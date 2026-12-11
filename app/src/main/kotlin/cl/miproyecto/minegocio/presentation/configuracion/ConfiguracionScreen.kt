package cl.miproyecto.minegocio.presentation.configuracion

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import cl.miproyecto.minegocio.core.ui.spConTope
import cl.miproyecto.minegocio.ui.theme.backgroundDark
import cl.miproyecto.minegocio.ui.theme.backgroundLight
import cl.miproyecto.minegocio.ui.theme.extra
import cl.miproyecto.minegocio.ui.theme.onSurfaceDark
import cl.miproyecto.minegocio.ui.theme.onSurfaceLight
import cl.miproyecto.minegocio.ui.theme.secondaryContainerDark
import cl.miproyecto.minegocio.ui.theme.secondaryContainerLight
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.miproyecto.minegocio.core.ui.AvatarProducto
import cl.miproyecto.minegocio.core.ui.BarraSuperior
import cl.miproyecto.minegocio.core.ui.EstadoVacio
import cl.miproyecto.minegocio.core.ui.Iconos
import cl.miproyecto.minegocio.core.utils.formatoFecha
import cl.miproyecto.minegocio.core.utils.formatoPesos
import cl.miproyecto.minegocio.core.utils.iniciales
import cl.miproyecto.minegocio.domain.model.Tema
import java.text.SimpleDateFormat
import java.util.Locale

