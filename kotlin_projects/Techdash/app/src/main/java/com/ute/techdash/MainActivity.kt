package com.ute.techdash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ute.techdash.ui.theme.TechDashTheme
import com.ute.techdash.ui.theme.ajustes.PantallaAjustes
import com.ute.techdash.ui.theme.hardware.PantallaDashboard
import com.ute.techdash.ui.theme.hardware.PantallaHardware
import com.ute.techdash.ui.theme.hardware.gps.PantallaGps
import com.ute.techdash.ui.theme.hardware.sensores.PantallaSensores
import com.ute.techdash.utils.PreferenciasRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs = remember { PreferenciasRepository(applicationContext) }
            val sistemaOscuro = isSystemInDarkTheme()
            val modoOscuro by prefs.modoOscuro.collectAsStateWithLifecycle(initialValue = sistemaOscuro)

            TechDashTheme(darkTheme = modoOscuro) {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "dashboard"
                ) {
                    composable("dashboard") { PantallaDashboard(navController) }
                    composable("gps")       { PantallaGps() }
                    composable("sensores")  { PantallaSensores() }
                    composable("hardware")  { PantallaHardware() }
                    composable("ajustes")   { PantallaAjustes() }
                }
            }
        }
    }
}