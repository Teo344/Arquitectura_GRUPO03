package ec.edu.monster.vista

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.unit.dp
import ec.edu.monster.R
import ec.edu.monster.controlador.AdminQRControlador
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.modelo.CobrosQRModelo
import ec.edu.monster.servicio.AdministracionRestService

/**
 * Administración · Pagos QR: dashboard de los cobros con código QR; al tocar uno se abre su comprobante o, si sigue
 * pendiente, se puede pagar o cancelar.
 *
 * @author Antonio Revilla
 */
class AdminQRActivity : ActividadBase() {

    private lateinit var controlador: AdminQRControlador
    private var cobros by mutableStateOf<CobrosQRModelo?>(null)

    override val pestana get() = AdminActivity::class.java

    override fun crearControlador(): ControladorBase {
        controlador = AdminQRControlador(this, AdministracionRestService(), sesion)
        return controlador
    }

    /** Se vuelve a leer al regresar de una factura o de un código que pudo cambiar. */
    override fun onResume() {
        super.onResume()
        if (::controlador.isInitialized) {
            controlador.cargar()
        }
    }

    fun mostrarCobros(c: CobrosQRModelo) {
        cobros = c
    }

    private fun irSeccion(seccion: String) {
        when (seccion) {
            "qr" -> Unit
            "ventas" -> ir(VentasActivity::class.java)
            "plano" -> ir(PlanoAdminActivity::class.java)
            else -> ir(AdminActivity::class.java) { putExtra(AdminActivity.EXTRA_SECCION, seccion) }
        }
    }

    @Composable
    override fun Pantalla() {
        Marco("Administración", "Pagos QR") {
            MenuAdmin("qr") { irSeccion(it) }
            val c = cobros ?: return@Marco
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
                TarjetaCifra("Cobros recibidos", "${c.cantidad}", Modifier.weight(1f))
                TarjetaCifra("Pendientes de pago", "${c.pendientes}", Modifier.weight(1f))
            }
            TarjetaCifra("Total cobrado", Formato.importe(c.total), Modifier.fillMaxWidth())
            Sobretitulo("Cobros")
            if (c.pagos.isEmpty()) {
                EstadoVacio(R.drawable.ic_comercio, "Aún no hay cobros", "Los pagos con QR de los clientes aparecerán aquí.")
            }
            c.pagos.forEach { p ->
                FilaPagoQR(p, mostrarCliente = true) {
                    abrirEncima(CobroQRActivity::class.java) { putExtra(CobroQRActivity.EXTRA_TOKEN, p.referencia) }
                }
                Spacer(Modifier.height(Espacio.xs))
            }
        }
    }
}
