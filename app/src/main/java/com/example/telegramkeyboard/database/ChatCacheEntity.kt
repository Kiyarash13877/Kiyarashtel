package com.example.telegramkeyboard.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_caches")
data class ChatCacheEntity(
    @PrimaryKey val chatId: Long,
    val chatTitle: String,
    val profilePhotoUri: String = "",
    val headerHash: String = "",
    val lastDetectedTimestamp: Long = System.currentTimeMillis()
)
