package com.example.ucp2.data.repository

import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.model.ApiResult
import com.example.ucp2.data.model.LoginRequest
import com.example.ucp2.data.model.LoginResponse
import com.example.ucp2.data.model.safeCall
import com.example.ucp2.data.remote.ApiService
import kotlinx.coroutines.flow.first

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): ApiResult<LoginResponse> {
        val result = safeCall { api.login(LoginRequest(email, password)) }
        if (result is ApiResult.Success) {
            result.data.token?.let { tokenManager.save(it) }
        }
        return result
    }

    suspend fun logout() {
        tokenManager.clear()
    }

    suspend fun isLoggedIn(): Boolean = !tokenManager.token.first().isNullOrBlank()
}