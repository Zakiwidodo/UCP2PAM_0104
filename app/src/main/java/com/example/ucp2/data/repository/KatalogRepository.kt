package com.example.ucp2.data.repository

import com.example.ucp2.data.model.Katalog
import com.example.ucp2.data.model.safeCall
import com.example.ucp2.data.remote.ApiService

class KatalogRepository(private val api: ApiService) {
    suspend fun getAll(search: String?) = safeCall { api.getAll(search) }
    suspend fun create(k: Katalog) = safeCall { api.create(k) }
    suspend fun update(id: Int, k: Katalog) = safeCall { api.update(id, k) }
    suspend fun delete(id: Int) = safeCall { api.delete(id) }
}