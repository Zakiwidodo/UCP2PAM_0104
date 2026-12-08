package com.example.ucp2.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session")

class TokenManager(private val context: Context) {

    private val KEY = stringPreferencesKey("jwt")

    val token: Flow<String?> = context.dataStore.data.map { it[KEY] }

    suspend fun save(token: String) {
        context.dataStore.edit { it[KEY] = token }
    }

    suspend fun clear() {
        context.dataStore.edit { it.remove(KEY) }
    }
}