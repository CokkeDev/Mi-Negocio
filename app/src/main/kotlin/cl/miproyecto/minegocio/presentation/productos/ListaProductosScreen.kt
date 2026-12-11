package cl.miproyecto.minegocio.presentation.productos

import cl.miproyecto.minegocio.core.ui.ObjetivoGuia
import cl.miproyecto.minegocio.core.ui.objetivoGuia
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.miproyecto.minegocio.core.ui.AvatarProducto
import cl.miproyecto.minegocio.core.ui.BarraInferior
import cl.miproyecto.minegocio.core.ui.Boleta
import cl.miproyecto.minegocio.core.ui.BotonPrincipal
import cl.miproyecto.minegocio.core.ui.EstadoVacio
import cl.miproyecto.minegocio.core.ui.Etiqueta
import cl.miproyecto.minegocio.core.ui.FilaDato
import cl.miproyecto.minegocio.core.ui.Iconos
import cl.miproyecto.minegocio.core.ui.LineaPunteada
import cl.miproyecto.minegocio.core.ui.Pestana
import cl.miproyecto.minegocio.core.ui.spConTope
import cl.miproyecto.minegocio.core.utils.diasHasta
import cl.miproyecto.minegocio.core.utils.fechaLarga
import cl.miproyecto.minegocio.core.utils.formatoDiaMes
import cl.miproyecto.minegocio.core.utils.formatoPesos
import cl.miproyecto.minegocio.domain.model.Configuracion
import cl.miproyecto.minegocio.domain.model.ProductoResumen
import cl.miproyecto.minegocio.domain.model.ResumenPeriodo
import cl.miproyecto.minegocio.ui.theme.FuenteCifras
import cl.miproyecto.minegocio.ui.theme.esOscuro
import cl.miproyecto.minegocio.ui.theme.extra

// PANTALLA DE INICIO: franja mostaza con el nombre del negocio, la "boleta" del día
// y la lista de productos con su stock.
@Composable
fun ListaProductosScreen(
    onAgregarClick: () -> Unit,
    onProductoClick: (Long) -> Unit,
    onIngresarLote: (Long) -> Unit,
    onEscanear: () -> Unit,
    onConfiguracion: () -> Unit,
    onPestana: (Pestana) -> Unit,
    viewModel: ListaProductosViewModel = viewModel(factory = ListaProductosViewModel.Factory),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val noche = estado.configuracion.tema.esOscuro()

    Scaffold(
        // Sin márgenes del sistema: la franja de arriba se pinta también detrás de la barra de estado.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { BarraInferior(Pestana.INICIO, onPestana) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAgregarClick,
                icon = { Icon(Iconos.Agregar, contentDescription = null) },
                text = { Text("Agregar producto") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                // Plano y con borde de tinta, en vez de sombra.
                elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                modifier = Modifier.objetivoGuia(ObjetivoGuia.AGREGAR_PRODUCTO).border(1.5.dp, MaterialTheme.extra.bordeTinta, MaterialTheme.shapes.large),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            // ── Franja + boleta del día (la boleta queda montada sobre la franja) ──
            item {
                Column {
                    Franja(
                        nombre = estado.configuracion.nombreNegocio,
                        noche = noche,
                        onModoNoche = viewModel::elegirModoNoche,
                        onEscanear = onEscanear,
                        onConfiguracion = onConfiguracion,
                    )
                    ResumenHoy(
                        hoy = estado.hoy,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            // Sube la boleta 24 dp sobre la franja sin dejar un hueco abajo.
                            .layout { medible, limites ->
                                val pieza = medible.measure(limites)
                                val sube = 24.dp.roundToPx()
                                layout(pieza.width, pieza.height - sube) { pieza.place(0, -sube) }
                            },
                    )
                }
            }
            // ── Buscador ──
            item {
                Buscador(estado.busqueda, viewModel::buscar, Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp))
            }
            // ── Filtros ──
            item {
                // horizontalScroll: con texto grande los 3 filtros no caben y ahora se desplazan
                // en vez de aplastarse.
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                ) {
                    Filtro("Todos · ${estado.totalProductos}", estado.filtro == FiltroProductos.TODOS, null) {
                        viewModel.elegirFiltro(FiltroProductos.TODOS)
                    }
                    Filtro(
                        "Por vencer · ${estado.porVencer}",
                        estado.filtro == FiltroProductos.POR_VENCER,
                        MaterialTheme.extra.puntoAviso,
                    ) { viewModel.elegirFiltro(FiltroProductos.POR_VENCER) }
                    Filtro(
                        "Sin stock · ${estado.sinStock}",
                        estado.filtro == FiltroProductos.SIN_STOCK,
                        MaterialTheme.extra.barraPerdida,
                    ) { viewModel.elegirFiltro(FiltroProductos.SIN_STOCK) }
                }
            }

            when {
                estado.cargando -> Unit
                // No hay ningún producto todavía.
                estado.totalProductos == 0 -> item {
                    EstadoVacio(
                        icono = Iconos.Lote,
                        titulo = "Aún no hay productos",
                        mensaje = "Agrega lo que vendes en tu kiosko para empezar a llevar el stock.",
                        modifier = Modifier.fillMaxWidth(),
                        accion = { BotonPrincipal("Agregar producto", onAgregarClick, icono = Iconos.Agregar) },
                    )
                }
                // Hay productos, pero ninguno coincide con la búsqueda o el filtro.
                estado.productos.isEmpty() -> item {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 24.dp)) {
                        // Se dice QUÉ se buscó: la búsqueda se conserva al volver desde otra pantalla
                        // y antes la lista parecía vacía sin saber por qué.
                        Text(
                            if (estado.busqueda.isBlank()) {
                                "No hay productos en este filtro."
                            } else {
                                "No hay productos que coincidan con “${estado.busqueda.trim()}”."
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (estado.busqueda.isNotBlank()) {
                            TextButton(onClick = { viewModel.buscar("") }) { Text("Borrar búsqueda") }
                        }
                    }
                }
                else -> items(estado.productos, key = { it.producto.idProducto }) { resumen ->
                    FilaProducto(
                        resumen = resumen,
                        config = estado.configuracion,
                        onClick = {
                            // Un producto que nunca ha tenido lotes va directo a ingresar uno (como en el diseño).
                            if (resumen.totalLotes == 0) onIngresarLote(resumen.producto.idProducto)
                            else onProductoClick(resumen.producto.idProducto)
                        },
                    )
                }
            }
        }
    }
}

