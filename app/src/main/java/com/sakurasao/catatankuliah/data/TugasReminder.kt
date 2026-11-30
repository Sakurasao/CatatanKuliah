package com.sakurasao.catatankuliah.data

/**
 * Data class merepresentasikan Tugas Kuliah & Pengingat (Reminder).
 *
 * @property id Identifikasi unik tugas.
 * @property judul Judul atau nama tugas.
 * @property matkul Mata kuliah terkait.
 * @property tenggat Tanggal & waktu batas pengumpulan.
 * @property catatan Catatan tambahan/detail tugas.
 * @property prioritas Tingkat prioritas (Tinggi, Sedang, Rendah).
 * @property isSelesai Status apakah tugas sudah dikerjakan.
 */
data class TugasReminder(
    val id: String,
    val judul: String,
    val matkul: String,
    val tenggat: String,
    val catatan: String,
    val prioritas: String = "Sedang",
    val isSelesai: Boolean = false
)
