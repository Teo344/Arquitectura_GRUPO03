package ec.edu.monster.vista

import androidx.compose.foundation.layout.Spacer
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
import ec.edu.monster.controlador.PagoQRControlador
import ec.edu.monster.modelo.PagoQRModelo
import ec.edu.monster.servicio.CompraRestService

/**
 * Mis pagos QR: historial de los pagos con código QR del cliente ; al tocar uno se ve su comprobante o se paga.
 *
 * @author Antonio Revilla
 */
class PagosQRActivity : ActividadBase() {

    private lateinit var controlador: PagoQRControlador
    private var pagos by mutableStateOf<List<PagoQRModelo>?>(null)

    override val pestana get() = ComprasActivity::class.java

    override fun crearControlador(): ControladorBase {
        controlador = PagoQRControlador(this, CompraRestService(), sesion)
        return controlador
    }

    /** Se vuelve a leer al regresar de una factura o de un código que pudo cambiar. */
    override fun onResume() {
        super.onResume()
        if (::controlador.isInitialized) {
            controlador.cargar()
        }
    }

    fun mostrarPagos(lista: List<PagoQRModelo>) {
        pagos = lista
    }

    @Composable
    override fun Pantalla() {
        Marco("Mis pagos QR", "Pagos debitados de tu cuenta del banco") {
            MenuCompras("qr") {
                if (it == "facturas") ir(ComprasActivity::class.java)
                if (it == "creditos") ir(CreditosActivity::class.java)
            }
            BotonPrimario("Leer un código QR", { abrirEncima(CobroQRActivity::class.java) }, icono = R.drawable.ic_camara)
            val lista = pagos ?: return@Marco
            if (lista.isEmpty()) {
                EstadoVacio(R.drawable.ic_qr, "Aún no tienes pagos con QR",
                    "Al pagar tus boletos con un código QR, el pago aparecerá aquí.")
                return@Marco
            }
            Text("${lista.size} pagos · toca uno para ver su comprobante o pagarlo", color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium)
            lista.forEach { p ->
                FilaPagoQR(p, mostrarCliente = false) {
                    abrirEncima(CobroQRActivity::class.java) { putExtra(CobroQRActivity.EXTRA_TOKEN, p.referencia) }
                }
                Spacer(Modifier.height(Espacio.xs))
            }
        }
    }
}
