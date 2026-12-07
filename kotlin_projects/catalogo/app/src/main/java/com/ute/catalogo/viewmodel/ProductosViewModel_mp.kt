
package com.ute.sacramentos.viewmodel

// viewmodel/EstudiantesViewModel.kt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ute.sacramentos.data.Estudiante
import com.ute.sacramentos.data.estudiantesDeMuestra
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EstudiantesViewModel : ViewModel() {

    // Estado privado mutable: solo el ViewModel lo modifica
    private val _estudiantes =
        MutableStateFlow<List<Estudiante>>(emptyList())

    // Estado público de solo lectura: la UI lo observa
    val estudiantes: StateFlow<List<Estudiante>> =
        _estudiantes.asStateFlow()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    // Lista completa en memoria: fuente de datos local
    private var todosLosEstudiantes: List<Estudiante> = emptyList()

    // init se ejecuta cuando se crea el ViewModel
    init {
        cargarEstudiantes()
    }

    private fun cargarEstudiantes() {
        // Coroutine vinculada al ciclo de vida del ViewModel
        viewModelScope.launch {
            _cargando.value = true

            delay(800) // Simula el tiempo de respuesta de un servidor

            todosLosEstudiantes = estudiantesDeMuestra
            _estudiantes.value = todosLosEstudiantes

            _cargando.value = false
        }
    }

    fun actualizarBusqueda(query: String) {
        _busqueda.value = query

        // Filtra los estudiantes por nombre, sacramento o catequista
        _estudiantes.value = if (query.isBlank()) {
            todosLosEstudiantes
        } else {
            todosLosEstudiantes.filter {
                it.nombre.contains(query, ignoreCase = true) ||
                it.sacramento.contains(query, ignoreCase = true) ||
                it.catequista.contains(query, ignoreCase = true)
            }
        }
    }

    fun recargar() {
        cargarEstudiantes()
    }
}
