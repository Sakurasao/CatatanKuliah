package com.sakurasao.catatankuliah.data

/**
 * Data class yang merepresentasikan entitas sebuah Catatan Kuliah.
 *
 * @property id Nomor identifikasi unik untuk setiap catatan.
 * @property judul Judul atau topik dari catatan kuliah.
 * @property isi Rincian atau isi lengkap dari catatan kuliah.
 * @property matkul Nama Mata Kuliah terkait.
 */
data class Catatan(
    val id: Int,
    val judul: String,
    val isi: String,
    val matkul: String = "Umum"
)
