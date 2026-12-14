package com.ute.techdash.ui.theme.hardware_mp

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.ute.techdash.ui.theme.hardware_mp.gps_mp.PantallaGps
import com.ute.techdash.ui.theme.hardware_mp.red_mp.PantallaRed
import com.ute.techdash.ui.theme.hardware_mp.sensores_mp.PantallaSensores

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaHardware() {
    var tabSeleccionada by remember { mutableIntStateOf(0) }
    val pestañas = listOf("Red", "GPS", "Sensores")
    val iconos = listOf(Icons.Default.CellTower, Icons.Default.GpsFixed, Icons.Default.Sensors)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hardware Unificado", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            PrimaryTabRow(selectedTabIndex = tabSeleccionada) {
                pestañas.forEachIndexed { indice, titulo ->
                    Tab(
                        selected = tabSeleccionada == indice,
                        onClick = { tabSeleccionada = indice },
                        text = { Text(titulo) },
                        icon = { Icon(iconos[indice], contentDescription = null) }
                    )
                }
            }

            when (tabSeleccionada) {
                0 -> PantallaRed(modifier = Modifier.fillMaxSize())
                1 -> PantallaGps(modifier = Modifier.fillMaxSize())
                2 -> PantallaSensores(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
