package com.ute.techdash.ui.theme.hardware_mp.sensores_mp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.SensorsOff
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaSensores(
    modifier: Modifier = Modifier,
    viewModel: SensoresViewModel = viewModel(
        factory = SensoresViewModel.factory(LocalContext.current.applicationContext)
    )
) {
    val state by viewModel.state.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    var reanudarAlVolver by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    if (state.escuchando) {
                        reanudarAlVolver = true
                        viewModel.detenerLectura()
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (reanudarAlVolver) {
                        reanudarAlVolver = false
                        viewModel.iniciarLectura()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (state.escuchando) Icons.Default.Sensors else Icons.Default.SensorsOff,
                            contentDescription = null,
                            tint = if (state.escuchando) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Sensores", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (state.escuchando) {
                                reanudarAlVolver = false
                                viewModel.detenerLectura()
                            } else {
                                viewModel.iniciarLectura()
                            }
                        },
                        colors = if (state.escuchando) {
                            ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (state.escuchando) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.escuchando) "Detener lectura" else "Iniciar lectura")
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (state.escuchando) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (state.escuchando) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${state.totalSensoresDispositivo} detectados",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (state.sacudidaDetectada) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Vibration, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "¡Sacudida detectada!",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                TarjetaSensorVector(
                    titulo = "Acelerómetro",
                    unidad = "m/s²",
                    icono = Icons.Default.Speed,
                    disponible = state.disponibles.tieneAcelerometro,
                    datos = state.acelerometro,
                    escuchando = state.escuchando
                )
            }

            item {
                TarjetaSensorVector(
                    titulo = "Giroscopio",
                    unidad = "rad/s",
                    icono = Icons.Default.RotateRight,
                    disponible = state.disponibles.tieneGiroscopio,
                    datos = state.giroscopio,
                    escuchando = state.escuchando
                )
            }

            item {
                TarjetaSensorEscalar(
                    titulo = "Luz ambiental",
                    icono = Icons.Default.LightMode,
                    disponible = state.disponibles.tieneLuz,
                    valorTexto = state.luzLux?.let { "${"%.1f".format(it)} lx" },
                    detalle = state.luzLux?.let { lux ->
                        when {
                            lux < 20f -> "Ambiente oscuro"
                            lux < 300f -> "Iluminación interior"
                            else -> "Luz intensa / exterior"
                        }
                    },
                    progreso = state.luzLux?.let { (it / 1000f).coerceIn(0f, 1f) },
                    escuchando = state.escuchando
                )
            }

            item {
                TarjetaSensorEscalar(
                    titulo = "Proximidad",
                    icono = Icons.Default.Sensors,
                    disponible = state.disponibles.tieneProximidad,
                    valorTexto = state.proximidadCm?.let { "${"%.1f".format(it)} cm" },
                    detalle = state.proximidadCm?.let { dist ->
                        if (dist < 5f) "Objeto cercano" else "Despejado"
                    },
                    progreso = null,
                    escuchando = state.escuchando
                )
            }

            item {
                TarjetaSensorVector(
                    titulo = "Magnetómetro",
                    unidad = "µT",
                    icono = Icons.Default.Explore,
                    disponible = state.disponibles.tieneMagnetometro,
                    datos = state.magnetometro,
                    escuchando = state.escuchando
                )
            }
        }
    }
}

@Composable
private fun TarjetaSensorVector(
    titulo: String,
    unidad: String,
    icono: ImageVector,
    disponible: Boolean,
    datos: DatosVector3D?,
    escuchando: Boolean
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            when {
                !disponible -> Text(
                    text = "No disponible en este dispositivo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                datos == null -> Text(
                    text = if (escuchando) "Esperando lecturas..." else "Lectura detenida",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        EjeSensor("X", datos.x, unidad)
                        EjeSensor("Y", datos.y, unidad)
                        EjeSensor("Z", datos.z, unidad)
                    }
                    Text(
                        text = "Magnitud: ${"%.2f".format(datos.magnitud)} $unidad",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
private fun EjeSensor(eje: String, valor: Float, unidad: String) {
    Column {
        Text(
            text = eje,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "${"%.2f".format(valor)} $unidad",
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TarjetaSensorEscalar(
    titulo: String,
    icono: ImageVector,
    disponible: Boolean,
    valorTexto: String?,
    detalle: String?,
    progreso: Float?,
    escuchando: Boolean
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            when {
                !disponible -> Text(
                    text = "No disponible en este dispositivo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                valorTexto == null -> Text(
                    text = if (escuchando) "Esperando lecturas..." else "Lectura detenida",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                else -> {
                    Text(
                        text = valorTexto,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    if (progreso != null) {
                        LinearProgressIndicator(
                            progress = { progreso },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                        )
                    }
                    if (detalle != null) {
                        Text(
                            text = detalle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
