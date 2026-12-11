package cl.miproyecto.minegocio.data.exportacion

// Modelo común de un reporte: una lista de hojas (tablas). El mismo modelo se escribe
// como PDF (una tabla tras otra) o como Excel (una pestaña por hoja).

// Un monto en pesos: se muestra como $1.234 en el PDF y como número con miles en Excel.
data class Dinero(val valor: Int)

enum class TipoFila { ENCABEZADO, NORMAL, TOTAL }

// Cada celda es String, Int (número) o Dinero.
class Fila(val celdas: List<Any>, val tipo: TipoFila = TipoFila.NORMAL)

// "anchos": ancho relativo de cada columna (en caracteres).
class Hoja(val nombre: String, val titulo: String, val anchos: List<Int>, val filas: List<Fila>)
