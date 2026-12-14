package com.ute.techdash.ui.theme.hardware_mp.red_mp

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RedState(
    val actual: EstadoRedDato = EstadoRedDato(),
    val historial: List<EstadoRedDato> = emptyList()
)

class RedViewModel(
    private val repositorio: RedRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RedState(actual = repositorio.estadoActual()))
    val state: StateFlow<RedState> = _state.asStateFlow()

    init {
        observarCambios()
    }

    private fun observarCambios() {
        viewModelScope.launch {
            repositorio.observarRedFlow().collect { nuevoEstado ->
                registrarEstado(nuevoEstado)
            }
        }
    }

    fun refrescar() {
        registrarEstado(repositorio.estadoActual())
    }

    fun limpiarHistorial() {
        _state.update { it.copy(historial = emptyList()) }
    }

    private fun registrarEstado(nuevo: EstadoRedDato) {
        _state.update { estado ->
            val ultimo = estado.historial.lastOrNull()
            val cambioRelevante = ultimo == null ||
                ultimo.conectado != nuevo.conectado ||
                ultimo.tipo != nuevo.tipo ||
                ultimo.internetValidado != nuevo.internetValidado ||
                ultimo.esMedida != nuevo.esMedida

            estado.copy(
                actual = nuevo,
                historial = if (cambioRelevante) {
                    (estado.historial + nuevo).takeLast(30)
                } else {
                    estado.historial
                }
            )
        }
    }

    companion object {
        fun factory(context: Context) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RedViewModel(RedRepository(context)) as T
        }
    }
}
