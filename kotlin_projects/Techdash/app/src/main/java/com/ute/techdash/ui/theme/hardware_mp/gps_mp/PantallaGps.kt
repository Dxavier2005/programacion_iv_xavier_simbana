package com.ute.techdash.ui.theme.hardware_mp.gps_mp

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.ute.techdash.utils_mp.PermisosHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaGps(
    modifier: Modifier = Modifier,
    viewModel: UbicacionViewModel = viewModel(
        factory = UbicacionViewModel.factory(LocalContext.current.applicationContext)
    )
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

    val permisosUbicacion = remember {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }

    var tienePermiso by remember {
        mutableStateOf(
            PermisosHelper.tienePermiso(context, Manifest.permission.ACCESS_FINE_LOCATION) ||
                PermisosHelper.tienePermiso(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }
    var permisoDenegado by remember { mutableStateOf(false) }

    val launcherPermisos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { resultados ->
        val concedido = resultados[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            resultados[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        tienePermiso = concedido
        permisoDenegado = !concedido
        if (concedido) {
            viewModel.iniciarRastreo()
        }
    }

    val tieneMapsApiKey = remember(context) {
        tieneGoogleMapsApiKey(context)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (state.rastreando) Icons.Default.GpsFixed else Icons.Default.GpsOff,
                            contentDescription = null,
                            tint = if (state.rastreando) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("GPS y Ubicación", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    if (state.historial.isNotEmpty()) {
                        IconButton(onClick = { viewModel.limpiarHistorial() }) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Limpiar historial")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (!tienePermiso) {
            SinPermisoUbicacion(
                permisoDenegado = permisoDenegado,
                onSolicitar = { launcherPermisos.launch(permisosUbicacion) },
                onAbrirAjustes = {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", context.packageName, null)
                    )
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Controles de rastreo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        if (state.rastreando) viewModel.detenerRastreo()
                        else viewModel.iniciarRastreo()
                    },
                    colors = if (state.rastreando) {
                        ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (state.rastreando) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.rastreando) "Detener rastreo" else "Iniciar rastreo")
                }

                EstadoBadge(rastreando = state.rastreando)
            }

            // Mensaje de error si existe
            state.error?.let { mensajeError ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Error: $mensajeError",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Tarjeta con datos actuales
            TarjetaUbicacionActual(ubicacion = state.ubicacion)

            // Mapa (solo si hay API Key configurada en AndroidManifest.xml)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                if (tieneMapsApiKey) {
                    MapaUbicacion(
                        ubicacion = state.ubicacion,
                        historial = state.historial,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    PlaceholderMapaSinApiKey(
                        ubicacion = state.ubicacion,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Historial de puntos
            Text(
                text = "Historial (${state.historial.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            if (state.historial.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (state.rastreando) {
                            "Esperando señal GPS..."
                        } else {
                            "Pulsa \"Iniciar rastreo\" para registrar ubicaciones"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(state.historial.reversed()) { dato ->
                        FilaHistorialUbicacion(dato = dato)
                    }
                }
            }
        }
    }
}

@Composable
private fun SinPermisoUbicacion(
    permisoDenegado: Boolean,
    onSolicitar: () -> Unit,
    onAbrirAjustes: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.LocationOff,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Se requiere permiso de ubicación",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "TechDash necesita acceso al GPS para mostrar tus coordenadas en tiempo real.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onSolicitar) {
            Icon(Icons.Default.MyLocation, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Conceder permiso")
        }
        if (permisoDenegado) {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onAbrirAjustes) {
                Text("Abrir ajustes de la app")
            }
        }
    }
}

@Composable
private fun EstadoBadge(rastreando: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (rastreando) {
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
                        if (rastreando) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (rastreando) "Activo" else "Pausado",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun TarjetaUbicacionActual(ubicacion: UbicacionDato?) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Ubicación actual",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            if (ubicacion == null) {
                Text(
                    text = "Sin lectura disponible aún",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = ubicacion.coordenadas,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                HorizontalDivider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DatoMetrica("Precisión", ubicacion.precisionTexto)
                    DatoMetrica("Altitud", "${"%.1f".format(ubicacion.altitud)} m")
                    DatoMetrica("Velocidad", "${"%.1f".format(ubicacion.velocidad * 3.6f)} km/h")
                }
            }
        }
    }
}

@Composable
private fun DatoMetrica(etiqueta: String, valor: String) {
    Column {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun MapaUbicacion(
    ubicacion: UbicacionDato?,
    historial: List<UbicacionDato>,
    modifier: Modifier = Modifier
) {
    val puntoInicial = ubicacion?.let { LatLng(it.latitud, it.longitud) }
        ?: LatLng(-0.180653, -78.467838)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(puntoInicial, 15f)
    }

    LaunchedEffect(ubicacion?.latitud, ubicacion?.longitud) {
        ubicacion?.let {
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(LatLng(it.latitud, it.longitud), 16f)
            )
        }
    }

    GoogleMap(
        modifier = modifier,
        cameraPositionState = cameraPositionState,
        properties = MapProperties(isMyLocationEnabled = true),
        uiSettings = MapUiSettings(myLocationButtonEnabled = true, zoomControlsEnabled = true)
    ) {
        ubicacion?.let {
            val nuevaPosicion = LatLng(it.latitud, it.longitud)
            val markerState = rememberMarkerState(position = nuevaPosicion)
            LaunchedEffect(nuevaPosicion) {
                markerState.position = nuevaPosicion
            }
            Marker(
                state = markerState,
                title = "Posición actual",
                snippet = "${it.coordenadas} (${it.precisionTexto})"
            )
        }

        if (historial.size >= 2) {
            Polyline(
                points = historial.map { LatLng(it.latitud, it.longitud) },
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun PlaceholderMapaSinApiKey(
    ubicacion: UbicacionDato?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = ubicacion?.let { "Coordenadas: ${it.coordenadas}" }
                    ?: "Mapa listo para usar",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Agrega tu com.google.android.geo.API_KEY en AndroidManifest.xml para visualizar Google Maps.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FilaHistorialUbicacion(dato: UbicacionDato) {
    val hora = remember(dato.timestamp) {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(dato.timestamp))
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = dato.coordenadas,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Precisión ${dato.precisionTexto} · ${"%.1f".format(dato.velocidad)} m/s",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = hora,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

private fun tieneGoogleMapsApiKey(context: Context): Boolean {
    return try {
        val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getApplicationInfo(
                context.packageName,
                PackageManager.ApplicationInfoFlags.of(PackageManager.GET_META_DATA.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getApplicationInfo(
                context.packageName,
                PackageManager.GET_META_DATA
            )
        }
        !appInfo.metaData?.getString("com.google.android.geo.API_KEY").isNullOrBlank()
    } catch (_: Exception) {
        false
    }
}
