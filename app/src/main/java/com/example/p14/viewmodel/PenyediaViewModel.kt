package com.example.p14.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.p14.repositori.AplikasiDataSiswa

fun CreationExtras.aplikasiDataSiswa(): AplikasiDataSiswa =
    checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as? AplikasiDataSiswa) {
        "Periksa android:name pada AndroidManifest.xml"
    }

private fun CreationExtras.repo() = aplikasiDataSiswa().container.repositorySiswa

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { HomeViewModel(repo()) }
        initializer { EntryViewModel(repo()) }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                repo()
            )
        }
        initializer {
            EditViewModel(
                this.createSavedStateHandle(),
                repo()
            )
        }
    }
}
