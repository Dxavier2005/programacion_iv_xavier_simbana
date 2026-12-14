
package com.ute.sacramentos.ui

// ui/Paso01_ViewModel.kt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ute.sacramentos.viewmodel.EstudiantesViewModel

@Composable
fun Paso01_ViewModelScreen(
    // Crea o recupera el ViewModel asociado al ciclo de vida
    vm: EstudiantesViewModel = viewModel()
) {
    // Observamos los estados del ViewModel
    val estudiantes by vm.estudiantes.collectAsStateWithLifecycle()
    val busqueda by vm.busqueda.collectAsStateWithLifecycle()
    val cargando by vm.cargando.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {

        Text(
            "Paso 1 · ViewModel + StateFlow",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp)
        )

        // Buscador de estudiantes
        OutlinedTextField(
            value = busqueda,
            onValueChange = { vm.actualizarBusqueda(it) },
            placeholder = { Text("Buscar estudiante...") },
            leadingIcon = {
                Icon(Icons.Default.Search, null)
            },
            trailingIcon = {
                if (busqueda.isNotEmpty()) {
                    IconButton(
                        onClick = { vm.actualizarBusqueda("") }
                    ) {
                        Icon(Icons.Default.Clear, "Limpiar")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // Indicador de carga
        if (cargando) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Contador de estudiantes
        Text(
            "${estudiantes.size} estudiante(s) registrado(s)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 4.dp
            )
        )

        // Lista de estudiantes
        LazyColumn(
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(estudiantes, key = { it.id }) { estudiante ->
                TarjetaEstudiante(
                    estudiante = estudiante
                )
            }
        }
    }
}

// Preview de la pantalla
@Preview(showBackground = true)
@Composable
fun Paso01_Preview() {
    MaterialTheme {
        Paso01_ViewModelScreen()
    }
}
