package com.example.kasku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kasku.data.model.DompetDto
import com.example.kasku.data.model.KategoriDto
import com.example.kasku.data.model.TransaksiDto
import com.example.kasku.data.model.TransaksiRequest
import com.example.kasku.data.repository.DompetRepository
import com.example.kasku.data.repository.KategoriRepository
import com.example.kasku.data.repository.Resource
import com.example.kasku.data.repository.TransaksiRepository
import com.example.kasku.ui.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransaksiUiState(
    val items: List<TransaksiDto> = emptyList(),
    val dompetList: List<DompetDto> = emptyList(),
    val kategoriList: List<KategoriDto> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class TransaksiViewModel(
    private val transaksiRepo: TransaksiRepository,
    private val dompetRepo: DompetRepository,
    private val kategoriRepo: KategoriRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransaksiUiState())
    val uiState: StateFlow<TransaksiUiState> = _uiState.asStateFlow()

    init {
        loadAll()
    }

    fun loadAll() {
        loadTransaksi(_uiState.value.query)
        viewModelScope.launch {
            val dRes = dompetRepo.getAll()
            val kRes = kategoriRepo.getAll()
            _uiState.update {
                it.copy(
                    dompetList = if (dRes is Resource.Success) dRes.data else it.dompetList,
                    kategoriList = if (kRes is Resource.Success) kRes.data else it.kategoriList
                )
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        loadTransaksi(newQuery)
    }

    fun loadTransaksi(query: String = _uiState.value.query) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = transaksiRepo.getAll(query)) {
                is Resource.Success -> _uiState.update { it.copy(items = res.data, isLoading = false) }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun saveTransaksi(
        editId: Int?,
        dompetId: Int,
        kategoriId: Int,
        jenis: String,
        nominalText: String,
        tanggal: String,
        catatan: String,
        onSuccess: () -> Unit
    ) {
        val nominal = Validators.parsePositiveDouble(nominalText)
        if (dompetId <= 0 || kategoriId <= 0) {
            _uiState.update { it.copy(errorMessage = "Dompet dan kategori wajib dipilih.") }
            return
        }
        if (nominal == null) {
            _uiState.update { it.copy(errorMessage = "Nominal harus berupa angka lebih dari 0.") }
            return
        }
        if (!Validators.isValidIsoDate(tanggal)) {
            _uiState.update { it.copy(errorMessage = "Format tanggal harus YYYY-MM-DD.") }
            return
        }

        val req = TransaksiRequest(
            dompetId = dompetId,
            kategoriId = kategoriId,
            jenis = jenis,
            nominal = nominal,
            tanggal = tanggal.trim(),
            catatan = catatan.trim().ifBlank { null }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val res = if (editId == null) transaksiRepo.create(req) else transaksiRepo.update(editId, req)
            when (res) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            infoMessage = if (editId == null) "Transaksi ditambahkan." else "Transaksi diperbarui."
                        )
                    }
                    loadTransaksi()
                    onSuccess()
                }
                is Resource.Error -> _uiState.update { it.copy(isSaving = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteTransaksi(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = transaksiRepo.delete(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, infoMessage = "Transaksi dihapus.") }
                    loadTransaksi()
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }
}