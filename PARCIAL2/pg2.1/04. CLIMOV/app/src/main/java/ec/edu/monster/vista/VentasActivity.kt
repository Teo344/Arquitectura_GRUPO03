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
import ec.edu.monster.R
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.VentasControlador
import ec.edu.monster.modelo.FacturaModelo
import ec.edu.monster.modelo.PartidoModelo
import ec.edu.monster.modelo.ReporteModelo
import ec.edu.monster.servicio.AdministracionRestService

/**
 * Administración · Ventas: Resumen de Ventas de un Partido (boletos y recaudado por localidad) y
 * todas las facturas emitidas.
 *
 * @author Antonio Revilla
 */
class VentasActivity : ActividadBase() {

    private lateinit var controlador: VentasControlador
    private var partidos by mutableStateOf<List<PartidoModelo>>(emptyList())
    private var facturas by mutableStateOf<List<FacturaModelo>>(emptyList())
    private var elegido by mutableStateOf<PartidoModelo?>(null)
    private var reporte by mutableStateOf<ReporteModelo?>(null)

    override val pestana get() = AdminActivity::class.java

    override fun crearControlador(): ControladorBase {
        controlador = VentasControlador(this, AdministracionRestService(), sesion)
        return controlador
    }

    override fun alIniciar() = controlador.cargar()

    fun mostrarDatos(listaPartidos: List<PartidoModelo>, listaFacturas: List<FacturaModelo>) {
        partidos = listaPartidos
        facturas = listaFacturas
    }

    fun mostrarReporte(r: ReporteModelo) {
        reporte = r
    }

    @Composable
    override fun Pantalla() {
        Marco("Administración", "Ventas y facturas") {
            MenuAdmin("ventas") { irSeccion(it) }
            Tarjeta {
                Sobretitulo("Resumen de Ventas de un Partido")
                Spacer(Modifier.height(Espacio.s))
                CampoLista(
                    etiqueta = "Partido",
                    opciones = partidos,
                    seleccionada = elegido,
                    texto = { "${it.nombre} · ${Formato.fecha(it.fecha)}" },
                    alSeleccionar = {
                        elegido = it
                        reporte = null
                        controlador.reporte(it.codigo)
                    },
                    habilitado = !cargando
                )
            }
            reporte?.let { r ->
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
                    TarjetaCifra("Boletos vendidos", "${r.totalBoletos}", Modifier.weight(1f))
                    TarjetaCifra("Total recaudado", Formato.importe(r.totalRecaudado), Modifier.weight(1f))
                }
                TarjetaCifra("Estadio", Formato.valorO(r.partido?.estadio), Modifier.fillMaxWidth())
                Tarjeta {
                    Sobretitulo("Por localidad")
                    Spacer(Modifier.height(Espacio.xs))
                    if (r.filas.isEmpty()) {
                        Text("Aún no hay ventas para este partido.", color = TextoSecundario,
                            style = MaterialTheme.typography.bodyMedium)
                    }
                    r.filas.forEach { f ->
                        FilaDato("${f.localidad} · ${f.vendidos} de ${f.asientos} vendidos, ${f.reservados} reservados", Formato.importe(f.totalRecaudado))
                    }
                    Spacer(Modifier.height(Espacio.s))
                    BotonSecundario("Ver plano del estadio", {
                        ir(PlanoAdminActivity::class.java) {
                            putExtra(PlanoAdminActivity.EXTRA_PARTIDO, r.partido.codigo)
                        }
                    }, icono = R.drawable.ic_estadio)
                }
            }
            TituloSeccion("Facturas emitidas", "${facturas.size} facturas")
            if (facturas.isEmpty()) {
                EstadoVacio(R.drawable.ic_factura, "Sin facturas", "Las compras de los clientes aparecerán aquí.")
            }
            facturas.forEach { f ->
                FilaFactura(f, mostrarCliente = true) {
                    abrirEncima(FacturaActivity::class.java) {
                        putExtra(FacturaActivity.EXTRA_NUMERO, f.numero)
                        putExtra(EXTRA_DESDE_ADMIN, true)
                    }
                }
            }
        }
    }

    private fun irSeccion(seccion: String) {
        when (seccion) {
            "ventas" -> Unit
            "plano" -> ir(PlanoAdminActivity::class.java)
            "qr" -> ir(AdminQRActivity::class.java)
            else -> ir(AdminActivity::class.java) { putExtra(AdminActivity.EXTRA_SECCION, seccion) }
        }
    }
}
