package cl.miproyecto.minegocio.data.exportacion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream
import javax.xml.parsers.DocumentBuilderFactory

class XlsxReporteTest {

    private fun escribir(vararg hojas: Hoja): Map<String, String> {
        val out = ByteArrayOutputStream()
        XlsxReporte.escribir(hojas.toList(), out)
        val archivos = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(out.toByteArray())).use { z ->
            generateSequence { z.nextEntry }.forEach { archivos[it.name] = z.readBytes().toString(Charsets.UTF_8) }
        }
        return archivos
    }

    @Test
    fun `todos los XML son validos aunque haya caracteres especiales`() {
        val hoja = Hoja(
            "Ventas: [A/B]?", "Título & <prueba>", listOf(10, 10),
            listOf(
                Fila(listOf("Producto", "Monto"), TipoFila.ENCABEZADO),
                Fila(listOf("Leche \"entera\" <1L> & más\u0001", Dinero(1500))),
                Fila(listOf("Total", Dinero(1500)), TipoFila.TOTAL),
            ),
        )
        val archivos = escribir(hoja)
        assertTrue(archivos.keys.containsAll(listOf("[Content_Types].xml", "xl/workbook.xml", "xl/styles.xml", "xl/worksheets/sheet1.xml")))
        val fabrica = DocumentBuilderFactory.newInstance()
        archivos.values.forEach { fabrica.newDocumentBuilder().parse(ByteArrayInputStream(it.toByteArray())) }
        assertTrue(archivos.getValue("xl/worksheets/sheet1.xml").contains("<v>1500</v>"))
        // El nombre de la pestaña no puede llevar : \ / ? * [ ]
        assertTrue(archivos.getValue("xl/workbook.xml").contains("""name="Ventas   A B  """"))
    }

    @Test
    fun `una pestana por hoja`() {
        val h = { n: String -> Hoja(n, n, listOf(5), listOf(Fila(listOf(1)))) }
        val archivos = escribir(h("Uno"), h("Dos"), h("Tres"))
        assertEquals(3, archivos.keys.count { it.startsWith("xl/worksheets/") })
    }
}
