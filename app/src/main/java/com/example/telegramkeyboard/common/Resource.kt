package com.example.telegramkeyboard.common

sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Resource<Nothing>()
    object Loading : Resource<Nothing>()
}

enum class AuthState {
    UNINITIALIZED,
    WAITING_FOR_API_CREDENTIALS,
    WAITING_FOR_PHONE_NUMBER,
    WAITING_FOR_CODE,
    WAITING_FOR_PASSWORD,
    AUTHORIZED,
    ERROR
}