// Franja mostaza (café oscuro de noche): fecha, nombre del negocio y los botones de arriba.
@Composable
private fun Franja(
    nombre: String,
    noche: Boolean,
    onModoNoche: (Boolean) -> Unit,
    onEscanear: () -> Unit,
    onConfiguracion: () -> Unit,
) {
    val extra = MaterialTheme.extra
    Column(
        Modifier
            .fillMaxWidth()
            .background(extra.franja)
            .statusBarsPadding()
            // Abajo queda espacio para que la boleta se monte sobre la franja.
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 34.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(fechaLarga(), fontSize = 13.sp, color = extra.onFranjaSuave, modifier = Modifier.weight(1f))
            Box(Modifier.objetivoGuia(ObjetivoGuia.MODO)) { SelectorModo(noche, onModoNoche) }
            IconButton(onClick = onConfiguracion, modifier = Modifier.objetivoGuia(ObjetivoGuia.AJUSTES)) {
                Icon(Iconos.Ajustes, contentDescription = "Configuración", tint = extra.onFranja)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                nombre,
                style = MaterialTheme.typography.headlineLarge,
                color = extra.onFranja,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            // Escanear: bloque de tinta con el ícono en el color de la franja.
            Box(
                Modifier
                    .padding(end = 8.dp)
                    .size(48.dp)
                    .background(extra.onFranja, MaterialTheme.shapes.small)
                    .clickable(onClickLabel = "Escanear para vender", onClick = onEscanear),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Iconos.Escanear, contentDescription = "Escanear para vender", tint = extra.franja)
            }
        }
    }
}

// Interruptor día / noche: dos cuadros con sol y luna; el elegido va relleno.
@Composable
private fun SelectorModo(noche: Boolean, onModoNoche: (Boolean) -> Unit) {
    val extra = MaterialTheme.extra
    Row(
        Modifier
            .border(1.5.dp, extra.onFranja, MaterialTheme.shapes.small)
            .selectableGroup(),
    ) {
        OpcionModo(Iconos.Sol, "Modo día", elegida = !noche) { onModoNoche(false) }
        OpcionModo(Iconos.Luna, "Modo noche", elegida = noche) { onModoNoche(true) }
    }
}

@Composable
private fun OpcionModo(icono: ImageVector, descripcion: String, elegida: Boolean, onClick: () -> Unit) {
    val extra = MaterialTheme.extra
    Box(
        Modifier
            // 44 x 40 dp: área de toque cómoda sin agrandar la franja.
            .size(width = 44.dp, height = 40.dp)
            .background(if (elegida) extra.onFranja else Color.Transparent, MaterialTheme.shapes.extraSmall)
            .selectable(selected = elegida, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icono,
            contentDescription = descripcion,
            tint = if (elegida) extra.franja else extra.onFranjaSuave,
            modifier = Modifier.size(20.dp),
        )
    }
}

