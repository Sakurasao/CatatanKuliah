package com.sakurasao.catatankuliah.data

/**
 * Data class merepresentasikan topik/sub-materi dari suatu Mata Kuliah.
 */
data class TopikMatkul(
    val id: String,
    val judul: String,
    val statusPaham: Boolean = false
)

/**
 * Data class merepresentasikan entitas Mata Kuliah beserta topik pembahasannya.
 */
data class MataKuliah(
    val id: String,
    val nama: String,
    val dosen: String,
    val sks: Int,
    val ruang: String,
    val topikList: List<TopikMatkul> = emptyList()
)
