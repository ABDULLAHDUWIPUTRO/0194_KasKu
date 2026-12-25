package com.example.kasku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kasku.data.model.DompetDto
import com.example.kasku.data.repository.DompetRepository
import com.example.kasku.data.repository.Resource
import com.example.kasku.ui.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DompetUiState(
    val items: List<DompetDto> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class DompetViewModel(
    private val repository: DompetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DompetUiState())
    val uiState: StateFlow<DompetUiState> = _uiState.asStateFlow()

    init {
        loadDompet()
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        loadDompet(newQuery)
    }

    fun loadDompet(query: String = _uiState.value.query) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.getAll(query)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(items = res.data, isLoading = false) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun saveDompet(
        editId: Int?,
        nama: String,
        jenisDompet: String,
        saldoText: String,
        catatan: String,
        onSuccess: () -> Unit
    ) {
        val cleanNama = nama.trim()
        val saldo = Validators.parseNonNegativeDouble(saldoText)
        if (cleanNama.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Nama dompet wajib diisi.") }
            return
        }
        if (saldo == null) {
            _uiState.update { it.copy(errorMessage = "Saldo harus berupa angka >= 0.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val res = if (editId == null) {
                repository.create(cleanNama, jenisDompet, saldo, catatan.trim())
            } else {
                repository.update(editId, cleanNama, jenisDompet, saldo, catatan.trim())
            }
            when (res) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            infoMessage = if (editId == null) "Dompet ditambahkan." else "Dompet diperbarui."
                        )
                    }
                    loadDompet()
                    onSuccess()
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isSaving = false, errorMessage = res.message) }
                }
            }
        }
    }

    fun deleteDompet(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = repository.delete(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, infoMessage = "Dompet dihapus.") }
                    loadDompet()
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