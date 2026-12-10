package com.example.data.request

data class PasswordResetMailRequest(
    val email: String
)

data class PasswordResetCodeRequest(
    val email: String,
    val code: String
)

data class PasswordResetRequest(
    val email: String,
    val code: String,
    val newPassword: String
)
