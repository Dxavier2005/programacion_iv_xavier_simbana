package com.ute.techdash.ui.theme.sacramentos_mp

data class CursoCatequesis(
    val id: String,
    val nombre: String,
    val sacramento: String,
    val descripcion: String,
    val horario: String
)

data class Catequizando(
    val id: String,
    val nombre: String,
    val cursoId: String
)

data class RegistroAsistencia(
    val catequizandoId: String,
    val fecha: String,
    val presente: Boolean
)

data class EstadoCatequesis(
    val catequizandos: List<Catequizando> = emptyList(),
    val asistencias: List<RegistroAsistencia> = emptyList()
)

val cursosCatequesis = listOf(
    CursoCatequesis(
        id = "primera_comunion",
        nombre = "Primera Comunión",
        sacramento = "Iniciación cristiana",
        descripcion = "Preparación para recibir la Eucaristía.",
        horario = "Sábados · 09:00"
    ),
    CursoCatequesis(
        id = "confirmacion",
        nombre = "Confirmación",
        sacramento = "Iniciación cristiana",
        descripcion = "Formación en la fe y vida de comunidad.",
        horario = "Sábados · 11:00"
    ),
    CursoCatequesis(
        id = "bautismo",
        nombre = "Preparación para el Bautismo",
        sacramento = "Iniciación cristiana",
        descripcion = "Encuentros para familias y padrinos.",
        horario = "Domingos · 10:00"
    )
)
