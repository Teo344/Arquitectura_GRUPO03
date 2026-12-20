package ec.edu.monster.vista

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import ec.edu.monster.R
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.ConversionControlador
import ec.edu.monster.modelo.ConversionModelo
import ec.edu.monster.modelo.MonedaModelo
import ec.edu.monster.servicio.ConversionRestService

/**
 * Mashup de conversión de moneda: el precio de los boletos (en USD) en otra moneda con las tasas del día de
 * Frankfurter, que consulta el servidor.
 *
 * @author Antonio Revilla
 */
class ConversionActivity : ActividadBase() {

    companion object {
        /** Importe inicial (por ejemplo, el total de la compra desde el pago). */
        const val EXTRA_IMPORTE = "importe"

        /** Acceso directo a las monedas habituales de los visitantes. */
        private val RAPIDAS = listOf("MXN", "CAD", "EUR", "COP", "PEN")
    }

    private lateinit var controlador: ConversionControlador
    private var monedas by mutableStateOf<List<MonedaModelo>>(emptyList())
    private var importe by mutableStateOf("150.00")
    private var origen by mutableStateOf<MonedaModelo?>(null)
    private var destino by mutableStateOf<MonedaModelo?>(null)
    private var conversion by mutableStateOf<ConversionModelo?>(null)

    override fun crearControlador(): ControladorBase {
        intent.getStringExtra(EXTRA_IMPORTE)?.let { importe = it }
        controlador = ConversionControlador(this, ConversionRestService(), sesion)
        return controlador
    }

    override fun alIniciar() = controlador.cargarMonedas()

    fun mostrarMonedas(lista: List<MonedaModelo>) {
        monedas = lista
        origen = lista.firstOrNull { it.codigo == "USD" }
        destino = lista.firstOrNull { it.codigo == "MXN" }
        convertir()
    }

    fun mostrarConversion(c: ConversionModelo) {
        conversion = c
    }

    private fun convertir() {
        val o = origen ?: return
        val d = destino ?: return
        controlador.convertir(importe, o.codigo, d.codigo)
    }

    @Composable
    override fun Pantalla() {
        Marco("Conversor de moneda", "Los boletos se cobran en dólares (USD)", alVolver = { finish() }) {
            Tarjeta {
                CampoTexto("Importe", importe, { importe = it }, tipoTeclado = KeyboardType.Decimal,
                    accionTeclado = ImeAction.Done, alConfirmar = { convertir() }, marcador = "150.00")
                Spacer(Modifier.height(Espacio.s))
                CampoLista("De", monedas, origen, { "${it.codigo} · ${it.nombre}" }, { origen = it; convertir() })
                Spacer(Modifier.height(Espacio.s))
                CampoLista("A", monedas, destino, { "${it.codigo} · ${it.nombre}" }, { destino = it; convertir() })
                Spacer(Modifier.height(Espacio.m))
                BotonPrimario("Convertir", { convertir() }, cargando = cargando, icono = R.drawable.ic_conversion)
                Spacer(Modifier.height(Espacio.xs))
                BotonSecundario("Invertir monedas", {
                    val a = origen
                    origen = destino
                    destino = a
                    convertir()
                }, icono = R.drawable.ic_conversion)
                Spacer(Modifier.height(Espacio.xs))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    RAPIDAS.forEach { codigo ->
                        BotonTexto(codigo, {
                            monedas.firstOrNull { it.codigo == codigo }?.let { destino = it; convertir() }
                        }, habilitado = !cargando)
                    }
                }
            }
            conversion?.let { c ->
                Tarjeta {
                    Sobretitulo("Resultado")
                    Text("${Formato.cantidad(c.importe)} ${c.monedaOrigen} =", color = TextoSecundario,
                        style = MaterialTheme.typography.bodyLarge)
                    Text("${Formato.cantidad(c.importeConvertido)} ${c.monedaDestino}", color = Bosque,
                        style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(Espacio.s))
                    LineaDivisoria()
                    FilaDato("Tasa", "1 ${c.monedaOrigen} = ${c.tasa?.toPlainString()} ${c.monedaDestino}")
                    FilaDato("Fecha de la tasa", Formato.valorO(c.fechaTasa))
                    FilaDato("Fuente", Formato.valorO(c.proveedor))
                    c.advertencia?.takeIf { it.isNotBlank() }?.let {
                        Spacer(Modifier.height(Espacio.s))
                        Alerta(it, false)
                    }
                }
            }
            Text("Tasas de referencia del Banco Central Europeo vía Frankfurter.", color = TextoSecundario,
                style = MaterialTheme.typography.bodySmall)
        }
    }
}
