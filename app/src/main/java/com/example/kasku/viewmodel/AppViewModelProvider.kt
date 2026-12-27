package com.example.kasku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kasku.KasKuApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(kasKuApp().container.authRepository)
            KategoriViewModel(kasKuApp().container.kategoriRepository)
            DompetViewModel(kasKuApp().container.dompetRepository)
            BerandaViewModel(kasKuApp().container.transaksiRepository)
            TransaksiViewModel(
                kasKuApp().container.transaksiRepository,
                kasKuApp().container.dompetRepository,
                kasKuApp().container.kategoriRepository
            )
            AnggaranViewModel(
                kasKuApp().container.anggaranRepository,
                kasKuApp().container.kategoriRepository
            )
            TargetViewModel(
                kasKuApp().container.targetRepository,
                kasKuApp().container.dompetRepository
            )
        }
    }
}


fun CreationExtras.kasKuApp(): KasKuApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KasKuApplication)