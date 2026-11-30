package com.sakurasao.catatankuliah.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * LocalDataManager mengelola penyimpanan data secara lokal pada perangkat menggunakan [SharedPreferences].
 * Seluruh operasi baca/tulis dipanggil dari background thread (Dispatchers.IO) melalui [CatatanRepository].
 */
class LocalDataManager(context: Context? = null) {

    private val prefs: SharedPreferences? =
        context?.getSharedPreferences("catatan_kuliah_prefs", Context.MODE_PRIVATE)

    // ================================= CATATAN =================================

    fun simpanCatatanList(list: List<Catatan>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("judul", item.judul)
                put("isi", item.isi)
                put("matkul", item.matkul)
            }
            array.put(obj)
        }
        prefs?.edit()?.putString("KEY_CATATAN", array.toString())?.commit()
    }

    fun bacaCatatanList(): List<Catatan> {
        val jsonString = prefs?.getString("KEY_CATATAN", null)
        if (jsonString.isNullOrEmpty()) return defaultCatatanList()
        return try {
            val array = JSONArray(jsonString)
            val result = mutableListOf<Catatan>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    Catatan(
                        id = obj.getInt("id"),
                        judul = obj.getString("judul"),
                        isi = obj.getString("isi"),
                        matkul = obj.optString("matkul", "Umum")
                    )
                )
            }
            result
        } catch (e: Exception) {
            defaultCatatanList()
        }
    }

    private fun defaultCatatanList() = listOf(
        Catatan(1, "Pemrograman Android", "Belajar Jetpack Compose UI, StateFlow, dan ViewModel.", "Pemrograman Mobile"),
        Catatan(2, "Basis Data", "Materi ERD, Normalisasi database 1NF-3NF, dan Query SQL Join.", "Basis Data"),
        Catatan(3, "Jaringan Komputer", "Model OSI 7 Layer, Protocol TCP/IP Suite, dan Konsep Routing IP.", "Jaringan Komputer")
    )

    // ================================= JADWAL =================================

    fun simpanJadwalList(list: List<JadwalKuliah>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("hari", item.hari)
                put("matkul", item.matkul)
                put("jamMulai", item.jamMulai)
                put("jamSelesai", item.jamSelesai)
                put("ruangan", item.ruangan)
                put("dosen", item.dosen)
            }
            array.put(obj)
        }
        prefs?.edit()?.putString("KEY_JADWAL", array.toString())?.commit()
    }

    fun bacaJadwalList(): List<JadwalKuliah> {
        val jsonString = prefs?.getString("KEY_JADWAL", null)
        if (jsonString.isNullOrEmpty()) return defaultJadwalList()
        return try {
            val array = JSONArray(jsonString)
            val result = mutableListOf<JadwalKuliah>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    JadwalKuliah(
                        id = obj.getString("id"),
                        hari = obj.getString("hari"),
                        matkul = obj.getString("matkul"),
                        jamMulai = obj.getString("jamMulai"),
                        jamSelesai = obj.getString("jamSelesai"),
                        ruangan = obj.getString("ruangan"),
                        dosen = obj.getString("dosen")
                    )
                )
            }
            result
        } catch (e: Exception) {
            defaultJadwalList()
        }
    }

    private fun defaultJadwalList() = listOf(
        JadwalKuliah("1", "Senin", "Pemrograman Mobile", "08:00", "10:30", "Lab Komputer 2", "-"),
        JadwalKuliah("2", "Senin", "Basis Data", "13:00", "15:30", "Ruang R.304", "-"),
        JadwalKuliah("3", "Selasa", "Jaringan Komputer", "09:00", "11:30", "Ruang R.201", "-"),
        JadwalKuliah("4", "Rabu", "Algoritma & Struktur Data", "10:00", "12:30", "Lab Software", "-"),
        JadwalKuliah("5", "Kamis", "Sistem Operasi", "08:00", "10:30", "Ruang R.105", "-")
    )

    // ================================= MATKUL & TOPIK =================================

    fun simpanMatkulList(list: List<MataKuliah>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("nama", item.nama)
                put("dosen", item.dosen)
                put("sks", item.sks)
                put("ruang", item.ruang)
                val topikArr = JSONArray()
                item.topikList.forEach { topik ->
                    val tObj = JSONObject().apply {
                        put("id", topik.id)
                        put("judul", topik.judul)
                        put("statusPaham", topik.statusPaham)
                    }
                    topikArr.put(tObj)
                }
                put("topikList", topikArr)
            }
            array.put(obj)
        }
        prefs?.edit()?.putString("KEY_MATKUL", array.toString())?.commit()
    }

    fun bacaMatkulList(): List<MataKuliah> {
        val jsonString = prefs?.getString("KEY_MATKUL", null)
        if (jsonString.isNullOrEmpty()) return defaultMatkulList()
        return try {
            val array = JSONArray(jsonString)
            val result = mutableListOf<MataKuliah>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val topikArr = obj.optJSONArray("topikList")
                val topikList = mutableListOf<TopikMatkul>()
                if (topikArr != null) {
                    for (j in 0 until topikArr.length()) {
                        val tObj = topikArr.getJSONObject(j)
                        topikList.add(
                            TopikMatkul(
                                id = tObj.getString("id"),
                                judul = tObj.getString("judul"),
                                statusPaham = tObj.optBoolean("statusPaham", false)
                            )
                        )
                    }
                }
                result.add(
                    MataKuliah(
                        id = obj.getString("id"),
                        nama = obj.getString("nama"),
                        dosen = obj.getString("dosen"),
                        sks = obj.getInt("sks"),
                        ruang = obj.getString("ruang"),
                        topikList = topikList
                    )
                )
            }
            result
        } catch (e: Exception) {
            defaultMatkulList()
        }
    }

    private fun defaultMatkulList() = listOf(
        MataKuliah(
            id = "m1",
            nama = "Pemrograman Mobile",
            dosen = "Dr. Budi Santoso",
            sks = 3,
            ruang = "Lab Komputer 2",
            topikList = listOf(
                TopikMatkul("t1", "Pengenalan Jetpack Compose & State", true),
                TopikMatkul("t2", "ViewModel & Architecture Pattern", true),
                TopikMatkul("t3", "Navigation 3 & Deep Linking", false)
            )
        ),
        MataKuliah(
            id = "m2",
            nama = "Basis Data",
            dosen = "Prof. Rina Wijaya",
            sks = 3,
            ruang = "Ruang R.304",
            topikList = listOf(
                TopikMatkul("t4", "Entity Relationship Diagram (ERD)", true),
                TopikMatkul("t5", "Normalisasi 1NF, 2NF, 3NF", false),
                TopikMatkul("t6", "SQL Inner & Outer Join", false)
            )
        ),
        MataKuliah(
            id = "m3",
            nama = "Jaringan Komputer",
            dosen = "Ahmad Fauzi, M.T.",
            sks = 2,
            ruang = "Ruang R.201",
            topikList = listOf(
                TopikMatkul("t7", "OSI Layer vs TCP/IP", true),
                TopikMatkul("t8", "Subnetting IP v4", false)
            )
        )
    )

    // ================================= TUGAS & REMINDER =================================

    fun simpanTugasList(list: List<TugasReminder>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("id", item.id)
                put("judul", item.judul)
                put("matkul", item.matkul)
                put("tenggat", item.tenggat)
                put("catatan", item.catatan)
                put("prioritas", item.prioritas)
                put("isSelesai", item.isSelesai)
            }
            array.put(obj)
        }
        prefs?.edit()?.putString("KEY_TUGAS", array.toString())?.commit()
    }

    fun bacaTugasList(): List<TugasReminder> {
        val jsonString = prefs?.getString("KEY_TUGAS", null)
        if (jsonString.isNullOrEmpty()) return defaultTugasList()
        return try {
            val array = JSONArray(jsonString)
            val result = mutableListOf<TugasReminder>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                result.add(
                    TugasReminder(
                        id = obj.getString("id"),
                        judul = obj.getString("judul"),
                        matkul = obj.getString("matkul"),
                        tenggat = obj.getString("tenggat"),
                        catatan = obj.getString("catatan"),
                        prioritas = obj.optString("prioritas", "Sedang"),
                        isSelesai = obj.optBoolean("isSelesai", false)
                    )
                )
            }
            result
        } catch (e: Exception) {
            defaultTugasList()
        }
    }

    private fun defaultTugasList() = listOf(
        TugasReminder(
            id = "g1",
            judul = "Tugas UI Layout Compose",
            matkul = "Pemrograman Mobile",
            tenggat = "Besok, 23:59",
            catatan = "Buat tampilan 4 tab dengan LazyColumn dan Card.",
            prioritas = "Tinggi",
            isSelesai = false
        ),
        TugasReminder(
            id = "g2",
            judul = "Laporan Normalisasi ERD",
            matkul = "Basis Data",
            tenggat = "Jumat, 17:00",
            catatan = "Kumpulkan file PDF desain database perpustakaan.",
            prioritas = "Sedang",
            isSelesai = false
        ),
        TugasReminder(
            id = "g3",
            judul = "Kuis Subnetting IPv4",
            matkul = "Jaringan Komputer",
            tenggat = "Senin Depan, 09:00",
            catatan = "Pelajari penghitungan Netmask dan Broadcast Address.",
            prioritas = "Tinggi",
            isSelesai = true
        )
    )
}