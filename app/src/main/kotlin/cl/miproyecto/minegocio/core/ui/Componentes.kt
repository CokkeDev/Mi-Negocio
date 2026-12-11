package cl.miproyecto.minegocio.core.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import cl.miproyecto.minegocio.ui.theme.extra
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.miproyecto.minegocio.core.utils.iniciales
import cl.miproyecto.minegocio.core.utils.separarMiles
import cl.miproyecto.minegocio.ui.theme.EstiloCifras
import cl.miproyecto.minegocio.ui.theme.FuenteCifras
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// COMPONENTES REUTILIZABLES
// Piezas de pantalla que se repiten en varias partes de la app.
// Así cada pantalla queda más corta y todas se ven iguales (como en el diseño).

// ── Barra de arriba con flecha para volver ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    titulo: String,
    onVolver: (() -> Unit)?,
    subtitulo: String? = null,
    iconoVolver: ImageVector = Iconos.Volver,
    // Para que la guía pueda señalar la flecha de volver.
    objetivoVolver: ObjetivoGuia? = null,
    acciones: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = {
            Column {
                Text(titulo, style = MaterialTheme.typography.titleLarge)
                if (subtitulo != null) {
                    Text(
                        subtitulo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        navigationIcon = {
            if (onVolver != null) {
                IconButton(onClick = onVolver, modifier = if (objetivoVolver != null) Modifier.objetivoGuia(objetivoVolver) else Modifier) { Icon(iconoVolver, contentDescription = "Volver") }
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
    )
}

// TAMAÑO DE LETRA CON TOPE
// Cuando el usuario agranda el texto del teléfono (accesibilidad), las letras crecen en todas
// partes. En lugares de ancho fijo (barra inferior, botones, filtros) eso las rompía:
// "Reporte/s", "Recha", "Sin stock" en vertical. Esta función deja que la letra crezca,
// pero solo hasta "tope" veces el tamaño normal (1,3 = 30 % más grande).
@Composable
fun spConTope(base: Float, tope: Float = 1.3f): TextUnit {
    val escala = LocalDensity.current.fontScale
    return (base * minOf(escala, tope) / escala).sp
}

// ── Las 4 pestañas de abajo: Inicio, Vender, Reportes, Gastos ──
enum class Pestana(val etiqueta: String, val icono: ImageVector, val objetivo: ObjetivoGuia) {
    INICIO("Inicio", Iconos.Inicio, ObjetivoGuia.TAB_INICIO),
    VENDER("Vender", Iconos.Vender, ObjetivoGuia.TAB_VENDER),
    REPORTES("Reportes", Iconos.Reportes, ObjetivoGuia.TAB_REPORTES),
    GASTOS("Gastos", Iconos.Gastos, ObjetivoGuia.TAB_GASTOS),
}

// Sin la "píldora" de Material: una raya de tinta arriba separa la barra,
// y la pestaña activa se marca con un bloque mostaza casi cuadrado y letra gruesa.
@Composable
fun BarraInferior(seleccionada: Pestana, onSeleccionar: (Pestana) -> Unit) {
    val colores = MaterialTheme.colorScheme
    val extra = MaterialTheme.extra
    Column {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(extra.bordeTinta),
        )
        NavigationBar(containerColor = extra.boleta, tonalElevation = 0.dp) {
            Pestana.entries.forEach { pestana ->
                val activa = pestana == seleccionada
                NavigationBarItem(
                    selected = activa,
                    onClick = { if (!activa) onSeleccionar(pestana) },
                    modifier = Modifier.objetivoGuia(pestana.objetivo),
                    icon = {
                        Box(
                            Modifier
                                .background(
                                    if (activa) colores.secondaryContainer else Color.Transparent,
                                    MaterialTheme.shapes.extraSmall,
                                )
                                .padding(horizontal = 12.dp, vertical = 2.dp),
                        ) { Icon(pestana.icono, contentDescription = null) }
                    },
                    label = {
                        Text(
                            pestana.etiqueta,
                            fontSize = spConTope(12f),
                            fontWeight = if (activa) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent,
                        selectedIconColor = colores.onSecondaryContainer,
                        selectedTextColor = colores.onSurface,
                        unselectedIconColor = colores.outline,
                        unselectedTextColor = colores.outline,
                    ),
                )
            }
        }
    }
}

// ── Botones rectangulares de esquinas casi rectas (52 dp de alto) ──
// Antes eran "píldoras" (26 dp de radio), la forma que traen casi todas las apps.
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    icono: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier.height(52.dp),
        shape = MaterialTheme.shapes.medium,
        // Borde de tinta: el botón tomate se ve como un letrero recortado.
        border = if (habilitado) BorderStroke(1.5.dp, MaterialTheme.extra.bordeTinta) else null,
        // Menos margen interno (antes 24 dp) para que "Rechazar" quepa con texto grande.
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(20.dp))
            Box(Modifier.width(8.dp))
        }
        Text(
            texto,
            fontSize = spConTope(15f),
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // Tinta (no tomate): el color fuerte queda solo para la acción principal.
    color: Color = MaterialTheme.colorScheme.onSurface,
    icono: ImageVector? = null,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.5.dp, color),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = color),
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(20.dp))
            Box(Modifier.width(8.dp))
        }
        Text(
            texto,
            fontSize = spConTope(15f),
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ── La franja de abajo que tienen los formularios (Cancelar / Guardar) ──
// Sube junto con el teclado (ime) y no queda debajo de la barra de gestos del sistema.
@Composable
fun FranjaAcciones(contenido: @Composable RowScope.() -> Unit) {
    Column(
        Modifier
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            content = contenido,
        )
    }
}

