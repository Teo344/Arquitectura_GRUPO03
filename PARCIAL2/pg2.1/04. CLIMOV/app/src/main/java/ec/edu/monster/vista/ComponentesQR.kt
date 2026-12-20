package ec.edu.monster.vista

import ec.edu.monster.modelo.CuentaBancoModelo
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ec.edu.monster.R
import ec.edu.monster.modelo.PagoQRModelo

/**
 * Piezas del mashup de pagos con QR que comparten las pantallas: la imagen del código, el comprobante electrónico y
 * la fila de un pago en una lista.
 *
 * @author Antonio Revilla
 */

/** Imagen PNG del código QR que genera el servidor. */
@Composable
fun ImagenQR(png: ByteArray?, tamano: Dp = 180.dp) {
    val imagen = remember(png) {
        png?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
    }
    if (imagen != null) {
        Image(imagen, contentDescription = "Código QR de pago", modifier = Modifier.size(tamano))
    } else {
        Text("No se pudo mostrar el código QR.", color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
    }
}

/** Comprobante electrónico del pago con QR (también se muestra en la factura). */
@Composable
fun ComprobanteQR(p: PagoQRModelo) {
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoEnCaja(R.drawable.ic_qr, VerdeSuave, VerdeAccion)
            Spacer(Modifier.width(Espacio.s))
            Column(Modifier.weight(1f)) {
                Sobretitulo("Comprobante electrónico")
                Text(Formato.valorO(p.factura), color = Texto, style = MaterialTheme.typography.titleLarge)
            }
        }
        Spacer(Modifier.height(Espacio.xs))
        Row {
            if (p.isCompletado) Chip("Completado", ExitoFondo, ExitoTexto, icono = R.drawable.ic_exito)
            else Chip(p.estadoTexto, AdvertenciaFondo, AdvertenciaTexto, icono = R.drawable.ic_advertencia)
        }
        Spacer(Modifier.height(Espacio.xs))
        FilaDato("Fecha", Formato.fecha(p.fecha))
        if (p.cliente != null) FilaDato("Cliente", "${p.cliente} · ${Formato.valorO(p.cedula)}")
        FilaDato("Cuenta debitada", Formato.valorO(p.cuentaOrigen))
        if (p.saldoCuenta != null) FilaDato("Saldo de la cuenta", Formato.importe(p.saldoCuenta))
        Text("Referencia ${Formato.valorO(p.referencia)}", color = TextoSecundario,
            style = MaterialTheme.typography.bodySmall)
        LineaDivisoria()
        FilaDato("Importe", Formato.importe(p.importe), destacado = true)
    }
}

/** Fila de un pago con QR; mostrarCliente agrega el nombre del cliente (dashboard del administrador). */
@Composable
fun FilaPagoQR(p: PagoQRModelo, mostrarCliente: Boolean, alPulsar: (() -> Unit)?) {
    Surface(
        onClick = { alPulsar?.invoke() },
        enabled = alPulsar != null,
        shape = RoundedCornerShape(22.dp),
        color = Blanco,
        border = BorderStroke(1.dp, Divisor)
    ) {
        Row(Modifier.fillMaxWidth().padding(Espacio.m), verticalAlignment = Alignment.CenterVertically) {
            IconoEnCaja(R.drawable.ic_qr, VerdeSuave, VerdeAccion)
            Spacer(Modifier.width(Espacio.s))
            Column(Modifier.weight(1f)) {
                Text(Formato.valorO(p.factura), color = Texto, style = MaterialTheme.typography.labelLarge)
                Text(
                    if (mostrarCliente) "${Formato.fecha(p.fecha)} · ${Formato.valorO(p.cliente)} · ${Formato.valorO(p.cedula)}"
                    else Formato.fecha(p.fecha),
                    color = TextoSecundario, style = MaterialTheme.typography.bodySmall, maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row {
                    if (p.isCompletado) Chip("Completado", ExitoFondo, ExitoTexto, icono = R.drawable.ic_exito)
                    else Chip(p.estadoTexto, AdvertenciaFondo, AdvertenciaTexto,
                        icono = R.drawable.ic_advertencia)
                }
            }
            Spacer(Modifier.width(Espacio.xs))
            Text(Formato.importe(p.importe), color = Bosque, style = MaterialTheme.typography.titleLarge)
        }
    }
}

/** Cuenta del banco que se debita, con su saldo y el aviso si no alcanza (también paga las cuotas de un crédito). */
@Composable
fun ElegirCuenta(cuentas: List<CuentaBancoModelo>, elegida: CuentaBancoModelo?, alcanza: Boolean, habilitado: Boolean,
                 alElegir: (CuentaBancoModelo) -> Unit) {
    CampoLista("Cuenta que se debita", cuentas, elegida,
        { "${it.numCuenta} · saldo ${Formato.importe(it.saldo)}" }, alElegir, habilitado = habilitado)
    if (elegida != null && !alcanza) {
        Spacer(Modifier.height(Espacio.xs))
        Alerta("El saldo de la cuenta no alcanza para este pago.", true)
    }
}
