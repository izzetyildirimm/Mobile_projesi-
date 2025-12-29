package com.example.mobile_project.features.auth.domain.repositories

import com.example.mobile_project.features.auth.domain.entities.User
import com.example.mobile_project.features.auth.domain.entities.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(email: String, password: String, displayName: String): Result<User>
    suspend fun logout(): Result<Unit>
    suspend fun resetPassword(email: String): Result<Unit>
    suspend fun getCurrentUser(): Flow<User?>
    suspend fun updateUserProfile(user: User): Result<Unit>
    suspend fun getAllUsers(): Result<List<User>>
    suspend fun deleteUser(userId: String): Result<Unit>
    suspend fun updateUserRole(userId: String, role: String): Result<Unit>
    suspend fun toggleFollowReport(userId: String, reportId: String): Result<Unit>
    suspend fun banUser(userId: String): Result<Unit>
    suspend fun setUserRole(userId: String, role: UserRole): Result<Unit>
}
