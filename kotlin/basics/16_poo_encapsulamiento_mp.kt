class AsistenciaEncapsulada {
    private var asistencia = 60

    fun registrarClases(cantidad: Int) {
        if (cantidad > 0) {
            asistencia += cantidad
            println("Clases registradas: $cantidad")
        } else {
            println("Cantidad no válida")
        }
    }
    fun mostrarAsistencia() {
        println("Asistencia: $asistencia")
    }
    fun asignarAsistencia(cantidad: Int) {
        asistencia = cantidad
    }
}

fun main() {
    val catequizando1 = AsistenciaEncapsulada()
    catequizando1.registrarClases(20)
    catequizando1.mostrarAsistencia()
    catequizando1.asignarAsistencia(50)
    catequizando1.mostrarAsistencia()
}