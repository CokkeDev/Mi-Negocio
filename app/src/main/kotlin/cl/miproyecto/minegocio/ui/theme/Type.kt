package cl.miproyecto.minegocio.ui.theme

import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// LETRAS DE LA APP
// Idea: que se parezca a la libreta o la boleta de un almacén, no a un panel de oficina.
// - Títulos: letra angosta y gruesa, como un letrero de negocio.
// - Montos y stock: letra de máquina (monoespaciada), como en una boleta; los números quedan alineados.
// - Texto normal: la letra del sistema, que se lee bien en cualquier tamaño.
// Son fuentes que ya vienen en Android: no hay que descargar ni agregar archivos.
// shortcut: fuentes del sistema; para una identidad más fuerte, agregar .ttf propios en res/font.

// "sans-serif-condensed" existe en Android desde la versión 4.1, antes del minSdk 24.
val FuenteTitulos = FontFamily(Typeface.create("sans-serif-condensed", Typeface.NORMAL))
val FuenteCifras = FontFamily.Monospace
private val FuenteTexto = FontFamily.Default

// Estilo para montos y cantidades: se usa con MaterialTheme.typography o directo en un Text.
val EstiloCifras = TextStyle(fontFamily = FuenteCifras, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)

private fun titulo(tamano: Int, alto: Int) = TextStyle(
    fontFamily = FuenteTitulos,
    fontWeight = FontWeight.Bold,
    fontSize = tamano.sp,
    lineHeight = alto.sp,
    letterSpacing = (-0.25).sp,
)

private fun texto(tamano: Int, alto: Int, peso: FontWeight = FontWeight.Normal, espacio: Float = 0.15f) = TextStyle(
    fontFamily = FuenteTexto,
    fontWeight = peso,
    fontSize = tamano.sp,
    lineHeight = alto.sp,
    letterSpacing = espacio.sp,
)

val Typography = Typography(
    displayLarge = titulo(52, 56),
    displayMedium = titulo(42, 48),
    displaySmall = titulo(34, 40),
    headlineLarge = titulo(30, 36),
    headlineMedium = titulo(26, 32),
    headlineSmall = titulo(23, 28),
    titleLarge = titulo(21, 26),
    titleMedium = texto(16, 22, FontWeight.SemiBold),
    titleSmall = texto(14, 20, FontWeight.SemiBold),
    bodyLarge = texto(16, 24),
    bodyMedium = texto(14, 20),
    bodySmall = texto(12, 16),
    // Etiquetas de botones y pestañas más gruesas y espaciadas: se ven como rótulos.
    labelLarge = texto(14, 20, FontWeight.SemiBold, 0.4f),
    labelMedium = texto(12, 16, FontWeight.SemiBold, 0.5f),
    labelSmall = texto(11, 16, FontWeight.Medium, 0.5f),
)
