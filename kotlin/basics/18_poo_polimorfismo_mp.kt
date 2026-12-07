open class Catequista {
    open fun dictarClase() {
        println("Dictando clase general de catequesis")
    }
}

class CatequistaComunion : Catequista() {
    override fun dictarClase() {
        println("Preparando a los niños para la Primera Comunión")
    }
}

class CatequistaConfirmacion : Catequista() {
    override fun dictarClase() {
        println("Preparando a los jóvenes para la Confirmación")
    }
}

fun main() {
    val catequista1: Catequista = CatequistaComunion()
    val catequista2: Catequista = CatequistaConfirmacion()

    catequista1.dictarClase()
    catequista2.dictarClase()
}