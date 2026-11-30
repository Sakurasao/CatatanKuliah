package com.sakurasao.catatankuliah.ui

import com.sakurasao.catatankuliah.data.Catatan
import com.sakurasao.catatankuliah.data.JadwalKuliah
import com.sakurasao.catatankuliah.data.MataKuliah
import com.sakurasao.catatankuliah.data.TugasReminder

/**
 * Data class merepresentasikan seluruh UI State aplikasi CatatanKuliah.
 */
data class CatatanUiState(
    val selectedTab: CatatanTab = CatatanTab.JADWAL,
    val selectedHari: String = "Senin",
    val pencarian: String = "",
    val sedangMemuat: Boolean = false,
    val pesan: String? = null,

    // 4 Feed Data Lists
    val jadwalList: List<JadwalKuliah> = emptyList(),
    val matkulList: List<MataKuliah> = emptyList(),
    val tugasList: List<TugasReminder> = emptyList(),
    val catatanList: List<Catatan> = emptyList(),

    // Legacy compatibility fields
    val daftar: List<Catatan> = emptyList(),
    val judulInput: String = "",
    val isiInput: String = ""
) {
    val jadwalFiltered: List<JadwalKuliah>
        get() = jadwalList.filter { it.hari.equals(selectedHari, ignoreCase = true) }

    val catatanFiltered: List<Catatan>
        get() {
            val source = if (catatanList.isNotEmpty()) catatanList else daftar
            return if (pencarian.isBlank()) source else source.filter {
                it.judul.contains(pencarian, ignoreCase = true) ||
                        it.isi.contains(pencarian, ignoreCase = true) ||
                        it.matkul.contains(pencarian, ignoreCase = true)
            }
        }

    val tugasFiltered: List<TugasReminder>
        get() = if (pencarian.isBlank()) tugasList else tugasList.filter {
            it.judul.contains(pencarian, ignoreCase = true) ||
                    it.matkul.contains(pencarian, ignoreCase = true)
        }
}