// ── Foto del producto, o sus iniciales si no tiene foto ──
@Composable
fun AvatarProducto(
    nombre: String,
    urlImagen: String?,
    modifier: Modifier = Modifier,
    tamano: Dp = 52.dp,
    apagado: Boolean = false,
) {
    val forma = RoundedCornerShape(tamano * 0.1f)
    val imagen = imagenLocal(urlImagen)
    Box(
        modifier = modifier
            .size(tamano)
            .clip(forma)
            .background(
                if (apagado) MaterialTheme.colorScheme.surfaceContainerHighest
                else colorDeProducto(nombre),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (imagen != null) {
            Image(
                bitmap = imagen,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(tamano),
                alpha = if (apagado) 0.5f else 1f,
            )
        } else {
            Text(
                iniciales(nombre),
                fontWeight = FontWeight.Bold,
                fontSize = (tamano.value * 0.3f).sp,
                color = if (apagado) MaterialTheme.colorScheme.outline else MaterialTheme.extra.onAvatar,
            )
        }
    }
}

// Color del cuadro de un producto. Sale del nombre: el mismo producto tiene siempre el mismo
// color, sin guardar nada en la base de datos. (No hay categorías de productos.)
@Composable
fun colorDeProducto(nombre: String): Color {
    val colores = MaterialTheme.extra.avatares
    return colores[Math.floorMod(nombre.trim().lowercase().hashCode(), colores.size)]
}

// ── Boleta: hoja clara con borde de tinta y el borde de abajo cortado en zigzag ──
// Se usa para el resumen del día (Inicio) y el desglose de la ganancia (Reportes).
@Composable
fun Boleta(modifier: Modifier = Modifier, contenido: @Composable ColumnScope.() -> Unit) {
    val forma = FormaBoleta
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.extra.boleta, forma)
            .border(1.5.dp, MaterialTheme.extra.bordeTinta, forma)
            // Abajo más margen: ahí van los dientes del zigzag.
            .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        content = contenido,
    )
}

// Rectángulo con el borde de abajo en zigzag (dientes de 8 dp de alto), como papel cortado.
val FormaBoleta: Shape = object : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val alto = with(density) { 8.dp.toPx() }
        val dientes = (size.width / (alto * 1.25f)).toInt().coerceAtLeast(1)
        val paso = size.width / dientes
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height - alto)
            for (i in dientes - 1 downTo 0) {
                lineTo(i * paso + paso / 2, size.height)
                lineTo(i * paso, size.height - alto)
            }
            close()
        }
        return Outline.Generic(path)
    }
}

// ── Línea punteada, como la que separa el total en una boleta ──
@Composable
fun LineaPunteada(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.outline) {
    Canvas(
        modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .height(1.dp),
    ) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
        )
    }
}

// Lee una imagen guardada en el teléfono SIN congelar la pantalla (produceState + IO).
// Se lee en tamaño reducido (inSampleSize) para no gastar memoria.
@Composable
fun imagenLocal(ruta: String?): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, ruta) {
        value = if (ruta == null) null else withContext(Dispatchers.IO) {
            runCatching {
                val archivo = File(ruta)
                if (!archivo.exists()) return@runCatching null
                val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(ruta, opciones)
                var escala = 1
                while (opciones.outWidth / (escala * 2) >= 300) escala *= 2
                BitmapFactory.decodeFile(ruta, BitmapFactory.Options().apply { inSampleSize = escala })
                    ?.let { b: Bitmap -> b.asImageBitmap() }
            }.getOrNull()
        }
    }
    return bitmap
}

// ── Etiqueta pequeña de color ("Vence 01/12", "Próximo en venderse") ──
@Composable
fun Etiqueta(texto: String, fondo: Color, color: Color, modifier: Modifier = Modifier) {
    Text(
        texto,
        modifier = modifier
            .clip(RoundedCornerShape(2.dp))
            .background(fondo)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
    )
}

