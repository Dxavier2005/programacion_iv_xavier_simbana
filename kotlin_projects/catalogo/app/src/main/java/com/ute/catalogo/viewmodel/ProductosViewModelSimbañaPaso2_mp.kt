
package com.ute.sacramentos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.sacramentos.data.Estudiante
import com.ute.sacramentos.data.estudiantesDeMuestra
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// sealed class: representa los posibles estados de la interfaz
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class EstudiantesViewModelSimbañaPaso2_mp : ViewModel() {

    // Un solo StateFlow con todos los estados posibles
    private val _uiState =
        MutableStateFlow<UiState<List<Estudiante>>>(UiState.Loading)

    val uiState: StateFlow<UiState<List<Estudiante>>> =
        _uiState.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private var todosLosEstudiantes: List<Estudiante> = emptyList()

    init {
        cargarEstudiantes()
    }

    fun cargarEstudiantes(simularError: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            delay(800)

            if (simularError) {
                _uiState.value = UiState.Error(
                    "Error de conexión (simulado)"
                )
                return@launch
            }

            try {
                todosLosEstudiantes = estudiantesDeMuestra

                _uiState.value = UiState.Success(
                    todosLosEstudiantes
                )
            } catch (e: Exception) {
                _uiState.value = UiState.Error(
                    e.message ?: "Error desconocido"
                )
            }
        }
    }

    fun actualizarBusqueda(query: String) {
        _busqueda.value = query

        val actual = _uiState.value

        if (actual is UiState.Success) {
            _uiState.value = UiState.Success(
                if (query.isBlank()) {
                    todosLosEstudiantes
                } else {
                    todosLosEstudiantes.filter {
                        it.nombre.contains(query, ignoreCase = true) ||
                        it.sacramento.contains(query, ignoreCase = true) ||
                        it.catequista.contains(query, ignoreCase = true)
                    }
                }
            )
        }
    }

    fun recargar() {
        cargarEstudiantes()
    }
}
