package com.ute.componentes.ui.components

// ui/Ejercicio_CalculadoraDescuento.kt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

// ── Lógica de negocio (independiente de la UI) ───────────────────────────────

/** Resultado detallado del cálculo, para poder mostrar subtotal y descuento. */
data class ResultadoCompra(
    val subtotal: Double,
    val porcentajeDescuento: Double, // en porcentaje: 0, 5, 10, 15, 20
    val montoDescuento: Double,
    val totalFinal: Double
)

/**
 * Calcula la compra aplicando las reglas de negocio.
 * Devuelve null si el tipo de cliente no es válido (1, 2 o 3).
 */
fun calcularCompraDetallada(precio: Double, cantidad: Int, tipoCliente: Int): ResultadoCompra? {
    val subtotal = precio * cantidad

    // Descuento por tipo de cliente
    val descuentoCliente = when (tipoCliente) {
        1 -> 0.0
        2 -> 5.0
        3 -> 15.0
        else -> return null
    }

    // Descuento adicional si el total supera $200 (se acumula con el anterior)
    val descuentoAdicional = if (subtotal > 200) 5.0 else 0.0

    val porcentajeTotal = descuentoCliente + descuentoAdicional
    val montoDescuento = subtotal * porcentajeTotal / 100
    return ResultadoCompra(subtotal, porcentajeTotal, montoDescuento, subtotal - montoDescuento)
}

/**
 * Función solicitada: recibe los tres parámetros y devuelve el valor final a pagar.
 * Devuelve null si el tipo de cliente no es válido.
 */
fun calcularCompra(precio: Double, cantidad: Int, tipoCliente: Int): Double? =
    calcularCompraDetallada(precio, cantidad, tipoCliente)?.totalFinal

// ── Pantalla ─────────────────────────────────────────────────────────────────

@Composable
fun CalculadoraDescuentoScreen() {
    // Estado de los campos de entrada
    var precioTxt by remember { mutableStateOf("") }
    var cantidadTxt by remember { mutableStateOf("") }
    var tipoTxt by remember { mutableStateOf("") }

    // Estado del resultado y del error: solo cambian al presionar el botón
    var resultado by remember { mutableStateOf<ResultadoCompra?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Calculadora de descuento en una compra",
            style = MaterialTheme.typography.titleMedium
        )
        HorizontalDivider()

        // Precio — acepta decimales
        OutlinedTextField(
            value = precioTxt,
            onValueChange = { precioTxt = it },
            label = { Text("Precio del producto ($)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Cantidad — solo enteros
        OutlinedTextField(
            value = cantidadTxt,
            onValueChange = { cantidadTxt = it },
            label = { Text("Cantidad") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Tipo de cliente
        OutlinedTextField(
            value = tipoTxt,
            onValueChange = { tipoTxt = it },
            label = { Text("Tipo de cliente") },
            supportingText = { Text("1 = Normal, 2 = Frecuente, 3 = VIP") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                // Se limpia el estado anterior y se valida en orden
                resultado = null
                error = null

                val precio = precioTxt.replace(',', '.').toDoubleOrNull()
                val cantidad = cantidadTxt.toIntOrNull()
                val tipo = tipoTxt.toIntOrNull()

                when {
                    precio == null || precio <= 0 ->
                        error = "El precio debe ser un número mayor que 0"
                    cantidad == null || cantidad <= 0 ->
                        error = "La cantidad debe ser un entero mayor que 0"
                    tipo == null || tipo !in 1..3 ->
                        error = "Tipo de cliente inválido: use 1 (Normal), 2 (Frecuente) o 3 (VIP)"
                    else -> {
                        resultado = calcularCompraDetallada(precio, cantidad, tipo)
                        if (resultado == null) error = "No se pudo calcular la compra"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calcular compra")
        }

        // Mensaje de error
        error?.let {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Resultado
        resultado?.let { r ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilaResultado("Subtotal", "$%.2f".format(r.subtotal))
                    FilaResultado(
                        "Descuento (%.0f%%)".format(r.porcentajeDescuento),
                        "-$%.2f".format(r.montoDescuento)
                    )
                    HorizontalDivider()
                    FilaResultado("Total a pagar", "$%.2f".format(r.totalFinal), destacado = true)
                }
            }
        }
    }
}

@Composable
private fun FilaResultado(titulo: String, valor: String, destacado: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            titulo,
            style = if (destacado) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.bodyLarge
        )
        Text(
            valor,
            style = if (destacado) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.bodyLarge,
            color = if (destacado) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CalculadoraDescuento_Preview() {
    MaterialTheme { CalculadoraDescuentoScreen() }
}