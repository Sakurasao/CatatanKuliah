package com.sakurasao.catatankuliah.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sakurasao.catatankuliah.data.CatatanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * CatatanViewModel mengelola state aplikasi untuk ke-4 Feed:
 * 1. Jadwal Kuliah
 * 2. Kelola Mata Kuliah & Topik
 * 3. Tugas & Reminder
 * 4. Catatan Kuliah
 */
class CatatanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CatatanRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    init {
        // Observe Catatan
        viewModelScope.launch {
            repository.catatan.collect { list ->
                _uiState.update { it.copy(catatanList = list) }
            }
        }
        // Observe Jadwal
        viewModelScope.launch {
            repository.jadwal.collect { list ->
                _uiState.update { it.copy(jadwalList = list) }
            }
        }
        // Observe Matkul
        viewModelScope.launch {
            repository.matkul.collect { list ->
                _uiState.update { it.copy(matkulList = list) }
            }
        }
        // Observe Tugas
        viewModelScope.launch {
            repository.tugas.collect { list ->
                _uiState.update { it.copy(tugasList = list) }
            }
        }
    }

    fun onEvent(event: CatatanEvent) {
        when (event) {
            is CatatanEvent.SelectTab ->
                _uiState.update { it.copy(selectedTab = event.tab, pencarian = "") }
            is CatatanEvent.SelectHari ->
                _uiState.update { it.copy(selectedHari = event.hari) }
            is CatatanEvent.PencarianBerubah ->
                _uiState.update { it.copy(pencarian = event.query) }
            CatatanEvent.BersihkanPesan ->
                _uiState.update { it.copy(pesan = null) }

            // Jadwal
            is CatatanEvent.TambahJadwal -> {
                repository.tambahJadwal(event.hari, event.matkul, event.jamMulai, event.jamSelesai, event.ruangan, event.dosen)
                _uiState.update { it.copy(pesan = "Jadwal berhasil ditambahkan") }
            }
            is CatatanEvent.HapusJadwal -> {
                repository.hapusJadwal(event.id)
                _uiState.update { it.copy(pesan = "Jadwal dihapus") }
            }

            // Matkul & Topik
            is CatatanEvent.TambahMatkul -> {
                repository.tambahMatkul(event.nama, event.dosen, event.sks, event.ruang)
                _uiState.update { it.copy(pesan = "Mata kuliah berhasil ditambahkan") }
            }
            is CatatanEvent.HapusMatkul -> {
                repository.hapusMatkul(event.id)
                _uiState.update { it.copy(pesan = "Mata kuliah dihapus") }
            }
            is CatatanEvent.TambahTopik -> {
                repository.tambahTopikMatkul(event.matkulId, event.judulTopik)
                _uiState.update { it.copy(pesan = "Topik ditambahkan") }
            }
            is CatatanEvent.ToggleTopikPaham -> {
                repository.toggleTopikPaham(event.matkulId, event.topikId)
            }

            // Tugas & Reminder
            is CatatanEvent.TambahTugas -> {
                repository.tambahTugas(event.judul, event.matkul, event.tenggat, event.catatan, event.prioritas)
                _uiState.update { it.copy(pesan = "Tugas & Pengingat ditambahkan") }
            }
            is CatatanEvent.ToggleTugasSelesai -> {
                repository.toggleTugasSelesai(event.id)
            }
            is CatatanEvent.HapusTugas -> {
                repository.hapusTugas(event.id)
                _uiState.update { it.copy(pesan = "Tugas dihapus") }
            }

            // Catatan
            is CatatanEvent.TambahCatatan -> {
                repository.tambahCatatan(event.judul, event.isi, event.matkul)
                _uiState.update { it.copy(pesan = "Catatan tersimpan") }
            }
            is CatatanEvent.HapusCatatan -> {
                repository.hapusCatatan(event.id)
                _uiState.update { it.copy(pesan = "Catatan dihapus") }
            }
        }
    }
}
