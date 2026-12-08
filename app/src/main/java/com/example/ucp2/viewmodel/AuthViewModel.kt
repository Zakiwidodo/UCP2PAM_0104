package com.example.ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.ApiResult
import com.example.ucp2.data.repository.AuthRepository
import kotlinx.coroutines.launch

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var loading by mutableStateOf(false)
    var error by mutableStateOf<String?>(null)

    // null = masih mengecek token, true = sudah login, false = belum login
    // Hanya dibaca sekali saat app dibuka, tidak diubah saat login/logout
    var isLoggedIn by mutableStateOf<Boolean?>(null)
        private set

    init {
        viewModelScope.launch {
            isLoggedIn = repo.isLoggedIn()
        }
    }

    fun login(onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            error = "Email dan password wajib diisi"
            return
        }
        viewModelScope.launch {
            loading = true
            error = null
            when (val r = repo.login(email.trim(), password)) {
                is ApiResult.Success -> {
                    if (r.data.token.isNullOrBlank()) error = "Token tidak diterima dari server"
                    else onSuccess()
                }
                is ApiResult.Error -> error = r.message
            }
            loading = false
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            password = ""
            error = null
            onDone()
        }
    }
}