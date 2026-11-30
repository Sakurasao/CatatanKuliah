package com.sakurasao.catatankuliah.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * CatatanRepository bertindak sebagai sumber data tunggal (Single Source of Truth) untuk seluruh fitur aplikasi:
 * - Catatan Kuliah
 * - Jadwal Perkuliahan
 * - Kelola Mata Kuliah & Topik
 * - Tugas & Pengingat (Reminder)
 *
 * Seluruh data disimpan dan dipulihkan secara otomatis melalui [LocalDataManager].
 */
class CatatanRepository(context: Context? = null) {

    private val dataManager = LocalDataManager(context)

    // Data StateFlow Internal & Publik
    private val _catatan = MutableStateFlow<List<Catatan>>(emptyList())
    val catatan: StateFlow<List<Catatan>> = _catatan.asStateFlow()

    private val _jadwal = MutableStateFlow<List<JadwalKuliah>>(emptyList())
    val jadwal: StateFlow<List<JadwalKuliah>> = _jadwal.asStateFlow()

    private val _matkul = MutableStateFlow<List<MataKuliah>>(emptyList())
    val matkul: StateFlow<List<MataKuliah>> = _matkul.asStateFlow()

    private val _tugas = MutableStateFlow<List<TugasReminder>>(emptyList())
    val tugas: StateFlow<List<TugasReminder>> = _tugas.asStateFlow()

    init {
        muatSemuaData()
    }

    fun muatSemuaData() {
        _catatan.value = dataManager.bacaCatatanList()
        _jadwal.value = dataManager.bacaJadwalList()
        _matkul.value = dataManager.bacaMatkulList()
        _tugas.value = dataManager.bacaTugasList()
    }

    // ================= CATATAN =================
    fun tambahCatatan(judul: String, isi: String, matkulName: String = "Umum") {
        val nextId = (_catatan.value.maxOfOrNull { it.id } ?: 0) + 1
        val newList = _catatan.value + Catatan(id = nextId, judul = judul, isi = isi, matkul = matkulName)
        _catatan.value = newList
        dataManager.simpanCatatanList(newList)
    }

    fun hapusCatatan(id: Int) {
        val newList = _catatan.value.filterNot { it.id == id }
        _catatan.value = newList
        dataManager.simpanCatatanList(newList)
    }

    // ================= JADWAL =================
    fun tambahJadwal(hari: String, matkul: String, jamMulai: String, jamSelesai: String, ruangan: String, dosen: String) {
        val id = UUID.randomUUID().toString()
        val item = JadwalKuliah(id, hari, matkul, jamMulai, jamSelesai, ruangan, dosen)
        val newList = _jadwal.value + item
        _jadwal.value = newList
        dataManager.simpanJadwalList(newList)
    }

    fun hapusJadwal(id: String) {
        val newList = _jadwal.value.filterNot { it.id == id }
        _jadwal.value = newList
        dataManager.simpanJadwalList(newList)
    }

    // ================= MATKUL & TOPIK =================
    fun tambahMatkul(nama: String, dosen: String, sks: Int, ruang: String) {
        val id = UUID.randomUUID().toString()
        val item = MataKuliah(id, nama, dosen, sks, ruang, emptyList())
        val newList = _matkul.value + item
        _matkul.value = newList
        dataManager.simpanMatkulList(newList)
    }

    fun hapusMatkul(id: String) {
        val newList = _matkul.value.filterNot { it.id == id }
        _matkul.value = newList
        dataManager.simpanMatkulList(newList)
    }

    fun tambahTopikMatkul(matkulId: String, judulTopik: String) {
        val newMatkulList = _matkul.value.map { m ->
            if (m.id == matkulId) {
                val newTopik = TopikMatkul(UUID.randomUUID().toString(), judulTopik, false)
                m.copy(topikList = m.topikList + newTopik)
            } else {
                m
            }
        }
        _matkul.value = newMatkulList
        dataManager.simpanMatkulList(newMatkulList)
    }

    fun toggleTopikPaham(matkulId: String, topikId: String) {
        val newMatkulList = _matkul.value.map { m ->
            if (m.id == matkulId) {
                val updatedTopik = m.topikList.map { t ->
                    if (t.id == topikId) t.copy(statusPaham = !t.statusPaham) else t
                }
                m.copy(topikList = updatedTopik)
            } else {
                m
            }
        }
        _matkul.value = newMatkulList
        dataManager.simpanMatkulList(newMatkulList)
    }

    // ================= TUGAS & REMINDER =================
    fun tambahTugas(judul: String, matkul: String, tenggat: String, catatan: String, prioritas: String) {
        val id = UUID.randomUUID().toString()
        val item = TugasReminder(id, judul, matkul, tenggat, catatan, prioritas, false)
        val newList = _tugas.value + item
        _tugas.value = newList
        dataManager.simpanTugasList(newList)
    }

    fun toggleTugasSelesai(id: String) {
        val newList = _tugas.value.map { t ->
            if (t.id == id) t.copy(isSelesai = !t.isSelesai) else t
        }
        _tugas.value = newList
        dataManager.simpanTugasList(newList)
    }

    fun hapusTugas(id: String) {
        val newList = _tugas.value.filterNot { it.id == id }
        _tugas.value = newList
        dataManager.simpanTugasList(newList)
    }
}
