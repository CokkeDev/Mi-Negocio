package cl.miproyecto.minegocio.data.exportacion

import cl.miproyecto.minegocio.core.utils.formatoFecha
import cl.miproyecto.minegocio.data.local.database.MiNegocioDatabase
import cl.miproyecto.minegocio.domain.model.CategoriaGasto
import cl.miproyecto.minegocio.domain.model.ResumenPeriodo
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Locale

// Lee la base de datos y arma las hojas del reporte (Resumen, Boletas, Detalle, Gastos, Inventario).
class ConstructorReporte(private val database: MiNegocioDatabase) {

    private val hora = SimpleDateFormat("HH:mm", Locale("es", "CL"))

    suspend fun construir(desde: Long, hasta: Long): List<Hoja> {
        val reporteDao = database.reporteDao()
        val lineas = reporteDao.lineasVendidas(desde, hasta)
        val gastos = database.gastoDao().obtenerTodos().first().filter { it.fecha >= desde && it.fecha < hasta }
        val productos = database.productoDao().obtenerConStock().first()
        val totales = reporteDao.totalesVentas(desde, hasta).first()
        val resumen = ResumenPeriodo(
            ventas = totales.ventas,
            boletas = totales.boletas,
            gananciaVentas = reporteDao.gananciaVentas(desde, hasta).first(),
            gastos = reporteDao.totalGastos(desde, hasta).first(),
            merma = reporteDao.costoMerma(desde, hasta).first(),
            compras = reporteDao.totalCompras(desde, hasta).first(),
        )
        fun enc(vararg t: String) = Fila(t.toList(), TipoFila.ENCABEZADO)

        val hojaResumen = Hoja(
            "Resumen", "Resumen del periodo", listOf(34, 16),
            listOf(
                enc("Concepto", "Monto"),
                Fila(listOf("Ventas", Dinero(resumen.ventas))),
                Fila(listOf("Boletas emitidas", resumen.boletas)),
                Fila(listOf("Ganancia de las ventas", Dinero(resumen.gananciaVentas))),
                Fila(listOf("Compras de lotes", Dinero(resumen.compras))),
                Fila(listOf("Gastos", Dinero(resumen.gastos))),
                Fila(listOf("Merma (costo)", Dinero(resumen.merma))),
                Fila(listOf("Ganancia neta (ventas - compras - gastos)", Dinero(resumen.gananciaNeta)), TipoFila.TOTAL),
            ),
        )

        val porBoleta = lineas.groupBy { it.idVenta }
        val hojaBoletas = Hoja(
            "Boletas", "Boletas de ventas", listOf(10, 14, 8, 16),
            listOf(enc("Boleta N°", "Fecha", "Hora", "Total")) +
                porBoleta.map { (id, ls) ->
                    Fila(listOf(id.toInt(), formatoFecha(ls[0].fecha), hora.format(ls[0].fecha), Dinero(ls.sumOf { it.precio * it.cantidad })))
                } +
                Fila(listOf("Total", "", "", Dinero(lineas.sumOf { it.precio * it.cantidad })), TipoFila.TOTAL),
        )

        val hojaDetalle = Hoja(
            "Detalle de ventas", "Detalle de lo vendido en cada boleta", listOf(9, 12, 32, 9, 13, 14),
            listOf(enc("Boleta N°", "Fecha", "Producto", "Cantidad", "Precio unit.", "Subtotal")) +
                lineas.map {
                    Fila(listOf(it.idVenta.toInt(), formatoFecha(it.fecha), it.producto, it.cantidad, Dinero(it.precio), Dinero(it.precio * it.cantidad)))
                } +
                Fila(listOf("Total", "", "", lineas.sumOf { it.cantidad }, "", Dinero(lineas.sumOf { it.precio * it.cantidad })), TipoFila.TOTAL),
        )

        val hojaGastos = Hoja(
            "Gastos", "Gastos del periodo", listOf(14, 34, 18, 14),
            listOf(enc("Fecha", "Descripción", "Categoría", "Monto")) +
                gastos.sortedBy { it.fecha }.map { Fila(listOf(formatoFecha(it.fecha), it.descripcion, CategoriaGasto.desdeNombre(it.categoria).etiqueta, Dinero(it.monto))) } +
                Fila(listOf("Total", "", "", Dinero(gastos.sumOf { it.monto })), TipoFila.TOTAL),
        )

        // El inventario es el estado actual de la tienda, no depende del periodo.
        val hojaInventario = Hoja(
            "Inventario", "Inventario actual (al ${formatoFecha(System.currentTimeMillis())})", listOf(34, 10, 14, 16, 16),
            listOf(enc("Producto", "Stock", "Precio venta", "Valor en stock", "Próx. vencimiento")) +
                productos.map {
                    Fila(listOf(
                        it.producto.nombre, it.stock, Dinero(it.producto.precioVenta), Dinero(it.stock * it.producto.precioVenta),
                        it.proximoVencimiento?.let(::formatoFecha) ?: "-",
                    ))
                } +
                Fila(listOf("Total", productos.sumOf { it.stock }, "", Dinero(productos.sumOf { it.stock * it.producto.precioVenta }), ""), TipoFila.TOTAL),
        )

        return listOf(hojaResumen, hojaBoletas, hojaDetalle, hojaGastos, hojaInventario)
    }
}
