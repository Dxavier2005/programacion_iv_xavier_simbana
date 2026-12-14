package com.ute.techdash.ui.theme.hardware_mp.red_mp

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

enum class TipoTransporteRed(val etiqueta: String) {
    WIFI("Wi-Fi"),
    DATOS_MOVILES("Datos móviles"),
    ETHERNET("Ethernet"),
    VPN("VPN"),
    SIN_CONEXION("Sin conexión"),
    OTRO("Otra red")
}

data class EstadoRedDato(
    val conectado: Boolean = false,
    val internetValidado: Boolean = false,
    val tipo: TipoTransporteRed = TipoTransporteRed.SIN_CONEXION,
    val esMedida: Boolean = false,
    val bajadaKbps: Int = 0,
    val subidaKbps: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

class RedRepository(context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun estadoActual(): EstadoRedDato {
        val redActiva = connectivityManager.activeNetwork
            ?: return EstadoRedDato(conectado = false, tipo = TipoTransporteRed.SIN_CONEXION)
        val capacidades = connectivityManager.getNetworkCapabilities(redActiva)
            ?: return EstadoRedDato(conectado = false, tipo = TipoTransporteRed.SIN_CONEXION)
        return mapearCapacidades(capacidades)
    }

    fun observarRedFlow(): Flow<EstadoRedDato> = callbackFlow {
        // Emitir estado inicial inmediatamente
        trySend(estadoActual())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(estadoActual())
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                trySend(mapearCapacidades(networkCapabilities))
            }

            override fun onLost(network: Network) {
                trySend(estadoActual())
            }

            override fun onUnavailable() {
                trySend(EstadoRedDato(conectado = false, tipo = TipoTransporteRed.SIN_CONEXION))
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, callback)

        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }

    private fun mapearCapacidades(capacidades: NetworkCapabilities): EstadoRedDato {
        val tieneInternet = capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val validado = capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        val noMedida = capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)

        val tipo = when {
            capacidades.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> TipoTransporteRed.WIFI
            capacidades.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> TipoTransporteRed.DATOS_MOVILES
            capacidades.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> TipoTransporteRed.ETHERNET
            capacidades.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> TipoTransporteRed.VPN
            tieneInternet -> TipoTransporteRed.OTRO
            else -> TipoTransporteRed.SIN_CONEXION
        }

        return EstadoRedDato(
            conectado = tieneInternet,
            internetValidado = validado,
            tipo = tipo,
            esMedida = !noMedida,
            bajadaKbps = capacidades.linkDownstreamBandwidthKbps,
            subidaKbps = capacidades.linkUpstreamBandwidthKbps,
            timestamp = System.currentTimeMillis()
        )
    }
}
