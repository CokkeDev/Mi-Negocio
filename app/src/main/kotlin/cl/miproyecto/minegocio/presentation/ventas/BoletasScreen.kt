package cl.miproyecto.minegocio.presentation.ventas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewModelScope
import cl.miproyecto.minegocio.MiNegocioApplication
import cl.miproyecto.minegocio.core.ui.Boleta
import cl.miproyecto.minegocio.core.ui.BarraSuperior
import cl.miproyecto.minegocio.core.ui.EstadoVacio
import cl.miproyecto.minegocio.core.ui.Iconos
import cl.miproyecto.minegocio.core.ui.LineaPunteada
import cl.miproyecto.minegocio.core.utils.formatoPesos
import cl.miproyecto.minegocio.domain.model.BoletaVenta
import cl.miproyecto.minegocio.domain.model.LineaBoleta
import cl.miproyecto.minegocio.domain.repository.HistorialRepository
import cl.miproyecto.minegocio.ui.theme.FuenteCifras
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Locale

private fun fechaHora(t: Long): String = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("es", "CL")).format(t)

class BoletasViewModel(repo: HistorialRepository, idVenta: Long?) : ViewModel() {
    val boletas: StateFlow<List<BoletaVenta>?> =
        repo.boletas().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val boleta: StateFlow<BoletaVenta?> =
        (if (idVenta != null) repo.boleta(idVenta) else kotlinx.coroutines.flow.flowOf(null))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val lineas: StateFlow<List<LineaBoleta>> =
        (if (idVenta != null) repo.lineas(idVenta) else kotlinx.coroutines.flow.flowOf(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    companion object {
        fun factory(idVenta: Long?): ViewModelProvider.Factory = viewModelFactory {
            initializer { BoletasViewModel(MiNegocioApplication.instancia.historialRepository, idVenta) }
        }
    }
}

// BOLETAS: lista de todas las ventas registradas, la más nueva primero.
@Composable
fun BoletasScreen(
    onVolver: () -> Unit,
    onBoleta: (Long) -> Unit,
    viewModel: BoletasViewModel = viewModel(key = "boletas", factory = BoletasViewModel.factory(null)),
) {
    val boletas by viewModel.boletas.collectAsStateWithLifecycle()
    Scaffold(topBar = { BarraSuperior("Boletas de ventas", onVolver) }) { padding ->
        val lista = boletas
        if (lista != null && lista.isEmpty()) {
            EstadoVacio(
                icono = Iconos.Vender,
                titulo = "Sin boletas",
                mensaje = "Cuando registres una venta, su boleta aparecerá aquí.",
                modifier = Modifier.fillMaxSize().padding(padding),
            )
            return@Scaffold
        }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(lista.orEmpty(), key = { it.idVenta }) { b ->
                Boleta(Modifier.clickable { onBoleta(b.idVenta) }) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Boleta N° ${b.idVenta}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(formatoPesos(b.total), fontFamily = FuenteCifras, fontWeight = FontWeight.Bold)
                    }
                    Text(fechaHora(b.fecha), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// DETALLE DE BOLETA: fecha y lo que se vendió.
@Composable
fun DetalleBoletaScreen(
    idVenta: Long,
    onVolver: () -> Unit,
    viewModel: BoletasViewModel = viewModel(key = "boleta-$idVenta", factory = BoletasViewModel.factory(idVenta)),
) {
    val boleta by viewModel.boleta.collectAsStateWithLifecycle()
    val lineas by viewModel.lineas.collectAsStateWithLifecycle()
    Scaffold(topBar = { BarraSuperior("Boleta N° $idVenta", onVolver, subtitulo = boleta?.let { fechaHora(it.fecha) }) }) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
            item {
                Boleta {
                    boleta?.let { Text("Fecha: ${fechaHora(it.fecha)}", fontSize = 13.sp) }
                    LineaPunteada()
                    lineas.forEach { l ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                            Text("${l.cantidad} × ${l.nombre}", fontSize = 14.sp, modifier = Modifier.weight(1f))
                            Text(formatoPesos(l.subtotal), fontSize = 14.sp, fontFamily = FuenteCifras)
                        }
                        Text("  ${formatoPesos(l.precioUnitario)} c/u", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LineaPunteada()
                    boleta?.let {
                        Row(Modifier.fillMaxWidth()) {
                            Text("Total", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(formatoPesos(it.total), fontFamily = FuenteCifras, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
