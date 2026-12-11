package cl.miproyecto.minegocio.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import cl.miproyecto.minegocio.domain.model.Tema

private val DarkColorScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = onPrimaryDark,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = onPrimaryContainerDark,
    secondary = secondaryDark,
    onSecondary = onSecondaryDark,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = onTertiaryDark,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    error = errorDark,
    onError = onErrorDark,
    errorContainer = errorContainerDark,
    onErrorContainer = onErrorContainerDark,
    background = backgroundDark,
    onBackground = onBackgroundDark,
    surface = surfaceDark,
    onSurface = onSurfaceDark,
    surfaceVariant = surfaceVariantDark,
    onSurfaceVariant = onSurfaceVariantDark,
    outline = outlineDark,
    outlineVariant = outlineVariantDark,
    inverseSurface = inverseSurfaceDark,
    inverseOnSurface = inverseOnSurfaceDark,
    inversePrimary = inversePrimaryDark,
    surfaceContainerLowest = surfaceContainerLowestDark,
    surfaceContainerLow = surfaceContainerLowDark,
    surfaceContainer = surfaceContainerDark,
    surfaceContainerHigh = surfaceContainerHighDark,
    surfaceContainerHighest = surfaceContainerHighestDark,
)

private val LightColorScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    error = errorLight,
    onError = onErrorLight,
    errorContainer = errorContainerLight,
    onErrorContainer = onErrorContainerLight,
    background = backgroundLight,
    onBackground = onBackgroundLight,
    surface = surfaceLight,
    onSurface = onSurfaceLight,
    surfaceVariant = surfaceVariantLight,
    onSurfaceVariant = onSurfaceVariantLight,
    outline = outlineLight,
    outlineVariant = outlineVariantLight,
    inverseSurface = inverseSurfaceLight,
    inverseOnSurface = inverseOnSurfaceLight,
    inversePrimary = inversePrimaryLight,
    surfaceContainerLowest = surfaceContainerLowestLight,
    surfaceContainerLow = surfaceContainerLowLight,
    surfaceContainer = surfaceContainerLight,
    surfaceContainerHigh = surfaceContainerHighLight,
    surfaceContainerHighest = surfaceContainerHighestLight,
)

// Colores que Material 3 no trae y que usa el diseño.
@Immutable
data class ColoresExtra(
    // Verde para la ganancia; naranjo para "por vencer".
    val exito: Color,
    val avisoContenedor: Color,
    val onAvisoContenedor: Color,
    // Punto naranjo del filtro "Por vencer" (de noche avisoContenedor es muy oscuro para un punto).
    val puntoAviso: Color,
    // La boleta (resumen del día, desglose de Reportes): un poco más clara que el fondo.
    val boleta: Color,
    // Bordes gruesos "de tinta" (boleta, buscador, botones).
    val bordeTinta: Color,
    // Franja de arriba de Inicio (mostaza) y sus textos.
    val franja: Color,
    val onFranja: Color,
    val onFranjaSuave: Color,
    // Franja de arriba de Reportes (verde botella), su texto y el número grande.
    val franjaReportes: Color,
    val onFranjaReportes: Color,
    // Número grande sobre las franjas de Reportes y Gastos (mostaza).
    val cifraFranja: Color,
    // Franja de arriba de Gastos (cobalto) y su texto.
    val franjaGastos: Color,
    val onFranjaGastos: Color,
    // Gráfico: barras normales (mostaza), mejor mes (cobalto) y meses con pérdida (tomate).
    val barraGrafico: Color,
    val barraMejor: Color,
    val barraPerdida: Color,
    // Puntos de color del desglose: ventas, compras y gastos.
    val puntoVentas: Color,
    val puntoCompras: Color,
    val puntoGastos: Color,
    // Cuadro de color de cada producto (se elige según el nombre) y la letra encima.
    val avatares: List<Color>,
    val onAvatar: Color,
    // Categorías de gastos.
    val categorias: List<Color>,
)

