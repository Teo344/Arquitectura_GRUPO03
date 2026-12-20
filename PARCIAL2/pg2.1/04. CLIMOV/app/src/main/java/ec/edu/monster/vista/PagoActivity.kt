package ec.edu.monster.vista

import androidx.compose.ui.text.input.KeyboardType
import ec.edu.monster.servicio.ConversionRestService
import ec.edu.monster.modelo.MonedaModelo
import ec.edu.monster.modelo.AsistenteModelo
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import ec.edu.monster.R
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.PagoControlador
import ec.edu.monster.modelo.CotizacionModelo
import ec.edu.monster.modelo.FacturaModelo
import ec.edu.monster.servicio.CompraRestService

/**
 * Paso 4 · Funcionalidad 3: forma de pago (efectivo con 12 % de descuento o crédito directo de 3 a 18
 * cuotas), totales con IVA, evaluación del banco, tabla de amortización y confirmación de la compra. Con QR la factura queda
 * pendiente y se abre su código para pagarla.
 *
 * @author Antonio Revilla
 */
class PagoActivity : ActividadBase() {

    companion object {
        const val EXTRA_ASISTENTES = "asistentes"
    }

    private lateinit var controlador: PagoControlador
    private lateinit var asistentes: HashMap<String, AsistenteModelo>
    private var formaPago by mutableStateOf(PagoControlador.EFECTIVO)
    private var cuotas by mutableIntStateOf(6)
    private var cotizacion by mutableStateOf<CotizacionModelo?>(null)
    private var confirmando by mutableStateOf(false)
    private var monedas by mutableStateOf<List<MonedaModelo>>(emptyList())
    private var moneda by mutableStateOf<String?>(null)
    // Solo el administrador: cédula escrita y la que ya se usó en la cotización
    private var cedulaCliente by mutableStateOf("")
    private var comprador by mutableStateOf("")

    override val pestana get() = CarritoActivity::class.java

    override fun crearControlador(): ControladorBase {
        @Suppress("UNCHECKED_CAST")
        asistentes = (IntentCompat.getSerializableExtra(intent, EXTRA_ASISTENTES, HashMap::class.java)
            as? HashMap<String, AsistenteModelo>) ?: HashMap()
        controlador = PagoControlador(this, CompraRestService(), ConversionRestService(), sesion)
        return controlador
    }

    override fun alIniciar() = controlador.cargarMonedas()

    fun mostrarMonedas(lista: List<MonedaModelo>) {
        monedas = lista
        cotizar()
    }

    private fun cotizar() = controlador.cotizar(formaPago, cuotas, comprador, moneda)

    fun mostrarCotizacion(c: CotizacionModelo) {
        cotizacion = c
    }

    private fun volverAlCarrito() {
        ir(CarritoActivity::class.java) { putExtra(EXTRA_ASISTENTES, asistentes) }
    }

    /** La factura quedó pendiente: se pasa a su código QR para pagarla. */
    fun abrirCobroQR(token: String) {
        ir(CobroQRActivity::class.java) { putExtra(CobroQRActivity.EXTRA_TOKEN, token) }
    }

    fun abrirFactura(factura: FacturaModelo) {
        ir(FacturaActivity::class.java) {
            putExtra(FacturaActivity.EXTRA_NUMERO, factura.numero)
            putExtra(FacturaActivity.EXTRA_MENSAJE, "Compra realizada. Factura N.º ${factura.numero}.")
        }
    }

    @Composable
    override fun Pantalla() {
        Marco("Pago", "Paso 4 · Pago", alVolver = { volverAlCarrito() }) {
            PasosCompra(4)
            Text("Elige cómo pagar. Los totales incluyen el IVA.", color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium)
            if (sesion.isAdmin) VenderACliente()
            Sobretitulo("Forma de pago")
            OpcionPago(PagoControlador.EFECTIVO, "Efectivo", "12 % de descuento sobre el subtotal.",
                R.drawable.ic_efectivo)
            OpcionPago(PagoControlador.CREDITO, "Crédito directo",
                "De 3 a 18 cuotas fijas con el banco (16,5 % anual).", R.drawable.ic_tarjeta)
            OpcionPago(PagoControlador.QR, "Pago con QR", "Te damos un código para pagar desde tu cuenta del banco.",
                R.drawable.ic_qr)
            if (formaPago == PagoControlador.CREDITO) {
                CampoLista(
                    etiqueta = "Número de cuotas mensuales",
                    opciones = (3..18).toList(),
                    seleccionada = cuotas,
                    texto = { "$it cuotas" },
                    alSeleccionar = {
                        cuotas = it
                        cotizar()
                    },
                    habilitado = !cargando
                )
            }
            cotizacion?.let { c ->
                if (c.isCredito) Evaluacion(c)
                if (c.isQr) Tarjeta {
                    Aviso("Tienes 15 minutos para pagar",
                        "Al confirmar se apartan tus asientos y se genera el código QR. Si no se paga, la compra se anula.")
                }
                Tarjeta {
                    Sobretitulo("Tu compra")
                    Text("A nombre de ${Formato.valorO(c.cliente)} · ${Formato.valorO(c.cedulaCliente)}",
                        color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(Espacio.xs))
                    c.items.forEach { item ->
                        FilaDato(
                            "${Formato.valorO(item.partido)}\n${item.asiento.localidad} · ${item.asiento.etiqueta} · " +
                                Formato.valorO(asistentes[item.asiento.codigo]?.nombre),
                            Formato.importe(item.precio)
                        )
                    }
                    LineaDivisoria()
                    FilaDato("Subtotal", Formato.importe(c.subtotal))
                    FilaDato("Descuento efectivo (12 %)", "− ${Formato.importe(c.descuento)}")
                    FilaDato("IVA (15 %)", Formato.importe(c.iva))
                    FilaDato("Total", Formato.importe(c.total), destacado = true)
                    TotalEnMoneda(monedas, moneda, c.conversion, !cargando) {
                        moneda = it
                        cotizar()
                    }
                    Spacer(Modifier.height(Espacio.m))
                    if (c.isPagable) {
                        BotonPrimario(if (c.isQr) "Generar código QR" else "Pagar ${Formato.importe(c.total)}", { confirmando = true }, cargando = cargando,
                            icono = if (c.isCredito) R.drawable.ic_tarjeta else if (c.isQr) R.drawable.ic_qr
                            else R.drawable.ic_efectivo)
                    } else {
                        BotonSecundario("No se puede pagar con crédito", {}, habilitado = false)
                    }
                    Spacer(Modifier.height(Espacio.xs))
                    BotonSecundario("Volver al carrito", { volverAlCarrito() }, icono = R.drawable.ic_volver)
                }
                if (confirmando) {
                    DialogoConfirmacion(
                        titulo = "¿Confirmas la compra?",
                        filas = buildList {
                            add("Forma de pago" to if (c.isCredito) "Crédito directo · $cuotas cuotas"
                                else if (c.isQr) "Pago con QR" else "Efectivo")
                            if (comprador.isNotEmpty()) add("Cliente" to Formato.valorO(c.cliente))
                            add("Boletos" to "${c.items.size}")
                            add("Total" to Formato.importe(c.total))
                        },
                        textoConfirmar = if (c.isQr) "Generar código" else "Pagar",
                        alConfirmar = {
                            confirmando = false
                            controlador.comprar(formaPago, cuotas, asistentes, comprador)
                        },
                        alCancelar = { confirmando = false }
                    )
                }
            }
        }
    }

