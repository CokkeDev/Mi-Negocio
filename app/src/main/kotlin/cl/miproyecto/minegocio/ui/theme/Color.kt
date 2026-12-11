package cl.miproyecto.minegocio.ui.theme

import androidx.compose.ui.graphics.Color

// COLORES DE LA APP: "almacén de barrio"
// Fondo color papel, texto color tinta y bloques de color como los letreros de un almacén:
// tomate (botones principales), mostaza (franja de Inicio, lo elegido), cobalto y verde botella.
// Los nombres siguen el esquema de Material 3 para que Theme.kt los arme igual.
//
// MODO NOCHE: no es el mismo diseño invertido. El fondo es café muy oscuro (no negro puro)
// y los colores son versiones apagadas, para que no encandilen de noche.

// ── Modo día ──
val primaryLight = Color(0xFFC8412A)          // tomate: botones principales
val onPrimaryLight = Color(0xFFFFF8F0)
val primaryContainerLight = Color(0xFFFFDAD0)
val onPrimaryContainerLight = Color(0xFF3D0C03)
val secondaryLight = Color(0xFF7A5C00)        // mostaza oscuro (texto sobre papel)
val onSecondaryLight = Color(0xFFFFFFFF)
val secondaryContainerLight = Color(0xFFF2B705) // mostaza: lo elegido (pestaña, filtro)
val onSecondaryContainerLight = Color(0xFF1F1B16)
val tertiaryLight = Color(0xFF2F5DA8)         // cobalto
val onTertiaryLight = Color(0xFFFFFFFF)
val tertiaryContainerLight = Color(0xFFD8E2FF)
val onTertiaryContainerLight = Color(0xFF001A42)
val errorLight = Color(0xFFBA1A1A)
val onErrorLight = Color(0xFFFFFFFF)
val errorContainerLight = Color(0xFFFFDAD6)
val onErrorContainerLight = Color(0xFF8C0009)
val backgroundLight = Color(0xFFFBE7C5)       // Soft Beige 2156-60 (Benjamin Moore)
val onBackgroundLight = Color(0xFF1F1B16)     // tinta
val surfaceLight = Color(0xFFFBE7C5)
val onSurfaceLight = Color(0xFF1F1B16)
val surfaceVariantLight = Color(0xFFE6DDCC)
val onSurfaceVariantLight = Color(0xFF5A5246)
val outlineLight = Color(0xFF4A4238)
val outlineVariantLight = Color(0xFFCFC5B4)
val inverseSurfaceLight = Color(0xFF2E2A24)
val inverseOnSurfaceLight = Color(0xFFF4EFE6)
val inversePrimaryLight = Color(0xFFF2B705)
val surfaceContainerLowestLight = Color(0xFFFDF1DE) // tarjetas: versión más clara del Soft Beige
val surfaceContainerLowLight = Color(0xFFF0EADF)
val surfaceContainerLight = Color(0xFFEAE3D6)
val surfaceContainerHighLight = Color(0xFFE4DCCE)
val surfaceContainerHighestLight = Color(0xFFDDD4C4)

// ── Modo noche ──
val primaryDark = Color(0xFFE0735A)           // tomate apagado
val onPrimaryDark = Color(0xFF1A1714)
val primaryContainerDark = Color(0xFF5A2419)
val onPrimaryContainerDark = Color(0xFFFFC2B4)
val secondaryDark = Color(0xFFD9A92E)
val onSecondaryDark = Color(0xFF1A1714)
val secondaryContainerDark = Color(0xFF4A3B14)
val onSecondaryContainerDark = Color(0xFFF0D27A)
val tertiaryDark = Color(0xFF7FA3E0)
val onTertiaryDark = Color(0xFF0D1E3D)
val tertiaryContainerDark = Color(0xFF1E3560)
val onTertiaryContainerDark = Color(0xFFD8E2FF)
val errorDark = Color(0xFFFF9C8A)
val onErrorDark = Color(0xFF5A1409)
val errorContainerDark = Color(0xFF5A2419)
val onErrorContainerDark = Color(0xFFFFC2B4)
val backgroundDark = Color(0xFF1A1714)        // café casi negro
val onBackgroundDark = Color(0xFFEAE3D6)
val surfaceDark = Color(0xFF1A1714)
val onSurfaceDark = Color(0xFFEAE3D6)
val surfaceVariantDark = Color(0xFF3A342D)
val onSurfaceVariantDark = Color(0xFFA89F90)
val outlineDark = Color(0xFF6E665A)
val outlineVariantDark = Color(0xFF3A342D)
val inverseSurfaceDark = Color(0xFFEAE3D6)
val inverseOnSurfaceDark = Color(0xFF2E2A24)
val inversePrimaryDark = Color(0xFFC8412A)
val surfaceContainerLowestDark = Color(0xFF141210)
val surfaceContainerLowDark = Color(0xFF211D19)
val surfaceContainerDark = Color(0xFF26221D)
val surfaceContainerHighDark = Color(0xFF2E2924)
val surfaceContainerHighestDark = Color(0xFF38322B)
