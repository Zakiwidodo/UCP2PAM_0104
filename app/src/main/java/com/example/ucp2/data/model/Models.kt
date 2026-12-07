package com.example.ucp2.data.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null
)

data class Katalog(
    val id: Int? = null,
    val nama: String = "",
    val jenis: String = "",
    val harga: Int = 0,
    val deskripsi: String? = null
)

data class KatalogResponse(
    val message: String? = null,
    val data: List<Katalog>? = null
)