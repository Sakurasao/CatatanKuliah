package com.sakurasao.catatankuliah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.sakurasao.catatankuliah.ui.CatatanScreen
import com.sakurasao.catatankuliah.ui.theme.CatatanKuliahTheme

/**
 * MainActivity adalah titik masuk (entry point) utama aplikasi Android.
 * Kelas ini mewarisi ComponentActivity dan menggunakan Jetpack Compose untuk merender antarmuka pengguna (UI).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Menetapkan konten UI menggunakan Jetpack Compose
        setContent {
            // Menerapkan tema aplikasi (Material 3 CatatanKuliahTheme)
            CatatanKuliahTheme {
                // Surface mengisi seluruh layar dengan warna latar belakang tema
                Surface(modifier = Modifier.fillMaxSize()) {
                    // Memanggil Composable utama layar catatan
                    CatatanScreen()
                }
            }
        }
    }
}

/**
 * Preview untuk MainActivity guna melihat tampilan keseluruhan aplikasi pada Android Studio Preview.
 */
@Preview(showBackground = true)
@Composable
private fun MainActivityPreview() {
    CatatanKuliahTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            CatatanScreen()
        }
    }
}
