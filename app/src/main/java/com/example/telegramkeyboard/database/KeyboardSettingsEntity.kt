package com.example.telegramkeyboard.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "keyboard_settings")
data class KeyboardSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val themeMode: String = "TELEGRAM_DARK", // TELEGRAM_DARK, LIGHT, OLED_BLACK, SYSTEM
    val keyboardHeightDp: Int = 260,
    val enableSound: Boolean = true,
    val soundVolume: Float = 0.5f,
    val enableVibration: Boolean = true,
    val vibrationStrengthMs: Int = 15,
    val enableNumberRow: Boolean = true,
    val currentLanguageCode: String = "en",
    val activeLanguagesCsv: String = "en,fa,ar",
    val selectedVoiceEffect: String = "NONE",
    val selectedVideoEffect: String = "NONE"
)
