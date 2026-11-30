package com.sakurasao.catatankuliah.ui

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Note
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sakurasao.catatankuliah.data.Catatan
import com.sakurasao.catatankuliah.data.JadwalKuliah
import com.sakurasao.catatankuliah.data.MataKuliah
import com.sakurasao.catatankuliah.data.TugasReminder
import com.sakurasao.catatankuliah.ui.theme.CatatanKuliahTheme

@Composable
fun CatatanScreen(
    viewModel: CatatanViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val onEvent = remember(viewModel) { viewModel::onEvent }

    CatatanContent(
        state = state,
        onEvent = onEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanContent(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    var showDialogTambah by remember { mutableStateOf(false) }
    var selectedMatkulIdForTopik by remember { mutableStateOf<String?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.pesan) {
        state.pesan?.let { pesan ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(pesan)
            onEvent(CatatanEvent.BersihkanPesan)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.selectedTab.title,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                val navItems = remember {
                    listOf(
                        Triple(CatatanTab.JADWAL, Icons.Default.CalendarMonth, "Jadwal"),
                        Triple(CatatanTab.MATKUL, Icons.Default.Book, "Matkul"),
                        Triple(CatatanTab.TUGAS, Icons.Default.NotificationsActive, "Tugas"),
                        Triple(CatatanTab.CATATAN, Icons.Default.EditNote, "Catatan")
                    )
                }
                navItems.forEach { (tab, icon, label) ->
                    NavigationBarItem(
                        selected = state.selectedTab == tab,
                        onClick = { onEvent(CatatanEvent.SelectTab(tab)) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialogTambah = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah Data"
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.sedangMemuat) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                when (state.selectedTab) {
                    CatatanTab.JADWAL -> JadwalFeedScreen(
                        state = state,
                        onEvent = onEvent
                    )

                    CatatanTab.MATKUL -> MatkulFeedScreen(
                        state = state,
                        onEvent = onEvent,
                        onTambahTopikClick = { matkulId ->
                            selectedMatkulIdForTopik = matkulId
                        }
                    )

                    CatatanTab.TUGAS -> TugasFeedScreen(
                        state = state,
                        onEvent = onEvent
                    )

                    CatatanTab.CATATAN -> CatatanFeedScreen(
                        state = state,
                        onEvent = onEvent
                    )
                }
            }
        }

        // Dialog Tambah Sesuai Feed Aktif
        if (showDialogTambah) {
            when (state.selectedTab) {
                CatatanTab.JADWAL -> DialogTambahJadwal(
                    onDismiss = { showDialogTambah = false },
                    onSimpan = { hari, matkul, jamMulai, jamSelesai, ruang, dosen ->
                        onEvent(CatatanEvent.TambahJadwal(hari, matkul, jamMulai, jamSelesai, ruang, dosen))
                        showDialogTambah = false
                    }
                )

                CatatanTab.MATKUL -> DialogTambahMatkul(
                    onDismiss = { showDialogTambah = false },
                    onSimpan = { nama, dosen, sks, ruang ->
                        onEvent(CatatanEvent.TambahMatkul(nama, dosen, sks, ruang))
                        showDialogTambah = false
                    }
                )

                CatatanTab.TUGAS -> DialogTambahTugas(
                    onDismiss = { showDialogTambah = false },
                    onSimpan = { judul, matkul, tenggat, catatan, prioritas ->
                        onEvent(CatatanEvent.TambahTugas(judul, matkul, tenggat, catatan, prioritas))
                        showDialogTambah = false
                    }
                )

                CatatanTab.CATATAN -> DialogTambahCatatan(
                    onDismiss = { showDialogTambah = false },
                    onSimpan = { judul, isi, matkul ->
                        onEvent(CatatanEvent.TambahCatatan(judul, isi, matkul))
                        showDialogTambah = false
                    }
                )
            }
        }

        // Dialog Tambah Topik Spesifik Matkul
        selectedMatkulIdForTopik?.let { matkulId ->
            DialogTambahTopik(
                onDismiss = { selectedMatkulIdForTopik = null },
                onSimpan = { judulTopik ->
                    onEvent(CatatanEvent.TambahTopik(matkulId, judulTopik))
                    selectedMatkulIdForTopik = null
                }
            )
        }
    }
}

// ================================= 1. JADWAL FEED =================================

@Composable
fun JadwalFeedScreen(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    val daftarHari = remember { listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu") }
    val itemsFiltered = remember(state.jadwalList, state.selectedHari) { state.jadwalFiltered }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(daftarHari, key = { it }) { hari ->
                FilterChip(
                    selected = state.selectedHari.equals(hari, ignoreCase = true),
                    onClick = { onEvent(CatatanEvent.SelectHari(hari)) },
                    label = { Text(hari, maxLines = 1, softWrap = false) }
                )
            }
        }

        if (itemsFiltered.isEmpty()) {
            EmptyFeedView(
                icon = Icons.Default.CalendarMonth,
                pesan = "Tidak ada jadwal kuliah di hari ${state.selectedHari}"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(itemsFiltered, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.matkul,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "⏰ ${item.jamMulai} - ${item.jamSelesai} | 📍 ${item.ruangan}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "👨‍🏫 ${item.dosen}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                            IconButton(onClick = { onEvent(CatatanEvent.HapusJadwal(item.id)) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================================= 2. MATKUL & TOPIK FEED =================================

@Composable
fun MatkulFeedScreen(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit,
    onTambahTopikClick: (String) -> Unit
) {
    if (state.matkulList.isEmpty()) {
        EmptyFeedView(
            icon = Icons.Default.Book,
            pesan = "Belum ada Mata Kuliah. Klik + untuk menambah."
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(state.matkulList, key = { it.id }) { matkul ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = matkul.nama,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${matkul.sks} SKS • Dosen: ${matkul.dosen} • ${matkul.ruang}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                            IconButton(onClick = { onEvent(CatatanEvent.HapusMatkul(matkul.id)) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Topik / Materi Pembahasan:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        if (matkul.topikList.isEmpty()) {
                            Text(
                                text = "Belum ada topik materi yang ditambahkan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                        } else {
                            matkul.topikList.forEach { topik ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onEvent(CatatanEvent.ToggleTopikPaham(matkul.id, topik.id)) }
                                ) {
                                    Checkbox(
                                        checked = topik.statusPaham,
                                        onCheckedChange = { onEvent(CatatanEvent.ToggleTopikPaham(matkul.id, topik.id)) }
                                    )
                                    Text(
                                        text = topik.judul,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        textDecoration = if (topik.statusPaham) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(
                            onClick = { onTambahTopikClick(matkul.id) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tambah Topik")
                        }
                    }
                }
            }
        }
    }
}

// ================================= 3. TUGAS & REMINDER FEED =================================

@Composable
fun TugasFeedScreen(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    val itemsFiltered = remember(state.tugasList, state.pencarian) { state.tugasFiltered }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.pencarian,
            onValueChange = { onEvent(CatatanEvent.PencarianBerubah(it)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Cari tugas / pengingat...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
            trailingIcon = {
                if (state.pencarian.isNotEmpty()) {
                    IconButton(onClick = { onEvent(CatatanEvent.PencarianBerubah("")) }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true
        )

        if (itemsFiltered.isEmpty()) {
            EmptyFeedView(
                icon = Icons.Default.NotificationsActive,
                pesan = "Belum ada tugas atau pengingat."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(itemsFiltered, key = { it.id }) { tugas ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Checkbox(
                                checked = tugas.isSelesai,
                                onCheckedChange = { onEvent(CatatanEvent.ToggleTugasSelesai(tugas.id)) }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tugas.judul,
                                        modifier = Modifier.weight(1f, fill = false),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textDecoration = if (tugas.isSelesai) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    val isTinggi = tugas.prioritas.equals("Tinggi", true)
                                    val isRendah = tugas.prioritas.equals("Rendah", true)
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = when {
                                            isTinggi -> MaterialTheme.colorScheme.errorContainer
                                            isRendah -> MaterialTheme.colorScheme.tertiaryContainer
                                            else -> MaterialTheme.colorScheme.secondaryContainer
                                        }
                                    ) {
                                        Text(
                                            text = tugas.prioritas,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = when {
                                                isTinggi -> MaterialTheme.colorScheme.onErrorContainer
                                                isRendah -> MaterialTheme.colorScheme.onTertiaryContainer
                                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                                            },
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "📚 ${tugas.matkul} • ⏰ ${tugas.tenggat}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                                if (tugas.catatan.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = tugas.catatan,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                            IconButton(onClick = { onEvent(CatatanEvent.HapusTugas(tugas.id)) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================================= 4. CATATAN FEED =================================

@Composable
fun CatatanFeedScreen(
    state: CatatanUiState,
    onEvent: (CatatanEvent) -> Unit
) {
    val itemsFiltered = remember(state.catatanList, state.daftar, state.pencarian) { state.catatanFiltered }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.pencarian,
            onValueChange = { onEvent(CatatanEvent.PencarianBerubah(it)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Cari catatan kuliah...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
            trailingIcon = {
                if (state.pencarian.isNotEmpty()) {
                    IconButton(onClick = { onEvent(CatatanEvent.PencarianBerubah("")) }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true
        )

        if (itemsFiltered.isEmpty()) {
            EmptyFeedView(
                icon = Icons.AutoMirrored.Filled.Note,
                pesan = "Belum ada catatan kuliah tersimpan."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(itemsFiltered, key = { it.id }) { catatan ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = catatan.judul,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "📚 ${catatan.matkul}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = catatan.isi,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                            IconButton(onClick = { onEvent(CatatanEvent.HapusCatatan(catatan.id)) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================================= DIALOGS =================================

@Composable
fun DialogTambahJadwal(
    onDismiss: () -> Unit,
    onSimpan: (hari: String, matkul: String, jamMulai: String, jamSelesai: String, ruang: String, dosen: String) -> Unit
) {
    var hari by remember { mutableStateOf("Senin") }
    var matkul by remember { mutableStateOf("") }
    var jamMulai by remember { mutableStateOf("08:00") }
    var jamSelesai by remember { mutableStateOf("10:30") }
    var ruang by remember { mutableStateOf("") }
    var dosen by remember { mutableStateOf("") }
    val hariList = remember { listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Jadwal Kuliah") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Pilih Hari:")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hariList.forEach { item ->
                        FilterChip(
                            selected = hari == item,
                            onClick = { hari = item },
                            label = { Text(item, maxLines = 1, softWrap = false) }
                        )
                    }
                }
                OutlinedTextField(value = matkul, onValueChange = { matkul = it }, label = { Text("Nama Mata Kuliah") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = jamMulai, onValueChange = { jamMulai = it }, label = { Text("Jam Mulai") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = jamSelesai, onValueChange = { jamSelesai = it }, label = { Text("Jam Selesai") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(value = ruang, onValueChange = { ruang = it }, label = { Text("Ruangan Kelas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dosen, onValueChange = { dosen = it }, label = { Text("Nama Dosen Pengampu") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (matkul.isNotBlank()) {
                        onSimpan(hari, matkul, jamMulai, jamSelesai, ruang, dosen)
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun DialogTambahMatkul(
    onDismiss: () -> Unit,
    onSimpan: (nama: String, dosen: String, sks: Int, ruang: String) -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var dosen by remember { mutableStateOf("") }
    var sksText by remember { mutableStateOf("3") }
    var ruang by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Mata Kuliah") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Mata Kuliah") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = dosen, onValueChange = { dosen = it }, label = { Text("Nama Dosen") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = sksText, onValueChange = { sksText = it }, label = { Text("Jumlah SKS") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = ruang, onValueChange = { ruang = it }, label = { Text("Ruangan Kelas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val sks = sksText.toIntOrNull() ?: 3
                    if (nama.isNotBlank()) onSimpan(nama, dosen, sks, ruang)
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun DialogTambahTopik(
    onDismiss: () -> Unit,
    onSimpan: (judulTopik: String) -> Unit
) {
    var judulTopik by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Topik Pembahasan") },
        text = {
            OutlinedTextField(
                value = judulTopik,
                onValueChange = { judulTopik = it },
                label = { Text("Judul Topik / Sub-Materi") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (judulTopik.isNotBlank()) onSimpan(judulTopik)
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun DialogTambahTugas(
    onDismiss: () -> Unit,
    onSimpan: (judul: String, matkul: String, tenggat: String, catatan: String, prioritas: String) -> Unit
) {
    var judul by remember { mutableStateOf("") }
    var matkul by remember { mutableStateOf("") }
    var tenggat by remember { mutableStateOf("Besok, 23:59") }
    var catatan by remember { mutableStateOf("") }
    var prioritas by remember { mutableStateOf("Sedang") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Tugas & Pengingat") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = judul, onValueChange = { judul = it }, label = { Text("Judul Tugas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = matkul, onValueChange = { matkul = it }, label = { Text("Mata Kuliah") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = tenggat, onValueChange = { tenggat = it }, label = { Text("Tanggal Tenggat (Due Date)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Prioritas:")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Rendah", "Sedang", "Tinggi").forEach { option ->
                        FilterChip(
                            selected = prioritas == option,
                            onClick = { prioritas = option },
                            label = { Text(option, maxLines = 1, softWrap = false) }
                        )
                    }
                }
                OutlinedTextField(value = catatan, onValueChange = { catatan = it }, label = { Text("Catatan Detail") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (judul.isNotBlank()) onSimpan(judul, matkul, tenggat, catatan, prioritas)
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun DialogTambahCatatan(
    onDismiss: () -> Unit,
    onSimpan: (judul: String, isi: String, matkul: String) -> Unit
) {
    var judul by remember { mutableStateOf("") }
    var matkul by remember { mutableStateOf("Umum") }
    var isi by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Catatan Kuliah") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = judul, onValueChange = { judul = it }, label = { Text("Judul Catatan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = matkul, onValueChange = { matkul = it }, label = { Text("Mata Kuliah") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = isi, onValueChange = { isi = it }, label = { Text("Isi Catatan") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (judul.isNotBlank() && isi.isNotBlank()) onSimpan(judul, isi, matkul)
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun EmptyFeedView(
    icon: ImageVector,
    pesan: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = pesan, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
        }
    }
}

// ================================= PREVIEWS =================================

@Preview(showBackground = true, name = "Jadwal Feed Preview")
@Composable
private fun JadwalFeedPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                selectedTab = CatatanTab.JADWAL,
                jadwalList = listOf(
                    JadwalKuliah("1", "Senin", "Pemrograman Mobile", "08:00", "10:30", "Lab 2", "Dr. Budi"),
                    JadwalKuliah("2", "Senin", "Basis Data", "13:00", "15:30", "R.304", "Prof. Rina")
                )
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Matkul Feed Preview")
@Composable
private fun MatkulFeedPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                selectedTab = CatatanTab.MATKUL,
                matkulList = listOf(
                    MataKuliah("1", "Pemrograman Mobile", "Dr. Budi", 3, "Lab 2")
                )
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Tugas Feed Preview")
@Composable
private fun TugasFeedPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                selectedTab = CatatanTab.TUGAS,
                tugasList = listOf(
                    TugasReminder("1", "Tugas UI Layout Compose", "Pemrograman Mobile", "Besok, 23:59", "Buat tampilan 4 tab.", "Tinggi"),
                    TugasReminder("2", "Laporan Normalisasi ERD", "Basis Data", "Jumat, 17:00", "Kumpulkan file PDF desain database perpustakaan.", "Sedang")
                )
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, name = "Catatan Feed Preview")
@Composable
private fun CatatanFeedPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                selectedTab = CatatanTab.CATATAN,
                catatanList = listOf(
                    Catatan(1, "Pemrograman Android", "Belajar Compose UI & ViewModel Architecture.", "Pemrograman Mobile")
                )
            ),
            onEvent = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark App Preview")
@Composable
private fun DarkAppPreview() {
    CatatanKuliahTheme {
        CatatanContent(
            state = CatatanUiState(
                selectedTab = CatatanTab.JADWAL,
                jadwalList = listOf(
                    JadwalKuliah("1", "Senin", "Pemrograman Mobile", "08:00", "10:30", "Lab 2", "Dr. Budi")
                )
            ),
            onEvent = {}
        )
    }
}