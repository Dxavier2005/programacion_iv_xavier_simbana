
package com.ute.sacramentos.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ute.sacramentos.data.Estudiante

@Composable
fun TarjetaProductoSimpleSimbaña_mp(
    estudiante: Estudiante,
    onClick: () -> Unit = {}
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Información del estudiante
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    estudiante.nombre,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall
                )

                Text(
                    estudiante.sacramento,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    "Catequista: ${estudiante.catequista}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Estado de inscripción
            Column(
                horizontalAlignment = Alignment.End
            ) {
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            estudiante.estado,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                )
            }
        }
    }
}

// Vista previa
@Preview(showBackground = true)
@Composable
fun TarjetaEstudiante_Preview() {

    MaterialTheme {

        TarjetaEstudiante(
            estudiante = Estudiante(
                id = 1,
                nombre = "Juan Pérez",
                sacramento = "Primera Comunión",
                catequista = "María González",
                estado = "Activo"
            )
        )
    }
}
