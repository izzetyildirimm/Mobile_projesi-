package com.example.mobile_project.features.auth.domain.entities

data class User(
    val id: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: UserRole = UserRole.USER,
    val isBanned: Boolean = false,
    val following: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

enum class UserRole {
    ADMIN,
    USER
}
