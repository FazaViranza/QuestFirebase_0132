package com.example.p14.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.p14.modeldata.DetailSiswa
import com.example.p14.modeldata.UIStateSiswa
import com.example.p14.modeldata.toDataSiswa
import com.example.p14.modeldata.toDetailSiswa
import com.example.p14.repositori.RepositorySiswa
import com.example.p14.view.route.DestinasiEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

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

    private val idSiswa = checkNotNull(savedStateHandle.get<Long>(DestinasiEdit.itemIdArg))
    var memuat by mutableStateOf(true)
        private set
    var tersedia by mutableStateOf(false)
        private set

    init {
        getSatuSiswa()
    }

    fun getSatuSiswa() {
        if (sibuk || selesai) return
        pesan = null
        memuat = true
        viewModelScope.launch {
            try {
                val siswa = repositorySiswa.getSatuSiswa(idSiswa)
                if (siswa == null) {
                    pesan = "Siswa tidak ditemukan."
                    tersedia = false
                } else {
                    updateUiState(siswa.toDetailSiswa())
                    tersedia = true
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                pesan = "Gagal memuat siswa. Periksa koneksi dan izin Firestore."
                tersedia = false
            } finally {
                memuat = false
            }
        }
    }

    fun editSatuSiswa() {
        if (sibuk || selesai || !tersedia || !uiStateSiswa.isEntryValid) return
        sibuk = true
        pesan = null
        viewModelScope.launch {
            try {
                repositorySiswa.editSatuSiswa(idSiswa, uiStateSiswa.detailSiswa.toDataSiswa())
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
