package com.example.ucp2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.data.remote.RetrofitClient
import com.example.ucp2.data.repository.AuthRepository
import com.example.ucp2.data.repository.KatalogRepository

class ViewModelFactory(private val tokenManager: TokenManager) : ViewModelProvider.Factory {

    private val api = RetrofitClient.create(tokenManager)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(AuthRepository(api, tokenManager)) as T
            modelClass.isAssignableFrom(KatalogViewModel::class.java) ->
                KatalogViewModel(KatalogRepository(api)) as T
            else -> throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}