    @Composable
    private fun OpcionPago(valor: String, titulo: String, descripcion: String, icono: Int) {
        val elegida = formaPago == valor
        Surface(
            onClick = {
                if (!elegida) {
                    formaPago = valor
                    cotizacion = null
                    cotizar()
                }
            },
            enabled = !cargando,
            shape = RoundedCornerShape(22.dp),
            color = if (elegida) VerdeSuave else Blanco,
            border = BorderStroke(if (elegida) 2.dp else 1.dp, if (elegida) VerdeAccion else Divisor)
        ) {
            Row(Modifier.padding(Espacio.m), horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
                IconoEnCaja(icono, if (elegida) VerdeAccion else VerdeSuave, if (elegida) Blanco else VerdeAccion)
                Column(Modifier.weight(1f)) {
                    Text(titulo, color = Texto, style = MaterialTheme.typography.titleLarge)
                    Text(descripcion, color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }

    /** El administrador puede vender a un cliente registrado; vacío, la compra es suya. */
    @Composable
    private fun VenderACliente() {
        Tarjeta {
            CampoTexto("Vender a un cliente", cedulaCliente, { cedulaCliente = it }, marcador = "Cédula del cliente",
                ayuda = "Déjala vacía si la compra es tuya.", tipoTeclado = KeyboardType.Number,
                accionTeclado = ImeAction.Done, alConfirmar = { aplicarCliente() }, habilitado = !cargando)
            Spacer(Modifier.height(Espacio.s))
            BotonSecundario("Usar este cliente", { aplicarCliente() }, habilitado = !cargando,
                icono = R.drawable.ic_usuario)
        }
    }

    private fun aplicarCliente() {
        comprador = cedulaCliente.trim()
        cotizacion = null
        cotizar()
    }

    /** Respuesta del banco: crédito aprobable con su tabla, o el motivo por el que no se puede. */
    @Composable
    private fun Evaluacion(c: CotizacionModelo) {
        Tarjeta {
            when {
                c.sujetoCredito != true -> Aviso("No eres sujeto de crédito",
                    "El banco indica: ${Formato.valorO(c.motivos)}. Puedes pagar en efectivo.")
                !c.isCreditoAprobable -> Aviso("El total supera tu monto máximo",
                    "Tu monto máximo de crédito es ${Formato.importe(c.montoMaximo)}. Quita asientos o paga en efectivo.")
                else -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
                        IconoEnCaja(R.drawable.ic_exito, ExitoFondo, ExitoRelleno)
                        Column {
                            Text("Crédito aprobable", color = Texto, style = MaterialTheme.typography.titleLarge)
                            Text("Monto máximo: ${Formato.importe(c.montoMaximo)}", color = TextoSecundario,
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    if (c.cuotas.isNotEmpty()) {
                        Spacer(Modifier.height(Espacio.xs))
                        Row {
                            Chip("${c.numCuotas} cuotas de ${Formato.importe(c.cuotas[0].valorCuota)}", VerdePastel, Bosque)
                        }
                    }
                    Spacer(Modifier.height(Espacio.m))
                    Text("Tabla de amortización", color = Texto, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(Espacio.xs))
                    TablaAmortizacion(c.cuotas)
                }
            }
        }
    }

    @Composable
    private fun Aviso(titulo: String, texto: String) {
        Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
            IconoEnCaja(R.drawable.ic_advertencia, AdvertenciaFondo, AdvertenciaRelleno)
            Column {
                Text(titulo, color = Texto, style = MaterialTheme.typography.titleLarge)
                Text(texto, color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