// CONFIGURACIÓN: nombre del negocio, respaldos, alertas, escáner y apariencia.
@Composable
fun ConfiguracionScreen(
    onVolver: () -> Unit,
    onProductosEliminados: () -> Unit,
    onCategoriasGastos: () -> Unit,
    viewModel: ConfiguracionViewModel = viewModel(factory = ConfiguracionViewModel.Factory),
) {
    val config by viewModel.configuracion.collectAsStateWithLifecycle()
    val eliminados by viewModel.eliminados.collectAsStateWithLifecycle()
    val trabajando by viewModel.trabajando.collectAsStateWithLifecycle()
    val reiniciar by viewModel.reiniciar.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var editarNombre by remember { mutableStateOf(false) }
    var confirmarRestaurar by remember { mutableStateOf(false) }

    // "Guardar como...": el usuario elige dónde guardar el archivo del respaldo.
    val crear = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) viewModel.crearRespaldo(uri)
    }
    // "Abrir...": el usuario elige el archivo del respaldo.
    val abrir = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.restaurarRespaldo(uri)
    }

    // Después de restaurar hay que reiniciar la app para abrir la base de datos nueva.
    LaunchedEffect(reiniciar) { if (reiniciar) reiniciarApp(context) }

    Scaffold(topBar = { BarraSuperior("Configuración", onVolver) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // ── El negocio ──
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.extra.boleta, MaterialTheme.shapes.small)
                        .border(1.5.dp, MaterialTheme.extra.bordeTinta, MaterialTheme.shapes.small)
                        .clip(MaterialTheme.shapes.small)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(iniciales(config.nombreNegocio), color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(config.nombreNegocio, fontSize = 17.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            "Todo se guarda en este teléfono · sin cuenta",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = { editarNombre = true }) {
                        Icon(Iconos.Lapiz, contentDescription = "Editar nombre del negocio")
                    }
                }
            }

            // ── Apariencia: modo día, noche o lo que diga el teléfono ──
            // Va arriba porque se cambia seguido (también hay un botón sol/luna en Inicio).
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TituloSeccion("Apariencia")
                    Text(
                        "El modo noche usa colores apagados para no cansar la vista.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(
                            Triple(Tema.CLARO, "Día", Iconos.Sol),
                            Triple(Tema.OSCURO, "Noche", Iconos.Luna),
                            Triple(Tema.SISTEMA, "Teléfono", Iconos.Telefono),
                        ).forEach { (tema, texto, icono) ->
                            TarjetaModo(
                                tema = tema,
                                texto = texto,
                                icono = icono,
                                elegida = config.tema == tema,
                                modifier = Modifier.weight(1f),
                            ) { viewModel.cambiar { it.copy(tema = tema) } }
                        }
                    }
                }
            }

            // ── Respaldo ──
            item {
                Seccion("Respaldo de datos") {
                    FilaBoton(
                        icono = Iconos.Descargar,
                        titulo = "Crear respaldo",
                        detalle = (config.ultimoRespaldo?.let { "Último: ${formatoFecha(it)}" } ?: "Nunca") + " · guardar en archivo",
                        habilitado = !trabajando,
                    ) {
                        val fecha = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(System.currentTimeMillis())
                        crear.launch("mi-negocio-respaldo-$fecha.zip")
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    FilaBoton(
                        icono = Iconos.Subir,
                        titulo = "Restaurar respaldo",
                        detalle = "Reemplaza los datos actuales",
                        habilitado = !trabajando,
                    ) { confirmarRestaurar = true }
                    if (trabajando) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("  Copiando datos…", fontSize = 13.sp)
                        }
                    }
                }
            }

            // ── Alertas ──
            item {
                Seccion("Alertas de inventario") {
                    FilaOpciones(
                        titulo = "Avisar vencimiento",
                        detalle = "Días antes de que venza un lote",
                        valor = config.diasAvisoVencimiento,
                        opciones = listOf(1, 3, 5, 7, 15),
                        formato = { if (it == 1) "1 día" else "$it días" },
                        onElegir = { dias -> viewModel.cambiar { it.copy(diasAvisoVencimiento = dias) } },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    FilaOpciones(
                        titulo = "Stock bajo",
                        detalle = "Marcar cuando queden menos de",
                        valor = config.stockBajo,
                        opciones = listOf(3, 5, 10, 20),
                        formato = { "$it u." },
                        onElegir = { n -> viewModel.cambiar { it.copy(stockBajo = n) } },
                    )
                }
            }

            // ── Venta y escáner ──
            item {
                Seccion("Venta y escáner") {
                    FilaInterruptor("Sonido al escanear", config.sonidoAlEscanear) { v ->
                        viewModel.cambiar { it.copy(sonidoAlEscanear = v) }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    FilaInterruptor("Vibrar al agregar producto", config.vibrarAlAgregar) { v ->
                        viewModel.cambiar { it.copy(vibrarAlAgregar = v) }
                    }
                }
            }

            // ── Datos ──
            item {
                Seccion("Datos") {
                    FilaBoton(
                        icono = Iconos.Eliminar,
                        titulo = "Productos eliminados",
                        detalle = when (eliminados.size) {
                            0 -> "Ninguno"
                            1 -> "1 producto · ver y reactivar"
                            else -> "${eliminados.size} productos · ver y reactivar"
                        },
                        conFlecha = true,
                        onClick = onProductosEliminados,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    FilaBoton(
                        icono = Iconos.Gastos,
                        titulo = "Categorías de gastos",
                        detalle = "Servicios, arriendo, transporte, insumos y otros",
                        conFlecha = true,
                        onClick = onCategoriasGastos,
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    // Vuelve a mostrar el tutorial de la primera vez (no borra nada).
                    FilaBoton(
                        icono = Iconos.Inicio,
                        titulo = "Ver guía de uso",
                        detalle = "Cómo usar la app, paso a paso",
                        conFlecha = true,
                        onClick = {
                            viewModel.cambiar { it.copy(tutorialVisto = false) }
                            onVolver()
                        },
                    )
                }
            }

            item {
                Text(
                    "Mi Negocio · versión 1.1.1 · funciona sin internet",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (editarNombre) {
        var nombre by remember { mutableStateOf(config.nombreNegocio) }
        AlertDialog(
            onDismissRequest = { editarNombre = false },
            title = { Text("Nombre del negocio") },
            text = {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it.take(40) },
                    singleLine = true,
                    // El contador deja ver que hay un máximo (antes el texto se cortaba sin avisar).
                    supportingText = { Text("${nombre.length}/40") },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.cambiarNombre(nombre); editarNombre = false },
                    enabled = nombre.isNotBlank(),
                ) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { editarNombre = false }) { Text("Cancelar") } },
        )
    }

    if (confirmarRestaurar) {
        AlertDialog(
            onDismissRequest = { confirmarRestaurar = false },
            icon = { Icon(Iconos.Alerta, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Restaurar respaldo") },
            text = {
                Text(
                    "Los productos, lotes, ventas y gastos actuales se reemplazarán por los del respaldo. " +
                        "Esto no se puede deshacer. La app se reiniciará al terminar.",
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmarRestaurar = false
                    abrir.launch(arrayOf("*/*"))
                }) { Text("Elegir archivo", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmarRestaurar = false }) { Text("Cancelar") } },
        )
    }
}

// Cierra la app y la vuelve a abrir desde cero.
private fun reiniciarApp(context: Context) {
    val intent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    context.startActivity(intent)
    Runtime.getRuntime().exit(0)
}

@Composable
private fun TituloSeccion(texto: String) {
    // Título de sección con letra de letrero (como en Reportes y Gastos).
    Text(texto, style = MaterialTheme.typography.titleLarge)
}

// Tarjeta para elegir el modo, con un dibujo chico de cómo se ve la pantalla en ese modo.
// "Teléfono" muestra mitad día y mitad noche: sigue lo que tenga configurado el celular.
@Composable
private fun TarjetaModo(
    tema: Tema,
    texto: String,
    icono: ImageVector,
    elegida: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colores = MaterialTheme.colorScheme
    val extra = MaterialTheme.extra
    Column(
        modifier
            .border(
                if (elegida) 2.5.dp else 1.5.dp,
                if (elegida) colores.secondary else extra.bordeTinta,
                MaterialTheme.shapes.small,
            )
            .background(if (elegida) colores.secondaryContainer.copy(alpha = 0.25f) else extra.boleta, MaterialTheme.shapes.small)
            .selectable(selected = elegida, role = Role.RadioButton, onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(MaterialTheme.shapes.extraSmall)
                .border(1.dp, extra.bordeTinta, MaterialTheme.shapes.extraSmall),
        ) {
            if (tema != Tema.OSCURO) VistaPreviaModo(noche = false, Modifier.weight(1f))
            if (tema != Tema.CLARO) VistaPreviaModo(noche = true, Modifier.weight(1f))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(
                texto,
                fontSize = spConTope(13f),
                fontWeight = if (elegida) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
            )
        }
    }
}

// Mini pantalla: fondo, franja de arriba y un renglón de texto, con los colores de cada modo.
@Composable
private fun VistaPreviaModo(noche: Boolean, modifier: Modifier) {
    Column(
        modifier
            .fillMaxHeight()
            .background(if (noche) backgroundDark else backgroundLight),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(if (noche) secondaryContainerDark else secondaryContainerLight),
        )
        Box(
            Modifier
                .padding(6.dp)
                .fillMaxWidth(0.6f)
                .height(5.dp)
                .background(if (noche) onSurfaceDark else onSurfaceLight),
        )
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TituloSeccion(titulo)
        Column(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.extra.boleta, MaterialTheme.shapes.small)
                .border(1.5.dp, MaterialTheme.extra.bordeTinta, MaterialTheme.shapes.small)
                .clip(MaterialTheme.shapes.small),
            content = contenido,
        )
    }
}

