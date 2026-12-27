package com.example.kasku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kasku.data.model.AnggaranDto
import com.example.kasku.data.model.AnggaranRequest
import com.example.kasku.data.model.KategoriDto
import com.example.kasku.data.repository.AnggaranRepository
import com.example.kasku.data.repository.KategoriRepository
import com.example.kasku.data.repository.Resource
import com.example.kasku.ui.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnggaranUiState(
    val items: List<AnggaranDto> = emptyList(),
    val kategoriList: List<KategoriDto> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class AnggaranViewModel(
    private val anggaranRepo: AnggaranRepository,
    private val kategoriRepo: KategoriRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnggaranUiState())
    val uiState: StateFlow<AnggaranUiState> = _uiState.asStateFlow()

    init {
        loadAll()
    }

    fun loadAll() {
        loadAnggaran(_uiState.value.query)
        viewModelScope.launch {
            val kRes = kategoriRepo.getAll()
            if (kRes is Resource.Success) {
                _uiState.update { it.copy(kategoriList = kRes.data) }
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        loadAnggaran(newQuery)
    }

    fun loadAnggaran(query: String = _uiState.value.query) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = anggaranRepo.getAll(query)) {
                is Resource.Success -> _uiState.update { it.copy(items = res.data, isLoading = false) }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun saveAnggaran(
        editId: Int?,
        kategoriId: Int,
        bulanText: String,
        tahunText: String,
        batasText: String,
        terpakaiText: String,
        catatan: String,
        onSuccess: () -> Unit
    ) {
        val bulan = Validators.isValidBulan(bulanText)
        val tahun = Validators.isValidTahun(tahunText)
        val batas = Validators.parsePositiveDouble(batasText)
        val terpakai = Validators.parseNonNegativeDouble(terpakaiText)

        if (kategoriId <= 0) {
            _uiState.update { it.copy(errorMessage = "Kategori wajib dipilih.") }
            return
        }
        if (bulan == null) {
            _uiState.update { it.copy(errorMessage = "Bulan harus 1 sampai 12.") }
            return
        }
        if (tahun == null) {
            _uiState.update { it.copy(errorMessage = "Tahun harus 2000 sampai 2100.") }
            return
        }
        if (batas == null) {
            _uiState.update { it.copy(errorMessage = "Batas nominal harus > 0.") }
            return
        }
        if (terpakai == null) {
            _uiState.update { it.copy(errorMessage = "Jumlah terpakai harus >= 0.") }
            return
        }

        val req = AnggaranRequest(
            kategoriId = kategoriId,
            bulan = bulan,
            tahun = tahun,
            batasNominal = batas,
            terpakai = terpakai,
            catatan = catatan.trim().ifBlank { null }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val res = if (editId == null) anggaranRepo.create(req) else anggaranRepo.update(editId, req)
            when (res) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            infoMessage = if (editId == null) "Anggaran ditambahkan." else "Anggaran diperbarui."
                        )
                    }
                    loadAnggaran()
                    onSuccess()
                }
                is Resource.Error -> _uiState.update { it.copy(isSaving = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteAnggaran(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = anggaranRepo.delete(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, infoMessage = "Anggaran dihapus.") }
                    loadAnggaran()
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }
}