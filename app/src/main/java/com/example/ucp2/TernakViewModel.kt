package com.example.ucp2.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.Hewan
import com.example.ucp2.data.LoginRequest
import com.example.ucp2.data.RegisterRequest
import com.example.ucp2.data.RetrofitClient
import com.example.ucp2.data.TokenManager
import kotlinx.coroutines.launch

class TernakViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenManager = TokenManager(application)

    var isLoggedIn by mutableStateOf(tokenManager.getToken() != null)
        private set

    var hewanList by mutableStateOf<List<Hewan>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var infoMessage by mutableStateOf<String?>(null)
        private set

    fun clearMessages() {
        errorMessage = null
        infoMessage = null
    }

    private fun bearerToken(): String? {
        val raw = tokenManager.getToken() ?: return null
        return if (raw.startsWith("Bearer ", ignoreCase = true)) raw else "Bearer $raw"
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            try {
                val res = RetrofitClient.api.login(LoginRequest(email.trim(), password))
                if (res.isSuccessful) {
                    val token = res.body()?.token ?: res.body()?.data?.token
                    if (!token.isNullOrBlank()) {
                        tokenManager.saveToken(token)
                        isLoggedIn = true
                        fetchHewan()
                        onSuccess()
                    } else {
                        errorMessage = res.body()?.message ?: "Token tidak ditemukan pada respons login"
                    }
                } else {
                    errorMessage = "Login gagal (${res.code()}): periksa email & password"
                }
            } catch (e: Exception) {
                errorMessage = "Koneksi error: ${e.localizedMessage ?: "gagal terhubung ke server"}"
            } finally {
                isLoading = false
            }
        }
    }

    fun register(nama: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            try {
                val res = RetrofitClient.api.register(
                    RegisterRequest(nama.trim(), email.trim(), password)
                )
                if (res.isSuccessful) {
                    val token = res.body()?.token ?: res.body()?.data?.token
                    if (!token.isNullOrBlank()) {
                        tokenManager.saveToken(token)
                        isLoggedIn = true
                        fetchHewan()
                    }
                    infoMessage = res.body()?.message ?: "Registrasi berhasil"
                    onSuccess()
                } else {
                    errorMessage = "Registrasi gagal (${res.code()})"
                }
            } catch (e: Exception) {
                errorMessage = "Koneksi error: ${e.localizedMessage ?: "gagal terhubung ke server"}"
            } finally {
                isLoading = false
            }
        }
    }

    fun fetchHewan() {
        val auth = bearerToken() ?: return
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val res = RetrofitClient.api.getHewan(auth)
                if (res.isSuccessful) {
                    hewanList = res.body()?.data ?: emptyList()
                } else if (res.code() == 401) {
                    logout()
                    errorMessage = "Sesi berakhir, silakan login ulang"
                } else {
                    errorMessage = "Gagal memuat data hewan (${res.code()})"
                }
            } catch (e: Exception) {
                errorMessage = "Koneksi error: ${e.localizedMessage ?: "gagal memuat data"}"
            } finally {
                isLoading = false
            }
        }
    }

    fun addHewan(hewan: Hewan, onSuccess: () -> Unit = {}) {
        val auth = bearerToken() ?: return
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            try {
                val res = RetrofitClient.api.addHewan(auth, hewan)
                if (res.isSuccessful) {
                    infoMessage = "Data hewan berhasil ditambahkan"
                    fetchHewan()
                    onSuccess()
                } else {
                    errorMessage = "Gagal menambah hewan (${res.code()})"
                }
            } catch (e: Exception) {
                errorMessage = "Koneksi error: ${e.localizedMessage ?: "gagal menambah data"}"
            } finally {
                isLoading = false
            }
        }
    }

    fun updateHewan(id: Int, hewan: Hewan, onSuccess: () -> Unit = {}) {
        val auth = bearerToken() ?: return
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            try {
                val res = RetrofitClient.api.updateHewan(auth, id, hewan)
                if (res.isSuccessful) {
                    infoMessage = "Data hewan berhasil diperbarui"
                    fetchHewan()
                    onSuccess()
                } else {
                    errorMessage = "Gagal memperbarui hewan (${res.code()})"
                }
            } catch (e: Exception) {
                errorMessage = "Koneksi error: ${e.localizedMessage ?: "gagal memperbarui data"}"
            } finally {
                isLoading = false
            }
        }
    }

    fun deleteHewan(id: Int) {
        val auth = bearerToken() ?: return
        viewModelScope.launch {
            isLoading = true
            clearMessages()
            try {
                val res = RetrofitClient.api.deleteHewan(auth, id)
                if (res.isSuccessful) {
                    infoMessage = "Data hewan berhasil dihapus"
                    fetchHewan()
                } else {
                    errorMessage = "Gagal menghapus hewan (${res.code()})"
                }
            } catch (e: Exception) {
                errorMessage = "Koneksi error: ${e.localizedMessage ?: "gagal menghapus data"}"
            } finally {
                isLoading = false
            }
        }
    }

    fun logout() {
        tokenManager.clearToken()
        hewanList = emptyList()
        isLoggedIn = false
    }
}