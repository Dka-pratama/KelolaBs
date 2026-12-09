
package com.example.kelolabs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.kelolabs.presentation.navigation.AppNavigation
import com.example.kelolabs.presentation.screens.splash.SplashScreen
import com.example.kelolabs.presentation.viewmodel.ViewModelFactory
import com.example.kelolabs.ui.theme.KelolaBSTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as KelolaBsApp
        val factory = ViewModelFactory(app)

        setContent {
            // Tema mengikuti pilihan di Pengaturan; baris pengaturan belum ada = ikut sistem.
            val themeMode by app.pengaturanRepository.observe()
                .map { it?.themeMode }
                .collectAsState(initial = null)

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

            KelolaBSTheme(darkTheme = gelap) {
                Crossfade(targetState = tampilSplash, label = "splash") { splash ->
                    if (splash) SplashScreen()
                    else AppNavigation(factory = factory)
                }
            }
        }
    }
}
