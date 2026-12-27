package com.example.kasku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kasku.data.model.DompetDto
import com.example.kasku.data.model.TargetDto
import com.example.kasku.data.model.TargetRequest
import com.example.kasku.data.repository.DompetRepository
import com.example.kasku.data.repository.Resource
import com.example.kasku.data.repository.TargetRepository
import com.example.kasku.ui.util.Validators
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TargetUiState(
    val items: List<TargetDto> = emptyList(),
    val dompetList: List<DompetDto> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)

class TargetViewModel(
    private val targetRepo: TargetRepository,
    private val dompetRepo: DompetRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TargetUiState())
    val uiState: StateFlow<TargetUiState> = _uiState.asStateFlow()

    init {
        loadAll()
    }

    fun loadAll() {
        loadTarget(_uiState.value.query)
        viewModelScope.launch {
            val dRes = dompetRepo.getAll()
            if (dRes is Resource.Success) {
                _uiState.update { it.copy(dompetList = dRes.data) }
            }
        }
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        loadTarget(newQuery)
    }

    fun loadTarget(query: String = _uiState.value.query) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = targetRepo.getAll(query)) {
                is Resource.Success -> _uiState.update { it.copy(items = res.data, isLoading = false) }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun saveTarget(
        editId: Int?,
        dompetId: Int,
        namaTarget: String,
        targetNominalText: String,
        terkumpulText: String,
        tenggat: String,
        status: String,
        onSuccess: () -> Unit
    ) {
        val cleanNama = namaTarget.trim()
        val targetNom = Validators.parsePositiveDouble(targetNominalText)
        val terkumpul = Validators.parseNonNegativeDouble(terkumpulText)

        if (dompetId <= 0) {
            _uiState.update { it.copy(errorMessage = "Dompet tujuan wajib dipilih.") }
            return
        }
        if (cleanNama.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Nama target wajib diisi.") }
            return
        }
        if (targetNom == null) {
            _uiState.update { it.copy(errorMessage = "Nominal target harus > 0.") }
            return
        }
        if (terkumpul == null) {
            _uiState.update { it.copy(errorMessage = "Jumlah terkumpul harus >= 0.") }
            return
        }
        if (!Validators.isValidIsoDate(tenggat)) {
            _uiState.update { it.copy(errorMessage = "Format tenggat harus YYYY-MM-DD.") }
            return
        }

        val req = TargetRequest(
            dompetId = dompetId,
            namaTarget = cleanNama,
            targetNominal = targetNom,
            terkumpul = terkumpul,
            tenggat = tenggat.trim(),
            status = status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val res = if (editId == null) targetRepo.create(req) else targetRepo.update(editId, req)
            when (res) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            infoMessage = if (editId == null) "Target ditambahkan." else "Target diperbarui."
                        )
                    }
                    loadTarget()
                    onSuccess()
                }
                is Resource.Error -> _uiState.update { it.copy(isSaving = false, errorMessage = res.message) }
            }
        }
    }

    fun deleteTarget(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val res = targetRepo.delete(id)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, infoMessage = "Target dihapus.") }
                    loadTarget()
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.message) }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }
}