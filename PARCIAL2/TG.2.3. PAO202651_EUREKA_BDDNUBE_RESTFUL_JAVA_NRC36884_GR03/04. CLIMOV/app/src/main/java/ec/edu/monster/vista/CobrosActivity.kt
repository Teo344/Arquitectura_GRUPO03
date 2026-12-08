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
import androidx.compose.ui.text.font.FontWeight
import ec.edu.monster.R
import ec.edu.monster.controlador.CobrosControlador
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.modelo.CobrosModelo
import ec.edu.monster.servicio.PagoQRRestService

/**
 * Cobros recibidos con QR (RF-19): cantidad y total de pagos completados, total por comercio y el
 * detalle. El cajero ve todos los comercios; el cliente, solo los que cobran en sus cuentas.
 */
class CobrosActivity : ActividadBase() {

    private lateinit var controlador: CobrosControlador
    private var cobros by mutableStateOf<CobrosModelo?>(null)

    override fun crearControlador(): ControladorBase {
        controlador = CobrosControlador(this, PagoQRRestService(), sesion)
        return controlador
    }

    override fun alIniciar() {
        controlador.cargar()
    }

    fun mostrarCobros(resultado: CobrosModelo) {
        cobros = resultado
    }

    @Composable
    override fun Pantalla() {
        val cajero = sesion.isCajero
        PantallaBase(
            if (cajero) "Cobros de los comercios" else "Cobros recibidos",
            if (cajero) "Pagos con QR de todos los comercios" else "Pagos con QR en los comercios de tus cuentas",
            alVolver = { finish() }
        ) { clase ->
            val columnas = if (clase == ClaseAncho.COMPACTO) 1 else 2
            ContenidoCentrado(Ancho.CONTENIDO) {
                MensajeActual()
                val c = cobros
                when {
                    c == null && cargando -> EstadoVacio(R.drawable.ic_cobros, "Cargando cobros",
                        "Un momento, estamos consultando al banco.")
                    c == null -> BotonPrimario("Volver a cargar", { controlador.cargar() }, icono = R.drawable.ic_cobros)
                    else -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
                            TarjetaCifra("Pagos completados", "${c.cantidad}", Modifier.weight(1f))
                            TarjetaCifra("Total cobrado", formatoImporte(c.total), Modifier.weight(1f))
                        }
                        if (c.cantidad == 0 && c.establecimientos.isEmpty()) {
                            EstadoVacio(R.drawable.ic_cobros, "Sin cobros",
                                if (cajero) "Los comercios todavía no han recibido pagos con QR."
                                else "No tienes comercios que cobren en tus cuentas, o aún no reciben pagos.")
                        } else {
                            Spacer(Modifier.height(Espacio.xs))
                            TituloSeccion("Por comercio", "Total cobrado por cada comercio")
                            c.establecimientos.chunked(columnas).forEach { fila ->
                                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.m)) {
                                    fila.forEach { est ->
                                        Tarjeta(Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconoEnCaja(R.drawable.ic_comercio, AzulSuave, AzulAccion)
                                                Spacer(Modifier.width(Espacio.s))
                                                Column {
                                                    Sobretitulo("Cuenta ${est.cuentaReceptora ?: "-"}")
                                                    Text(est.nombre ?: "-", color = Texto,
                                                        style = MaterialTheme.typography.titleLarge)
                                                }
                                            }
                                            Spacer(Modifier.height(Espacio.s))
                                            Text("${formatoImporte(est.totalCobrado)} ${est.moneda ?: ""}", color = AzulOscuro,
                                                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                                            Text("${est.cobros ?: 0} pagos recibidos", color = TextoSecundario,
                                                style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                    repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                            Tarjeta {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Sobretitulo("Detalle")
                                        Text("Pagos recibidos", color = Texto, style = MaterialTheme.typography.titleLarge)
                                    }
                                    Chip("${c.pagos.size} pagos", AzulSuave, AzulHover)
                                }
                                if (c.pagos.isEmpty()) {
                                    Text("Sin pagos para mostrar.", color = TextoSecundario,
                                        style = MaterialTheme.typography.bodyMedium)
                                }
                                c.pagos.forEachIndexed { i, pago ->
                                    if (i > 0) LineaDivisoria()
                                    ItemPago(pago, ingreso = true)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
