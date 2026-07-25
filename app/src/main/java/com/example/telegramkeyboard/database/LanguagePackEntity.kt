package com.example.telegramkeyboard.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "language_packs")
data class LanguagePackEntity(
    @PrimaryKey val code: String, // e.g., "fa", "en", "ar", "tr", "ru", "de", "fr", "es"
    val displayName: String,
    val nativeName: String,
    val isPrimary: Boolean = false,
    val isActive: Boolean = false,
    val isRtl: Boolean = false,
    val installedTimestamp: Long = System.currentTimeMillis()
)
