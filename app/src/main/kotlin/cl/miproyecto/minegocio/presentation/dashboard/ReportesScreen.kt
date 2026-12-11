package cl.miproyecto.minegocio.presentation.dashboard

import cl.miproyecto.minegocio.core.ui.ObjetivoGuia
import cl.miproyecto.minegocio.core.ui.objetivoGuia
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.miproyecto.minegocio.core.ui.BarraInferior
import cl.miproyecto.minegocio.core.ui.Boleta
import cl.miproyecto.minegocio.core.ui.BotonSecundario
import cl.miproyecto.minegocio.core.ui.LineaPunteada
import cl.miproyecto.minegocio.core.ui.Pestana
import cl.miproyecto.minegocio.core.ui.spConTope
import cl.miproyecto.minegocio.core.utils.formatoPesos
import cl.miproyecto.minegocio.core.utils.formatoPesosConSigno
import cl.miproyecto.minegocio.core.utils.nombreMes
import cl.miproyecto.minegocio.core.utils.nombreMesCorto
import cl.miproyecto.minegocio.domain.model.GananciaMes
import cl.miproyecto.minegocio.domain.model.ResumenPeriodo
import cl.miproyecto.minegocio.ui.theme.FuenteCifras
import cl.miproyecto.minegocio.ui.theme.extra
import kotlin.math.abs
import kotlin.math.roundToInt

// REPORTES: franja verde botella con la ganancia neta, su desglose en forma de boleta,
// el gráfico de los últimos meses y los más vendidos.
@Composable
fun ReportesScreen(
    onPestana: (Pestana) -> Unit,
    onBoletas: () -> Unit = {},
    viewModel: ReportesViewModel = viewModel(factory = ReportesViewModel.Factory),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Exportar: primero se elige rango y formato; luego el sistema pregunta dónde guardar.
    var mostrarExportar by rememberSaveable { mutableStateOf(false) }
    var rango by rememberSaveable { mutableStateOf(RangoExport.MES) }
    var formato by rememberSaveable { mutableStateOf(FormatoExport.PDF) }
    val guardarPdf = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(FormatoExport.PDF.mime)) { uri ->
        if (uri != null) viewModel.exportar(uri, FormatoExport.PDF, rango)
    }
    val guardarExcel = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(FormatoExport.EXCEL.mime)) { uri ->
        if (uri != null) viewModel.exportar(uri, FormatoExport.EXCEL, rango)
    }
    if (mostrarExportar) {
        val fecha = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(System.currentTimeMillis()) }
        AlertDialog(
            onDismissRequest = { mostrarExportar = false },
            title = { Text("Exportar reporte") },
            text = {
                Column {
                    Text("¿Qué periodo quieres exportar?", fontSize = 14.sp)
                    RangoExport.entries.forEach { r ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(selected = rango == r, role = Role.RadioButton, onClick = { rango = r }),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = rango == r, onClick = null)
                            Text(r.etiqueta, Modifier.padding(start = 8.dp, top = 10.dp, bottom = 10.dp))
                        }
                    }
                    Text("Incluye resumen, boletas, detalle de ventas, gastos e inventario.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {
                Row {
                    TextButton(onClick = { mostrarExportar = false; guardarPdf.launch("reporte-mi-negocio-$fecha.pdf") }) { Text("PDF") }
                    TextButton(onClick = { mostrarExportar = false; guardarExcel.launch("reporte-mi-negocio-$fecha.xlsx") }) { Text("Excel") }
                }
            },
            dismissButton = { TextButton(onClick = { mostrarExportar = false }) { Text("Cancelar") } },
        )
    }

    Scaffold(
        // La franja de arriba se pinta también detrás de la barra de estado.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { BarraInferior(Pestana.REPORTES, onPestana) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { Franja(estado.periodo, estado.resumen, viewModel::elegirPeriodo) }
            item { Desglose(estado.resumen, Modifier.padding(horizontal = 16.dp)) }
            item {
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BotonSecundario("Ver boletas de ventas", onBoletas, Modifier.fillMaxWidth())
                    BotonSecundario("Exportar reporte (PDF / Excel)", { mostrarExportar = true }, Modifier.fillMaxWidth())
                }
            }
            item { GraficoMeses(estado.meses, Modifier.padding(horizontal = 16.dp)) }
            item { MasVendidos(estado, Modifier.padding(horizontal = 16.dp)) }
        }
    }
}

