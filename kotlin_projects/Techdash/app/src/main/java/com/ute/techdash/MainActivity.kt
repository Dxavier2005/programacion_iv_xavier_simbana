package com.ute.techdash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ute.techdash.ui.theme.TechDashTheme
import com.ute.techdash.ui.theme.ajustes_mp.PantallaAjustes
import com.ute.techdash.ui.theme.hardware_mp.PantallaDashboard
import com.ute.techdash.ui.theme.multimedia_mp.PantallaMultimedia
import com.ute.techdash.ui.theme.sacramentos_mp.CatequesisViewModel
import com.ute.techdash.ui.theme.sacramentos_mp.PantallaAsistencia
import com.ute.techdash.ui.theme.sacramentos_mp.PantallaCatequizandos
import com.ute.techdash.ui.theme.sacramentos_mp.PantallaCursos
import com.ute.techdash.ui.theme.sacramentos_mp.PantallaInformes
import com.ute.techdash.utils_mp.PreferenciasRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current.applicationContext
            val prefs = remember { PreferenciasRepository(context) }
            val sistemaOscuro = isSystemInDarkTheme()
            val modoOscuro by prefs.modoOscuro.collectAsStateWithLifecycle(initialValue = sistemaOscuro)
            val catequesisViewModel: CatequesisViewModel = viewModel(
                factory = CatequesisViewModel.factory(context)
            )

            TechDashTheme(darkTheme = modoOscuro, dynamicColor = false) {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "dashboard"
                ) {
                    composable("dashboard") { PantallaDashboard(navController, catequesisViewModel) }
                    composable("cursos") { PantallaCursos(navController, catequesisViewModel) }
                    composable("catequizandos") {
                        PantallaCatequizandos(navController, catequesisViewModel)
                    }
                    composable("asistencia") {
                        PantallaAsistencia(navController, catequesisViewModel)
                    }
                    composable("informes") {
                        PantallaInformes(navController, catequesisViewModel)
                    }
                    composable("materiales") { PantallaMultimedia() }
                    composable("ajustes") { PantallaAjustes() }
                }
            }
        }
    }
}
