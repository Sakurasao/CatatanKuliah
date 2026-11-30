package com.sakurasao.catatankuliah.ui

/**
 * Enum merepresentasikan 4 Tab Utama (Feed) pada navigasi aplikasi:
 * 1. JADWAL (Jadwal Perkuliahan)
 * 2. MATKUL (Kelola Mata Kuliah & Topik)
 * 3. TUGAS (Tugas & Pengingat / Reminder)
 * 4. CATATAN (Catatan Kuliah)
 */
enum class CatatanTab(val title: String) {
    JADWAL("Jadwal Kuliah"),
    MATKUL("Mata Kuliah & Topik"),
    TUGAS("Tugas & Reminder"),
    CATATAN("Catatan Kuliah")
}