// Franja verde: título, Semana / Mes / Año y la ganancia neta en grande.
@Composable
private fun Franja(periodo: Periodo, resumen: ResumenPeriodo, onPeriodo: (Periodo) -> Unit) {
    val extra = MaterialTheme.extra
    val titulo = when (periodo) {
        Periodo.SEMANA -> "Ganancia neta de la semana"
        Periodo.MES -> "Ganancia neta del mes"
        Periodo.ANIO -> "Ganancia neta del año"
    }
    Column(
        Modifier
            .objetivoGuia(ObjetivoGuia.GANANCIA_REPORTES)
            .fillMaxWidth()
            .background(extra.franjaReportes)
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
    ) {
        Text("Reportes", style = MaterialTheme.typography.headlineLarge, color = extra.onFranjaReportes)

        val opciones = listOf(
            Periodo.SEMANA to "Semana",
            Periodo.MES to nombreMes(System.currentTimeMillis()),
            Periodo.ANIO to "Año",
        )
        SingleChoiceSegmentedButtonRow(
            Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
        ) {
            opciones.forEachIndexed { i, (opcion, texto) ->
                SegmentedButton(
                    selected = periodo == opcion,
                    onClick = { onPeriodo(opcion) },
                    shape = SegmentedButtonDefaults.itemShape(i, opciones.size, MaterialTheme.shapes.small),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        activeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        activeBorderColor = extra.onFranjaReportes,
                        inactiveContainerColor = Color.Transparent,
                        inactiveContentColor = extra.onFranjaReportes,
                        inactiveBorderColor = extra.onFranjaReportes,
                    ),
                    label = { Text(texto, fontSize = spConTope(14f), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    icon = {},
                )
            }
        }

        Text(
            titulo,
            fontSize = 13.sp,
            color = extra.onFranjaReportes.copy(alpha = 0.85f),
            modifier = Modifier.padding(top = 14.dp),
        )
        Text(
            formatoPesos(resumen.gananciaNeta),
            fontSize = 34.sp,
            fontFamily = FuenteCifras,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-1).sp,
            color = extra.cifraFranja,
        )
    }
}

// Cómo se llega a la ganancia neta, escrito como una boleta: ventas − compras − gastos = neta.
@Composable
private fun Desglose(resumen: ResumenPeriodo, modifier: Modifier) {
    val extra = MaterialTheme.extra
    Boleta(modifier) {
        FilaBoleta(extra.puntoVentas, "Ventas", formatoPesos(resumen.ventas))
        FilaBoleta(extra.puntoCompras, "− Compras de lotes", formatoPesos(resumen.compras))
        FilaBoleta(extra.puntoGastos, "− Gastos", formatoPesos(resumen.gastos))
        LineaPunteada()
        FilaBoleta(null, "= Ganancia neta", formatoPesos(resumen.gananciaNeta), total = true)
    }
}

@Composable
private fun FilaBoleta(punto: Color?, etiqueta: String, valor: String, total: Boolean = false) {
    val peso = if (total) FontWeight.Bold else FontWeight.Normal
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (punto != null) {
            Box(
                Modifier
                    .padding(end = 8.dp)
                    .size(8.dp)
                    .background(punto, MaterialTheme.shapes.extraSmall),
            )
        }
        Text(etiqueta, fontSize = 14.sp, fontWeight = peso, modifier = Modifier.weight(1f))
        Text(valor, fontSize = 14.sp, fontFamily = FuenteCifras, fontWeight = peso)
    }
}

