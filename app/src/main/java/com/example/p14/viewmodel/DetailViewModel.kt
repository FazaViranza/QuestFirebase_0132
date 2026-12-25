package com.example.p14.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.p14.modeldata.Siswa
import com.example.p14.repositori.RepositorySiswa
import com.example.p14.view.route.DestinasiDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

sealed interface StatusUIDetail {
    data class Success(val satusiswa: Siswa) : StatusUIDetail
    object Error : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    var sibuk by mutableStateOf(false)
        private set
    var selesai by mutableStateOf(false)
        private set
    var pesan by mutableStateOf<String?>(null)
        private set

    private val idSiswa = checkNotNull(savedStateHandle.get<Long>(DestinasiDetail.itemIdArg))
    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set
    private var pemuatan: kotlinx.coroutines.Job? = null

    fun getSatuSiswa() {
        if (sibuk || selesai) return
        pesan = null
        pemuatan?.cancel()
        statusUIDetail = StatusUIDetail.Loading
        pemuatan = viewModelScope.launch {
            try {
                val siswa = repositorySiswa.getSatuSiswa(idSiswa)
                if (siswa == null) {
                    pesan = "Siswa tidak ditemukan."
                    statusUIDetail = StatusUIDetail.Error
                } else {
                    statusUIDetail = StatusUIDetail.Success(siswa)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                pesan = "Gagal memuat siswa. Periksa koneksi dan izin Firestore."
                statusUIDetail = StatusUIDetail.Error
            }
        }
    }

    fun hapusSatuSiswa() {
        if (sibuk || selesai || statusUIDetail !is StatusUIDetail.Success) return
        sibuk = true
        pesan = null
        viewModelScope.launch {
            try {
                repositorySiswa.hapusSatuSiswa(idSiswa)
                selesai = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                pesan = "Gagal menghapus data. Periksa koneksi dan izin Firestore."
            } finally {
                sibuk = false
            }
        }
    }
}
