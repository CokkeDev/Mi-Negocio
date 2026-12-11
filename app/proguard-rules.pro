# Reglas de ProGuard/R8 específicas del proyecto.
# Se aplican cuando isMinifyEnabled = true en build.gradle.kts.
# Más información: https://developer.android.com/build/shrink-code

# Conservar números de línea en los stack traces de release.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ML Kit (lector de códigos de barras): R8 renombra/quita campos internos y el escáner
# se cierra al salir de la pantalla de venta (NullPointerException en BarcodeScanner.close()).
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_barcode.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_common.** { *; }
-dontwarn com.google.mlkit.**
