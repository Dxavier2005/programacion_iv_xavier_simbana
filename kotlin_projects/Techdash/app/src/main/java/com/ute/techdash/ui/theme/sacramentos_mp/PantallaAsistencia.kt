package com.ute.techdash.ui.theme.sacramentos_mp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAsistencia(navController: NavController, viewModel: CatequesisViewModel) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    var cursoSeleccionadoId by remember { mutableStateOf(cursosCatequesis.first().id) }
    val catequizandos = estado.catequizandos.filter { it.cursoId == cursoSeleccionadoId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Asistencia de hoy", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        if (catequizandos.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("No hay listas de asistencia todavía", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Inscribe catequizandos para empezar a registrar su participación.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Fecha: $fechaHoy", style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(cursosCatequesis) { curso ->
                                FilterChip(
                                    selected = cursoSeleccionadoId == curso.id,
                                    onClick = { cursoSeleccionadoId = curso.id },
                                    label = { Text(curso.nombre) }
                                )
                            }
                        }
                    }
                }
                if (catequizandos.isEmpty()) {
                    item {
                        Text(
                            "No hay catequizandos inscritos en este curso.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(catequizandos, key = { it.id }) { catequizando ->
                    val curso = cursosCatequesis.firstOrNull { it.id == catequizando.cursoId }
                    val registro = estado.asistencias.firstOrNull {
                        it.catequizandoId == catequizando.id && it.fecha == fechaHoy
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(catequizando.nombre, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${curso?.nombre ?: "Curso no disponible"} · ${
                                        when (registro?.presente) {
                                            true -> "Presente"
                                            false -> "Ausente"
                                            null -> "Pendiente"
                                        }
                                    }",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = registro?.presente == true,
                                onCheckedChange = { presente ->
                                    viewModel.registrarAsistencia(catequizando.id, fechaHoy, presente)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
