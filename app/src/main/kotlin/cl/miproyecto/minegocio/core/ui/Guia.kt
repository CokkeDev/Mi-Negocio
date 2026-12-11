package cl.miproyecto.minegocio.core.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.layout.layout
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.miproyecto.minegocio.ui.theme.extra
import kotlin.math.roundToInt

// GUÍA INTERACTIVA
// Oscurece toda la pantalla menos el botón o campo que hay que usar, lo marca con un recuadro
// y una flecha, y explica qué hacer en una tarjeta. El usuario usa la app de verdad: al tocar
// lo marcado, la guía avanza sola.

// Las partes de la app que la guía puede marcar. Cada una se marca con Modifier.objetivoGuia(...).
enum class ObjetivoGuia {
    AGREGAR_PRODUCTO, NOMBRE_PRODUCTO, ESCANEAR_PRODUCTO, PRECIO_PRODUCTO, GUARDAR_PRODUCTO,
    INGRESAR_LOTE, COSTO_LOTE, UNIDADES_LOTE, VENCIMIENTO_LOTE, GUARDAR_LOTE, MERMA, VOLVER_DETALLE,
    TAB_INICIO, TAB_VENDER, TAB_REPORTES, TAB_GASTOS,
    SIN_CODIGO, TOTAL_VENTA, CERRAR_VENTA, AGREGAR_GASTO, GANANCIA_REPORTES, MODO, AJUSTES,
}

// Cómo se pasa al paso siguiente.
enum class Avance {
    // Tocando lo marcado (ej: un botón que abre otra pantalla).
    TOCAR,

    // Con el botón "Siguiente" de la tarjeta (pasos que solo explican).
    BOTON,

    // Cuando aparece en pantalla lo marcado del paso siguiente. Para botones de guardar:
    // si el formulario tiene un error, la pantalla no cambia y la guía espera.
    APARECE,
}

data class PasoGuia(
    // null = tarjeta al centro, sin nada marcado (bienvenida y final).
    val objetivo: ObjetivoGuia?,
    val titulo: String,
    val texto: String,
    val avance: Avance = Avance.BOTON,
    // En pasos BOTON: true deja usar lo marcado (escribir en un campo); false solo lo muestra.
    val usable: Boolean = false,
)

class Guia(val pasos: List<PasoGuia>) {
    // Índice del paso que se ve. null = la guía no está activa.
    var actual by mutableStateOf<Int?>(null)
        private set

    // Dónde está en pantalla cada objetivo visible ahora.
    val objetivos = mutableStateMapOf<ObjetivoGuia, Rect>()

    // Se llama al terminar o saltar la guía (para guardarla como vista).
    var alTerminar: () -> Unit = {}

    fun iniciar() {
        actual = 0
    }

    fun siguiente() {
        val p = actual ?: return
        if (p == pasos.lastIndex) terminar() else actual = p + 1
    }

    fun atras() {
        val p = actual ?: return
        if (p > 0) actual = p - 1
    }

    fun terminar() {
        actual = null
        alTerminar()
    }

    // "Atrás" solo tiene sentido si lo marcado del paso anterior sigue en esta pantalla
    // (ej: volver al campo de nombre si al guardar faltaba algo).
    fun puedeVolver(): Boolean {
        val p = actual ?: return false
        val anterior = pasos.getOrNull(p - 1) ?: return false
        return anterior.avance == Avance.BOTON && anterior.objetivo != null && anterior.objetivo in objetivos
    }

    fun registrar(objetivo: ObjetivoGuia, donde: Rect) {
        if (objetivos[objetivo] != donde) objetivos[objetivo] = donde
        val p = actual ?: return
        if (pasos[p].avance == Avance.APARECE && pasos.getOrNull(p + 1)?.objetivo == objetivo) actual = p + 1
    }

    fun quitar(objetivo: ObjetivoGuia) {
        objetivos.remove(objetivo)
    }

