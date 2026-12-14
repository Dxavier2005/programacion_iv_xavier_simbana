package com.ute.techdash.ui.theme.sacramentos_mp

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ute.techdash.utils_mp.dataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class RepositorioCatequesis(context: Context) {
    private val dataStore = context.applicationContext.dataStore

    val estado: Flow<EstadoCatequesis> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(androidx.datastore.preferences.core.emptyPreferences())
            else throw error
        }
        .map { preferencias ->
            EstadoCatequesis(
                catequizandos = leerCatequizandos(preferencias[CLAVE_CATEQUIZANDOS].orEmpty()),
                asistencias = leerAsistencias(preferencias[CLAVE_ASISTENCIAS].orEmpty())
            )
        }

    suspend fun agregarCatequizando(nombre: String, cursoId: String) {
        val nombreLimpio = nombre.trim()
        require(nombreLimpio.isNotEmpty()) { "El nombre del catequizando no puede estar vacío." }
        require(cursosCatequesis.any { it.id == cursoId }) { "El curso seleccionado no existe." }

        dataStore.edit { preferencias ->
            val actuales = leerCatequizandos(preferencias[CLAVE_CATEQUIZANDOS].orEmpty())
            val actualizados = actuales + Catequizando(
                id = java.util.UUID.randomUUID().toString(),
                nombre = nombreLimpio,
                cursoId = cursoId
            )
            preferencias[CLAVE_CATEQUIZANDOS] = serializarCatequizandos(actualizados)
        }
    }

    suspend fun registrarAsistencia(catequizandoId: String, fecha: String, presente: Boolean) {
        dataStore.edit { preferencias ->
            val actuales = leerAsistencias(preferencias[CLAVE_ASISTENCIAS].orEmpty())
                .filterNot { it.catequizandoId == catequizandoId && it.fecha == fecha }
            val actualizadas = actuales + RegistroAsistencia(catequizandoId, fecha, presente)
            preferencias[CLAVE_ASISTENCIAS] = serializarAsistencias(actualizadas)
        }
    }

    private fun leerCatequizandos(json: String): List<Catequizando> {
        if (json.isBlank()) return emptyList()
        val array = JSONArray(json)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            Catequizando(
                id = item.getString("id"),
                nombre = item.getString("nombre"),
                cursoId = item.getString("cursoId")
            )
        }
    }

    private fun leerAsistencias(json: String): List<RegistroAsistencia> {
        if (json.isBlank()) return emptyList()
        val array = JSONArray(json)
        return List(array.length()) { index ->
            val item = array.getJSONObject(index)
            RegistroAsistencia(
                catequizandoId = item.getString("catequizandoId"),
                fecha = item.getString("fecha"),
                presente = item.getBoolean("presente")
            )
        }
    }

    private fun serializarCatequizandos(catequizandos: List<Catequizando>): String =
        JSONArray().apply {
            catequizandos.forEach { catequizando ->
                put(
                    JSONObject()
                        .put("id", catequizando.id)
                        .put("nombre", catequizando.nombre)
                        .put("cursoId", catequizando.cursoId)
                )
            }
        }.toString()

    private fun serializarAsistencias(asistencias: List<RegistroAsistencia>): String =
        JSONArray().apply {
            asistencias.forEach { registro ->
                put(
                    JSONObject()
                        .put("catequizandoId", registro.catequizandoId)
                        .put("fecha", registro.fecha)
                        .put("presente", registro.presente)
                )
            }
        }.toString()

    private companion object {
        val CLAVE_CATEQUIZANDOS = stringPreferencesKey("catequizandos_mp")
        val CLAVE_ASISTENCIAS = stringPreferencesKey("asistencias_mp")
    }
}
