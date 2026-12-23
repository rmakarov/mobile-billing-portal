package com.rm.mybillingportal.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rm.mybillingportal.data.model.User
import com.rm.mybillingportal.data.repository.AuthRepository
import com.rm.mybillingportal.data.repository.BillingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: BillingRepository = BillingRepository(),
    private val authRepository: AuthRepository? = null  // Добавили
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState

    // Убрали _currentUser — теперь навигация передаёт userId, а Dashboard сам загрузит данные

    fun login(login: String, password: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            val result = repository.login(login, password)
            _uiState.value = when {
                result.isSuccess -> {
                    val user = result.getOrNull()
                    user?.let {
                        authRepository?.saveSession(it.id, it.login)
                        LoginUiState.Success(it.id)  // it.id точно не null внутри let
                    } ?: LoginUiState.Error("Пользователь не найден")
                }
                else -> LoginUiState.Error(result.exceptionOrNull()?.message ?: "Ошибка")
            }
        }
    }

    fun resetError() {
        _uiState.value = LoginUiState.Idle
    }
}

sealed class LoginUiState {
    object Idle : LoginUiState()
    object Loading : LoginUiState()
    data class Success(val userId: String) : LoginUiState()  // Теперь несёт userId
    data class Error(val message: String) : LoginUiState()
}