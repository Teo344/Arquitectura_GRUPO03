package ec.edu.monster.vista

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import ec.edu.monster.R
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.PagoQRControlador
import ec.edu.monster.modelo.CuentaModelo
import ec.edu.monster.modelo.PagoModelo
import ec.edu.monster.modelo.PagoQRModelo
import ec.edu.monster.modelo.QRValidadoModelo
import ec.edu.monster.servicio.CuentaSoapService
import ec.edu.monster.servicio.PagoQRSoapService

/**
 * Pago con QR (RF-15 y RF-16) en tres pasos: 1) escanear el QR con la cámara (ZXing) o pegar su
 * contenido; 2) elegir la cuenta y el importe; 3) confirmar. Al terminar muestra el comprobante.
 * Si la comunicación falla al pagar, "Reintentar pago" envía la misma clave de idempotencia.
 */
class PagoQRActivity : ActividadBase() {

    private lateinit var controlador: PagoQRControlador
    private var contenido by mutableStateOf("")
    private var validado by mutableStateOf<QRValidadoModelo?>(null)
    private var cuentasPropias by mutableStateOf<List<CuentaModelo>>(emptyList())
    private var cuenta by mutableStateOf<CuentaModelo?>(null)
    private var importe by mutableStateOf("")
    private var porConfirmar by mutableStateOf<PagoQRModelo?>(null)
    private var porReintentar by mutableStateOf<PagoQRModelo?>(null)
    private var comprobante by mutableStateOf<PagoModelo?>(null)

    // Lector de ZXing: abre la cámara (pide el permiso si hace falta) y devuelve el texto del QR
    private val escanear = registerForActivityResult(ScanContract()) { resultado ->
        val texto = resultado.contents
        if (texto == null) {
            mostrarMensaje("Lectura cancelada. Puedes pegar el contenido del QR.", false)
        } else {
            contenido = texto
            controlador.validar(texto)
        }
    }

    override fun crearControlador(): ControladorBase {
        controlador = PagoQRControlador(this, PagoQRSoapService(), CuentaSoapService(), sesion)
        return controlador
    }

    // ---- Métodos que usa el controlador ----

    fun mostrarComercio(resultado: QRValidadoModelo) {
        validado = resultado
        comprobante = null
        porReintentar = null
    }

    fun mostrarCuentasPropias(lista: List<CuentaModelo>) {
        cuentasPropias = lista
        val moneda = validado?.establecimiento?.moneda
        cuenta = lista.firstOrNull { it.moneda == moneda } ?: lista.firstOrNull()
        if (lista.isEmpty()) {
            mostrarMensaje("No tienes cuentas activas para pagar.", true)
        }
    }

    fun pedirConfirmacion(pago: PagoQRModelo) {
        mensaje = null
        porConfirmar = pago
    }

    fun permitirReintento(pago: PagoQRModelo, texto: String) {
        porReintentar = pago
        mostrarMensaje(texto, true)
    }

    fun mostrarComprobante(pago: PagoModelo) {
        comprobante = pago
        porReintentar = null
        validado = null
        importe = ""
        contenido = ""
    }

    private fun abrirCamara() {
        escanear.launch(
            ScanOptions()
                .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                .setPrompt("Apunta la cámara al código QR del comercio")
                .setBeepEnabled(false)
                .setOrientationLocked(false)
        )
    }

    private fun empezarDeNuevo() {
        controlador.empezarDeNuevo()
        validado = null
        comprobante = null
        porReintentar = null
        importe = ""
        contenido = ""
        mensaje = null
    }

    // ---- Interfaz ----

    @Composable
    override fun Pantalla() {
        PantallaBase("Pagar con QR", "Paga en comercios desde tus cuentas", alVolver = { finish() }) { _ ->
            ContenidoCentrado(Ancho.FORMULARIO) {
                val pago = comprobante
                if (pago != null) {
                    Comprobante(pago)
                } else {
                    Tarjeta {
                        PasosFlujo(listOf("Leer el QR", "Datos del pago", "Confirmar"),
                            actual = if (validado == null) 1 else if (porConfirmar == null) 2 else 3)
                        Spacer(Modifier.height(Espacio.m))
                        LineaDivisoria()
                        Spacer(Modifier.height(Espacio.m))
                        if (validado == null) PasoLeer() else PasoDatos()
                        MensajeActual()
                        porReintentar?.let { pendiente ->
                            Spacer(Modifier.height(Espacio.m))
                            BotonPrimario("Reintentar pago", {
                                // Si vuelve a fallar la comunicación, el controlador lo vuelve a ofrecer
                                porReintentar = null
                                controlador.pagar(pendiente)
                            }, cargando = cargando,
                                icono = R.drawable.ic_qr)
                        }
                    }
                    validado?.let { Comercio(it) }
                }
            }
        }

        porConfirmar?.let { pago ->
            DialogoConfirmacion(
                titulo = "Confirmar pago con QR",
                filas = listOf(
                    "Comercio" to (pago.establecimiento.nombre ?: "-"),
                    "Cuenta del comercio" to (pago.establecimiento.cuentaReceptora ?: "-"),
                    "Cuenta de origen" to pago.cuentaOrigen,
                    "Importe" to "${formatoImporte(pago.importe)} ${pago.establecimiento.moneda ?: ""}"
                ),
                textoConfirmar = "Pagar",
                alConfirmar = {
                    porConfirmar = null
                    porReintentar = null
                    controlador.pagar(pago)
                },
                alCancelar = { porConfirmar = null }
            )
        }
    }

