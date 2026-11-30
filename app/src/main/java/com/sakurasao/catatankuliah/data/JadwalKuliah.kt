package com.sakurasao.catatankuliah.data

/**
 * Data class merepresentasikan entitas Jadwal Kuliah harian.
 *
 * @property id Identifikasi unik jadwal.
 * @property hari Hari perkuliahan (Senin, Selasa, Rabu, Kamis, Jumat, Sabtu, Minggu).
 * @property matkul Nama Mata Kuliah.
 * @property jamMulai Jam mulai perkuliahan (misal: "08:00").
 * @property jamSelesai Jam selesai perkuliahan (misal: "10:30").
 * @property ruangan Kode/nomor ruangan kelas.
 * @property dosen Nama dosen pengampu.
 */
data class JadwalKuliah(
    val id: String,
    val hari: String,
    val matkul: String,
    val jamMulai: String,
    val jamSelesai: String,
    val ruangan: String,
    val dosen: String
)
