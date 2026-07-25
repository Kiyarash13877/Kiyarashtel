package com.example.telegramkeyboard.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_sessions")
data class UserSessionEntity(
    @PrimaryKey val id: Int = 1,
    val encryptedApiId: String = "",
    val encryptedApiHash: String = "",
    val encryptedPhoneNumber: String = "",
    val authState: String = "UNINITIALIZED",
    val userId: Long = 0L,
    val userName: String = "",
    val userPhone: String = "",
    val isSessionValid: Boolean = false,
    val lastActiveTimestamp: Long = System.currentTimeMillis()
)
