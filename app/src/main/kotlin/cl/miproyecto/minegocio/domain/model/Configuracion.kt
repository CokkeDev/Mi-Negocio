package cl.miproyecto.minegocio.domain.model

// Las preferencias del usuario (pantalla Configuración).
data class Configuracion(
    val nombreNegocio: String = "Mi Negocio",
    // Cuántos días antes de vencer se marca un lote como "por vencer".
    val diasAvisoVencimiento: Int = 3,
    // Bajo cuántas unidades se marca un producto con "stock bajo".
    val stockBajo: Int = 5,
    val sonidoAlEscanear: Boolean = true,
    val vibrarAlAgregar: Boolean = true,
    val tema: Tema = Tema.SISTEMA,
    // Cuándo se hizo el último respaldo (null = nunca).
    val ultimoRespaldo: Long? = null,
    // false = la próxima vez que se abra la app se muestra el tutorial.
    val tutorialVisto: Boolean = false,
    // Id del último producto que existía al empezar la guía; lo creado después es de práctica
    // y se borra al terminarla. -1 = no hay guía en curso.
    val inicioGuia: Long = -1,
)

enum class Tema { SISTEMA, CLARO, OSCURO }
