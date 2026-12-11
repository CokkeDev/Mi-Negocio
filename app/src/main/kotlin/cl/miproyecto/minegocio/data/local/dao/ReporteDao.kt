package cl.miproyecto.minegocio.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import cl.miproyecto.minegocio.data.local.relacion.FilaMasVendido
import cl.miproyecto.minegocio.data.local.relacion.FilaVentaExport
import cl.miproyecto.minegocio.data.local.relacion.MontoPorCategoria
import cl.miproyecto.minegocio.data.local.relacion.MontoPorMes
import cl.miproyecto.minegocio.data.local.relacion.TotalesVentas
import kotlinx.coroutines.flow.Flow

// Consultas que SUMAN datos para los reportes.
// Reciben un rango de fechas: desde (incluido) y hasta (no incluido), en milisegundos.
// Todas son Flow: si se registra una venta, los reportes se actualizan solos.
// Costo de UNA unidad del lote, con decimales. precio_compra está redondeado al peso
// (ej: $0,10 queda en $0), y eso inflaba la ganancia en lotes de unidades muy baratas.
// costo_total / unidades_iniciales es exacto; en lotes antiguos (-1) se usa precio_compra.
private const val COSTO_UNIDAD =
    "(CASE WHEN l.costo_total >= 0 THEN l.costo_total * 1.0 / l.unidades_iniciales ELSE l.precio_compra END)"

@Dao
interface ReporteDao {

    // Todo lo vendido en el rango, línea por línea (un producto de 2 lotes se junta en una línea).
    @Query(
        """
        SELECT v.id_venta AS idVenta, v.fecha AS fecha, p.nombre AS producto,
               SUM(d.cantidad) AS cantidad, d.precio_unitario AS precio
        FROM detalle_venta d
        JOIN venta v ON v.id_venta = d.id_venta
        JOIN lote l ON l.id_lote = d.id_lote
        JOIN producto p ON p.id_producto = l.id_producto
        WHERE v.fecha >= :desde AND v.fecha < :hasta
        GROUP BY v.id_venta, p.id_producto, d.precio_unitario
        ORDER BY v.fecha, v.id_venta, p.nombre
        """
    )
    suspend fun lineasVendidas(desde: Long, hasta: Long): List<FilaVentaExport>

    // Total vendido y número de boletas.
    @Query(
        """
        SELECT COALESCE(SUM(total), 0) AS ventas, COUNT(*) AS boletas
        FROM venta WHERE fecha >= :desde AND fecha < :hasta
        """
    )
    fun totalesVentas(desde: Long, hasta: Long): Flow<TotalesVentas>

    // Ganancia: por cada detalle, (precio de venta - costo de una unidad del lote) x cantidad.
    // JOIN une tablas: el detalle con su venta (para la fecha) y con su lote (para el costo).
    @Query(
        """
        SELECT CAST(ROUND(COALESCE(SUM(d.cantidad * (d.precio_unitario - $COSTO_UNIDAD)), 0)) AS INTEGER)
        FROM detalle_venta d
        JOIN venta v ON v.id_venta = d.id_venta
        JOIN lote l ON l.id_lote = d.id_lote
        WHERE v.fecha >= :desde AND v.fecha < :hasta
        """
    )
    fun gananciaVentas(desde: Long, hasta: Long): Flow<Int>

    // Cuánto costó la merma: unidades perdidas x precio de compra del lote.
    @Query(
        """
        SELECT CAST(ROUND(COALESCE(SUM(p.cantidad * $COSTO_UNIDAD), 0)) AS INTEGER)
        FROM perdida p JOIN lote l ON l.id_lote = p.id_lote
        WHERE p.fecha >= :desde AND p.fecha < :hasta
        """
    )
    fun costoMerma(desde: Long, hasta: Long): Flow<Int>

