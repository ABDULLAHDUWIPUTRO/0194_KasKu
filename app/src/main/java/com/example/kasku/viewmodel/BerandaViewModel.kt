package com.example.kasku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kasku.data.model.RingkasanDto
import com.example.kasku.data.model.TransaksiDto
import com.example.kasku.data.repository.Resource
import com.example.kasku.data.repository.TransaksiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BerandaUiState(
    val ringkasan: RingkasanDto = RingkasanDto(0.0, 0.0, 0.0),
    val recentTransaksi: List<TransaksiDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class BerandaViewModel(
    private val transaksiRepository: TransaksiRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BerandaUiState())
    val uiState: StateFlow<BerandaUiState> = _uiState.asStateFlow()

    init {
        loadBeranda()
    }

    fun loadBeranda() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val ringRes = transaksiRepository.getRingkasan()
            val trxRes = transaksiRepository.getAll()

            val err = (ringRes as? Resource.Error)?.message ?: (trxRes as? Resource.Error)?.message
            _uiState.update {
                it.copy(
                    ringkasan = if (ringRes is Resource.Success) ringRes.data else it.ringkasan,
                    recentTransaksi = if (trxRes is Resource.Success) trxRes.data.take(5) else it.recentTransaksi,
                    isLoading = false,
                    errorMessage = err
                )
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}