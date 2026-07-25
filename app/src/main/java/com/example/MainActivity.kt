package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.example.telegramkeyboard.telegramengine.TdLibEngine
import com.example.telegramkeyboard.ui.SettingsScreen
import com.example.telegramkeyboard.ui.SetupWizardScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private lateinit var tdLibEngine: TdLibEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        tdLibEngine = TdLibEngine.getInstance(this)

        setContent {
            MyApplicationTheme {
                var isWizardActive by remember { mutableStateOf(false) }

                if (isWizardActive) {
                    SetupWizardScreen(
                        tdLibEngine = tdLibEngine,
                        onComplete = { isWizardActive = false }
                    )
                } else {
                    SettingsScreen(
                        tdLibEngine = tdLibEngine,
                        onOpenWizard = { isWizardActive = true }
                    )
                }
            }
        }
    }
}
