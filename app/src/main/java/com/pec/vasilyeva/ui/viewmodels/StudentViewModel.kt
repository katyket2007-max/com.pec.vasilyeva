package com.pec.vasilyeva.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pec.vasilyeva.data.api.RetrofitInstance
import com.pec.vasilyeva.data.models.LoginRequest
import com.pec.vasilyeva.data.models.Student
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val student: Student) : LoginState()
    data class Error(val message: String) : LoginState()
}

class StudentViewModel : ViewModel() {
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    private val _currentStudent = MutableStateFlow<Student?>(null)
    val currentStudent: StateFlow<Student?> = _currentStudent

    private val _localAvatarUri = MutableStateFlow<String?>(null)
    val localAvatarUri: StateFlow<String?> = _localAvatarUri

    fun updateAvatar(uri: String) {
        _localAvatarUri.value = uri
    }

    fun login(code: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val student = RetrofitInstance.api.login(LoginRequest(code))
                _currentStudent.value = student
                _loginState.value = LoginState.Success(student)
            } catch (e: Exception) {
                _loginState.value = LoginState.Error(e.message ?: "Ошибка входа")
            }
        }
    }

    fun logout() {
        _currentStudent.value = null
        _loginState.value = LoginState.Idle
    }
}
