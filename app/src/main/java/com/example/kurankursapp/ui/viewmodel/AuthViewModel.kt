package com.example.kurankursapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.kurankursapp.data.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(app: Application, private val authRepo: AuthRepository) : AndroidViewModel(app) {
    val loggedIn: StateFlow<Boolean> = authRepo.isLoggedInFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun login(email: String, password: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = authRepo.login(email, password)
            onResult(result.isSuccess)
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
}
