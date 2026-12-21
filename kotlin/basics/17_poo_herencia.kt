open class Vehiculo(val mommbre: String){
    fun mostrarNOmbre{
        println("Vehiculo: $nombre")
    }
}

class NaveInterespacial(combre: String, val energia: Int):
Vehiculo(nombre){
    fun mostrarEnergia(){
        println("Energia: $energia")
    }
}

fun main (){
    val nave = NaveInterespacial("Nave Interdimensional", 100)
    nave.mostrarNombre()
    nave.mostrarEnergia()
}