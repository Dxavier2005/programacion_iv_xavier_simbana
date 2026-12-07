abstract class Actividad {
    abstract fun iniciar()

}
class ClaseCatequesis : Actividad() {
    override fun iniciar() {
        println("Iniciando la clase de catequesis")
    }
}


class RetiroEspiritual : Actividad() {

    override fun iniciar() {
        println("Iniciando el retiro espiritual")
    }
}

fun main() {

    val clase = ClaseCatequesis()
    clase.iniciar()

    val retiro = RetiroEspiritual()
    retiro.iniciar()

    //
    //val actividad = Actividad()
}