// ── Campo de texto con la etiqueta ARRIBA, como en el diseño ──
@Composable
fun Campo(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    ayuda: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    prefijo: String? = null,
    transformacion: VisualTransformation = VisualTransformation.None,
    unaLinea: Boolean = true,
    final: (@Composable () -> Unit)? = null,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            etiqueta,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            modifier = Modifier.fillMaxWidth(),
            placeholder = placeholder?.let { { Text(it) } },
            prefix = prefijo?.let { { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) } },
            isError = error != null,
            singleLine = unaLinea,
            minLines = if (unaLinea) 1 else 2,
            keyboardOptions = KeyboardOptions(keyboardType = teclado),
            visualTransformation = transformacion,
            trailingIcon = final,
            shape = MaterialTheme.shapes.small,
        )
        val textoAbajo = error ?: ayuda
        if (textoAbajo != null) {
            Text(
                textoAbajo,
                fontSize = 12.sp,
                color = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// Deja solo los números (máximo 9 cifras) de lo que escribe el usuario.
fun soloDigitos(texto: String, maximo: Int = 9): String = texto.filter { it.isDigit() }.take(maximo)

// Muestra "1190" como "1.190" mientras se escribe, sin cambiar el valor guardado.
// OffsetMapping le dice al cursor dónde quedar cuando aparecen los puntos.
object MilesTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        if (original.isEmpty() || original.any { !it.isDigit() } || original.length > 9) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val n = original.length
        val formateado = separarMiles(original.toInt())
        // Ajuste para ceros a la izquierda ("007"): si no calza, no se transforma.
        if (formateado.count { it.isDigit() } != n) return TransformedText(text, OffsetMapping.Identity)
        val mapeo = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                offset + (1..minOf(offset, n - 1)).count { (n - it) % 3 == 0 }

            override fun transformedToOriginal(offset: Int): Int =
                (0..n).last { originalToTransformed(it) <= offset }
        }
        return TransformedText(AnnotatedString(formateado), mapeo)
    }
}

// ── Contador con botones − y + (unidades, cantidad perdida) ──
// El número del centro también se puede escribir con el teclado.
@Composable
fun Contador(
    valor: Int,
    onCambio: (Int) -> Unit,
    modifier: Modifier = Modifier,
    minimo: Int = 1,
    maximo: Int = 99_999,
    etiquetaMenos: String = "Restar una unidad",
    etiquetaMas: String = "Sumar una unidad",
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest, MaterialTheme.shapes.medium)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledIconButton(
            onClick = { onCambio((valor - 1).coerceAtLeast(minimo)) },
            enabled = valor > minimo,
            modifier = Modifier.size(44.dp),
            shape = MaterialTheme.shapes.small,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.primary,
            ),
        ) { Icon(Iconos.Quitar, contentDescription = etiquetaMenos) }

        BasicTextField(
            value = valor.toString(),
            onValueChange = { texto ->
                val numero = soloDigitos(texto, 5).toIntOrNull() ?: minimo
                onCambio(numero.coerceIn(minimo, maximo))
            },
            modifier = Modifier.weight(1f),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            textStyle = EstiloCifras.copy(
                fontSize = 22.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
            ),
        )

        FilledIconButton(
            onClick = { onCambio((valor + 1).coerceAtMost(maximo)) },
            enabled = valor < maximo,
            modifier = Modifier.size(44.dp),
            shape = MaterialTheme.shapes.small,
        ) { Icon(Iconos.Agregar, contentDescription = etiquetaMas) }
    }
}

// ── Fila "etiqueta ........ valor" (resúmenes) ──
// El valor va en letra de boleta (monoespaciada) para que los montos queden alineados.
@Composable
fun FilaDato(
    etiqueta: String,
    valor: String,
    colorValor: Color = MaterialTheme.colorScheme.onSurface,
    destacado: Boolean = false,
    // Tamaño del valor (el resumen del día lo usa más grande).
    tamanoValor: TextUnit = 14.sp,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            etiqueta,
            fontSize = 14.sp,
            fontWeight = if (destacado) FontWeight.Medium else FontWeight.Normal,
            color = if (destacado) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            valor,
            fontSize = tamanoValor,
            fontFamily = FuenteCifras,
            fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal,
            color = colorValor,
        )
    }
}

// ── Estado vacío (cuando no hay nada que mostrar) ──
@Composable
fun EstadoVacio(
    icono: ImageVector,
    titulo: String,
    mensaje: String,
    modifier: Modifier = Modifier,
    accion: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Cuadro con borde de tinta, como una etiqueta de precio (antes: círculo de color).
        Box(
            Modifier
                .size(72.dp)
                .border(1.5.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.small),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
        }
        Text(titulo, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(
            mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        accion?.invoke()
    }
}
