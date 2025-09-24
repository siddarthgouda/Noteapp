package com.example.noteapp.data.models

data class User(
    val id: String,
    val username: String,
    val email: String
)

data class AuthResponse(
    val token: String,
    val user: User
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class SignupRequest(
    val username: String,
    val email: String,
    val password: String
)