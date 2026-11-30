package com.sakurasao.catatankuliah.ui

import com.sakurasao.catatankuliah.data.JadwalKuliah
import com.sakurasao.catatankuliah.data.MataKuliah
import com.sakurasao.catatankuliah.data.TugasReminder

/**
 * Sealed interface untuk semua event (interaksi pengguna) di aplikasi.
 */
sealed interface CatatanEvent {
    // Navigasi Tab
    data class SelectTab(val tab: CatatanTab) : CatatanEvent
    data class SelectHari(val hari: String) : CatatanEvent
    data class PencarianBerubah(val query: String) : CatatanEvent
    data object BersihkanPesan : CatatanEvent

    // Event Jadwal
    data class TambahJadwal(
        val hari: String,
        val matkul: String,
        val jamMulai: String,
        val jamSelesai: String,
        val ruangan: String,
        val dosen: String
    ) : CatatanEvent
    data class HapusJadwal(val id: String) : CatatanEvent

    // Event Matkul & Topik
    data class TambahMatkul(
        val nama: String,
        val dosen: String,
        val sks: Int,
        val ruang: String
    ) : CatatanEvent
    data class HapusMatkul(val id: String) : CatatanEvent
    data class TambahTopik(val matkulId: String, val judulTopik: String) : CatatanEvent
    data class ToggleTopikPaham(val matkulId: String, val topikId: String) : CatatanEvent

    // Event Tugas & Reminder
    data class TambahTugas(
        val judul: String,
        val matkul: String,
        val tenggat: String,
        val catatan: String,
        val prioritas: String
    ) : CatatanEvent
    data class ToggleTugasSelesai(val id: String) : CatatanEvent
    data class HapusTugas(val id: String) : CatatanEvent

    // Event Catatan
    data class TambahCatatan(val judul: String, val isi: String, val matkul: String) : CatatanEvent
    data class HapusCatatan(val id: Int) : CatatanEvent
}
