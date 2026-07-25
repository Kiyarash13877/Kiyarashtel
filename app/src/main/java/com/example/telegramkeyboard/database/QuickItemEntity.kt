package com.example.telegramkeyboard.database

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class QuickItemType {
    EMOJI, STICKER, GIF, VOICE, VIDEO_NOTE
}

@Entity(tableName = "quick_items")
data class QuickItemEntity(
    @PrimaryKey val id: String,
    val type: QuickItemType,
    val contentUrl: String,
    val thumbnailUrl: String = "",
    val title: String = "",
    val isFavorite: Boolean = false,
    val useCount: Int = 0,
    val lastUsedTimestamp: Long = System.currentTimeMillis()
)