    @Composable
    private fun PasoLeer() {
        Text("Lee el código QR del comercio", color = Texto, style = MaterialTheme.typography.titleLarge)
        Text("Apunta la cámara al código. Se valida solo al leerlo.", color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(Espacio.m))
        BotonPrimario("Escanear con la cámara", { abrirCamara() }, cargando = cargando, icono = R.drawable.ic_camara)
        Spacer(Modifier.height(Espacio.l))
        Text("o pega el código", color = TextoSecundario, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(Espacio.xs))
        CampoTexto("Contenido del QR o token", contenido, { contenido = it },
            ayuda = "Pegue el contenido del QR (EUREKABANK|PAY|...) o su token.", marcador = "EUREKABANK|PAY|...",
            accionTeclado = ImeAction.Done, alConfirmar = { controlador.validar(contenido) }, habilitado = !cargando)
        Spacer(Modifier.height(Espacio.m))
        BotonSecundario("Validar código", { controlador.validar(contenido) }, habilitado = !cargando,
            icono = R.drawable.ic_exito)
    }

    @Composable
    private fun PasoDatos() {
        val comercio = validado?.establecimiento ?: return
        Text("¿Cuánto vas a pagar?", color = Texto, style = MaterialTheme.typography.titleLarge)
        Text("Pagas a ${comercio.nombre} en ${comercio.moneda}.", color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(Espacio.m))
        CampoLista(
            etiqueta = "Pagar desde la cuenta",
            opciones = cuentasPropias,
            seleccionada = cuenta,
            texto = { "${it.codigo} · ${it.moneda} · saldo ${formatoImporte(it.saldo)}" },
            alSeleccionar = { cuenta = it },
            ayuda = "Debe ser de la misma moneda que el comercio (${comercio.moneda})",
            habilitado = !cargando
        )
        Spacer(Modifier.height(Espacio.m))
        CampoTexto("Importe (${comercio.moneda})", importe, { importe = it },
            ayuda = "Mayor que cero y con máximo dos decimales", marcador = "25.50",
            tipoTeclado = KeyboardType.Decimal, accionTeclado = ImeAction.Done,
            alConfirmar = { controlador.preparar(validado, cuenta?.codigo, importe) }, habilitado = !cargando)
        Spacer(Modifier.height(Espacio.l))
        BotonPrimario("Revisar y pagar", { controlador.preparar(validado, cuenta?.codigo, importe) },
            cargando = cargando, icono = R.drawable.ic_qr)
        BotonTexto("Leer otro código QR", { empezarDeNuevo() }, habilitado = !cargando)
    }

    @Composable
    private fun Comercio(datos: QRValidadoModelo) {
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoEnCaja(R.drawable.ic_exito, ExitoFondo, ExitoRelleno)
                Spacer(Modifier.width(Espacio.s))
                Column {
                    Sobretitulo("Código válido", color = ExitoTexto)
                    Text(datos.establecimiento.nombre ?: "-", color = Texto, style = MaterialTheme.typography.titleLarge)
                }
            }
            Spacer(Modifier.height(Espacio.s))
            LineaDivisoria()
            FilaDato("RUC", datos.establecimiento.ruc ?: "-")
            FilaDato("Dirección", datos.establecimiento.direccion ?: "-")
            FilaDato("Cuenta del comercio", datos.establecimiento.cuentaReceptora ?: "-")
            FilaDato("QR válido hasta", fechaLegible(datos.qr.fechaExpiracion))
        }
    }

    @Composable
    private fun Comprobante(pago: PagoModelo) {
        TarjetaResultado(pago.nombreEstablecimiento ?: "Pago realizado", filasComprobante(pago),
            sobretitulo = "Pago realizado")
        Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
            BotonSecundario("Nuevo pago", { empezarDeNuevo() }, Modifier.weight(1f), icono = R.drawable.ic_qr)
            BotonSecundario("Mis pagos", {
                MenuActivity.abrir(this@PagoQRActivity, PagosActivity::class.java, sesion)
            }, Modifier.weight(1f), icono = R.drawable.ic_historial)
        }
    }
}

/** Filas del comprobante de un pago con QR (RF-17); la primera es la destacada. */
fun filasComprobante(pago: PagoModelo): List<Pair<String, String>> = listOf(
    "Importe pagado" to "${formatoImporte(pago.importe)} ${pago.moneda ?: ""}",
    "Referencia" to (pago.referencia ?: "-"),
    "Fecha" to fechaLegible(pago.fechaPago),
    "Estado" to (pago.estado ?: "-"),
    "Cliente" to (pago.cliente ?: "-"),
    "Cuenta de origen" to (pago.cuentaOrigen ?: "-"),
    "Comercio" to (pago.nombreEstablecimiento ?: "-"),
    "Cuenta del comercio" to (pago.cuentaDestino ?: "-"),
    "Movimiento de débito" to "N.º ${pago.movDebito ?: "-"}",
    "Movimiento de crédito" to "N.º ${pago.movCredito ?: "-"}"
)
