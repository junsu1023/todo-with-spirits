package com.example.data.request

data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)
