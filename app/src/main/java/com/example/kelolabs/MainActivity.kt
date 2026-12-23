
package com.example.kelolabs

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.kelolabs.presentation.navigation.AppNavigation
import com.example.kelolabs.presentation.screens.splash.SplashScreen
import com.example.kelolabs.presentation.viewmodel.ViewModelFactory
import com.example.kelolabs.ui.theme.KelolaBSTheme
import com.example.kelolabs.utils.restartAplikasi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    // File .kbs yang dibuka dari luar aplikasi (mis. dari WhatsApp / file manager).
    private val pendingRestoreUri = mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ambilUriRestore(intent)

        val app = application as KelolaBsApp
        val factory = ViewModelFactory(app)

        setContent {
            // Tema & skala mengikuti pilihan di Pengaturan; baris belum ada = default.
            val pengaturan by remember { app.pengaturanRepository.observe() }
                .collectAsState(initial = null)
            val themeMode = pengaturan?.themeMode

            var tampilSplash by rememberSaveable { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                delay(1200)
                tampilSplash = false
            }

            val gelap = when (themeMode) {
                "TERANG" -> false
                "GELAP" -> true
                else -> isSystemInDarkTheme()
            }

            val restoreUri by pendingRestoreUri
            var memulihkan by remember { mutableStateOf(false) }
            var restoreSelesai by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()
            val context = LocalContext.current

            KelolaBSTheme(darkTheme = gelap, skalaUkuran = pengaturan?.skalaUkuran ?: 1f) {
                Crossfade(targetState = tampilSplash, label = "splash") { splash ->
                    if (splash) SplashScreen()
                    else AppNavigation(factory = factory)
                }

                restoreUri?.let { uri ->
                    AlertDialog(
                        onDismissRequest = { if (!memulihkan) pendingRestoreUri.value = null },
                        title = { Text("Restore Data") },
                        text = {
                            Text(
                                "File backup KelolaBS ditemukan. Data saat ini akan diganti dengan isi file tersebut. " +
                                    "Cadangan pengaman dibuat otomatis sebelum data ditimpa. Lanjutkan restore?"
                            )
                        },
                        confirmButton = {
                            TextButton(
                                enabled = !memulihkan,
                                onClick = {
                                    memulihkan = true
                                    scope.launch {
                                        try {
                                            app.backupManager.restoreDari(uri)
                                            pendingRestoreUri.value = null
                                            restoreSelesai = true
                                        } catch (e: Exception) {
                                            Toast.makeText(
                                                context,
                                                "Restore gagal: ${e.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } finally {
                                            memulihkan = false
                                        }
                                    }
                                }
                            ) { Text(if (memulihkan) "Memulihkan..." else "OK, Restore") }
                        },
                        dismissButton = {
                            TextButton(
                                enabled = !memulihkan,
                                onClick = { pendingRestoreUri.value = null }
                            ) { Text("Batal") }
                        }
                    )
                }

                if (restoreSelesai) {
                    AlertDialog(
                        onDismissRequest = {},
                        title = { Text("Restore Berhasil") },
                        text = { Text("Data berhasil dipulihkan. Aplikasi akan dibuka kembali.") },
                        confirmButton = {
                            TextButton(onClick = { restartAplikasi(context) }) { Text("OK") }
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        ambilUriRestore(intent)
    }

    private fun ambilUriRestore(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW && intent.data != null) {
            pendingRestoreUri.value = intent.data
        }
    }
}