    // Lo invertido en compras: costo de todos los lotes INGRESADOS en el rango.
    // Se usa costo_total (lo realmente pagado); en lotes antiguos (-1) precio_compra x unidades.
    // Si el producto fue eliminado (agregado por error) y el lote nunca se vendió, no cuenta.
    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN l.costo_total >= 0 THEN l.costo_total ELSE l.precio_compra * l.unidades_iniciales END), 0)
        FROM lote l JOIN producto p ON p.id_producto = l.id_producto
        WHERE l.fecha_ingreso >= :desde AND l.fecha_ingreso < :hasta
          AND (p.activo = 1
               OR EXISTS (SELECT 1 FROM detalle_venta d WHERE d.id_lote = l.id_lote))
        """
    )
    fun totalCompras(desde: Long, hasta: Long): Flow<Int>

    @Query("SELECT MIN(COALESCE(SUM(monto), 0), 2147483647) FROM gasto WHERE fecha >= :desde AND fecha < :hasta")
    fun totalGastos(desde: Long, hasta: Long): Flow<Int>

    // Gastos sumados por categoría (para la barra de colores de la pantalla Gastos).
    @Query(
        """
        SELECT categoria, MIN(SUM(monto), 2147483647) AS monto FROM gasto
        WHERE fecha >= :desde AND fecha < :hasta
        GROUP BY categoria ORDER BY monto DESC
        """
    )
    fun gastosPorCategoria(desde: Long, hasta: Long): Flow<List<MontoPorCategoria>>

    // Ranking de productos por unidades vendidas.
    // GROUP BY junta todas las filas del mismo producto en una sola.
    @Query(
        """
        SELECT pr.nombre AS nombre,
               SUM(d.cantidad) AS unidades,
               CAST(ROUND(SUM(d.cantidad * (d.precio_unitario - $COSTO_UNIDAD))) AS INTEGER) AS ganancia
        FROM detalle_venta d
        JOIN venta v ON v.id_venta = d.id_venta
        JOIN lote l ON l.id_lote = d.id_lote
        JOIN producto pr ON pr.id_producto = l.id_producto
        WHERE v.fecha >= :desde AND v.fecha < :hasta
        GROUP BY pr.id_producto
        ORDER BY unidades DESC
        LIMIT :limite
        """
    )
    fun masVendidos(desde: Long, hasta: Long, limite: Int): Flow<List<FilaMasVendido>>

    // Unidades vendidas de un producto desde una fecha.
    @Query(
        """
        SELECT COALESCE(SUM(d.cantidad), 0)
        FROM detalle_venta d
        JOIN venta v ON v.id_venta = d.id_venta
        JOIN lote l ON l.id_lote = d.id_lote
        WHERE l.id_producto = :idProducto AND v.fecha >= :desde
        """
    )
    fun unidadesVendidas(idProducto: Long, desde: Long): Flow<Int>

    // --- Por mes, para el gráfico ---
    // strftime('%Y-%m', ...) convierte la fecha a texto "2026-11".
    // fecha / 1000 porque SQLite usa segundos y nosotros guardamos milisegundos.
    // 'localtime' para usar la hora del teléfono y no la de Londres (UTC).

    @Query(
        """
        SELECT strftime('%Y-%m', fecha / 1000, 'unixepoch', 'localtime') AS mes,
               SUM(total) AS monto
        FROM venta WHERE fecha >= :desde GROUP BY mes
        """
    )
    fun ventasPorMes(desde: Long): Flow<List<MontoPorMes>>

    @Query(
        """
        SELECT strftime('%Y-%m', fecha / 1000, 'unixepoch', 'localtime') AS mes,
               MIN(SUM(monto), 2147483647) AS monto
        FROM gasto WHERE fecha >= :desde GROUP BY mes
        """
    )
    fun gastosPorMes(desde: Long): Flow<List<MontoPorMes>>

    @Query(
        """
        SELECT strftime('%Y-%m', l.fecha_ingreso / 1000, 'unixepoch', 'localtime') AS mes,
               SUM(CASE WHEN l.costo_total >= 0 THEN l.costo_total ELSE l.precio_compra * l.unidades_iniciales END) AS monto
        FROM lote l JOIN producto p ON p.id_producto = l.id_producto
        WHERE l.fecha_ingreso >= :desde
          AND (p.activo = 1
               OR EXISTS (SELECT 1 FROM detalle_venta d WHERE d.id_lote = l.id_lote))
        GROUP BY mes
        """
    )
    fun comprasPorMes(desde: Long): Flow<List<MontoPorMes>>
}
