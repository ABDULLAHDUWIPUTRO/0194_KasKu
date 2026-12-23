package com.example.kasku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kasku.data.model.KategoriDto
import com.example.kasku.data.repository.KategoriRepository
import com.example.kasku.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KategoriUiState(
    val items: List<KategoriDto> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class KategoriViewModel(
    private val repository: KategoriRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(KategoriUiState())
    val uiState: StateFlow<KategoriUiState> = _uiState.asStateFlow()

    init {
        loadKategori()
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        loadKategori(newQuery)
    }

    fun loadKategori(query: String = _uiState.value.query) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getAll(q = query)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(items = res.data, isLoading = false) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun saveKategori(
        editId: Int?,
        nama: String,
        jenis: String,
        deskripsi: String,
        onSuccess: () -> Unit
    ) {
        val cleanNama = nama.trim()
        if (cleanNama.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Nama kategori wajib diisi.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val res = if (editId == null) {
                repository.create(cleanNama, jenis, deskripsi.trim())
            } else {
                repository.update(editId, cleanNama, jenis, deskripsi.trim())
            }
            when (res) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            infoMessage = if (editId == null) "Kategori ditambahkan." else "Kategori diperbarui."
                        )
                    }
                    loadKategori()
                    onSuccess()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteKategori(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.delete(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, infoMessage = "Kategori dihapus.") }
                    loadKategori()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }
}