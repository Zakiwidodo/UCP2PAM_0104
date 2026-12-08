package com.example.ucp2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2.data.model.ApiResult
import com.example.ucp2.data.model.Katalog
import com.example.ucp2.data.repository.KatalogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KatalogUiState(
    val loading: Boolean = false,
    val items: List<Katalog> = emptyList(),
    val error: String? = null,
    val unauthorized: Boolean = false,
    val saving: Boolean = false,
    val formError: String? = null
)

class KatalogViewModel(private val repo: KatalogRepository) : ViewModel() {

    private val _state = MutableStateFlow(KatalogUiState())
    val state: StateFlow<KatalogUiState> = _state.asStateFlow()

    var query by mutableStateOf("")

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val r = repo.getAll(query.trim().ifBlank { null })) {
                is ApiResult.Success -> _state.update {
                    it.copy(loading = false, items = r.data.data ?: emptyList())
                }
                is ApiResult.Error -> _state.update {
                    it.copy(loading = false, error = r.message, unauthorized = r.code == 401)
                }
            }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            when (val r = repo.delete(id)) {
                is ApiResult.Success -> load()
                is ApiResult.Error -> _state.update {
                    it.copy(error = r.message, unauthorized = r.code == 401)
                }
            }
        }
    }

    // Create jika id == null, Update jika id terisi
    fun save(k: Katalog, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(saving = true, formError = null) }
            val r = if (k.id == null) repo.create(k) else repo.update(k.id, k)
            when (r) {
                is ApiResult.Success -> {
                    _state.update { it.copy(saving = false) }
                    onSuccess()
                }
                is ApiResult.Error -> _state.update {
                    it.copy(saving = false, formError = r.message, unauthorized = r.code == 401)
                }
            }
        }
    }

    fun clearFormError() {
        _state.update { it.copy(formError = null) }
    }

    // Dipanggil saat logout / 401 agar data lama tidak tersisa
    fun resetState() {
        query = ""
        _state.value = KatalogUiState()
    }
}