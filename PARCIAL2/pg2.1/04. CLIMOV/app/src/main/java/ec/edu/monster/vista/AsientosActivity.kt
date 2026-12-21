package ec.edu.monster.vista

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
import androidx.compose.ui.unit.dp
import ec.edu.monster.R
import ec.edu.monster.controlador.AsientoControlador
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.modelo.LocalidadModelo
import ec.edu.monster.modelo.PlanoModelo
import ec.edu.monster.servicio.CompraRestService
import ec.edu.monster.servicio.PartidoRestService
import java.math.BigDecimal

/**
 * Paso 2 · Funcionalidad 2: localidades con precio y el plano del estadio. Tocar un asiento libre lo
 * agrega al carrito; tocar uno propio lo quita.
 *
 * @author Antonio Revilla
 */
class AsientosActivity : ActividadBase() {

    companion object {
        const val EXTRA_PARTIDO = "partido"
    }

    private lateinit var controlador: AsientoControlador
    private lateinit var codigoPartido: String
    private var plano by mutableStateOf<PlanoModelo?>(null)
    private var localidades by mutableStateOf<List<LocalidadModelo>>(emptyList())

    /** Al tocar un asiento el plano no se mueve: el asiento cambia de color. */
    override val subirConAviso get() = false

    override val pestana get() = PartidosActivity::class.java

    override fun crearControlador(): ControladorBase {
        codigoPartido = intent.getStringExtra(EXTRA_PARTIDO) ?: ""
        controlador = AsientoControlador(this, PartidoRestService(), CompraRestService(), sesion)
        return controlador
    }

    override fun alIniciar() = controlador.cargar(codigoPartido)

    fun mostrarPlano(nuevo: PlanoModelo, lista: List<LocalidadModelo>) {
        plano = nuevo
        localidades = lista
    }

    fun actualizarPlano(nuevo: PlanoModelo) {
        plano = nuevo
    }

    @Composable
    override fun Pantalla() {
        val actual = plano
        Marco(
            titulo = actual?.partido?.nombre ?: "Asientos",
            subtitulo = "Paso 2 · Elige tus asientos",
            alVolver = { ir(PartidosActivity::class.java) }
        ) {
            PasosCompra(2)
            if (actual == null) {
                return@Marco
            }
            actual.partido?.let { p ->
                Tarjeta {
                    Text(p.nombre, color = Texto, style = MaterialTheme.typography.titleLarge)
                    Text("${Formato.fecha(p.fecha)} · ${Formato.valorO(p.estadio)}", color = TextoSecundario,
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
            Tarjeta {
                Sobretitulo("Localidades y precios")
                Spacer(Modifier.height(Espacio.xs))
                if (localidades.isEmpty()) {
                    Text("No quedan boletos para este partido.", color = TextoSecundario,
                        style = MaterialTheme.typography.bodyMedium)
                }
                localidades.forEach { l ->
                    FilaDato(l.descripcion ?: l.codigoFifa, "${Formato.importe(l.precio)} · ${l.disponibilidad ?: 0} libres")
                }
            }
            Text("Toca un asiento libre para agregarlo a tu carrito; tócalo otra vez para quitarlo.",
                color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
            val precios: Map<String, BigDecimal> = localidades.filter { it.precio != null }
                .associate { it.codigo to it.precio }
            PlanoEstadio(actual, admin = false, elegido = null, precios = precios) { a ->
                if (cargando) return@PlanoEstadio
                if (a.isReservadoPorMi) controlador.liberar(codigoPartido, a.codigo, a.etiqueta)
                else controlador.reservar(codigoPartido, a.codigo, a.etiqueta)
            }
            Tarjeta {
                Sobretitulo("Tu selección en este partido")
                Spacer(Modifier.height(Espacio.xs))
                val mios = actual.mios
                if (mios.isEmpty()) {
                    Text("Aún no eliges asientos.", color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
                }
                mios.forEach { a ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoEnCaja(R.drawable.ic_asiento, VerdeSuave, VerdeAccion, 36.dp)
                        Spacer(Modifier.width(Espacio.s))
                        Text(a.etiqueta, color = Texto, style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f))
                        Text(Formato.importe(precios[a.codLocalidad]), color = Bosque,
                            style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(Modifier.height(Espacio.m))
                BotonPrimario("Ir al carrito", { ir(CarritoActivity::class.java) }, icono = R.drawable.ic_carrito)
                Spacer(Modifier.height(Espacio.xs))
                BotonSecundario("Cambiar de partido", { ir(PartidosActivity::class.java) }, icono = R.drawable.ic_volver)
            }
            if (sesion.isAdmin) {
                TarjetaOcupantes(actual) { numero ->
                    abrirEncima(FacturaActivity::class.java) {
                        putExtra(FacturaActivity.EXTRA_NUMERO, numero)
                        putExtra(EXTRA_DESDE_ADMIN, true)
                    }
                }
            }
        }
    }
}
