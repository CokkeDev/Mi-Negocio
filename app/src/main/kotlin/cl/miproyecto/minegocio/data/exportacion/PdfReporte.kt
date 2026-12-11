package cl.miproyecto.minegocio.data.exportacion

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import cl.miproyecto.minegocio.core.utils.formatoPesos
import java.io.OutputStream

// Escribe las hojas como un PDF A4: título, y cada hoja como tabla con encabezado repetido
// en cada página, filas alternadas y número de página.
object PdfReporte {
    private const val ANCHO = 595
    private const val ALTO = 842
    private const val MARGEN = 36f
    private const val ALTO_FILA = 17f

    private fun pincel(tam: Float, negrita: Boolean = false, color: Int = Color.BLACK) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = tam
        this.color = color
        typeface = if (negrita) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }

    private val normal = pincel(9f)
    private val negrita = pincel(9f, true)
    private val gris = pincel(8f, color = Color.DKGRAY)
    private val relleno = Paint().apply { color = Color.rgb(217, 226, 214) }
    private val cebra = Paint().apply { color = Color.rgb(246, 246, 242) }
    private val linea = Paint().apply { color = Color.DKGRAY; strokeWidth = 0.8f }

    fun escribir(negocio: String, subtitulo: String, hojas: List<Hoja>, out: OutputStream) {
        val doc = PdfDocument()
        var numero = 0
        lateinit var pagina: PdfDocument.Page
        var y = 0f
        var numerica = BooleanArray(0)

        fun abrir() {
            numero++
            pagina = doc.startPage(PdfDocument.PageInfo.Builder(ANCHO, ALTO, numero).create())
            y = MARGEN
        }
        fun cerrar() {
            pagina.canvas.drawText("Página $numero", ANCHO - MARGEN - gris.measureText("Página $numero"), ALTO - 20f, gris)
            doc.finishPage(pagina)
        }
        fun asegurar(alto: Float): Boolean {
            if (y + alto <= ALTO - 40f) return false
            cerrar(); abrir(); return true
        }

        abrir()
        pagina.canvas.drawText(negocio, MARGEN, y + 16f, pincel(18f, true))
        y += 34f
        pagina.canvas.drawText(subtitulo, MARGEN, y, pincel(10f, color = Color.DKGRAY))
        y += 24f

        val util = ANCHO - 2 * MARGEN
        for (hoja in hojas) {
            val total = hoja.anchos.sum().toFloat()
            val x = FloatArray(hoja.anchos.size + 1)
            for (i in hoja.anchos.indices) x[i + 1] = x[i] + util * hoja.anchos[i] / total

            fun titulo(continuacion: Boolean) {
                pagina.canvas.drawText(hoja.titulo + if (continuacion) " (continuación)" else "", MARGEN, y + 12f, pincel(12f, true))
                y += 22f
            }
            fun fila(f: Fila, par: Boolean) {
                val c = pagina.canvas
                val tope = y + ALTO_FILA
                when {
                    f.tipo == TipoFila.ENCABEZADO -> c.drawRect(MARGEN, y, MARGEN + util, tope, relleno)
                    par -> c.drawRect(MARGEN, y, MARGEN + util, tope, cebra)
                }
                if (f.tipo == TipoFila.TOTAL) c.drawLine(MARGEN, y, MARGEN + util, y, linea)
                val p = if (f.tipo == TipoFila.NORMAL) normal else negrita
                f.celdas.forEachIndexed { i, celda ->
                    // El encabezado se alinea igual que los valores de su columna.
                    val derecha = celda !is String || (f.tipo == TipoFila.ENCABEZADO && numerica[i])
                    val texto = ajustar(textoDe(celda), p, x[i + 1] - x[i] - 8f)
                    val px = if (derecha) MARGEN + x[i + 1] - 4f - p.measureText(texto) else MARGEN + x[i] + 4f
                    c.drawText(texto, px, y + 12f, p)
                }
                y = tope
            }

            val encabezado = hoja.filas.firstOrNull { it.tipo == TipoFila.ENCABEZADO }
            val ejemplo = hoja.filas.firstOrNull { it.tipo == TipoFila.NORMAL }
            numerica = BooleanArray(hoja.anchos.size) { i -> ejemplo?.celdas?.getOrNull(i).let { it != null && it !is String } }
            asegurar(22f + 2 * ALTO_FILA)
            titulo(false)
            var n = 0
            for (f in hoja.filas) {
                if (asegurar(ALTO_FILA)) {
                    titulo(true)
                    if (encabezado != null && f !== encabezado) fila(encabezado, false)
                }
                fila(f, f.tipo == TipoFila.NORMAL && n++ % 2 == 1)
            }
            y += 14f
        }
        cerrar()
        doc.writeTo(out)
        doc.close()
    }

    internal fun textoDe(c: Any): String = when (c) {
        is Dinero -> formatoPesos(c.valor)
        else -> c.toString()
    }

    // Recorta con "…" si el texto no cabe en la columna.
    private fun ajustar(t: String, p: Paint, ancho: Float): String {
        if (p.measureText(t) <= ancho) return t
        val n = p.breakText(t, true, ancho - p.measureText("…"), null)
        return t.take(n) + "…"
    }
}
