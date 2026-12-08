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
import ec.edu.monster.R
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.ConversionControlador
import ec.edu.monster.modelo.ConversionModelo
import ec.edu.monster.modelo.SaldosConvertidosModelo
import ec.edu.monster.servicio.ConversionSoapService

/**
 * Conversión de monedas (RF-09) y saldos del cliente en otra moneda (RF-10). La tasa la obtiene
 * el servidor; si la API externa no respondió, el servidor usa la última tasa y envía un aviso.
 */
class ConversionActivity : ActividadBase() {

    companion object {
        const val EXTRA_SALDOS = "saldos"
    }

    private enum class Modo(val etiqueta: String, val icono: Int) {
        IMPORTE("Un importe", R.drawable.ic_conversion),
        SALDOS("Mis saldos", R.drawable.ic_cuenta)
    }

    private lateinit var controlador: ConversionControlador
    private var modo by mutableStateOf(Modo.IMPORTE)
    private var importe by mutableStateOf("")
    private var origen by mutableStateOf("USD")
    private var destino by mutableStateOf("PEN")
    private var conversion by mutableStateOf<ConversionModelo?>(null)
    private var saldos by mutableStateOf<SaldosConvertidosModelo?>(null)

    override fun crearControlador(): ControladorBase {
        controlador = ConversionControlador(this, ConversionSoapService(), sesion)
        if (intent.getBooleanExtra(EXTRA_SALDOS, false) && controlador.puedeConvertirSaldos()) {
            modo = Modo.SALDOS
            destino = "USD"
        }
        return controlador
    }

    fun mostrarConversion(resultado: ConversionModelo) {
        conversion = resultado
    }

    fun mostrarSaldos(resultado: SaldosConvertidosModelo) {
        saldos = resultado
    }

    private fun enviar() {
        if (modo == Modo.IMPORTE) controlador.convertir(importe, origen, destino) else controlador.convertirSaldos(destino)
    }

    @Composable
    override fun Pantalla() {
        PantallaBase("Convertir moneda", "Tasa del día obtenida por el servidor", alVolver = { finish() }) { clase ->
            if (clase == ClaseAncho.AMPLIO) {
                ContenidoCentrado(Ancho.CONTENIDO) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Espacio.l)) {
                        Column(Modifier.weight(0.42f)) { Formulario() }
                        Column(Modifier.weight(0.58f)) { Resultado() }
                    }
                }
            } else {
                ContenidoCentrado(Ancho.FORMULARIO) {
                    Formulario()
                    Resultado()
                }
            }
        }
    }

    @Composable
    private fun Formulario() {
        Tarjeta {
            Sobretitulo("Conversión")
            Text(if (modo == Modo.IMPORTE) "Convertir un importe" else "Mis saldos en otra moneda", color = Texto,
                style = MaterialTheme.typography.titleLarge)
            if (controlador.puedeConvertirSaldos()) {
                Spacer(Modifier.height(Espacio.m))
                SelectorSegmentado(Modo.entries, modo, {
                    modo = it
                    mensaje = null
                }, { it.etiqueta }, icono = { it.icono }, habilitado = !cargando)
            }
            if (modo == Modo.IMPORTE) {
                Spacer(Modifier.height(Espacio.m))
                CampoTexto("Importe", importe, { importe = it }, ayuda = "Cero o mayor", marcador = "100.00",
                    tipoTeclado = KeyboardType.Decimal, habilitado = !cargando)
                Spacer(Modifier.height(Espacio.m))
                CampoTexto("Moneda de origen", origen, { origen = it.uppercase() },
                    ayuda = "Código de 3 letras: USD, PEN, EUR...", marcador = "USD", habilitado = !cargando)
            }
            Spacer(Modifier.height(Espacio.m))
            CampoTexto("Moneda de destino", destino, { destino = it.uppercase() },
                ayuda = "Código de 3 letras: USD, PEN, EUR...", marcador = "PEN", accionTeclado = ImeAction.Done,
                alConfirmar = { enviar() }, habilitado = !cargando)
            Spacer(Modifier.height(Espacio.s))
            Row(horizontalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                listOf("USD", "PEN", "EUR").forEach { BotonTexto(it, { destino = it }, habilitado = !cargando) }
            }
            Spacer(Modifier.height(Espacio.m))
            BotonPrimario(if (modo == Modo.IMPORTE) "Convertir" else "Ver mis saldos convertidos", { enviar() },
                cargando = cargando, icono = R.drawable.ic_conversion)
            MensajeActual()
        }
    }

    @Composable
    private fun Resultado() {
        val c = conversion
        val s = saldos
        if (modo == Modo.IMPORTE && c != null) {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(R.drawable.ic_conversion, AzulSuave, AzulAccion)
                    Spacer(Modifier.width(Espacio.s))
                    Column {
                        Sobretitulo("${formatoImporte(c.importe)} ${c.monedaOrigen} equivalen a")
                        Text(formatoImporte(c.importeConvertido), color = AzulOscuro,
                            style = MaterialTheme.typography.headlineMedium)
                        Text(c.monedaDestino ?: "", color = CianTexto, style = MaterialTheme.typography.labelLarge)
                    }
                }
                c.advertencia?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(Espacio.m))
                    Alerta(it, false)
                }
                Spacer(Modifier.height(Espacio.m))
                LineaDivisoria()
                FilaDato("Tasa", "1 ${c.monedaOrigen} = ${formatoTasa(c.tasa)} ${c.monedaDestino}")
                FilaDato("Fecha de la tasa", c.fechaTasa ?: "-")
                FilaDato("Proveedor", c.proveedor ?: "-")
                FilaDato("Origen de la tasa", if (c.isDesdeCache) "Guardada (caché)" else "Consultada ahora")
            }
        } else if (modo == Modo.SALDOS && s != null) {
            Tarjeta {
                Sobretitulo("Total de tus cuentas activas en ${s.monedaDestino}")
                Text(formatoImporte(s.total), color = AzulOscuro, style = MaterialTheme.typography.headlineMedium)
                s.advertencia?.takeIf { it.isNotBlank() }?.let {
                    Spacer(Modifier.height(Espacio.m))
                    Alerta(it, false)
                }
                Spacer(Modifier.height(Espacio.m))
                LineaDivisoria()
                s.saldos.forEach { saldo ->
                    FilaDato("${saldo.cuenta} · ${formatoImporte(saldo.saldo)} ${saldo.moneda}",
                        saldo.saldoConvertido?.let { "${formatoImporte(it)} ${saldo.monedaDestino}" } ?: "Sin tasa")
                }
            }
        } else {
            EstadoVacio(R.drawable.ic_conversion, "Sin conversión",
                if (modo == Modo.IMPORTE) "Escribe un importe y las monedas para ver su equivalencia."
                else "Elige la moneda para ver cuánto suman tus cuentas en ella.")
        }
    }
}