@Composable
private fun FilaBoton(
    icono: ImageVector,
    titulo: String,
    detalle: String,
    habilitado: Boolean = true,
    conFlecha: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(enabled = habilitado, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(Modifier.weight(1f)) {
            Text(titulo, fontSize = 15.sp)
            Text(detalle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (conFlecha) Icon(Iconos.Adelante, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FilaOpciones(
    titulo: String,
    detalle: String,
    valor: Int,
    opciones: List<Int>,
    formato: (Int) -> String,
    onElegir: (Int) -> Unit,
) {
    var abierto by remember { mutableStateOf(false) }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(titulo, fontSize = 15.sp)
            Text(detalle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box {
            TextButton(onClick = { abierto = true }) { Text(formato(valor) + "  ▾") }
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(
                        text = { Text(formato(opcion)) },
                        onClick = { onElegir(opcion); abierto = false },
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaInterruptor(titulo: String, activado: Boolean, onCambio: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onCambio(!activado) }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(titulo, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Switch(checked = activado, onCheckedChange = onCambio)
    }
}

// PRODUCTOS ELIMINADOS: la lista para reactivarlos.
@Composable
fun ProductosEliminadosScreen(
    onVolver: () -> Unit,
    viewModel: ConfiguracionViewModel = viewModel(factory = ConfiguracionViewModel.Factory),
) {
    val eliminados by viewModel.eliminados.collectAsStateWithLifecycle()
    Scaffold(topBar = { BarraSuperior("Productos eliminados", onVolver) }) { padding ->
        if (eliminados.isEmpty()) {
            EstadoVacio(
                icono = Iconos.Eliminar,
                titulo = "No hay productos eliminados",
                mensaje = "Cuando elimines un producto aparecerá aquí y podrás reactivarlo.",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            )
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(eliminados, key = { it.idProducto }) { producto ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.extra.boleta, MaterialTheme.shapes.small)
                        .border(1.5.dp, MaterialTheme.extra.bordeTinta, MaterialTheme.shapes.small)
                        .clip(MaterialTheme.shapes.small)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AvatarProducto(producto.nombre, producto.urlImagen, apagado = true)
                    Column(Modifier.weight(1f)) {
                        Text(producto.nombre, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(formatoPesos(producto.precioVenta), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Button(onClick = { viewModel.reactivar(producto) }) { Text("Reactivar") }
                }
            }
        }
    }
}
