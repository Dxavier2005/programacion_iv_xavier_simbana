package com.ute.techdash.ui.theme.sacramentos_mp

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CatequesisViewModel(
    private val repositorio: RepositorioCatequesis
) : ViewModel() {
    val estado = repositorio.estado.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EstadoCatequesis()
    )

    fun agregarCatequizando(nombre: String, cursoId: String) {
        viewModelScope.launch { repositorio.agregarCatequizando(nombre, cursoId) }
    }

    fun registrarAsistencia(catequizandoId: String, fecha: String, presente: Boolean) {
        viewModelScope.launch {
            repositorio.registrarAsistencia(catequizandoId, fecha, presente)
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (!modelClass.isAssignableFrom(CatequesisViewModel::class.java)) {
                        throw IllegalArgumentException("ViewModel no compatible: ${modelClass.name}")
                    }
                    return CatequesisViewModel(RepositorioCatequesis(context)) as T
                }
            }
    }
}
