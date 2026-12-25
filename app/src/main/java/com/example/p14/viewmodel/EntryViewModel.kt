package com.example.p14.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.p14.modeldata.DetailSiswa
import com.example.p14.modeldata.UIStateSiswa
import com.example.p14.modeldata.toDataSiswa
import com.example.p14.repositori.RepositorySiswa
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class EntryViewModel(private val repositorySiswa: RepositorySiswa): ViewModel() {
    var sibuk by mutableStateOf(false)
        private set
    var selesai by mutableStateOf(false)
        private set
    var pesan by mutableStateOf<String?>(null)
        private set

    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    fun updateUiState(detailSiswa: DetailSiswa) {
        if (sibuk || selesai) return
        val valid = with(detailSiswa) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
        uiStateSiswa = UIStateSiswa(detailSiswa, valid)
        pesan = null
    }

    fun addSiswa() {
        if (sibuk || selesai || !uiStateSiswa.isEntryValid) return
        sibuk = true
        pesan = null
        viewModelScope.launch {
            try {
                repositorySiswa.postDataSiswa(uiStateSiswa.detailSiswa.toDataSiswa())
                selesai = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                pesan = "Gagal menyimpan data. Periksa koneksi dan izin Firestore."
            } finally {
                sibuk = false
            }
        }
    }
}