// Título de sección con una raya de tinta arriba (como las secciones de un cuaderno).
@Composable
private fun TituloSeccion(texto: String, derecha: String? = null) {
    Column {
        HorizontalDivider(thickness = 1.5.dp, color = MaterialTheme.extra.bordeTinta)
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.Bottom) {
            Text(texto, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            if (derecha != null) {
                Text(derecha, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// Gráfico de barras hecho con cajas: el alto de cada barra es proporcional a la ganancia.
// Mostaza = mes normal, cobalto = mejor mes, tomate = mes con pérdida.
@Composable
private fun GraficoMeses(meses: List<GananciaMes>, modifier: Modifier) {
    val colores = MaterialTheme.colorScheme
    val extra = MaterialTheme.extra
    val maximo = meses.maxOfOrNull { abs(it.gananciaNeta) }?.takeIf { it > 0 } ?: 1
    val conDatos = meses.any { it.gananciaNeta != 0 }
    val mejor = if (conDatos) meses.maxByOrNull { it.gananciaNeta }?.takeIf { it.gananciaNeta > 0 } else null
    val hayPerdida = meses.any { it.gananciaNeta < 0 }
    // Descripción para lectores de pantalla.
    val descripcion = meses.joinToString(", ") { "${nombreMes(it.inicioMes)} ${formatoPesos(it.gananciaNeta)}" }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TituloSeccion("Ganancia neta por mes", "miles de $")
        Row(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .semantics { contentDescription = "Ganancia neta: $descripcion" },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            meses.forEach { mes ->
                val perdida = mes.gananciaNeta < 0
                val color = when {
                    perdida -> extra.barraPerdida
                    mes == mejor -> extra.barraMejor
                    else -> extra.barraGrafico
                }
                val fraccion = (abs(mes.gananciaNeta).toFloat() / maximo).coerceIn(0.02f, 1f)
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    Text(
                        (mes.gananciaNeta / 1000.0).roundToInt().toString(),
                        fontSize = 11.sp,
                        fontFamily = FuenteCifras,
                        fontWeight = if (mes == mejor) FontWeight.Bold else FontWeight.Normal,
                        color = if (perdida) colores.error else colores.onSurfaceVariant,
                    )
                    // Un mes en $0 no lleva barra (con borde se veía como una raya gruesa).
                    if (mes.gananciaNeta != 0) {
                        Box(
                            Modifier
                                .padding(top = 2.dp)
                                .fillMaxWidth()
                                .fillMaxHeight(fraccion * 0.85f)
                                .background(color)
                                .border(1.5.dp, extra.bordeTinta),
                        )
                    }
                }
            }
        }
        // Línea de base del gráfico.
        HorizontalDivider(thickness = 1.5.dp, color = extra.bordeTinta)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            meses.forEach { mes ->
                Text(
                    nombreMesCorto(mes.inicioMes),
                    fontSize = 12.sp,
                    color = colores.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (mejor != null || hayPerdida) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                if (mejor != null) Leyenda(extra.barraMejor, "Mejor mes")
                if (hayPerdida) Leyenda(extra.barraPerdida, "Pérdida")
            }
        }
    }
}

@Composable
private fun Leyenda(color: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier
                .size(10.dp)
                .background(color, RoundedCornerShape(2.dp)),
        )
        Text(texto, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// Ranking de los más vendidos: número de puesto en letra de boleta; el primero en mostaza.
@Composable
private fun MasVendidos(estado: ReportesUiState, modifier: Modifier) {
    val colores = MaterialTheme.colorScheme
    val extra = MaterialTheme.extra
    Column(modifier) {
        TituloSeccion("Más vendidos")
        if (estado.masVendidos.isEmpty()) {
            Text(
                "Todavía no hay ventas en este periodo.",
                color = colores.onSurfaceVariant,
                fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        }
        estado.masVendidos.forEachIndexed { i, item ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    (i + 1).toString().padStart(2, '0'),
                    fontSize = 13.sp,
                    fontFamily = FuenteCifras,
                    fontWeight = FontWeight.Bold,
                    color = if (i == 0) colores.onSecondaryContainer else colores.onSurface,
                    modifier = Modifier
                        .background(if (i == 0) colores.secondaryContainer else Color.Transparent, MaterialTheme.shapes.extraSmall)
                        .border(1.5.dp, extra.bordeTinta, MaterialTheme.shapes.extraSmall)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
                Text(item.nombre, fontSize = 15.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${item.unidades} u.", fontSize = 13.sp, fontFamily = FuenteCifras, color = colores.onSurfaceVariant)
                Text(
                    formatoPesosConSigno(item.ganancia),
                    fontSize = 14.sp,
                    fontFamily = FuenteCifras,
                    fontWeight = FontWeight.Medium,
                    color = if (item.ganancia < 0) colores.error else extra.exito,
                )
            }
            if (i < estado.masVendidos.lastIndex) HorizontalDivider(color = colores.outlineVariant)
        }
    }
}
