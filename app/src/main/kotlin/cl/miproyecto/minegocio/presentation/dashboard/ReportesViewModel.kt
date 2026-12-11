package cl.miproyecto.minegocio.presentation.dashboard

import android.net.Uri
import androidx.lifecycle.ViewModel
import cl.miproyecto.minegocio.core.ui.Mensajero
import cl.miproyecto.minegocio.core.utils.formatoFecha
import cl.miproyecto.minegocio.data.exportacion.ConstructorReporte
import cl.miproyecto.minegocio.data.exportacion.PdfReporte
import cl.miproyecto.minegocio.data.exportacion.XlsxReporte
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.miproyecto.minegocio.MiNegocioApplication
import cl.miproyecto.minegocio.core.utils.diaActual
import cl.miproyecto.minegocio.core.utils.inicioDeAnio
import cl.miproyecto.minegocio.core.utils.inicioDeMes
import cl.miproyecto.minegocio.core.utils.inicioDeSemana
import cl.miproyecto.minegocio.core.utils.inicioDelDiaSiguiente
import cl.miproyecto.minegocio.domain.model.GananciaMes
import cl.miproyecto.minegocio.domain.model.MasVendido
import cl.miproyecto.minegocio.domain.model.ResumenPeriodo
import cl.miproyecto.minegocio.domain.repository.ReporteRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

enum class Periodo { SEMANA, MES, ANIO }

// Qué rango se exporta y en qué formato.
enum class RangoExport(val etiqueta: String) {
    SEMANA("Esta semana"), MES("Este mes"), ANIO("Este año"), TODO("Todo el historial")
}

enum class FormatoExport(val mime: String, val extension: String) {
    PDF("application/pdf", "pdf"),
    EXCEL("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "xlsx"),
}

data class ReportesUiState(
    val periodo: Periodo = Periodo.MES,
    val resumen: ResumenPeriodo = ResumenPeriodo(),
    val masVendidos: List<MasVendido> = emptyList(),
    val meses: List<GananciaMes> = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class ReportesViewModel(
    repository: ReporteRepository,
) : ViewModel() {

    private val periodo = MutableStateFlow(Periodo.MES)

    // flatMapLatest: cada vez que cambia el periodo, se "cambia de canal"
    // y se escuchan las consultas del nuevo rango de fechas.
    // combine(periodo, diaActual()): también se vuelve a consultar cuando cambia el día.
    val uiState: StateFlow<ReportesUiState> = combine(periodo, diaActual()) { p, dia -> p to dia }
        .flatMapLatest { (p, dia) ->
        val desde = when (p) {
            Periodo.SEMANA -> inicioDeSemana(dia)
            Periodo.MES -> inicioDeMes(dia)
            Periodo.ANIO -> inicioDeAnio(dia)
        }
        val hasta = inicioDelDiaSiguiente(dia)
        combine(
            repository.resumen(desde, hasta),
            repository.masVendidos(desde, hasta, limite = 5),
            repository.gananciaPorMes(meses = 6),
        ) { resumen, top, meses -> ReportesUiState(p, resumen, top, meses) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportesUiState())

    fun elegirPeriodo(nuevo: Periodo) {
        periodo.value = nuevo
    }

    // Arma el reporte y lo escribe en el archivo que eligió el usuario.
    fun exportar(uri: Uri, formato: FormatoExport, rango: RangoExport) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    val app = MiNegocioApplication.instancia
                    val ahora = System.currentTimeMillis()
                    val desde = when (rango) {
                        RangoExport.SEMANA -> inicioDeSemana(ahora)
                        RangoExport.MES -> inicioDeMes(ahora)
                        RangoExport.ANIO -> inicioDeAnio(ahora)
                        RangoExport.TODO -> 0L
                    }
                    val hasta = inicioDelDiaSiguiente(ahora)
                    val hojas = ConstructorReporte(app.database).construir(desde, hasta)
                    val negocio = app.configuracionRepository.configuracion.value.nombreNegocio
                    val periodoTexto = if (rango == RangoExport.TODO) "Todo el historial"
                    else "${formatoFecha(desde)} al ${formatoFecha(ahora)}"
                    val salida = app.contentResolver.openOutputStream(uri, "wt") ?: error("sin salida")
                    salida.use {
                        when (formato) {
                            FormatoExport.PDF -> PdfReporte.escribir(negocio, "Reporte de ventas · $periodoTexto", hojas, it)
                            FormatoExport.EXCEL -> XlsxReporte.escribir(hojas, it)
                        }
                    }
                }
                Mensajero.mostrar("Reporte guardado")
            } catch (e: Exception) {
                Mensajero.mostrar("No se pudo guardar el reporte")
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { ReportesViewModel(MiNegocioApplication.instancia.reporteRepository) }
        }
    }
}
