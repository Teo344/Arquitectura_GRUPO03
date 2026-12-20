package ec.edu.monster.vista

import ec.edu.monster.servicio.ConversionRestService
import ec.edu.monster.modelo.MonedaModelo
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import ec.edu.monster.R
import ec.edu.monster.controlador.CompraControlador
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.modelo.FacturaModelo
import ec.edu.monster.servicio.CompraRestService

/**
 * Detalle de una factura: cliente, boletos con quién se sienta, totales y, si fue a crédito, la
 * tabla de amortización del banco.
 *
 * @author Antonio Revilla
 */
class FacturaActivity : ActividadBase() {

    companion object {
        const val EXTRA_NUMERO = "numero"
        const val EXTRA_MENSAJE = "mensaje"
    }

    private lateinit var controlador: CompraControlador
    private var factura by mutableStateOf<FacturaModelo?>(null)
    private var monedas by mutableStateOf<List<MonedaModelo>>(emptyList())
    private var moneda by mutableStateOf<String?>(null)

    override val pestana get() = if (sesion.isAdmin && intent.getBooleanExtra(EXTRA_DESDE_ADMIN, false))
        AdminActivity::class.java else ComprasActivity::class.java

    override fun crearControlador(): ControladorBase {
        controlador = CompraControlador(CompraRestService(), ConversionRestService(), sesion)
        return controlador
    }

    override fun alIniciar() = controlador.cargarMonedas(this)

    fun mostrarMonedas(lista: List<MonedaModelo>) {
        monedas = lista
        ver()
    }

    private fun ver() = controlador.ver(this, intent.getStringExtra(EXTRA_NUMERO) ?: "", moneda)

    fun mostrarFactura(f: FacturaModelo) {
        factura = f
        intent.getStringExtra(EXTRA_MENSAJE)?.let {
            mostrarMensaje(it, false)
            intent.removeExtra(EXTRA_MENSAJE)
        }
    }

    @Composable
    override fun Pantalla() {
        val f = factura
        Marco("Factura", "Detalle de la compra", alVolver = { finish() }) {
            if (f == null) return@Marco
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(R.drawable.ic_factura, VerdeSuave, VerdeAccion)
                    Spacer(Modifier.width(Espacio.s))
                    Column(Modifier.weight(1f)) {
                        Text(f.numero, color = Texto, style = MaterialTheme.typography.titleLarge)
                        Text(Formato.fecha(f.fecha), color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(Espacio.s))
                Row {
                    if (f.isConCredito) Chip("Crédito directo · ${f.numCuotas} cuotas", Lavanda, LavandaTexto,
                        icono = R.drawable.ic_tarjeta)
                    else if (f.isQr) Chip("Pago con QR", VerdePastel, Bosque, icono = R.drawable.ic_qr)
                    else Chip("Efectivo", Durazno, DuraznoTexto, icono = R.drawable.ic_efectivo)
                }
                Spacer(Modifier.height(Espacio.xs))
                Row { ChipFactura(f) }
                Spacer(Modifier.height(Espacio.xs))
                FilaDato("Cliente", Formato.valorO(f.cliente))
                FilaDato("Cédula", Formato.valorO(f.cedula))
                if (f.cedulaVendedor != null) FilaDato("Vendido por", f.cedulaVendedor)
                if (f.isPendiente && f.tokenQR != null) {
                    Spacer(Modifier.height(Espacio.s))
                    Alerta("Falta pagar el código QR; si el tiempo termina, la compra se anula.", true)
                    f.venceQR?.let { v -> FilaVence("Tiempo para pagar", v) { ver() } }
                    Spacer(Modifier.height(Espacio.s))
                    BotonPrimario("Pagar ahora", {
                        ir(CobroQRActivity::class.java) { putExtra(CobroQRActivity.EXTRA_TOKEN, f.tokenQR) }
                    }, cargando = cargando, icono = R.drawable.ic_qr)
                }
                f.aviso?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(Espacio.s))
                    Alerta(it, false)
                }
            }
            Tarjeta {
                Sobretitulo("Boletos")
                Spacer(Modifier.height(Espacio.xs))
                f.detalles.forEach { d ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(Formato.valorO(d.partido), color = Texto, style = MaterialTheme.typography.labelLarge)
                            Text("${Formato.fecha(d.fechaPartido)} · ${Formato.valorO(d.localidad)} · Fila ${d.fila}, " +
                                "asiento ${d.numero}", color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                            Text("Se sienta: ${Formato.valorO(d.asistente)} · ${Formato.valorO(d.cedulaAsistente)}", color = VerdeHover,
                                style = MaterialTheme.typography.bodySmall)
                        }
                        Text(Formato.importe(d.precioUnitario), color = Bosque, style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(Espacio.s))
                }
                LineaDivisoria()
                FilaDato("Subtotal", Formato.importe(f.subtotal))
                FilaDato("Descuento efectivo (12 %)", "− ${Formato.importe(f.descuento)}")
                FilaDato("IVA (15 %)", Formato.importe(f.iva))
                FilaDato("Total", Formato.importe(f.total), destacado = true)
                TotalEnMoneda(monedas, moneda, f.conversion, !cargando) {
                    moneda = it
                    ver()
                }
            }
            f.pagoQR?.let { ComprobanteQR(it) }
            if (f.isConCredito && f.cuotas.isNotEmpty()) {
                Tarjeta {
                    Sobretitulo("Tabla de amortización")
                    Spacer(Modifier.height(Espacio.xs))
                    TablaAmortizacion(f.cuotas)
                }
            }
        }
    }
}

/** La factura se abrió desde la administración (ventas o plano). */
const val EXTRA_DESDE_ADMIN = "desdeAdmin"
