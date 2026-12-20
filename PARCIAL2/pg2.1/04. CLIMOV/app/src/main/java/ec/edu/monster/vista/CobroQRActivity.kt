package ec.edu.monster.vista

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import ec.edu.monster.R
import ec.edu.monster.controlador.CobroQRControlador
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.modelo.CuentaBancoModelo
import ec.edu.monster.servicio.CompraRestService
import java.util.UUID

/**
 * Cobro con QR: lee un código de TicketPremium con la cámara (o se pega su contenido), muestra a quién se paga y
 * cuánto, lo paga desde una cuenta del banco y enseña el comprobante; si la compra es propia, también la cancela.
 *
 * @author Antonio Revilla
 */
class CobroQRActivity : ActividadBase() {

    companion object {
        /** Token del cobro que se abre; sin él, la pantalla empieza en el lector. */
        const val EXTRA_TOKEN = "token"
    }

    private lateinit var controlador: CobroQRControlador
    private var contenido by mutableStateOf("")
    private var datos by mutableStateOf<CobroQRControlador.Cobro?>(null)
    private var cuenta by mutableStateOf<CuentaBancoModelo?>(null)
    private var confirmarPago by mutableStateOf(false)
    private var confirmarCancelar by mutableStateOf(false)

    // Un intento de pago = una clave; si se repite la misma, el banco no debita dos veces
    private var claveIdempotencia = UUID.randomUUID().toString()

    // Lector de ZXing: abre la cámara (pide el permiso si hace falta) y devuelve el texto del QR
    private val escanear = registerForActivityResult(ScanContract()) { resultado ->
        val texto = resultado.contents
        if (texto == null) {
            mostrarMensaje("Lectura cancelada. Puedes leer una foto del código o pegar su contenido.", false)
        } else {
            contenido = texto
            controlador.leer(texto)
        }
    }

