package com.example.telegramkeyboard.keyboard

import android.inputmethodservice.InputMethodService
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.*
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.telegramkeyboard.accessibility.TelegramAccessibilityService
import com.example.telegramkeyboard.database.AppDatabase
import com.example.telegramkeyboard.database.QuickItemEntity
import com.example.telegramkeyboard.language.LanguageEngine
import com.example.telegramkeyboard.telegramengine.TdLibEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

/**
 * Modern Android Input Method Service (IME Keyboard).
 * Hosts Jetpack Compose Keypad, Quick Panel, and integrates with Telegram TDLib.
 */
class TelegramInputMethodService : InputMethodService(), LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val viewModelStoreValue = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = viewModelStoreValue
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val undoStack = mutableListOf<String>()
    private val redoStack = mutableListOf<String>()

    private lateinit var db: AppDatabase
    private lateinit var tdLibEngine: TdLibEngine
    private val languageEngine = LanguageEngine()
    private val scope = CoroutineScope(Dispatchers.Main)
    private var composeView: ComposeView? = null

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        db = AppDatabase.getInstance(this)
        tdLibEngine = TdLibEngine.getInstance(this)
    }

    override fun onCreateInputView(): View {
        val view = ComposeView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setViewTreeLifecycleOwner(this@TelegramInputMethodService)
            setViewTreeViewModelStoreOwner(this@TelegramInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@TelegramInputMethodService)

            setContent {
                val activeChatTitle by TelegramAccessibilityService.activeChatTitle.collectAsState()
                val quickItems by db.quickItemDao().getRecents().collectAsState(initial = emptyList())

                KeyboardMainView(
                    activeChatTitle = activeChatTitle,
                    quickItems = quickItems,
                    languageEngine = languageEngine,
                    onKeyPress = { text ->
                        triggerHaptic()
                        saveStateForUndo()
                        currentInputConnection?.commitText(text, 1)
                    },
                    onDelete = {
                        triggerHaptic()
                        saveStateForUndo()
                        currentInputConnection?.deleteSurroundingText(1, 0)
                    },
                    onEnter = {
                        triggerHaptic()
                        currentInputConnection?.performEditorAction(EditorInfo.IME_ACTION_SEND)
                    },
                    onSpace = {
                        triggerHaptic()
                        saveStateForUndo()
                        currentInputConnection?.commitText(" ", 1)
                    },
                    onCursorSwipe = { offset ->
                        triggerHaptic()
                        val currentPos = currentInputConnection?.getExtractedText(ExtractedTextRequest(), 0)?.selectionStart ?: 0
                        val newPos = (currentPos + offset).coerceAtLeast(0)
                        currentInputConnection?.setSelection(newPos, newPos)
                    },
                    onUndo = { performUndo() },
                    onRedo = { performRedo() },
                    onMediaSend = { item -> handleMediaSend(item) },
                    onOpenSettings = {
                        val intent = packageManager.getLaunchIntentForPackage(packageName)
                        intent?.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        if (intent != null) startActivity(intent)
                    }
                )
            }
        }
        composeView = view
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (lifecycleRegistry.currentState == Lifecycle.State.CREATED) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
    }

    override fun onEvaluateInputViewShown(): Boolean {
        super.onEvaluateInputViewShown()
        return true
    }

    private fun handleMediaSend(item: QuickItemEntity) {
        val activeChatId = TelegramAccessibilityService.activeChatId.value ?: 0L
        tdLibEngine.sendMediaToChat(activeChatId, item) { success ->
            if (item.type == com.example.telegramkeyboard.database.QuickItemType.EMOJI) {
                currentInputConnection?.commitText(item.contentUrl, 1)
            }
        }
    }

    private fun saveStateForUndo() {
        val text = currentInputConnection?.getExtractedText(ExtractedTextRequest(), 0)?.text?.toString() ?: ""
        undoStack.add(text)
        if (undoStack.size > 20) undoStack.removeAt(0)
        redoStack.clear()
    }

    private fun performUndo() {
        if (undoStack.isNotEmpty()) {
            val previous = undoStack.removeAt(undoStack.lastIndex)
            val current = currentInputConnection?.getExtractedText(ExtractedTextRequest(), 0)?.text?.toString() ?: ""
            redoStack.add(current)
            currentInputConnection?.setSelection(0, current.length)
            currentInputConnection?.commitText(previous, 1)
        }
    }

    private fun performRedo() {
        if (redoStack.isNotEmpty()) {
            val next = redoStack.removeAt(redoStack.lastIndex)
            val current = currentInputConnection?.getExtractedText(ExtractedTextRequest(), 0)?.text?.toString() ?: ""
            undoStack.add(current)
            currentInputConnection?.setSelection(0, current.length)
            currentInputConnection?.commitText(next, 1)
        }
    }

    private fun triggerHaptic() {
        try {
            val vibrator = getSystemService(VIBRATOR_SERVICE) as? Vibrator
            if (vibrator?.hasVibrator() == true) {
                vibrator.vibrate(VibrationEffect.createOneShot(12, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Exception) {}
    }

    override fun onDestroy() {
        try {
            if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
                lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            }
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        } catch (_: Exception) {}
        super.onDestroy()
    }
}
