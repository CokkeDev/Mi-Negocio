package cl.miproyecto.minegocio.domain.model

// Una línea de una boleta ya guardada: qué se vendió, cuánto y a qué precio.
// Room la llena directo desde la consulta (los nombres coinciden con las columnas).
data class LineaBoleta(
    val nombre: String,
    val cantidad: Int,
    val precioUnitario: Int,
) {
    val subtotal: Int get() = precioUnitario * cantidad
}

// Una boleta guardada (cabecera).
data class BoletaVenta(
    val idVenta: Long,
    val fecha: Long,
    val total: Int,
)
