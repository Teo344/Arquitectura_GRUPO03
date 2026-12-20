package ec.edu.monster.vista

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import ec.edu.monster.R
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.PartidoControlador
import ec.edu.monster.modelo.PartidoModelo
import ec.edu.monster.servicio.PartidoRestService

/**
 * Paso 1 · Funcionalidad 1: partidos disponibles agrupados por día.
 *
 * @author Antonio Revilla
 */
class PartidosActivity : ActividadBase() {

    private lateinit var controlador: PartidoControlador
    private var porDia by mutableStateOf<Map<String, List<PartidoModelo>>?>(null)

    override fun crearControlador(): ControladorBase {
        controlador = PartidoControlador(this, PartidoRestService(), sesion)
        return controlador
    }

    override fun alIniciar() = controlador.cargar()

    fun mostrarPartidos(partidos: Map<String, List<PartidoModelo>>) {
        porDia = partidos
    }

    @Composable
    override fun Pantalla() {
        Marco("Partidos", "Paso 1 · Selección de partidos") {
            PasosCompra(1)
            Text("¿A qué partido quieres ir?", color = Texto, style = MaterialTheme.typography.headlineSmall)
            val dias = porDia
            if (dias != null && dias.isEmpty()) {
                EstadoVacio(R.drawable.ic_calendario, "No hay partidos disponibles",
                    "Cuando la Federación publique nuevos partidos aparecerán aquí.")
            }
            dias?.forEach { (dia, partidos) ->
                Sobretitulo(Formato.diaLargo(partidos.first().fecha))
                partidos.forEach { p ->
                    TarjetaPartido(p, {
                        ir(AsientosActivity::class.java) { putExtra(AsientosActivity.EXTRA_PARTIDO, p.codigo) }
                    })
                }
            }
        }
    }
}
