open class Curso(val nombre: String) {
    fun mostrarNombre() {
        println("Curso: $nombre")
    }
}

class CursoSacramento(nombre: String, val inscritos: Int) :
    Curso(nombre) {
    fun mostrarInscritos() {
        println("Inscritos: $inscritos")
    }
}

fun main() {
    val curso = CursoSacramento("Curso de Primera Comunión", 25)
    curso.mostrarNombre()
    curso.mostrarInscritos()
}