    fun tocado(objetivo: ObjetivoGuia) {
        val p = actual ?: return
        if (pasos[p].objetivo == objetivo && pasos[p].avance == Avance.TOCAR) siguiente()
    }
}

// La guía de toda la app (los pasos están en PasosGuia.kt).
val guia = Guia(PASOS_GUIA)

// Marca esta parte de la pantalla para que la guía la pueda señalar.
// Además avisa a la guía cuando se toca, sin quitarle el toque al botón.
fun Modifier.objetivoGuia(objetivo: ObjetivoGuia): Modifier = composed {
    DisposableEffect(objetivo) { onDispose { guia.quitar(objetivo) } }
    // Si este es el objetivo del paso actual, la pantalla se desplaza hasta que se vea entero.
    val pedirVista = remember { BringIntoViewRequester() }
    val esActual = guia.actual?.let { guia.pasos[it].objetivo } == objetivo
    LaunchedEffect(esActual) { if (esActual) pedirVista.bringIntoView() }
    this
        .bringIntoViewRequester(pedirVista)
        .onGloballyPositioned { guia.registrar(objetivo, it.boundsInRoot()) }
        .pointerInput(objetivo) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                if (waitForUpOrCancellation(PointerEventPass.Initial) != null) guia.tocado(objetivo)
            }
        }
}

// Se traga todos los toques: lo de abajo no se puede usar.
private val Bloqueo = Modifier.pointerInput(Unit) {
    awaitPointerEventScope {
        while (true) awaitPointerEvent().changes.forEach { it.consume() }
    }
}

