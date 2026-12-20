package ec.edu.monster.vista

import android.app.Activity
import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import ec.edu.monster.R
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.MenuControlador
import ec.edu.monster.modelo.PartidoModelo
import ec.edu.monster.modelo.SesionModelo
import ec.edu.monster.servicio.AutenticacionRestService
import ec.edu.monster.servicio.PartidoRestService

/**
 * Inicio: saludo con la foto de portada, accesos a las funciones del rol y los próximos partidos.
 *
 * @author Antonio Revilla
 */
class MenuActivity : ActividadBase() {

    companion object {
        const val EXTRA_SESION = "sesion"
        const val EXTRA_MENSAJE = "mensaje"
        const val EXTRA_ES_ERROR = "esError"

        /** Cierra todas las pantallas y vuelve al login, opcionalmente con un mensaje. */
        fun abrirLogin(actividad: Activity, mensaje: String? = null, esError: Boolean = true) {
            actividad.startActivity(
                Intent(actividad, LoginActivity::class.java)
                    .putExtra(EXTRA_MENSAJE, mensaje)
                    .putExtra(EXTRA_ES_ERROR, esError)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            actividad.finish()
        }

        /** Sesión recibida de la pantalla anterior, o null si no llegó. */
        fun leerSesion(intent: Intent): SesionModelo? =
            IntentCompat.getSerializableExtra(intent, EXTRA_SESION, SesionModelo::class.java)

        /** Abre otra pantalla pasándole la sesión. */
        fun abrir(actividad: Activity, destino: Class<*>, sesion: SesionModelo, extras: Intent.() -> Unit = {}) {
            actividad.startActivity(Intent(actividad, destino).putExtra(EXTRA_SESION, sesion).apply(extras))
        }
    }

    private lateinit var controlador: MenuControlador
    private var totalPartidos by mutableStateOf<Int?>(null)
    private var proximos by mutableStateOf<List<PartidoModelo>>(emptyList())

    override fun crearControlador(): ControladorBase {
        controlador = MenuControlador(this, AutenticacionRestService(), PartidoRestService(), sesion)
        return controlador
    }

    override fun alIniciar() = controlador.cargar()

    fun mostrarProximos(partidos: List<PartidoModelo>, total: Int) {
        proximos = partidos
        totalPartidos = total
    }

    fun volverAlLogin(texto: String, esError: Boolean) {
        abrirLogin(this, texto, esError)
    }

    @Composable
    override fun Pantalla() {
        Marco(
            titulo = "TicketPremium",
            subtitulo = "${sesion.nombre} · ${if (sesion.isAdmin) "Administrador" else "Cliente"}",
            accion = {
                BotonPeligro("Salir", { controlador.cerrarSesion() }, icono = R.drawable.ic_salir,
                    habilitado = !cargando)
            }
        ) {
            Portada()
            TituloSeccion("Copa Mundial FIFA 2026", "¿Qué deseas hacer?")
            TarjetaAccion("Comprar boletos", "Partidos disponibles con su fecha y estadio.", R.drawable.ic_balon,
                { ir(PartidosActivity::class.java) }, acento = true)
            TarjetaAccion("Carrito", "Tus asientos reservados y quién se sienta.", R.drawable.ic_carrito,
                { ir(CarritoActivity::class.java) })
            TarjetaAccion("Mis compras", "Tus facturas y boletos.", R.drawable.ic_factura,
                { ir(ComprasActivity::class.java) })
            if (sesion.isAdmin) {
                TarjetaAccion("Administración", "Catálogo, clientes, ventas y reporte.", R.drawable.ic_ajustes,
                    { ir(AdminActivity::class.java) })
            }
            TarjetaAccion("Estadios y cómo llegar", "Mapa de los 16 estadios y la mejor ruta en auto.",
                R.drawable.ic_ubicacion, { ir(MapaActivity::class.java) })
            TarjetaAccion("Conversor de moneda", "El precio de tus boletos en tu moneda.", R.drawable.ic_conversion,
                { ir(ConversionActivity::class.java) })
            TarjetaAccion("Mis créditos", "Revisa tus cuotas y paga la siguiente.", R.drawable.ic_tarjeta,
                { ir(CreditosActivity::class.java) })
            TarjetaAccion("Leer un código QR", "Escanea un código de TicketPremium y págalo.", R.drawable.ic_camara,
                { ir(CobroQRActivity::class.java) })
            TarjetaAccion("Mis pagos QR", "Pagos con código QR y sus comprobantes.", R.drawable.ic_qr,
                { ir(PagosQRActivity::class.java) })
            if (sesion.isAdmin) {
                TarjetaAccion("Cobros con QR", "Dashboard de los cobros recibidos y pendientes.", R.drawable.ic_comercio,
                    { ir(AdminQRActivity::class.java) })
            }
            if (proximos.isNotEmpty()) {
                TituloSeccion("Próximos partidos", "No te quedes sin tu lugar")
                proximos.forEach { p ->
                    TarjetaPartido(p, {
                        ir(AsientosActivity::class.java) { putExtra(AsientosActivity.EXTRA_PARTIDO, p.codigo) }
                    })
                }
            }
        }
    }

    /** Foto de portada con el degradado verde y el saludo, como el inicio del cliente web. */
    @Composable
    private fun Portada() {
        Box(Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(28.dp)).background(Bosque)) {
            Image(
                painter = painterResource(R.drawable.foto_login),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, -0.35f)
            )
            Box(
                Modifier.matchParentSize().background(
                    Brush.horizontalGradient(listOf(Bosque.copy(alpha = 0.9f), VerdeAccion.copy(alpha = 0.35f)))
                )
            )
            Column(Modifier.padding(Espacio.l), verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                Row { Chip("Selección de partidos", VerdePastel, Bosque, icono = R.drawable.ic_ticket) }
                Text("Hola, ${sesion.nombre}", color = Blanco, style = MaterialTheme.typography.headlineSmall)
                Text(totalPartidos?.let { "Hay $it partidos con boletos a la venta. Tu sesión está activa hasta las " +
                    "${Formato.hora(sesion.expiraEn)}." } ?: "Elige tu partido y asegura tu asiento.", color = VerdePastel,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(Espacio.xxs))
    }
}
