package cl.miproyecto.minegocio.data.exportacion

import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

// Escribe las hojas como un .xlsx real (zip de XML), sin librerías externas.
// Una pestaña por hoja, encabezado en negrita con color, montos con separador de miles.
object XlsxReporte {

    fun escribir(hojas: List<Hoja>, out: OutputStream) {
        ZipOutputStream(out).use { z ->
            fun archivo(nombre: String, contenido: String) {
                z.putNextEntry(ZipEntry(nombre))
                z.write(contenido.toByteArray(Charsets.UTF_8))
                z.closeEntry()
            }
            val cab = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>"""
            archivo(
                "[Content_Types].xml",
                cab + """<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">""" +
                    """<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>""" +
                    """<Default Extension="xml" ContentType="application/xml"/>""" +
                    """<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>""" +
                    """<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>""" +
                    hojas.indices.joinToString("") {
                        """<Override PartName="/xl/worksheets/sheet${it + 1}.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>"""
                    } + "</Types>",
            )
            archivo(
                "_rels/.rels",
                cab + """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""" +
                    """<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""",
            )
            archivo(
                "xl/workbook.xml",
                cab + """<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><sheets>""" +
                    hojas.mapIndexed { i, h -> """<sheet name="${esc(nombreHoja(h.nombre))}" sheetId="${i + 1}" r:id="rId${i + 1}"/>""" }.joinToString("") +
                    "</sheets></workbook>",
            )
            archivo(
                "xl/_rels/workbook.xml.rels",
                cab + """<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">""" +
                    hojas.indices.joinToString("") {
                        """<Relationship Id="rId${it + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet${it + 1}.xml"/>"""
                    } +
                    """<Relationship Id="rId${hojas.size + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/></Relationships>""",
            )
            archivo("xl/styles.xml", cab + ESTILOS)
            hojas.forEachIndexed { i, h -> archivo("xl/worksheets/sheet${i + 1}.xml", cab + hojaXml(h)) }
        }
    }

    // Estilos (índice de cellXfs): 0 normal, 1 encabezado, 2 dinero, 3 total, 4 total dinero, 5 título.
    private const val ESTILOS =
        """<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""" +
            """<fonts count="3"><font><sz val="11"/><name val="Calibri"/></font>""" +
            """<font><b/><sz val="11"/><name val="Calibri"/></font>""" +
            """<font><b/><sz val="14"/><name val="Calibri"/></font></fonts>""" +
            """<fills count="3"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill>""" +
            """<fill><patternFill patternType="solid"><fgColor rgb="FFD9E2D6"/><bgColor indexed="64"/></patternFill></fill></fills>""" +
            """<borders count="2"><border><left/><right/><top/><bottom/><diagonal/></border>""" +
            """<border><left/><right/><top style="thin"><color auto="1"/></top><bottom/><diagonal/></border></borders>""" +
            """<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>""" +
            """<cellXfs count="6">""" +
            """<xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>""" +
            """<xf numFmtId="0" fontId="1" fillId="2" borderId="0" xfId="0" applyFont="1" applyFill="1"/>""" +
            """<xf numFmtId="3" fontId="0" fillId="0" borderId="0" xfId="0" applyNumberFormat="1"/>""" +
            """<xf numFmtId="0" fontId="1" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1"/>""" +
            """<xf numFmtId="3" fontId="1" fillId="0" borderId="1" xfId="0" applyFont="1" applyBorder="1" applyNumberFormat="1"/>""" +
            """<xf numFmtId="0" fontId="2" fillId="0" borderId="0" xfId="0" applyFont="1"/>""" +
            """</cellXfs></styleSheet>"""

    private fun hojaXml(h: Hoja): String {
        val sb = StringBuilder()
        sb.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><cols>""")
        h.anchos.forEachIndexed { i, a -> sb.append("""<col min="${i + 1}" max="${i + 1}" width="${a + 2}" customWidth="1"/>""") }
        sb.append("</cols><sheetData>")
        // Fila 1: título de la hoja. Fila 2 vacía. Desde la 3: la tabla.
        sb.append("""<row r="1"><c r="A1" s="5" t="inlineStr"><is><t>${esc(h.titulo)}</t></is></c></row>""")
        h.filas.forEachIndexed { i, f ->
            val r = i + 3
            sb.append("""<row r="$r">""")
            f.celdas.forEachIndexed { j, c ->
                val ref = "${columna(j)}$r"
                val dinero = c is Dinero
                val s = when (f.tipo) {
                    TipoFila.ENCABEZADO -> 1
                    TipoFila.NORMAL -> if (dinero) 2 else 0
                    TipoFila.TOTAL -> if (dinero) 4 else 3
                }
                when (c) {
                    is Dinero -> sb.append("""<c r="$ref" s="$s"><v>${c.valor}</v></c>""")
                    is Int -> sb.append("""<c r="$ref" s="$s"><v>$c</v></c>""")
                    else -> sb.append("""<c r="$ref" s="$s" t="inlineStr"><is><t xml:space="preserve">${esc(c.toString())}</t></is></c>""")
                }
            }
            sb.append("</row>")
        }
        sb.append("</sheetData></worksheet>")
        return sb.toString()
    }

    private fun columna(i: Int): String {
        var n = i
        val s = StringBuilder()
        do { s.insert(0, 'A' + n % 26); n = n / 26 - 1 } while (n >= 0)
        return s.toString()
    }

    // Excel no permite estos caracteres en el nombre de una pestaña, ni más de 31.
    private fun nombreHoja(n: String) = n.replace(Regex("[\\\\/?*\\[\\]:]"), " ").take(31)

    // Escapa XML y quita caracteres de control que vuelven inválido el archivo.
    private fun esc(t: String): String = buildString {
        for (ch in t) when {
            ch == '&' -> append("&amp;")
            ch == '<' -> append("&lt;")
            ch == '>' -> append("&gt;")
            ch == '"' -> append("&quot;")
            ch.code < 32 && ch != '\n' && ch != '\t' -> {}
            else -> append(ch)
        }
    }
}
