package com.example.kurankursapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kurankursapp.data.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuthException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(app: Application, private val authRepo: AuthRepository) : AndroidViewModel(app) {
    val loggedIn: StateFlow<Boolean> = authRepo.isLoggedInFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    fun login(email: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            _loginError.value = null
            val result = authRepo.login(email, password)
            if (result.isSuccess) {
                onResult(true)
            } else {
                val message = mapLoginError(result.exceptionOrNull())
                _loginError.value = message
                onResult(false)
            }
        }
    }

    fun register(email: String, password: String, firstName: String, lastName: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = authRepo.register(email, password, firstName, lastName)
            onResult(result.isSuccess)
        }
    }

    fun logout() {
        authRepo.logout()
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    private fun mapLoginError(ex: Throwable?): String {
        return when (ex) {
            is FirebaseAuthException -> when (ex.errorCode) {
                "ERROR_INVALID_EMAIL" -> "Geçersiz e-posta formatı."
                "ERROR_USER_NOT_FOUND" -> "Bu e-posta ile kayıtlı kullanıcı bulunamadı."
                "ERROR_WRONG_PASSWORD" -> "E-posta veya şifre hatalı."
                "ERROR_USER_DISABLED" -> "Hesap devre dışı bırakılmış. Lütfen destek ile iletişime geçin."
                "ERROR_TOO_MANY_REQUESTS" -> "Çok fazla başarısız deneme. Lütfen birkaç dakika sonra tekrar deneyin."
                "ERROR_NETWORK_REQUEST_FAILED" -> "Ağ bağlantısı kurulamadı. İnternet bağlantınızı kontrol edin."
                else -> "Giriş başarısız. Lütfen e-posta ve şifrenizi kontrol edin."
            }
            else -> "Giriş başarısız. Lütfen e-posta ve şifrenizi kontrol edin."
        }
    }
}