// La "boleta" del día: ventas y ganancia en letra de máquina, separadas por una línea punteada.
@Composable
private fun ResumenHoy(hoy: ResumenPeriodo, modifier: Modifier) {
    val colores = MaterialTheme.colorScheme
    Boleta(modifier) {
        Text(
            if (hoy.boletas == 1) "HOY · 1 BOLETA" else "HOY · ${hoy.boletas} BOLETAS",
            style = MaterialTheme.typography.labelMedium,
            color = colores.primary,
        )
        FilaDato("Ventas", formatoPesos(hoy.ventas), destacado = true, tamanoValor = 20.sp)
        // Si la ganancia es negativa se muestra en rojo (no en verde).
        FilaDato(
            "Ganancia",
            formatoPesos(hoy.ventasMenosCompras),
            colorValor = if (hoy.ventasMenosCompras < 0) colores.error else MaterialTheme.extra.exito,
            destacado = true,
            tamanoValor = 20.sp,
        )
        LineaPunteada()
        Text("Ganancia = ventas − costo de lotes", style = MaterialTheme.typography.bodySmall, color = colores.onSurfaceVariant)
    }
}

@Composable
private fun Buscador(texto: String, onCambio: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(MaterialTheme.extra.boleta, MaterialTheme.shapes.small)
            .border(1.5.dp, MaterialTheme.extra.bordeTinta, MaterialTheme.shapes.small)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(Iconos.Buscar, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(Modifier.weight(1f)) {
            if (texto.isEmpty()) {
                Text("Buscar producto o código", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            BasicTextField(
                value = texto,
                onValueChange = onCambio,
                singleLine = true,
                textStyle = TextStyle(fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (texto.isNotEmpty()) {
            IconButton(onClick = { onCambio("") }, modifier = Modifier.size(32.dp)) {
                Icon(Iconos.Cerrar, contentDescription = "Borrar búsqueda", modifier = Modifier.size(18.dp))
            }
        }
    }
}

// Filtro con un punto de color que dice de qué trata (naranjo = por vencer, tomate = sin stock).
// El elegido va en tinta con letra clara.
@Composable
private fun Filtro(texto: String, seleccionado: Boolean, punto: Color?, onClick: () -> Unit) {
    val colores = MaterialTheme.colorScheme
    FilterChip(
        selected = seleccionado,
        onClick = onClick,
        label = { Text(texto, fontSize = spConTope(13f), maxLines = 1, softWrap = false) },
        leadingIcon = punto?.let {
            { Box(Modifier.size(8.dp).background(it, MaterialTheme.shapes.extraSmall)) }
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colores.onSurface,
            selectedLabelColor = colores.surface,
        ),
        border = if (seleccionado) null else BorderStroke(1.5.dp, MaterialTheme.extra.bordeTinta),
    )
}

// Una fila de producto (sin tarjeta): separada por una línea fina, como un renglón de libreta.
// Si no tiene stock se ve pálida.
@Composable
private fun FilaProducto(resumen: ProductoResumen, config: Configuracion, onClick: () -> Unit) {
    val producto = resumen.producto
    val apagado = resumen.stock == 0
    val colores = MaterialTheme.colorScheme

    Column(Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (apagado) 0.55f else 1f)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AvatarProducto(producto.nombre, producto.urlImagen, tamano = 44.dp, apagado = apagado)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    producto.nombre,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    subtitulo(resumen),
                    fontSize = 13.sp,
                    color = colores.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val stockBajo = !apagado && resumen.stock < config.stockBajo
                Text(
                    "${resumen.stock} u.",
                    fontSize = 17.sp,
                    fontFamily = FuenteCifras,
                    fontWeight = FontWeight.Bold,
                    color = if (stockBajo) colores.error else colores.onSurface,
                )
                EtiquetaVencimiento(resumen, config)
            }
        }
        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = colores.outlineVariant)
    }
}

// "$2.500 · 2 lotes", "$700 · sin vencimiento", "Sin lotes · toca para ingresar uno"...
private fun subtitulo(resumen: ProductoResumen): String {
    val precio = formatoPesos(resumen.producto.precioVenta)
    return when {
        resumen.totalLotes == 0 -> "Sin lotes · toca para ingresar uno"
        resumen.stock == 0 -> "$precio · sin stock"
        resumen.proximoVencimiento == null -> "$precio · sin vencimiento"
        resumen.lotesConStock == 1 -> "$precio · 1 lote"
        else -> "$precio · ${resumen.lotesConStock} lotes"
    }
}

// Etiqueta de color según cuánto falta para que venza el lote más próximo.
@Composable
fun EtiquetaVencimiento(resumen: ProductoResumen, config: Configuracion) {
    val vence = resumen.proximoVencimiento ?: return
    if (resumen.stock == 0) return
    val dias = diasHasta(vence)
    val colores = MaterialTheme.colorScheme
    when {
        dias < 0 -> Etiqueta("Vencido", colores.errorContainer, colores.onErrorContainer)
        dias == 0 -> Etiqueta("Vence hoy", colores.errorContainer, colores.onErrorContainer)
        dias == 1 -> Etiqueta("Vence mañana", colores.errorContainer, colores.onErrorContainer)
        dias <= config.diasAvisoVencimiento ->
            Etiqueta("Vence ${formatoDiaMes(vence)}", MaterialTheme.extra.avisoContenedor, MaterialTheme.extra.onAvisoContenedor)
    }
}
