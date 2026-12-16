package ec.edu.monster.vista

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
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
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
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
 * Pago con QR (RF-15 y RF-16) en tres pasos: 1) leer el QR con la cámara, desde una foto o
 * pegando su contenido; 2) elegir la cuenta y el importe; 3) confirmar. Al terminar muestra el
 * comprobante. Si la comunicación falla al pagar, "Reintentar pago" envía la misma clave de
 * idempotencia.
 */
class PagoQRActivity : ActividadBase() {

    private lateinit var controlador: PagoQRControlador
    private var contenido by mutableStateOf("")
    private var estadoLector by mutableStateOf<String?>(null)
    private var leyendoFoto by mutableStateOf(false)
    private var validado by mutableStateOf<QRValidadoModelo?>(null)
    private var cuentasPropias by mutableStateOf<List<CuentaModelo>>(emptyList())
    private var cuenta by mutableStateOf<CuentaModelo?>(null)
    private var importe by mutableStateOf("")
    private var porConfirmar by mutableStateOf<PagoQRModelo?>(null)
    private var porReintentar by mutableStateOf<PagoQRModelo?>(null)
    private var comprobante by mutableStateOf<PagoModelo?>(null)

    // Lector de ZXing: abre la cámara (pide el permiso si hace falta) y devuelve el texto del QR
    private val escanear = registerForActivityResult(ScanContract()) { resultado ->
        val texto = resultado.contents?.trim()
        if (texto.isNullOrEmpty()) {
            estadoLector = null
            mostrarMensaje("Lectura cancelada. Puedes leer una foto del QR o pegar el contenido.", false)
        } else {
            contenido = texto
            estadoLector = "Código QR leído. Consultando cobro..."
            controlador.validar(texto)
        }
    }

    // Selector de foto o imagen de la galería para decodificar el QR sin abrir la cámara
    private val seleccionarFoto = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            decodificarFoto(uri)
        }
    }

    override fun crearControlador(): ControladorBase {
        controlador = PagoQRControlador(this, PagoQRSoapService(), CuentaSoapService(), sesion)
        return controlador
    }

    // ---- Métodos que usa el controlador ----

    fun mostrarComercio(resultado: QRValidadoModelo) {
        estadoLector = null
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
        mensaje = null
        estadoLector = "Abriendo cámara... apunta al código QR del comercio."
        escanear.launch(
            ScanOptions()
                .setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                .setPrompt("Apunta la cámara al código QR del comercio")
                .setBeepEnabled(false)
                .setOrientationLocked(false)
        )
    }

    private fun abrirFoto() {
        mensaje = null
        seleccionarFoto.launch("image/*")
    }

    private fun decodificarFoto(uri: Uri) {
        mensaje = null
        leyendoFoto = true
        estadoLector = "Leyendo código QR de la imagen..."
        Thread {
            var bitmap: Bitmap? = null
            val texto = try {
                bitmap = cargarBitmapEscalado(uri)
                bitmap?.let { decodificarQrDeBitmap(it) }
            } catch (_: Exception) {
                null
            } finally {
                bitmap?.recycle()
            }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                leyendoFoto = false
                if (!texto.isNullOrBlank()) {
                    contenido = texto
                    estadoLector = "Código QR leído. Consultando cobro..."
                    controlador.validar(texto)
                } else {
                    estadoLector = null
                    mostrarMensaje("No se encontró un código QR en esa imagen. Prueba con otra foto más nítida.", true)
                }
            }
        }.start()
    }

    private fun cargarBitmapEscalado(uri: Uri, maxLado: Int = 1600): Bitmap? {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
        val ancho = limites.outWidth
        val alto = limites.outHeight
        if (ancho <= 0 || alto <= 0) return null
        var escala = 1
        while (ancho / escala > maxLado || alto / escala > maxLado) {
            escala *= 2
        }
        val opciones = BitmapFactory.Options().apply {
            inSampleSize = escala
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
    }

    private fun decodificarQrDeBitmap(bitmap: Bitmap): String? {
        val ancho = bitmap.width
        val alto = bitmap.height
        val pixeles = IntArray(ancho * alto)
        bitmap.getPixels(pixeles, 0, ancho, 0, 0, ancho, alto)
        val fuente: LuminanceSource = RGBLuminanceSource(ancho, alto, pixeles)
        val hints = mapOf(
            DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
            DecodeHintType.TRY_HARDER to true,
            DecodeHintType.CHARACTER_SET to "UTF-8"
        )
        val lector = MultiFormatReader()
        val intentos = listOf(
            BinaryBitmap(HybridBinarizer(fuente)),
            BinaryBitmap(GlobalHistogramBinarizer(fuente)),
            BinaryBitmap(HybridBinarizer(fuente.invert()))
        )
        for (binario in intentos) {
            try {
                val texto = lector.decode(binario, hints).text?.trim()
                if (!texto.isNullOrEmpty()) return texto
            } catch (_: NotFoundException) {
                lector.reset()
            }
        }
        return null
    }

    private fun empezarDeNuevo() {
        controlador.empezarDeNuevo()
        validado = null
        comprobante = null
        porReintentar = null
        estadoLector = null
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
        val ocupado = cargando || leyendoFoto
        Text("¿Qué cobro vas a pagar?", color = Texto, style = MaterialTheme.typography.titleLarge)
        Text("Escanea el código QR con tu cámara, elige una foto o pega el contenido/token.", color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(Espacio.m))
        BotonPrimario("Abrir cámara", { abrirCamara() }, cargando = ocupado, icono = R.drawable.ic_camara)
        Spacer(Modifier.height(Espacio.xs))
        BotonSecundario("Leer foto del QR", { abrirFoto() }, habilitado = !ocupado, icono = R.drawable.ic_qr)
        if (!estadoLector.isNullOrBlank() && mensaje == null) {
            Spacer(Modifier.height(Espacio.xs))
            Text(estadoLector!!, color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(Espacio.l))
        Text("O pega el contenido / token del QR", color = TextoSecundario, style = MaterialTheme.typography.labelMedium)
        Spacer(Modifier.height(Espacio.xs))
        CampoTexto("Contenido del QR o token", contenido, { contenido = it },
            ayuda = "Pegue el contenido del QR (EUREKABANK|PAY|...) o su token.", marcador = "EUREKABANK|PAY|...",
            accionTeclado = ImeAction.Done, alConfirmar = { controlador.validar(contenido) }, habilitado = !ocupado)
        Spacer(Modifier.height(Espacio.m))
        BotonSecundario("Validar código", { controlador.validar(contenido) }, habilitado = !ocupado,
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