// La capa oscura con el hueco, la flecha y la tarjeta. Va encima de toda la app.
@Composable
fun CapaGuia(g: Guia = guia) {
    val indice = g.actual ?: return
    val paso = g.pasos[indice]
    // Al cambiar de paso se cierra el teclado: si no, tapa lo que hay que marcar.
    val foco = LocalFocusManager.current
    LaunchedEffect(indice) { foco.clearFocus() }

    // Solo se recompone cuando lo marcado aparece o desaparece. Su posición se lee al medir y al
    // dibujar (no aquí): mientras baja el teclado cambia en cada cuadro y recomponer todo era lo
    // que hacía sentir la guía pegada.
    val presente by remember(paso) { derivedStateOf { paso.objetivo == null || paso.objetivo in g.objetivos } }

    // Lo marcado no está en esta pantalla (ej: el usuario se fue a otra): solo la tarjeta abajo,
    // sin oscurecer, para que pueda volver.
    if (!presente) {
        Box(Modifier.fillMaxSize()) {
            Tarjeta(g, indice, paso, Modifier.align(Alignment.BottomCenter).padding(16.dp).padding(bottom = 72.dp))
        }
        return
    }

    val densidad = LocalDensity.current
    val margen = with(densidad) { 8.dp.toPx() }
    val hayObjetivo = paso.objetivo != null
    val hueco: () -> Rect? = { paso.objetivo?.let { g.objetivos[it] }?.inflate(margen) }
    val colorMarco = MaterialTheme.extra.cifraFranja
    val pulso by rememberInfiniteTransition(label = "pulso").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "pulso",
    )

    Box(Modifier.fillMaxSize()) {
        // Fondo oscuro con el hueco (EvenOdd: el rectángulo interior queda sin pintar) y el marco.
        Canvas(Modifier.fillMaxSize()) {
            // Si lo marcado toca el borde de la pantalla, el marco se mete un poco para que se vea entero.
            val b = 3.dp.toPx()
            val hueco = hueco()?.let { Rect(maxOf(it.left, b), maxOf(it.top, b), minOf(it.right, size.width - b), minOf(it.bottom, size.height - b)) }
            val path = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, size))
                hueco?.let { addRoundRect(RoundRect(it, CornerRadius(margen))) }
            }
            drawPath(path, Color.Black.copy(alpha = 0.75f))
            hueco?.let {
                drawRoundRect(
                    color = colorMarco,
                    topLeft = it.topLeft,
                    size = it.size,
                    cornerRadius = CornerRadius(margen),
                    style = Stroke(width = (3 + 2 * pulso).dp.toPx()),
                )
            }
        }

        // Bloqueos: toda la pantalla, o todo menos el hueco si hay que usar lo marcado.
        val usable = hayObjetivo && (paso.avance != Avance.BOTON || paso.usable)
        if (!usable) {
            Box(Modifier.fillMaxSize().then(Bloqueo))
            // Paso que solo muestra algo: tocar lo marcado avanza (si no, parece que no responde).
            if (hayObjetivo && paso.avance == Avance.BOTON) {
                Box(
                    Modifier
                        .offset { hueco()?.let { IntOffset(it.left.roundToInt(), it.top.roundToInt()) } ?: IntOffset.Zero }
                        .layout { m, c ->
                            val h = hueco()
                            val p = m.measure(Constraints.fixed((h?.width ?: 0f).roundToInt().coerceAtLeast(0), (h?.height ?: 0f).roundToInt().coerceAtLeast(0)))
                            layout(p.width, p.height) { p.place(0, 0) }
                        }
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = g::siguiente),
                )
            }
        } else {
            // Arriba, abajo, izquierda y derecha del hueco; se miden con la posición actual.
            Layout(
                content = { repeat(4) { Box(Modifier.then(Bloqueo)) } },
                modifier = Modifier.fillMaxSize(),
            ) { medibles, c ->
                val w = c.maxWidth
                val alto = c.maxHeight
                val h = hueco()
                val top = (h?.top ?: 0f).roundToInt().coerceIn(0, alto)
                val bottom = (h?.bottom ?: 0f).roundToInt().coerceIn(top, alto)
                val left = (h?.left ?: 0f).roundToInt().coerceIn(0, w)
                val right = (h?.right ?: 0f).roundToInt().coerceIn(left, w)
                val zonas = listOf(
                    intArrayOf(0, 0, w, top),
                    intArrayOf(0, bottom, w, alto),
                    intArrayOf(0, top, left, bottom),
                    intArrayOf(right, top, w, bottom),
                )
                layout(w, alto) {
                    zonas.forEachIndexed { i, z ->
                        medibles[i].measure(Constraints.fixed(z[2] - z[0], z[3] - z[1])).place(z[0], z[1])
                    }
                }
            }
        }

        // La tarjeta va abajo o arriba de lo marcado (donde quepa) y la flecha entre ambos.
        val ime = WindowInsets.ime
        val barraNav = WindowInsets.navigationBars
        val barraEstado = WindowInsets.statusBars
        Layout(
            content = {
                Tarjeta(g, indice, paso, Modifier.fillMaxWidth().then(Bloqueo))
                Flecha(colorMarco)
            },
            modifier = Modifier.fillMaxSize(),
        ) { medibles, restricciones ->
            val ancho = restricciones.maxWidth
            val altoTotal = restricciones.maxHeight
            val borde = 16.dp.roundToPx()
            val tarjeta = medibles[0].measure(Constraints(maxWidth = ancho - 2 * borde, maxHeight = altoTotal))
            val flecha = medibles[1].measure(Constraints())
            val hueco = hueco()
            val estado = barraEstado.getTop(this)
            layout(ancho, altoTotal) {
                if (hueco == null) {
                    tarjeta.place(borde, (altoTotal - tarjeta.height) / 2)
                    return@layout
                }
                val limiteAbajo = altoTotal - maxOf(ime.getBottom(this@Layout), barraNav.getBottom(this@Layout))
                val separacion = flecha.height + 12.dp.roundToPx()
                val cabeAbajo = hueco.bottom + separacion + tarjeta.height <= limiteAbajo
                val cabeArriba = hueco.top - separacion - tarjeta.height >= estado
                val abajo = cabeAbajo || (!cabeArriba && limiteAbajo - hueco.bottom > hueco.top)
                val yTarjeta = if (abajo) hueco.bottom + separacion else hueco.top - separacion - tarjeta.height
                tarjeta.place(borde, yTarjeta.roundToInt().coerceIn(estado, (altoTotal - tarjeta.height).coerceAtLeast(estado)))
                val xFlecha = (hueco.center.x - flecha.width / 2f).roundToInt().coerceIn(0, ancho - flecha.width)
                val yFlecha = if (abajo) hueco.bottom + 4.dp.toPx() else hueco.top - 4.dp.toPx() - flecha.height
                // La flecha se dibuja apuntando hacia arriba; si la tarjeta va arriba, se da vuelta.
                flecha.placeWithLayer(xFlecha, yFlecha.roundToInt()) {
                    rotationZ = if (abajo) 0f else 180f
                    translationY = (if (abajo) 1 else -1) * pulso * 6.dp.toPx()
                }
            }
        }
    }
}

