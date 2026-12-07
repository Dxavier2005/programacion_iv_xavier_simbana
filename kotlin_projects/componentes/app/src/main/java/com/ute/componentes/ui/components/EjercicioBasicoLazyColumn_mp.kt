package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp

// Ejercicio básico: lista de sesiones del curso, par o impar
@Composable
fun EjercicioBasicoLazyColumn() {
    val sesiones = (1..20).toList()

    LazyColumn(
        contentPadding      = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        items(sesiones) { sesion ->
            // Condicional simple por cada elemento de la lista
            val esPar = sesion % 2 == 0
            Text(
                text  = "Sesión $sesion → ${if (esPar) "Par" else "Impar"}",
                color = if (esPar) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error
            )
        }
    }
}