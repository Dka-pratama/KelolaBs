
package com.example.kelolabs

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.kelolabs.presentation.navigation.AppNavigation
import com.example.kelolabs.presentation.viewmodel.ViewModelFactory
import com.example.kelolabs.ui.theme.KelolaBSTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val factory = ViewModelFactory(
            application as KelolaBsApp
        )

        setContent {
            KelolaBSTheme {
                AppNavigation(factory = factory)
            }
        }
    }
}
