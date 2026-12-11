package cl.miproyecto.minegocio.core.ui

import androidx.compose.ui.geometry.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GuiaTest {

    private val rect = Rect(0f, 0f, 10f, 10f)

    private fun guiaDePrueba() = Guia(
        listOf(
            PasoGuia(null, "Hola", ""),
            PasoGuia(ObjetivoGuia.AGREGAR_PRODUCTO, "Toca", "", Avance.TOCAR),
            PasoGuia(ObjetivoGuia.NOMBRE_PRODUCTO, "Escribe", "", usable = true),
            PasoGuia(ObjetivoGuia.GUARDAR_PRODUCTO, "Guarda", "", Avance.APARECE),
            PasoGuia(ObjetivoGuia.INGRESAR_LOTE, "Lote", "", Avance.TOCAR),
        ),
    )

    @Test
    fun tocarSoloAvanzaConElObjetivoDelPaso() {
        val g = guiaDePrueba()
        g.iniciar()
        g.tocado(ObjetivoGuia.AGREGAR_PRODUCTO) // paso 0 es de botón: tocar no avanza
        assertEquals(0, g.actual)
        g.siguiente()
        g.tocado(ObjetivoGuia.MERMA)
        assertEquals(1, g.actual)
        g.tocado(ObjetivoGuia.AGREGAR_PRODUCTO)
        assertEquals(2, g.actual)
    }

    @Test
    fun apareceAvanzaCuandoSeVeElObjetivoSiguiente() {
        val g = guiaDePrueba()
        g.iniciar()
        repeat(3) { g.siguiente() }
        assertEquals(3, g.actual)
        g.registrar(ObjetivoGuia.GUARDAR_PRODUCTO, rect) // sigue en el formulario: espera
        assertEquals(3, g.actual)
        g.registrar(ObjetivoGuia.INGRESAR_LOTE, rect) // se guardó y abrió el detalle
        assertEquals(4, g.actual)
    }

    @Test
    fun atrasSoloSiElPasoAnteriorSigueEnPantalla() {
        val g = guiaDePrueba()
        g.iniciar()
        repeat(3) { g.siguiente() }
        assertFalse(g.puedeVolver())
        g.registrar(ObjetivoGuia.NOMBRE_PRODUCTO, rect)
        assertTrue(g.puedeVolver())
        g.quitar(ObjetivoGuia.NOMBRE_PRODUCTO)
        assertFalse(g.puedeVolver())
    }

    @Test
    fun terminarOSaltarAvisaYApaga() {
        val g = guiaDePrueba()
        var avisos = 0
        g.alTerminar = { avisos++ }
        g.iniciar()
        g.terminar()
        assertNull(g.actual)
        assertEquals(1, avisos)
        // Pasos del último al final.
        g.iniciar()
        repeat(g.pasos.size) { g.siguiente() }
        assertNull(g.actual)
        assertEquals(2, avisos)
    }
}
