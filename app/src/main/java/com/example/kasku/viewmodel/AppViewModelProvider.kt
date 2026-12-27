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
        }
        initializer {
            KategoriViewModel(kasKuApp().container.kategoriRepository)
        }
        initializer {
            DompetViewModel(kasKuApp().container.dompetRepository)
        }
        initializer {
            BerandaViewModel(kasKuApp().container.transaksiRepository)
        }
        initializer {
            TransaksiViewModel(
                kasKuApp().container.transaksiRepository,
                kasKuApp().container.dompetRepository,
                kasKuApp().container.kategoriRepository
            )
        }
        initializer {
            AnggaranViewModel(
                kasKuApp().container.anggaranRepository,
                kasKuApp().container.kategoriRepository
            )
        }
        initializer {
            TargetViewModel(
                kasKuApp().container.targetRepository,
                kasKuApp().container.dompetRepository
            )
        }
    }
}

fun CreationExtras.kasKuApp(): KasKuApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KasKuApplication)