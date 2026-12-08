package ec.edu.monster.vista

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ec.edu.monster.R
import ec.edu.monster.controlador.ComercioControlador
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.modelo.CodigoQRModelo
import ec.edu.monster.modelo.EstablecimientoModelo
import ec.edu.monster.servicio.PagoQRRestService

/**
 * Comercios y códigos QR (RF-13) e imagen del QR (RF-14), solo del cajero: cada comercio con sus
 * QR, botones para verlos, activarlos o desactivarlos y para generar uno nuevo. La imagen que
 * genera el servidor se muestra grande para que el cliente la escanee desde su celular.
 */
class ComercioActivity : ActividadBase() {

    private lateinit var controlador: ComercioControlador
    private var comercios by mutableStateOf<List<EstablecimientoModelo>?>(null)
    private var qrVisible by mutableStateOf<CodigoQRModelo?>(null)
    private var imagen by mutableStateOf<ImageBitmap?>(null)

    override fun crearControlador(): ControladorBase {
        controlador = ComercioControlador(this, PagoQRRestService(), sesion)
        return controlador
    }

    override fun alIniciar() {
        controlador.cargar()
    }

    // ---- Métodos que usa el controlador ----

    fun mostrarComercios(lista: List<EstablecimientoModelo>) {
        comercios = lista
    }

    fun mostrarImagen(qr: CodigoQRModelo, png: ByteArray) {
        val mapa = BitmapFactory.decodeByteArray(png, 0, png.size)
        if (mapa == null) {
            mostrarMensaje("La imagen del código QR no es válida.", true)
            return
        }
        qrVisible = qr
        imagen = mapa.asImageBitmap()
    }

    // ---- Interfaz ----

    @Composable
    override fun Pantalla() {
        PantallaBase("Comercios y códigos QR", "Genera, muestra y administra los QR de cobro", alVolver = { finish() }) { clase ->
            val columnas = if (clase == ClaseAncho.AMPLIO) 2 else 1
            ContenidoCentrado(Ancho.CONTENIDO) {
                MensajeActual()
                val lista = comercios
                when {
                    lista == null && cargando -> EstadoVacio(R.drawable.ic_comercio, "Cargando comercios",
                        "Un momento, estamos consultando al banco.")
                    lista == null -> BotonPrimario("Volver a cargar", { controlador.cargar() }, icono = R.drawable.ic_comercio)
                    lista.isEmpty() -> EstadoVacio(R.drawable.ic_comercio, "Sin comercios",
                        "No hay comercios registrados en el banco.")
                    else -> lista.chunked(columnas).forEach { fila ->
                        Row(horizontalArrangement = Arrangement.spacedBy(Espacio.m)) {
                            fila.forEach { TarjetaComercio(it, Modifier.weight(1f)) }
                            repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }
        val qr = qrVisible
        val png = imagen
        if (qr != null && png != null) {
            DialogoImagen(qr, png)
        }
    }

    @Composable
    private fun TarjetaComercio(comercio: EstablecimientoModelo, modifier: Modifier) {
        Tarjeta(modifier) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoEnCaja(R.drawable.ic_comercio, AzulSuave, AzulAccion)
                Spacer(Modifier.width(Espacio.s))
                Column(Modifier.weight(1f)) {
                    Sobretitulo("RUC ${comercio.ruc ?: "-"}")
                    Text(comercio.nombre ?: "-", color = Texto, style = MaterialTheme.typography.titleLarge)
                }
                ChipEstado(comercio.estado)
            }
            Text("Cobra en la cuenta ${comercio.cuentaReceptora ?: "-"} (${comercio.moneda ?: "-"})",
                color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
            FilaDato("Dirección", comercio.direccion ?: "-")
            FilaDato("Teléfono", comercio.telefono ?: "-")
            Spacer(Modifier.height(Espacio.s))
            LineaDivisoria()
            Spacer(Modifier.height(Espacio.s))
            Sobretitulo("Códigos QR (${comercio.codigos.size})")
            if (comercio.codigos.isEmpty()) {
                Text("Este comercio todavía no tiene códigos QR.", color = TextoSecundario,
                    style = MaterialTheme.typography.bodyMedium)
            }
            comercio.codigos.forEach { qr -> FilaQR(qr) }
            Spacer(Modifier.height(Espacio.m))
            BotonPrimario("Generar nuevo QR", { controlador.generarQR(comercio.id) }, cargando = cargando,
                icono = R.drawable.ic_qr)
        }
    }

    @Composable
    private fun FilaQR(qr: CodigoQRModelo) {
        Column(Modifier.fillMaxWidth().padding(vertical = Espacio.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoEnCaja(R.drawable.ic_qr, if (qr.estado == "ACTIVO" && !qr.isExpirado) CianSuave else AzulSuave,
                    if (qr.estado == "ACTIVO" && !qr.isExpirado) CianTexto else AzulAccion, 36.dp)
                Spacer(Modifier.width(Espacio.s))
                Column(Modifier.weight(1f)) {
                    Text("QR N.º ${qr.id}", color = Texto, style = MaterialTheme.typography.bodyLarge)
                    Text("Vence ${fechaLegible(qr.fechaExpiracion)}", color = TextoSecundario,
                        style = MaterialTheme.typography.bodySmall)
                }
                ChipEstado(if (qr.isExpirado) "EXPIRADO" else qr.estado)
            }
            Spacer(Modifier.height(Espacio.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                BotonSecundario("Ver QR", { controlador.verImagen(qr) }, Modifier.weight(1f), habilitado = !cargando,
                    icono = R.drawable.ic_ver)
                BotonSecundario(if (qr.estado == "ACTIVO") "Desactivar" else "Activar", { controlador.cambiarEstado(qr) },
                    Modifier.weight(1f), habilitado = !cargando)
            }
        }
    }

    @Composable
    private fun DialogoImagen(qr: CodigoQRModelo, png: ImageBitmap) {
        val cerrar = {
            qrVisible = null
            imagen = null
        }
        AlertDialog(
            onDismissRequest = cerrar,
            containerColor = Blanco,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Código para cobrar", color = Texto, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Image(png, contentDescription = "Código QR de pago N.º ${qr.id}", modifier = Modifier.size(240.dp),
                        filterQuality = FilterQuality.None)
                    Spacer(Modifier.height(Espacio.s))
                    Text("El cliente lo escanea en \"Pagar con QR\".", color = TextoSecundario,
                        style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(Espacio.s))
                    FilaDato("QR", "N.º ${qr.id}")
                    FilaDato("Estado", if (qr.isExpirado) "EXPIRADO" else qr.estado ?: "-")
                    FilaDato("Vence", fechaLegible(qr.fechaExpiracion))
                    Text(qr.contenido ?: "", color = TextoSecundario, style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center)
                }
            },
            confirmButton = {
                TextButton(onClick = cerrar) { Text("Cerrar", color = AzulHover, style = MaterialTheme.typography.labelLarge) }
            }
        )
    }
}
