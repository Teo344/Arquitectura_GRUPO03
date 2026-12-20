package ec.edu.monster.vista

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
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
import ec.edu.monster.R
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.CreditoControlador
import ec.edu.monster.modelo.CreditoModelo
import ec.edu.monster.modelo.CuentaBancoModelo
import ec.edu.monster.modelo.CuotaModelo
import ec.edu.monster.servicio.CompraRestService

/**
 * Mis créditos: las compras con crédito directo del banco, su tabla de amortización y el pago de la siguiente cuota.
 *
 * @author Antonio Revilla
 */
class CreditosActivity : ActividadBase() {

    private lateinit var controlador: CreditoControlador
    private var creditos by mutableStateOf<List<CreditoModelo>?>(null)
    private var detalle by mutableStateOf<CreditoControlador.Detalle?>(null)
    private var cuenta by mutableStateOf<CuentaBancoModelo?>(null)
    private var confirmando by mutableStateOf(false)

    override val pestana get() = ComprasActivity::class.java

    override fun crearControlador(): ControladorBase {
        controlador = CreditoControlador(this, CompraRestService(), sesion)
        return controlador
    }

    override fun alIniciar() = controlador.cargar()

    fun mostrarCreditos(lista: List<CreditoModelo>) {
        creditos = lista
    }

    fun mostrarCredito(d: CreditoControlador.Detalle) {
        detalle = d
        val valor = d.credito.proximaCuota?.valorCuota
        cuenta = d.cuentas.firstOrNull { valor != null && it.alcanza(valor) } ?: d.cuentas.firstOrNull()
    }

    private fun cerrarDetalle() {
        detalle = null
        controlador.cargar()
    }

    @Composable
    override fun Pantalla() {
        val d = detalle
        Marco("Mis créditos", "Crédito directo del banco", alVolver = if (d == null) null else ({ cerrarDetalle() })) {
            if (d != null) {
                Detalle(d)
                return@Marco
            }
            MenuCompras("creditos") {
                if (it == "facturas") ir(ComprasActivity::class.java)
                if (it == "qr") ir(PagosQRActivity::class.java)
            }
            val lista = creditos ?: return@Marco
            if (lista.isEmpty()) {
                EstadoVacio(R.drawable.ic_tarjeta, "No tienes créditos",
                    "Al comprar con crédito directo, tus cuotas aparecerán aquí.")
                return@Marco
            }
            Text("Toca un crédito para ver sus cuotas y pagar la siguiente.", color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium)
            lista.forEach { Fila(it) }
        }
    }

    @Composable
    private fun Fila(c: CreditoModelo) {
        Surface(onClick = { controlador.ver(c.codigo) }, enabled = !cargando, shape = RoundedCornerShape(22.dp),
            color = Blanco, border = BorderStroke(1.dp, Divisor)) {
            Row(Modifier.fillMaxWidth().padding(Espacio.m), verticalAlignment = Alignment.CenterVertically) {
                IconoEnCaja(R.drawable.ic_tarjeta, Lavanda, LavandaTexto)
                Spacer(Modifier.width(Espacio.s))
                Column(Modifier.weight(1f)) {
                    Text("Crédito N.º ${c.codigo}", color = Texto, style = MaterialTheme.typography.labelLarge)
                    Text("${Formato.fecha(c.fechaAprobacion)} · ${c.plazoMeses} cuotas de ${Formato.importe(c.cuota)}",
                        color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(4.dp))
                    Estado(c)
                }
                Text(Formato.importe(c.monto), color = Bosque, style = MaterialTheme.typography.titleLarge)
            }
        }
    }

    @Composable
    private fun Estado(c: CreditoModelo) {
        if (c.isActivo) Chip("Activo", ExitoFondo, ExitoTexto, icono = R.drawable.ic_exito)
        else Chip("Cancelado", VerdeSuave, TextoSecundario)
    }

    @Composable
    private fun Detalle(d: CreditoControlador.Detalle) {
        val c = d.credito
        Tarjeta {
            Sobretitulo("Crédito N.º ${c.codigo}")
            Text(Formato.valorO(c.referencia), color = Texto, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(Espacio.xs))
            Row { Estado(c) }
            Spacer(Modifier.height(Espacio.xs))
            FilaDato("Monto", Formato.importe(c.monto))
            FilaDato("Tasa anual", "${c.tasaAnual?.toPlainString()} %")
            FilaDato("Intereses", Formato.importe(c.totalIntereses))
            FilaDato("Total a pagar", Formato.importe(c.totalPagar))
            FilaDato("Cuotas pagadas", "${c.cuotasPagadas} de ${c.plazoMeses}")
            LineaDivisoria()
            FilaDato("Saldo pendiente", Formato.importe(c.saldoPendiente), destacado = true)
            val proxima = c.proximaCuota
            if (c.isActivo && proxima != null) PagoCuota(c, proxima, d.cuentas)
        }
        Tarjeta {
            Sobretitulo("Tabla de amortización")
            Spacer(Modifier.height(Espacio.xs))
            TablaAmortizacion(c.cuotas, conEstado = true)
        }
        BotonSecundario("Ver todos mis créditos", { cerrarDetalle() }, icono = R.drawable.ic_volver)
    }

    @Composable
    private fun PagoCuota(c: CreditoModelo, cuota: CuotaModelo, cuentas: List<CuentaBancoModelo>) {
        Spacer(Modifier.height(Espacio.m))
        if (cuentas.isEmpty()) {
            Alerta("No tienes cuentas en el banco para pagar la cuota.", true)
            return
        }
        val alcanza = cuenta?.alcanza(cuota.valorCuota) == true
        ElegirCuenta(cuentas, cuenta, alcanza, !cargando) { cuenta = it }
        Spacer(Modifier.height(Espacio.s))
        if (alcanza) {
            BotonPrimario("Pagar cuota ${cuota.numero} · ${Formato.importe(cuota.valorCuota)}", { confirmando = true },
                cargando = cargando, icono = R.drawable.ic_tarjeta)
        }
        if (confirmando) {
            DialogoConfirmacion(
                titulo = "¿Pagar la cuota ${cuota.numero}?",
                filas = listOf("Crédito" to "N.º ${c.codigo}", "Desde la cuenta" to Formato.valorO(cuenta?.numCuenta),
                    "Importe" to Formato.importe(cuota.valorCuota)),
                textoConfirmar = "Pagar cuota",
                alConfirmar = {
                    confirmando = false
                    controlador.pagarCuota(c.codigo, cuota.numero, cuenta)
                },
                alCancelar = { confirmando = false }
            )
        }
    }
}
