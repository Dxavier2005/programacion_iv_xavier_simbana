abstract class Dispositivo{
    abstract fun activar()

}
class PortalInterdimensional: Dispositivo(){
    override fun activar() {
        println("Abriendo portal interdimensional")
    }
}


class Escudo : Dispositivo(){
    
    override fun activar() {
        println("Activando escudo de proteccion")
    }
}

fun main (){

    val portal = PortalInterdimensional()
    portal.activar()

    val escudo = Escudo()
    escudo.activar()

    //
    //val dispositivo = DIspositivo
}