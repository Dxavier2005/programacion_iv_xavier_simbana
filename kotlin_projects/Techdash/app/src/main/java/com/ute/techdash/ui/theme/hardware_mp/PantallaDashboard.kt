package com.ute.techdash.ui.theme.hardware_mp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import com.ute.techdash.ui.theme.sacramentos_mp.CatequesisViewModel
import com.ute.techdash.ui.theme.sacramentos_mp.cursosCatequesis

private data class AccesoCatequesis(
    val titulo: String,
    val descripcion: String,
    val ruta: String,
    val icono: androidx.compose.ui.graphics.vector.ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDashboard(navController: NavController, viewModel: CatequesisViewModel) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val accesos = listOf(
        AccesoCatequesis("Cursos sacramentales", "Horarios y preparación", "cursos", Icons.Default.AutoStories),
        AccesoCatequesis("Catequizandos", "Inscripciones por curso", "catequizandos", Icons.Default.Group),
        AccesoCatequesis("Asistencia", "Registro de encuentros", "asistencia", Icons.Default.AssignmentTurnedIn),
        AccesoCatequesis("Informes", "Participación y progreso", "informes", Icons.Default.BarChart),
        AccesoCatequesis("Materiales", "Recursos para catequesis", "materiales", Icons.Default.Book),
        AccesoCatequesis("Ajustes", "Perfil de la parroquia", "ajustes", Icons.Default.Settings)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Catequesis parroquial", fontWeight = FontWeight.Bold)
                        Text(
                            "Control de cursos sacramentales",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            "«Vayan y hagan discípulos»",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Organiza la formación, acompaña a cada grupo y registra sus encuentros.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ResumenCard("Cursos", "${cursosCatequesis.size}", Modifier.weight(1f))
                    ResumenCard("Catequizandos", "${estado.catequizandos.size}", Modifier.weight(1f))
                    ResumenCard("Registros", "${estado.asistencias.size}", Modifier.weight(1f))
                }
            }
            item {
                Text(
                    "Gestión de catequesis",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(accesos) { acceso ->
                ElevatedCard(
                    onClick = { navController.navigate(acceso.ruta) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Icon(
                            acceso.icono,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(acceso.titulo, fontWeight = FontWeight.SemiBold)
                            Text(
                                acceso.descripcion,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun ResumenCard(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(valor, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(titulo, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
