package ec.edu.monster.vista

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import ec.edu.monster.R
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.PagosControlador
import ec.edu.monster.modelo.PagoModelo
import ec.edu.monster.servicio.PagoQRRestService

/**
 * Historial de pagos con QR (RF-18) y comprobante por referencia (RF-17). Tocar un pago del
 * historial abre su comprobante.
 */
class PagosActivity : ActividadBase() {

    companion object {
        const val EXTRA_COMPROBANTE = "comprobante"
    }

    private enum class Modo(val etiqueta: String, val icono: Int) {
        HISTORIAL("Mis pagos", R.drawable.ic_historial),
        COMPROBANTE("Comprobante", R.drawable.ic_movimientos)
    }

    private lateinit var controlador: PagosControlador
    private var modo by mutableStateOf(Modo.HISTORIAL)
    private var pagos by mutableStateOf<List<PagoModelo>?>(null)
    private var referencia by mutableStateOf("")
    private var comprobante by mutableStateOf<PagoModelo?>(null)

    override fun crearControlador(): ControladorBase {
        controlador = PagosControlador(this, PagoQRRestService(), sesion)
        if (intent.getBooleanExtra(EXTRA_COMPROBANTE, false)) {
            modo = Modo.COMPROBANTE
        }
        return controlador
    }

    override fun alIniciar() {
        controlador.cargarHistorial()
    }

    fun mostrarHistorial(lista: List<PagoModelo>) {
        pagos = lista
    }

    fun mostrarComprobante(pago: PagoModelo) {
        comprobante = pago
        referencia = pago.referencia ?: referencia
        modo = Modo.COMPROBANTE
    }

    @Composable
    override fun Pantalla() {
        PantallaBase("Pagos con QR", "Historial y comprobantes", alVolver = { finish() }) { _ ->
            ContenidoCentrado(Ancho.FORMULARIO) {
                SelectorSegmentado(Modo.entries, modo, {
                    modo = it
                    mensaje = null
                }, { it.etiqueta }, icono = { it.icono }, habilitado = !cargando)
                if (modo == Modo.HISTORIAL) Historial() else Busqueda()
            }
        }
    }

    @Composable
    private fun Historial() {
        val lista = pagos
        MensajeActual()
        when {
            lista == null && cargando -> EstadoVacio(R.drawable.ic_historial, "Cargando tus pagos",
                "Un momento, estamos consultando al banco.")
            lista == null -> BotonPrimario("Volver a cargar", { controlador.cargarHistorial() }, icono = R.drawable.ic_historial)
            lista.isEmpty() -> EstadoVacio(R.drawable.ic_historial, "Todavía no tienes pagos",
                "Cuando pagues con un código QR, tus pagos aparecerán aquí.")
            else -> Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Sobretitulo("Pagos con QR")
                        Text("Del más reciente al más antiguo", color = Texto, style = MaterialTheme.typography.titleLarge)
                    }
                    Chip("${lista.size} pagos", AzulSuave, AzulHover)
                }
                Text("Toca un pago para ver su comprobante.", color = TextoSecundario,
                    style = MaterialTheme.typography.bodySmall)
                lista.forEachIndexed { i, pago ->
                    if (i > 0) LineaDivisoria()
                    ItemPago(pago, ingreso = false, alPulsar = { controlador.consultarComprobante(pago.referencia) })
                }
            }
        }
    }

    @Composable
    private fun Busqueda() {
        Tarjeta {
            Sobretitulo("Buscar")
            Text("Ver un comprobante", color = Texto, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(Espacio.m))
            CampoTexto("Referencia", referencia, { referencia = it.uppercase() },
                ayuda = "Está en tu historial de pagos", marcador = "PQR-20261130-ABC123",
                accionTeclado = ImeAction.Done, alConfirmar = { controlador.consultarComprobante(referencia) },
                habilitado = !cargando)
            Spacer(Modifier.height(Espacio.l))
            BotonPrimario("Buscar comprobante", { controlador.consultarComprobante(referencia) }, cargando = cargando,
                icono = R.drawable.ic_movimientos)
            MensajeActual()
        }
        val pago = comprobante
        if (pago == null) {
            EstadoVacio(R.drawable.ic_movimientos, "Sin comprobante",
                "Escribe la referencia de un pago o tócalo en tu historial.")
        } else {
            TarjetaResultado(pago.nombreEstablecimiento ?: "Pago", filasComprobante(pago),
                sobretitulo = "Pago ${(pago.estado ?: "").lowercase()}")
            Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
                BotonSecundario("Volver al historial", { modo = Modo.HISTORIAL }, Modifier.weight(1f),
                    icono = R.drawable.ic_historial)
            }
        }
    }
}
