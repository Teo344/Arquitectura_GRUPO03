package ec.edu.monster.vista

import ec.edu.monster.servicio.ConversionRestService
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ec.edu.monster.R
import ec.edu.monster.controlador.CompraControlador
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.modelo.FacturaModelo
import ec.edu.monster.servicio.CompraRestService

/**
 * Mis compras: las facturas del cliente; al tocar una se abre su detalle.
 *
 * @author Antonio Revilla
 */
class ComprasActivity : ActividadBase() {

    private lateinit var controlador: CompraControlador
    private var facturas by mutableStateOf<List<FacturaModelo>?>(null)

    override fun crearControlador(): ControladorBase {
        controlador = CompraControlador(CompraRestService(), ConversionRestService(), sesion)
        return controlador
    }

    /** Se vuelve a leer al regresar de una factura o de un código que pudo cambiar. */
    override fun onResume() {
        super.onResume()
        if (::controlador.isInitialized) {
            controlador.cargar(this)
        }
    }

    fun mostrarFacturas(lista: List<FacturaModelo>) {
        facturas = lista
    }

    @Composable
    override fun Pantalla() {
        Marco("Mis compras", "Tus facturas, créditos y pagos con QR") {
            MenuCompras("facturas") {
                if (it == "creditos") ir(CreditosActivity::class.java)
                if (it == "qr") ir(PagosQRActivity::class.java)
            }
            val lista = facturas ?: return@Marco
            if (lista.isEmpty()) {
                EstadoVacio(R.drawable.ic_factura, "Aún no tienes compras",
                    "Cuando pagues tus boletos, la factura aparecerá aquí.")
                BotonPrimario("Ver partidos", { ir(PartidosActivity::class.java) }, icono = R.drawable.ic_balon)
                return@Marco
            }
            Text("${lista.size} facturas", color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
            lista.forEach { f ->
                FilaFactura(f, mostrarCliente = false) {
                    abrirEncima(FacturaActivity::class.java) { putExtra(FacturaActivity.EXTRA_NUMERO, f.numero) }
                }
            }
        }
    }
}
