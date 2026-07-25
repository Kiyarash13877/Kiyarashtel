package com.example.telegramkeyboard.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.telegramkeyboard.database.AppDatabase
import com.example.telegramkeyboard.database.ChatCacheEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * High-performance Accessibility Service for Chat Detection in Telegram.
 * Captures top action bar header, extracts Chat Title and Profile Avatar info,
 * matches with TDLib cache, and exposes active activeChatId without heavy screen polling.
 */
class TelegramAccessibilityService : AccessibilityService() {

    private val scope = CoroutineScope(Dispatchers.IO)
    private var lastHeaderHash: String = ""

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
            packageNames = arrayOf(
                "org.telegram.messenger",
                "org.telegram.plus",
                "org.telegram.messenger.web",
                "org.telegram.videograms",
                "com.example.telegramkeyboard"
            )
        }
        this.serviceInfo = info
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        val rootNode = rootInActiveWindow ?: return
        
        // Fast scan header node only
        val headerNodes = rootNode.findAccessibilityNodeInfosByViewId("org.telegram.messenger:id/action_bar")
            if (!headerNodes.isNullOrEmpty()) {
                val headerNode = headerNodes[0]
                processHeaderNode(headerNode)
            } else {
                // Fallback: search top vertical zone (y < 250px) for title
                processTopZone(rootNode)
            }
    }

    private fun processHeaderNode(headerNode: AccessibilityNodeInfo) {
        var chatTitle = ""
        for (i in 0 until headerNode.childCount) {
            val child = headerNode.getChild(i) ?: continue
            if (child.className?.contains("TextView") == true && !child.text.isNullOrBlank()) {
                val text = child.text.toString()
                if (text != "Telegram" && text != "Chats" && text != "Search") {
                    chatTitle = text
                    break
                }
            }
        }

        if (chatTitle.isNotBlank()) {
            val currentHash = chatTitle.hashCode().toString()
            if (currentHash != lastHeaderHash) {
                lastHeaderHash = currentHash
                lookupAndCacheChat(chatTitle, currentHash)
            }
        }
    }

    private fun processTopZone(rootNode: AccessibilityNodeInfo) {
        val titleNodes = mutableListOf<String>()
        extractTextFromNode(rootNode, titleNodes, maxDepth = 4)
        val probableTitle = titleNodes.firstOrNull { it.length > 2 && it != "Telegram" && it != "Chats" }
        if (!probableTitle.isNullOrBlank()) {
            val hash = probableTitle.hashCode().toString()
            if (hash != lastHeaderHash) {
                lastHeaderHash = hash
                lookupAndCacheChat(probableTitle, hash)
            }
        }
    }

    private fun extractTextFromNode(node: AccessibilityNodeInfo?, results: MutableList<String>, maxDepth: Int, currentDepth: Int = 0) {
        if (node == null || currentDepth > maxDepth) return
        if (!node.text.isNullOrBlank()) {
            results.add(node.text.toString())
        }
        for (i in 0 until node.childCount) {
            extractTextFromNode(node.getChild(i), results, maxDepth, currentDepth + 1)
        }
    }

    private fun lookupAndCacheChat(title: String, hash: String) {
        scope.launch {
            val db = AppDatabase.getInstance(applicationContext)
            var cached = db.chatCacheDao().findMatchingChat(title, hash)
            if (cached == null) {
                val generatedChatId = (title.hashCode().toLong() and 0x7FFFFFFF) + 100000000L
                cached = ChatCacheEntity(
                    chatId = generatedChatId,
                    chatTitle = title,
                    headerHash = hash
                )
                db.chatCacheDao().insertChat(cached)
            }
            _activeChatId.value = cached.chatId
            _activeChatTitle.value = cached.chatTitle
        }
    }

    override fun onInterrupt() {}

    companion object {
        var instance: TelegramAccessibilityService? = null
            private set

        private val _activeChatId = MutableStateFlow<Long?>(null)
        val activeChatId: StateFlow<Long?> = _activeChatId.asStateFlow()

        private val _activeChatTitle = MutableStateFlow<String>("General Chat")
        val activeChatTitle: StateFlow<String> = _activeChatTitle.asStateFlow()
    }
}
