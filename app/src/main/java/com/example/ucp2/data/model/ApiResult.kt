package com.example.ucp2.data.model

import org.json.JSONObject
import retrofit2.Response
import android.util.Log
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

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
        Log.e("safeCall", "Network error: ${e::class.java.name}: ${e.message}", e)
        val detail = when (e) {
            is SocketTimeoutException -> "Koneksi timeout"
            is ConnectException -> "Server menolak koneksi (cek IP/port & firewall)"
            is UnknownHostException -> "Alamat server tidak ditemukan"
            else -> e.message ?: e::class.java.simpleName
        }
        ApiResult.Error("Tidak dapat terhubung ke server: $detail")
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Terjadi kesalahan")
    }
}