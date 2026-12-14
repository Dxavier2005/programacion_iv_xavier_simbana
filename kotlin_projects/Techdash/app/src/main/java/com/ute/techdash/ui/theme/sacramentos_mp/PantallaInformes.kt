package com.ute.techdash.ui.theme.sacramentos_mp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInformes(navController: NavController, viewModel: CatequesisViewModel) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val porcentajeGeneral = if (estado.asistencias.isEmpty()) {
        0f
    } else {
        estado.asistencias.count { it.presente }.toFloat() / estado.asistencias.size
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Informes de participación", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Resumen general", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${estado.catequizandos.size} catequizandos · ${estado.asistencias.size} registros de asistencia")
                        LinearProgressIndicator(
                            progress = { porcentajeGeneral },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            if (estado.asistencias.isEmpty()) "Aún no hay asistencias registradas"
                            else "Participación registrada: ${(porcentajeGeneral * 100).toInt()}%"
                        )
                    }
                }
            }
            item {
                Text("Progreso por curso", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            items(cursosCatequesis) { curso ->
                val alumnosDelCurso = estado.catequizandos
                    .filter { it.cursoId == curso.id }
                    .map { it.id }
                    .toSet()
                val registros = estado.asistencias.filter { it.catequizandoId in alumnosDelCurso }
                val progreso = if (registros.isEmpty()) {
                    0f
                } else {
                    registros.count { it.presente }.toFloat() / registros.size
                }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(curso.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        LinearProgressIndicator(
                            progress = { progreso },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            if (registros.isEmpty()) "Sin registros de asistencia"
                            else "${(progreso * 100).toInt()}% de asistencia · ${registros.size} registros",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
