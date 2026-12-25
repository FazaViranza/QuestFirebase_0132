package com.example.p14.repositori

import com.example.p14.modeldata.Siswa
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID
import kotlinx.coroutines.tasks.await

interface RepositorySiswa {
    suspend fun getDataSiswa(): List<Siswa>
    suspend fun postDataSiswa(siswa: Siswa)
    suspend fun getSatuSiswa(id: Long): Siswa?
    suspend fun editSatuSiswa(id: Long, siswa: Siswa)
    suspend fun hapusSatuSiswa(id: Long)
}

class FirebaseRepositorySiswa : RepositorySiswa {
    private val collection = FirebaseFirestore.getInstance().collection("siswa")

    private fun DocumentSnapshot.asSiswa() = Siswa(
        id = requireNotNull(getLong("id")) { "ID siswa tidak tersedia" },
        nama = getString("nama").orEmpty(),
        alamat = getString("alamat").orEmpty(),
        telpon = getString("telpon") ?: getString("telepon").orEmpty()
    )

    private fun Siswa.fields(): Map<String, Any> = mapOf(
        "nama" to nama.trim(),
        "alamat" to alamat.trim(),
        "telpon" to telpon.trim()
    )

    private suspend fun cari(id: Long): DocumentSnapshot? {
        val docs = collection.whereEqualTo("id", id).limit(2L).get().await().documents
        check(docs.size <= 1) { "ID siswa ganda. Periksa data di Firestore." }
        return docs.singleOrNull()
    }

    override suspend fun getDataSiswa(): List<Siswa> {
        val daftar = collection.get().await().documents.map { it.asSiswa() }
        check(daftar.distinctBy { it.id }.size == daftar.size) { "ID siswa ganda" }
        return daftar
    }

    override suspend fun postDataSiswa(siswa: Siswa) {
        val id = UUID.randomUUID().mostSignificantBits and Long.MAX_VALUE
        collection.document().set(siswa.fields() + ("id" to id)).await()
    }

    override suspend fun getSatuSiswa(id: Long): Siswa? = cari(id)?.asSiswa()

    override suspend fun editSatuSiswa(id: Long, siswa: Siswa) {
        val doc = checkNotNull(cari(id)) { "Siswa tidak ditemukan" }
        val data = siswa.fields().toMutableMap()
        if (doc.contains("telepon")) data["telepon"] = siswa.telpon.trim()
        doc.reference.update(data).await()
    }

    override suspend fun hapusSatuSiswa(id: Long) {
        val doc = checkNotNull(cari(id)) { "Siswa tidak ditemukan" }
        doc.reference.delete().await()
    }
}
