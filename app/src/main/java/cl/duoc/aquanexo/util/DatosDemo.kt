package cl.duoc.aquanexo.util

import cl.duoc.aquanexo.model.Rol
import cl.duoc.aquanexo.model.Usuario
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class PlantillaItem(val categoria: String, val nombre: String, val critico: Boolean = false, val requiereFoto: Boolean = false)

data class BuzoDemo(
    val nombre: String,
    val edad: Int,
    val testEsfuerzoVigente: Boolean,
    val gradoEscuela: String?,
    val habilitado: Boolean,
    val documentos: List<String>,
    val centrosAsociados: List<String>,
    val ultimaFaena: LocalDateTime? = null
)

object ChecklistBase {
    private const val EQUIPO = "Equipamiento del buzo"
    private const val AIRE = "Compresor y suministro de aire"
    private const val EMERGENCIA = "Emergencia"
    private const val ENTORNO = "Entorno y señalización"

    val items = listOf(
        PlantillaItem(EQUIPO, "Máscara facial con comunicaciones", true),
        PlantillaItem(EQUIPO, "Regulador", true),
        PlantillaItem(EQUIPO, "Botella de emergencia", true),
        PlantillaItem(EQUIPO, "Arnés de escape rápido", true),
        PlantillaItem(EQUIPO, "Cinturón de lastro"),
        PlantillaItem(EQUIPO, "Umbilical", true),
        PlantillaItem(EQUIPO, "Profundímetro y reloj de buceo"),
        PlantillaItem(EQUIPO, "Traje, aletas y cuchillo", requiereFoto = true),
        PlantillaItem(AIRE, "Maleta de aire", true, requiereFoto = true),
        PlantillaItem(AIRE, "Compresor operativo", true),
        PlantillaItem(AIRE, "Filtros en buen estado", true, requiereFoto = true),
        PlantillaItem(AIRE, "Toma de aire del compresor"),
        PlantillaItem(AIRE, "Consola / manifold"),
        PlantillaItem(EMERGENCIA, "Buzo de emergencia disponible", true),
        PlantillaItem(EMERGENCIA, "Equipamiento del buzo de emergencia verificado", true),
        PlantillaItem(EMERGENCIA, "Oxígeno de contingencia disponible", true),
        PlantillaItem(ENTORNO, "Census / registro de faena", requiereFoto = true),
        PlantillaItem(ENTORNO, "Señalización visible", true),
        PlantillaItem(ENTORNO, "Comunicaciones probadas"),
        PlantillaItem(ENTORNO, "Condiciones del mar y clima aptas")
    )
}

object DatosDemo {
    private val formatoFechaHora = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")
    val centros = listOf("Centro Demo Calbuco","Centro Demo Hornopirén","Centro Demo Quellón")
    val profundidades = listOf("1-10 m","11-20 m","21-30 m","31-40 m")
    val estadosPuerto = listOf("ABIERTO · simulación local","CERRADO por mal clima · simulación local")

    val buzosDemo = listOf(
        BuzoDemo("Buzo Demo 01",34,true,"Grado B · Escuela de buceo",true,listOf("Ficha AST simulada","Aptitud médica simulada"),centros),
        BuzoDemo("Buzo Demo 02",41,true,"Grado A · Escuela de buceo",true,listOf("Ficha AST simulada","Aptitud médica simulada"),centros),
        BuzoDemo("Buzo Demo 03",38,true,"Grado B · Escuela de buceo",true,listOf("Ficha AST simulada","Aptitud médica simulada"),centros),
        BuzoDemo("Buzo Demo 04",50,true,"Grado B · Escuela de buceo",true,listOf("Ficha AST simulada","Test de esfuerzo vigente (simulado)"),centros),
        BuzoDemo("Buzo Demo 05",29,true,"Grado C · Escuela de buceo",true,listOf("Ficha AST simulada","Aptitud médica simulada"),centros),
        BuzoDemo("Buzo Demo 06",36,true,"Grado A · Escuela de buceo",true,listOf("Ficha AST simulada","Aptitud médica simulada"),centros)
    )

    val buzos = buzosDemo.map { it.nombre }
    fun buzo(nombre: String): BuzoDemo? = buzosDemo.firstOrNull { it.nombre == nombre }
    fun proximaDisponibilidad(perfil: BuzoDemo?): LocalDateTime? = perfil?.ultimaFaena?.let(Reglas::proximaDisponibilidad)

    fun motivoBloqueoBuzo(perfil: BuzoDemo?): String? {
        perfil ?: return null
        if (perfil.gradoEscuela.isNullOrBlank()) return "Sin puntaje/grado de escuela registrado"
        if (!perfil.habilitado) return "Buzo no habilitado para asignación"
        val proxima = proximaDisponibilidad(perfil)
        if (proxima != null && LocalDateTime.now().isBefore(proxima)) {
            return "Descanso de 24 h activo hasta ${proxima.format(formatoFechaHora)}"
        }
        return null
    }

    val usuarios = listOf(
        Usuario("Supervisor Demo","supervisor","1234",Rol.SUPERVISOR),
        Usuario("Jefe de Centro Demo","admin","1234",Rol.ADMIN)
    )
}
