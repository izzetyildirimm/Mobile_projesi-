package com.example.mobile_project.features.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mobile_project.features.auth.domain.entities.User
import com.example.mobile_project.features.auth.domain.entities.UserRole
import com.example.mobile_project.features.auth.domain.repositories.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val currentUser: User? = null,
    val error: String? = null,
    val users: List<User> = emptyList()
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow(AuthState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        observeAuthState()
    }

    private fun observeAuthState() {
        viewModelScope.launch {
            authRepository.getCurrentUser().collect { user ->
                _authState.value = _authState.value.copy(
                    isAuthenticated = user != null,
                    currentUser = user
                )
            }
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            
            authRepository.login(email, password)
                .onSuccess { user ->
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        currentUser = user,
                        error = null
                    )
                    onSuccess()
                }
                .onFailure { exception ->
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }

    fun register(email: String, password: String, displayName: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            
            authRepository.register(email, password, displayName)
                .onSuccess { user ->
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        currentUser = user,
                        error = null
                    )
                    onSuccess()
                }
                .onFailure { exception ->
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
                .onSuccess {
                    _authState.value = AuthState()
                    onSuccess()
                }
        }
    }

    fun resetPassword(email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true, error = null)
            
            authRepository.resetPassword(email)
                .onSuccess {
                    _authState.value = _authState.value.copy(isLoading = false, error = null)
                    onSuccess()
                }
                .onFailure { exception ->
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }

    fun loadAllUsers() {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isLoading = true)
            
            authRepository.getAllUsers()
                .onSuccess { users ->
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        users = users
                    )
                }
                .onFailure { exception ->
                    _authState.value = _authState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }

    fun deleteUser(userId: String) {
        viewModelScope.launch {
            authRepository.deleteUser(userId)
                .onSuccess {
                    loadAllUsers()
                }
        }
    }

    fun updateUserRole(userId: String, role: String) {
        viewModelScope.launch {
            authRepository.updateUserRole(userId, role)
                .onSuccess {
                    loadAllUsers()
                }
        }
    }

    fun toggleFollow(userId: String, reportId: String) {
        viewModelScope.launch {
            authRepository.toggleFollowReport(userId, reportId)
                // AuthState updates automatically via observeAuthState listener
        }
    }

    fun clearError() {
        _authState.value = _authState.value.copy(error = null)
    }

    suspend fun getAllUsers(): List<User> {
        return authRepository.getAllUsers().getOrElse { emptyList() }
    }

    suspend fun banUser(userId: String) {
        authRepository.banUser(userId)
    }

    suspend fun setUserRole(userId: String, role: UserRole) {
        authRepository.setUserRole(userId, role)
    }
}
