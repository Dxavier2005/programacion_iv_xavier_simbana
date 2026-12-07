package com.ute.componentes.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

// Función básica del cálculo del área de un aula con forma de trapecio
fun areaTrapecio(
    baseMayor: Double,
    baseMenor: Double,
    altura: Double): Double {
    return ((baseMayor + baseMenor) * altura) / 2.0
}
@Composable
fun EjercicioTrapecio() {
    var baseMayor by remember { mutableStateOf("") }
    var baseMenor by remember { mutableStateOf("") }
    var altura by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Calculadora del área del aula",
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(
            value = baseMayor,
            onValueChange = { baseMayor = it },
            label = { Text("Ancho del fondo del aula (m)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = baseMenor,
            onValueChange = { baseMenor = it },
            label = { Text("Ancho de la entrada del aula (m)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = altura,
            onValueChange = { altura = it },
            label = { Text("Largo del aula (m)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                val bMayor = baseMayor.toDoubleOrNull()
                val bMenor = baseMenor.toDoubleOrNull()
                val h = altura.toDoubleOrNull()

                if (bMayor != null && bMenor != null && h != null &&
                    bMayor > 0 && bMenor > 0 && h > 0
                ) {
                    val area = areaTrapecio(bMayor, bMenor, h)
                    resultado = "Área del aula: %.2f m²".format(area)
                } else {
                    resultado = "Ingrese valores numéricos mayores que cero"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular área")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = resultado,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}