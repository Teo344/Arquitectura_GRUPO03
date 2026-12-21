package ec.edu.monster.vista

import ec.edu.monster.servicio.PartidoRestService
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
import ec.edu.monster.controlador.PlanoControlador
import ec.edu.monster.modelo.AsientoModelo
import ec.edu.monster.modelo.PartidoModelo
import ec.edu.monster.modelo.PlanoModelo
import ec.edu.monster.servicio.AdministracionRestService

/**
 * Administración · Plano: el plano de un partido con los asientos vendidos; al tocar uno se ve la
 * factura, el cliente que lo compró y quién se sienta.
 *
 * @author Antonio Revilla
 */
class PlanoAdminActivity : ActividadBase() {

    companion object {
        /** Código del partido que se abre primero. */
        const val EXTRA_PARTIDO = "partido"
    }

    private lateinit var controlador: PlanoControlador
    private var partidos by mutableStateOf<List<PartidoModelo>>(emptyList())
    private var partido by mutableStateOf<PartidoModelo?>(null)
    private var plano by mutableStateOf<PlanoModelo?>(null)
    private var asiento by mutableStateOf<AsientoModelo?>(null)

    override val pestana get() = AdminActivity::class.java

    override fun crearControlador(): ControladorBase {
        controlador = PlanoControlador(this, AdministracionRestService(), PartidoRestService(), sesion)
        return controlador
    }

    override fun alIniciar() = controlador.cargarPartidos()

    fun mostrarPartidos(lista: List<PartidoModelo>) {
        partidos = lista
        // El partido que llega desde Ventas o, si no, el primero de la lista
        val inicial = intent.getStringExtra(EXTRA_PARTIDO)
        (lista.firstOrNull { it.codigo == inicial } ?: lista.firstOrNull())?.let {
            partido = it
            controlador.plano(it.codigo)
        }
    }

    fun mostrarPlano(nuevo: PlanoModelo) {
        plano = nuevo
        asiento = null
    }

    @Composable
    override fun Pantalla() {
        Marco("Administración", "Plano del estadio") {
            MenuAdmin("plano") { seccion ->
                when (seccion) {
                    "plano" -> Unit
                    "ventas" -> ir(VentasActivity::class.java)
                    "qr" -> ir(AdminQRActivity::class.java)
                    else -> ir(AdminActivity::class.java) { putExtra(AdminActivity.EXTRA_SECCION, seccion) }
                }
            }
            CampoLista(
                etiqueta = "Partido",
                opciones = partidos,
                seleccionada = partido,
                texto = { "${it.nombre} · ${Formato.fecha(it.fecha)}" },
                alSeleccionar = {
                    partido = it
                    controlador.plano(it.codigo)
                },
                habilitado = !cargando
            )
            val actual = plano ?: return@Marco
            Text("${Formato.valorO(actual.partido?.estadio)} · ${actual.libres} libres · ${actual.vendidos} vendidos. Toca un asiento vendido para ver quién se sienta.",
                color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
            asiento?.let { a ->
                Tarjeta {
                    Sobretitulo("Asiento vendido")
                    Text(a.etiqueta, color = Texto, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(Espacio.xs))
                    FilaDato("Factura", a.numFactura ?: "-")
                    FilaDato("Cliente", Formato.valorO(a.cliente))
                    FilaDato("Cédula", Formato.valorO(a.cedulaCliente))
                    FilaDato("Se sienta", Formato.valorO(a.asistente), destacado = true)
                    FilaDato("Su cédula", Formato.valorO(a.cedulaAsistente))
                    a.numFactura?.let { numero ->
                        Spacer(Modifier.height(Espacio.s))
                        BotonSecundario("Ver factura", {
                            abrirEncima(FacturaActivity::class.java) {
                                putExtra(FacturaActivity.EXTRA_NUMERO, numero)
                                putExtra(EXTRA_DESDE_ADMIN, true)
                            }
                        }, icono = R.drawable.ic_factura)
                    }
                }
            }
            PlanoEstadio(actual, admin = true, elegido = asiento?.codigo) { asiento = it }
            TarjetaOcupantes(actual) { numero ->
                abrirEncima(FacturaActivity::class.java) {
                    putExtra(FacturaActivity.EXTRA_NUMERO, numero)
                    putExtra(EXTRA_DESDE_ADMIN, true)
                }
            }
        }
    }
}
