class Aula {
    var nombre = ""
    var cupos = 0

}

class Catequizando(var nombre: String, var clasesAsistidas: Int = 0) {
    fun asistir() {
        println("$nombre asiste a la clase de catequesis")
    }

    fun puedeRecibirSacramento(clasesProgramadas: Int = 0) {
        var porcentaje: Int = clasesAsistidas * 100 / clasesProgramadas
        if (porcentaje >= 75) {
            println("$nombre cumple la asistencia para recibir el sacramento")
        } else {
            println("$nombre no cumple la asistencia para recibir el sacramento")
        }
    }
}
fun main() {
    val aula1 = Aula()
    aula1.nombre = "Aula de Primera Comunión"
    val aula2 = Aula()
    aula2.nombre = "Aula de Confirmación"
    aula2.cupos = 60
    println("${aula1.nombre}: ${aula1.cupos}")
    println("${aula2.nombre}: ${aula2.cupos}")
    val catequizando1 = Catequizando("María Fernanda López", 15)
    val catequizando2 = Catequizando("Juan Pablo Torres", 15)

    catequizando1.asistir()
    catequizando2.asistir()

    println("${catequizando1.nombre}")
    println("${catequizando2.nombre}")

    catequizando1.puedeRecibirSacramento(16)
    catequizando2.puedeRecibirSacramento(40)

}