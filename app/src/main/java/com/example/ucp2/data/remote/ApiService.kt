package com.example.ucp2.data.remote

import com.example.ucp2.data.model.Katalog
import com.example.ucp2.data.model.KatalogResponse
import com.example.ucp2.data.model.LoginRequest
import com.example.ucp2.data.model.LoginResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @GET("api/v1/hewan")
    suspend fun getAll(@Query("search") search: String? = null): Response<KatalogResponse>

    @POST("api/v1/hewan")
    suspend fun create(@Body body: Katalog): Response<ResponseBody>

    @PUT("api/v1/hewan/{id}")
    suspend fun update(@Path("id") id: Int, @Body body: Katalog): Response<ResponseBody>

    @DELETE("api/v1/hewan/{id}")
    suspend fun delete(@Path("id") id: Int): Response<ResponseBody>
}