package com.ute.techdash.ui.theme.hardware_mp.sensores_mp

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SensoresState(
    val escuchando: Boolean = false,
    val disponibles: EstadoSensoresDisponibles = EstadoSensoresDisponibles(),
    val totalSensoresDispositivo: Int = 0,
    val acelerometro: DatosVector3D? = null,
    val giroscopio: DatosVector3D? = null,
    val magnetometro: DatosVector3D? = null,
    val luzLux: Float? = null,
    val proximidadCm: Float? = null,
    val sacudidaDetectada: Boolean = false
)

class SensoresViewModel(
    private val repositorio: SensoresRepository
) : ViewModel() {

    private val _state = MutableStateFlow(
        SensoresState(
            disponibles = repositorio.sensoresDisponibles(),
            totalSensoresDispositivo = repositorio.totalSensoresDispositivo()
        )
    )
    val state: StateFlow<SensoresState> = _state.asStateFlow()

    private var jobSensores: Job? = null

    fun iniciarLectura() {
        if (_state.value.escuchando) return
        _state.update { it.copy(escuchando = true) }

        jobSensores = viewModelScope.launch {
            launch {
                repositorio.acelerometroFlow().collect { datos ->
                    _state.update {
                        it.copy(
                            acelerometro = datos,
                            sacudidaDetectada = datos.magnitud > 15f
                        )
                    }
                }
            }
            launch {
                repositorio.giroscopioFlow().collect { datos ->
                    _state.update { it.copy(giroscopio = datos) }
                }
            }
            launch {
                repositorio.magnetometroFlow().collect { datos ->
                    _state.update { it.copy(magnetometro = datos) }
                }
            }
            launch {
                repositorio.luzFlow().collect { lux ->
                    _state.update { it.copy(luzLux = lux) }
                }
            }
            launch {
                repositorio.proximidadFlow().collect { distancia ->
                    _state.update { it.copy(proximidadCm = distancia) }
                }
            }
        }
    }

    fun detenerLectura() {
        jobSensores?.cancel()
        jobSensores = null
        _state.update { it.copy(escuchando = false, sacudidaDetectada = false) }
    }

    override fun onCleared() {
        detenerLectura()
    }

    companion object {
        fun factory(context: Context) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SensoresViewModel(SensoresRepository(context)) as T
        }
    }
}