// Flecha gruesa que apunta hacia arriba.
@Composable
private fun Flecha(color: Color) {
    Canvas(Modifier.size(width = 28.dp, height = 40.dp)) {
        val ancho = size.width
        val grosor = 6.dp.toPx()
        drawLine(color, Offset(ancho / 2, size.height), Offset(ancho / 2, ancho * 0.6f), strokeWidth = grosor)
        val punta = Path().apply {
            moveTo(ancho / 2, 0f)
            lineTo(ancho, ancho * 0.75f)
            lineTo(0f, ancho * 0.75f)
            close()
        }
        drawPath(punta, color)
    }
}

@Composable
private fun Tarjeta(g: Guia, indice: Int, paso: PasoGuia, modifier: Modifier) {
    val colores = MaterialTheme.colorScheme
    val ultimo = indice == g.pasos.lastIndex
    // Cierra el teclado en el mismo toque: si no, la pantalla espera a que termine de bajar
    // antes de mostrar el paso siguiente y la guía se siente lenta.
    val foco = LocalFocusManager.current
    val teclado = LocalSoftwareKeyboardController.current
    val puedeVolver by remember(indice) { derivedStateOf { g.puedeVolver() } }
    val cerrarTeclado = { teclado?.hide(); foco.clearFocus() }
    Column(
        modifier
            .background(MaterialTheme.extra.boleta, MaterialTheme.shapes.small)
            .border(1.5.dp, MaterialTheme.extra.bordeTinta, MaterialTheme.shapes.small)
            .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            "GUÍA · PASO ${indice + 1} DE ${g.pasos.size}",
            style = MaterialTheme.typography.labelMedium,
            color = colores.primary,
        )
        Text(paso.titulo, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(end = 8.dp))
        Text(paso.texto, fontSize = 15.sp, lineHeight = 21.sp, modifier = Modifier.padding(end = 8.dp))
        if (paso.avance != Avance.BOTON) {
            Text("Toca lo marcado para seguir.", fontSize = 13.sp, color = colores.onSurfaceVariant)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!ultimo) {
                TextButton(onClick = { cerrarTeclado(); g.terminar() }) { Text("Saltar guía", color = colores.onSurfaceVariant) }
            }
            Spacer(Modifier.weight(1f))
            if (puedeVolver) TextButton(onClick = { cerrarTeclado(); g.atras() }) { Text("Atrás", color = colores.onSurface) }
            if (paso.avance == Avance.BOTON) {
                Button(
                    onClick = { cerrarTeclado(); g.siguiente() },
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(containerColor = colores.primary),
                ) {
                    Text(
                        when {
                            indice == 0 -> "Empezar"
                            ultimo -> "Terminar"
                            else -> "Siguiente"
                        },
                    )
                }
            }
        }
    }
}