private val ExtraClaro = ColoresExtra(
    exito = Color(0xFF1F7A4D),
    avisoContenedor = Color(0xFFF08A24),
    onAvisoContenedor = Color(0xFF1F1B16),
    puntoAviso = Color(0xFFF08A24),
    boleta = Color(0xFFFDF1DE), // tarjetas y barras: Soft Beige más claro
    bordeTinta = Color(0xFF1F1B16),
    franja = Color(0xFFF2B705),
    onFranja = Color(0xFF1F1B16),
    onFranjaSuave = Color(0xFF3D2E00),
    franjaReportes = Color(0xFF1F5E45),
    onFranjaReportes = Color(0xFFFBF8F2),
    cifraFranja = Color(0xFFF2B705),
    franjaGastos = Color(0xFF8A4B2D),
    onFranjaGastos = Color(0xFFFBF8F2),
    barraGrafico = Color(0xFFF2B705),
    barraMejor = Color(0xFF2F5DA8),
    barraPerdida = Color(0xFFD9472B),
    puntoVentas = Color(0xFF1F7A4D),
    puntoCompras = Color(0xFF2F5DA8),
    puntoGastos = Color(0xFFD9472B),
    // Cobalto, tomate, verde, rosa, mostaza oscuro y petróleo.
    avatares = listOf(
        Color(0xFF2F5DA8), Color(0xFFD9472B), Color(0xFF1F7A4D),
        Color(0xFFC2508A), Color(0xFFA67C00), Color(0xFF1F6F78),
    ),
    onAvatar = Color(0xFFFBF8F2),
    // Más oscuros que los de las barras: llevan un ícono claro encima y debe verse.
    categorias = listOf(
        Color(0xFF7A3E5C), Color(0xFFA67C00), Color(0xFFD9472B), Color(0xFF1F7A4D), Color(0xFF6F665A),
    ),
)

// Noche: los mismos colores, más claros y menos intensos sobre fondo oscuro.
private val ExtraOscuro = ColoresExtra(
    exito = Color(0xFF7CC79A),
    avisoContenedor = Color(0xFF5A3A14),
    onAvisoContenedor = Color(0xFFF5C88E),
    puntoAviso = Color(0xFFE09A55),
    boleta = Color(0xFF26221D),
    bordeTinta = Color(0xFF4A433A),
    franja = Color(0xFF3A2E12),
    onFranja = Color(0xFFF0D27A),
    onFranjaSuave = Color(0xFFC9B27A),
    franjaReportes = Color(0xFF1E3B2E),
    onFranjaReportes = Color(0xFFD6EBDD),
    cifraFranja = Color(0xFFF0D27A),
    franjaGastos = Color(0xFF4A2E20),
    onFranjaGastos = Color(0xFFFFDCC8),
    barraGrafico = Color(0xFFB08A2A),
    barraMejor = Color(0xFF7FA3E0),
    barraPerdida = Color(0xFFE0735A),
    puntoVentas = Color(0xFF7CC79A),
    puntoCompras = Color(0xFF7FA3E0),
    puntoGastos = Color(0xFFE0735A),
    avatares = listOf(
        Color(0xFF7FA3E0), Color(0xFFE0735A), Color(0xFF6FBF8E),
        Color(0xFFD98BB4), Color(0xFFD9A92E), Color(0xFF6FB8BF),
    ),
    onAvatar = Color(0xFF1A1714),
    categorias = listOf(
        Color(0xFFC98AA8), Color(0xFFD9A92E), Color(0xFFE0735A), Color(0xFF6FBF8E), Color(0xFF7A7164),
    ),
)

// Esquinas casi rectas, como una boleta o una etiqueta de precio (Material trae 12–28 dp).
// Las usan los componentes de Material (diálogos, menús, chips, campos).
private val Formas = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(12.dp),
)

// "CompositionLocal": una forma de entregar un valor a todas las pantallas
// sin pasarlo como parámetro una por una. Se lee con MaterialTheme.extra.
private val LocalColoresExtra = staticCompositionLocalOf { ExtraClaro }

val MaterialTheme.extra: ColoresExtra
    @Composable get() = LocalColoresExtra.current

// true si con este tema la app se ve en modo noche ("Sistema" sigue lo que diga el teléfono).
@Composable
fun Tema.esOscuro(): Boolean = when (this) {
    Tema.SISTEMA -> isSystemInDarkTheme()
    Tema.CLARO -> false
    Tema.OSCURO -> true
}

@Composable
fun MiNegocioTheme(
    tema: Tema = Tema.SISTEMA,
    content: @Composable () -> Unit,
) {
    val oscuro = tema.esOscuro()
    // Los íconos de la barra de estado (hora, batería) deben verse claros sobre el tema oscuro
    // y oscuros sobre el claro, aunque el teléfono tenga otro modo.
    val vista = LocalView.current
    if (!vista.isInEditMode) {
        SideEffect {
            val ventana = (vista.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(ventana, vista).apply {
                isAppearanceLightStatusBars = !oscuro
                isAppearanceLightNavigationBars = !oscuro
            }
        }
    }
    CompositionLocalProvider(LocalColoresExtra provides if (oscuro) ExtraOscuro else ExtraClaro) {
        MaterialTheme(
            colorScheme = if (oscuro) DarkColorScheme else LightColorScheme,
            typography = Typography,
            shapes = Formas,
            content = content,
        )
    }
}