    // Una foto o captura del código, sin abrir la cámara
    private val elegirFoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            leerFoto(uri)
        }
    }

    override val pestana get() = ComprasActivity::class.java

    override fun crearControlador(): ControladorBase {
        controlador = CobroQRControlador(this, CompraRestService(), sesion)
        return controlador
    }

    override fun alIniciar() {
        intent.getStringExtra(EXTRA_TOKEN)?.let { controlador.cargar(it) }
    }

    fun mostrarCobro(c: CobroQRControlador.Cobro) {
        if (datos?.cobro?.token != c.cobro.token) {
            claveIdempotencia = UUID.randomUUID().toString()
        }
        datos = c
        cuenta = c.cuentas.firstOrNull { it.alcanza(c.cobro.importe) } ?: c.cuentas.firstOrNull()
    }

    /** Vuelve a consultar al regresar a la pantalla; mientras tanto no se pregunta por el cobro. */
    override fun onStart() {
        super.onStart()
        datos?.let { controlador.vigilar(it) }
    }

    override fun onStop() {
        if (::controlador.isInitialized) controlador.dejarDeVigilar()
        super.onStop()
    }

    private fun leerFoto(uri: Uri) {
        cargando = true
        Thread {
            val texto = runCatching { cargarFoto(uri)?.let { leerQR(it) } }.getOrNull()
            runOnUiThread {
                cargando = false
                if (texto == null) {
                    mostrarMensaje("No se encontró un código QR en esa imagen. Prueba con otra foto más nítida.", true)
                } else {
                    contenido = texto
                    controlador.leer(texto)
                }
            }
        }.start()
    }

    /** La foto reducida a un tamaño que ZXing lee rápido. */
    private fun cargarFoto(uri: Uri): Bitmap? {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
        var escala = 1
        while (maxOf(limites.outWidth, limites.outHeight) / escala > 1600) {
            escala *= 2
        }
        val opciones = BitmapFactory.Options().apply { inSampleSize = escala }
        return contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
    }

    private fun leerQR(foto: Bitmap): String? {
        val pixeles = IntArray(foto.width * foto.height)
        foto.getPixels(pixeles, 0, foto.width, 0, 0, foto.width, foto.height)
        val fuente = RGBLuminanceSource(foto.width, foto.height, pixeles)
        val lector = MultiFormatReader()
        for (binario in listOf(BinaryBitmap(HybridBinarizer(fuente)), BinaryBitmap(GlobalHistogramBinarizer(fuente)))) {
            try {
                return lector.decode(binario, mapOf(DecodeHintType.TRY_HARDER to true)).text
            } catch (_: NotFoundException) {
                lector.reset()
            }
        }
        return null
    }

    private fun abrirCamara() {
        escanear.launch(
            ScanOptions()
                .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                .setPrompt("Apunta la cámara al código QR de TicketPremium")
                .setBeepEnabled(false)
                .setOrientationLocked(false)
        )
    }

    @Composable
    override fun Pantalla() {
        Marco("Pago con QR", "El banco debita tu cuenta al instante", alVolver = { finish() }) {
            val d = datos
            if (d == null) {
                if (intent.getStringExtra(EXTRA_TOKEN) == null) Lector()
                return@Marco
            }
            Cobro(d)
            d.comprobante?.let { ComprobanteQR(it) }
            BotonSecundario("Leer otro código", {
                controlador.dejarDeVigilar()
                intent.removeExtra(EXTRA_TOKEN)
                datos = null
                contenido = ""
                mensaje = null
            }, habilitado = !cargando, icono = R.drawable.ic_camara)
        }
    }

    @Composable
    private fun Lector() {
        Tarjeta {
            Sobretitulo("Leer un código")
            Text("Escanea el código QR de una compra de TicketPremium, tuya o de otra persona.", color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(Espacio.m))
            BotonPrimario("Escanear con la cámara", { abrirCamara() }, cargando = cargando, icono = R.drawable.ic_camara)
            Spacer(Modifier.height(Espacio.xs))
            BotonSecundario("Leer una foto", { elegirFoto.launch("image/*") }, habilitado = !cargando,
                icono = R.drawable.ic_qr)
            Spacer(Modifier.height(Espacio.m))
            CampoTexto("O pega el contenido del código", contenido, { contenido = it }, marcador = "http://…/PagoQR/…",
                accionTeclado = ImeAction.Done, alConfirmar = { controlador.leer(contenido) }, habilitado = !cargando)
            Spacer(Modifier.height(Espacio.xs))
            BotonSecundario("Buscar el cobro", { controlador.leer(contenido) }, habilitado = !cargando,
                icono = R.drawable.ic_qr)
        }
    }

    @Composable
    private fun Cobro(d: CobroQRControlador.Cobro) {
        val c = d.cobro
        Tarjeta {
            Sobretitulo("Cobro de ${Formato.valorO(c.beneficiario)}")
            Text(Formato.importe(c.importe), color = Bosque, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(Espacio.xs))
            Row {
                when {
                    c.isPagado -> Chip("Pagado", ExitoFondo, ExitoTexto, icono = R.drawable.ic_exito)
                    c.isPendiente -> Chip("Pendiente", AdvertenciaFondo, AdvertenciaTexto, icono = R.drawable.ic_advertencia)
                    else -> Chip(if (c.estado == "VENCIDO") "Vencido" else "Anulado", VerdeSuave, TextoSecundario)
                }
            }
            Spacer(Modifier.height(Espacio.xs))
            FilaDato("Factura", Formato.valorO(c.factura))
            FilaDato("Cliente", Formato.valorO(c.cliente))
            FilaDato("Concepto", Formato.valorO(c.concepto))
            if (c.isPendiente) {
                FilaVence("Tiempo para pagar", c.fechaVencimiento) { controlador.cargar(c.token) }
                Pago(d)
            } else if (!c.isPagado) {
                Spacer(Modifier.height(Espacio.xs))
                Alerta("Este código ya no se puede pagar: la compra se anuló y los asientos quedaron libres.", true)
            }
            if (d.propia) {
                Spacer(Modifier.height(Espacio.xs))
                BotonSecundario("Ver la factura", {
                    ir(FacturaActivity::class.java) { putExtra(FacturaActivity.EXTRA_NUMERO, c.factura) }
                }, habilitado = !cargando, icono = R.drawable.ic_factura)
                if (c.isPendiente) {
                    Spacer(Modifier.height(Espacio.xs))
                    BotonPeligro("Cancelar la compra", { confirmarCancelar = true }, Modifier.fillMaxWidth(),
                        icono = R.drawable.ic_borrar, habilitado = !cargando)
                }
            }
        }
        if (c.isPendiente) {
            Tarjeta {
                Sobretitulo("Código QR")
                Spacer(Modifier.height(Espacio.xs))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { ImagenQR(d.imagen) }
                Text("También se puede pagar desde otro equipo: escanéalo con el celular o con el cliente web. " +
                    "Esta pantalla se actualiza sola cuando se pague.",
                    color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(Espacio.s))
                BotonSecundario("Actualizar estado", { controlador.cargar(c.token) }, habilitado = !cargando,
                    icono = R.drawable.ic_conversion)
            }
        }
        if (confirmarCancelar) {
            DialogoConfirmacion(
                titulo = "¿Cancelar la compra?",
                filas = listOf("Factura" to Formato.valorO(c.factura), "Asientos" to "Quedan libres"),
                textoConfirmar = "Cancelar compra",
                alConfirmar = {
                    confirmarCancelar = false
                    controlador.cancelar(c.token)
                },
                alCancelar = { confirmarCancelar = false }
            )
        }
    }

    /** Cuenta que se debita y el botón de pagar, mientras el cobro sigue pendiente. */
    @Composable
    private fun Pago(d: CobroQRControlador.Cobro) {
        val c = d.cobro
        Spacer(Modifier.height(Espacio.s))
        if (d.cuentas.isEmpty()) {
            Alerta("No tienes cuentas en el banco. Muestra el código para que lo pague otra persona.", true)
            return
        }
        val alcanza = cuenta?.alcanza(c.importe) == true
        ElegirCuenta(d.cuentas, cuenta, alcanza, !cargando) { cuenta = it }
        Spacer(Modifier.height(Espacio.s))
        if (alcanza) {
            BotonPrimario("Pagar ${Formato.importe(c.importe)}", { confirmarPago = true }, cargando = cargando,
                icono = R.drawable.ic_qr)
        }
        if (confirmarPago) {
            DialogoConfirmacion(
                titulo = "¿Pagar este código?",
                filas = listOf("Paga a" to Formato.valorO(c.beneficiario),
                    "Desde la cuenta" to Formato.valorO(cuenta?.numCuenta), "Importe" to Formato.importe(c.importe)),
                textoConfirmar = "Pagar",
                alConfirmar = {
                    confirmarPago = false
                    controlador.pagar(c.token, cuenta, claveIdempotencia)
                },
                alCancelar = { confirmarPago = false }
            )
        }
    }
}
