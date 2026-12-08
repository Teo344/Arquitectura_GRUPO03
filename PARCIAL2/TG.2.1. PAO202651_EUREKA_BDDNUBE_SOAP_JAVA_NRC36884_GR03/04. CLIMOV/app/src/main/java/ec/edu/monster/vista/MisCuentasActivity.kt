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
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.MisCuentasControlador
import ec.edu.monster.modelo.CuentaModelo
import ec.edu.monster.modelo.MisCuentasModelo
import ec.edu.monster.servicio.CuentaSoapService

/** Mis cuentas (RF-08, cliente): total por moneda de las cuentas activas y todas sus cuentas. */
class MisCuentasActivity : ActividadBase() {

    private lateinit var controlador: MisCuentasControlador
    private var datos by mutableStateOf<MisCuentasModelo?>(null)

    override fun crearControlador(): ControladorBase {
        controlador = MisCuentasControlador(this, CuentaSoapService(), sesion)
        return controlador
    }

    override fun alIniciar() {
        controlador.cargar()
    }

    fun mostrarCuentas(resultado: MisCuentasModelo) {
        datos = resultado
    }

    private fun verMovimientos(cuenta: CuentaModelo) {
        MenuActivity.abrir(this, CuentaActivity::class.java, sesion) {
            putExtra(CuentaActivity.EXTRA_MOVIMIENTOS, true)
            putExtra(CuentaActivity.EXTRA_CUENTA, cuenta.codigo)
        }
    }

    @Composable
    override fun Pantalla() {
        PantallaBase("Mis cuentas", "Saldos y total por moneda", alVolver = { finish() }) { clase ->
            val columnas = if (clase == ClaseAncho.COMPACTO) 1 else 2
            ContenidoCentrado(Ancho.CONTENIDO) {
                MensajeActual()
                val actual = datos
                when {
                    actual == null && cargando -> EstadoVacio(R.drawable.ic_cuenta, "Cargando tus cuentas",
                        "Un momento, estamos consultando al banco.")
                    actual == null -> BotonPrimario("Volver a cargar", { controlador.cargar() }, icono = R.drawable.ic_cuenta)
                    else -> {
                        TituloSeccion("Total disponible", "Suma de tus cuentas activas")
                        Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
                            actual.totales.forEach { total ->
                                TarjetaCifra("Total en ${total.moneda}", formatoImporte(total.total), Modifier.weight(1f))
                            }
                        }
                        Spacer(Modifier.height(Espacio.xs))
                        TituloSeccion("Cuentas", "${actual.cuentas.size} cuentas a tu nombre")
                        if (actual.cuentas.isEmpty()) {
                            EstadoVacio(R.drawable.ic_cuenta, "Sin cuentas", "No tienes cuentas registradas.")
                        }
                        actual.cuentas.chunked(columnas).forEach { fila ->
                            Row(horizontalArrangement = Arrangement.spacedBy(Espacio.m)) {
                                fila.forEach { cuenta -> TarjetaCuenta(cuenta, Modifier.weight(1f)) }
                                repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun TarjetaCuenta(cuenta: CuentaModelo, modifier: Modifier) {
        Tarjeta(modifier) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoEnCaja(R.drawable.ic_cuenta, AzulSuave, AzulAccion)
                Spacer(Modifier.width(Espacio.s))
                Column(Modifier.weight(1f)) {
                    Sobretitulo(cuenta.moneda ?: "-")
                    Text(cuenta.codigo ?: "-", color = Texto, style = MaterialTheme.typography.titleLarge)
                }
                ChipEstado(cuenta.estado)
            }
            Spacer(Modifier.height(Espacio.m))
            Text(formatoImporte(cuenta.saldo), color = AzulOscuro, style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold)
            Text("Sucursal ${cuenta.sucursal ?: "-"}", color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(Espacio.m))
            BotonSecundario("Ver movimientos", { verMovimientos(cuenta) }, icono = R.drawable.ic_movimientos)
        }
    }
}
