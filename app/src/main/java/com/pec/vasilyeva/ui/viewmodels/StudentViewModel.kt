package com.pec.vasilyeva.ui.viewmodels

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pec.vasilyeva.data.api.RetrofitInstance
import com.pec.vasilyeva.data.models.LoginRequest
import com.pec.vasilyeva.data.models.Student
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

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

    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading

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

    fun uploadAvatar(imageBytes: ByteArray) {
        val student = _currentStudent.value ?: return
        viewModelScope.launch {
            _isUploading.value = true
            try {
                val requestFile = imageBytes.toRequestBody("image/png".toMediaTypeOrNull())
                val body = MultipartBody.Part.createFormData("file", "avatar.png", requestFile)
                
                RetrofitInstance.api.uploadAvatar(student.id, body)
                
                // Refresh student data to get new avatar_base64
                login(student.id) 
            } catch (e: Exception) {
                // Handle error (maybe add an error flow)
            } finally {
                _isUploading.value = false
            }
        }
    }

    fun uploadAvatarFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                if (bytes != null) {
                    uploadAvatar(bytes)
                }
            } catch (e: Exception) {
                // Log or handle error
            }
        }
    }

    fun uploadAvatarFromResource(context: Context, resId: Int) {
        viewModelScope.launch {
            try {
                val inputStream = context.resources.openRawResource(resId)
                val bytes = inputStream.readBytes()
                uploadAvatar(bytes)
            } catch (e: Exception) {
                // Log or handle error
            }
        }
    }

    fun logout() {
        _currentStudent.value = null
        _loginState.value = LoginState.Idle
    }
}
