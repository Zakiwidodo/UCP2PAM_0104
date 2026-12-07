package com.example.ucp2.data.model

import org.json.JSONObject
import retrofit2.Response
import java.io.IOException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

suspend fun <T> safeCall(call: suspend () -> Response<T>): ApiResult<T> {
    return try {
        val res = call()
        if (res.isSuccessful) {
            @Suppress("UNCHECKED_CAST")
            ApiResult.Success((res.body() ?: Unit) as T)
        } else {
            val serverMsg = try {
                JSONObject(res.errorBody()?.string() ?: "").optString("message")
            } catch (e: Exception) {
                ""
            }
            val msg = serverMsg.ifBlank {
                when (res.code()) {
                    400 -> "Data tidak valid"
                    401 -> "Sesi habis atau login gagal, silakan login ulang"
                    403 -> "Akses ditolak"
                    404 -> "Data tidak ditemukan"
                    else -> "Server error (${res.code()})"
                }
            }
            ApiResult.Error(msg, res.code())
        }
    } catch (e: IOException) {
        ApiResult.Error("Tidak dapat terhubung ke server")
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan")
    }
}