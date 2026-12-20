package ec.edu.monster.vista

import android.app.Activity
import android.graphics.Color as ColorAndroid
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ec.edu.monster.R
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.VistaOperacion
import ec.edu.monster.modelo.SesionModelo

/**
 * Base de las pantallas que necesitan sesión: lee la sesión (o vuelve al login), aplica el tema,
 * crea el controlador y lo detiene al cerrar, y ofrece al controlador lo que pide VistaOperacion
 * (espera, mensaje y regreso al login). Dibuja el marco común: barra superior y la navegación del
 * cliente web (Inicio, Partidos, Carrito, Mis compras y Administración) como barra inferior.
 *
 * @author Antonio Revilla
 */
abstract class ActividadBase : ComponentActivity(), VistaOperacion {

    protected lateinit var sesion: SesionModelo
    protected var mensaje by mutableStateOf<String?>(null)
    protected var mensajeEsError by mutableStateOf(false)
    protected var cargando by mutableStateOf(false)
    private var avisos by mutableIntStateOf(0)
    private var controladorBase: ControladorBase? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val recibida = MenuActivity.leerSesion(intent)
        if (recibida == null) {
            MenuActivity.abrirLogin(this, "Inicia sesión para continuar.")
            return
        }
        sesion = recibida
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(ColorAndroid.TRANSPARENT, ColorAndroid.TRANSPARENT))
        controladorBase = crearControlador()
        setContent { TemaTicket { Pantalla() } }
        alIniciar()
    }

    override fun onDestroy() {
        controladorBase?.detener()
        super.onDestroy()
    }

    /** Crea el controlador de la pantalla (se detiene solo al cerrarla). */
    protected abstract fun crearControlador(): ControladorBase

    /** Contenido de la pantalla. */
    @Composable
    protected abstract fun Pantalla()

    /** Primera carga de datos, después de dibujar la pantalla. */
    protected open fun alIniciar() {}

    // ---- Métodos que usa el controlador ----

    override fun setProcesando(procesando: Boolean) {
        cargando = procesando
        if (procesando) {
            mensaje = null
        }
    }

    override fun mostrarMensaje(texto: String, esError: Boolean) {
        mensaje = texto
        mensajeEsError = esError
        if (esError || subirConAviso) {
            avisos++
        }
    }

    override fun volverAlLogin(mensaje: String) {
        MenuActivity.abrirLogin(this, "$mensaje. Inicia sesión nuevamente.")
    }

    // ---- Navegación ----

    /** Abre otra pantalla con la sesión; si no es el inicio, esta se cierra para no apilar pestañas. */
    protected fun ir(destino: Class<out Activity>, extras: android.content.Intent.() -> Unit = {}) {
        if (destino == javaClass) {
            return
        }
        MenuActivity.abrir(this, destino, sesion, extras)
        if (this !is MenuActivity) {
            finish()
        }
    }

    /** Abre una pantalla de detalle encima de esta (Volver regresa aquí). */
    protected fun abrirEncima(destino: Class<out Activity>, extras: android.content.Intent.() -> Unit = {}) {
        MenuActivity.abrir(this, destino, sesion, extras)
    }

    /** Destino de la barra inferior y la pantalla que abre. */
    private class Destino(val texto: String, val icono: Int, val pantalla: Class<out Activity>)

    private fun destinos(): List<Destino> = buildList {
        add(Destino("Inicio", R.drawable.ic_inicio, MenuActivity::class.java))
        add(Destino("Partidos", R.drawable.ic_balon, PartidosActivity::class.java))
        add(Destino("Carrito", R.drawable.ic_carrito, CarritoActivity::class.java))
        add(Destino("Compras", R.drawable.ic_ticket, ComprasActivity::class.java))
        if (sesion.isAdmin) {
            add(Destino("Admin", R.drawable.ic_ajustes, AdminActivity::class.java))
        }
    }

    /** Pestaña marcada en la barra inferior (la pantalla de detalle marca la de su sección). */
    protected open val pestana: Class<out Activity> get() = javaClass

    /** Si los avisos que no son errores también llevan la pantalla arriba, donde se muestran. */
    protected open val subirConAviso get() = true

    /**
     * Marco de la pantalla: barra superior con título, contenido desplazable con el último mensaje
     * y barra de navegación inferior.
     */
    @Composable
    protected fun Marco(
        titulo: String,
        subtitulo: String,
        alVolver: (() -> Unit)? = null,
        accion: (@Composable () -> Unit)? = null,
        contenido: @Composable ColumnScope.() -> Unit
    ) {
        val desplazamiento = rememberScrollState()
        // El mensaje sale arriba: se sube para que siempre se vea
        LaunchedEffect(avisos) { desplazamiento.animateScrollTo(0) }
        Column(Modifier.fillMaxSize().background(Superficie)) {
            BarraSuperior(titulo, subtitulo, alVolver = alVolver, accion = accion)
            if (cargando) {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = VerdeAccion, trackColor = VerdePastel)
            } else {
                Spacer(Modifier.height(4.dp))
            }
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(desplazamiento)
                    .imePadding()
                    .padding(Espacio.m)
            ) {
                ContenidoCentrado(Ancho.CONTENIDO) {
                    mensaje?.let {
                        Alerta(it, mensajeEsError)
                        Spacer(Modifier.height(Espacio.m))
                    }
                    contenido()
                }
            }
            NavigationBar(containerColor = Blanco, tonalElevation = 0.dp) {
                destinos().forEach { d ->
                    NavigationBarItem(
                        selected = d.pantalla == pestana,
                        onClick = { ir(d.pantalla) },
                        icon = { Icon(painterResource(d.icono), contentDescription = null, Modifier.size(22.dp)) },
                        label = { Text(d.texto, style = MaterialTheme.typography.bodySmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = VerdeHover,
                            selectedTextColor = VerdeHover,
                            indicatorColor = VerdePastel,
                            unselectedIconColor = TextoSecundario,
                            unselectedTextColor = TextoSecundario
                        )
                    )
                }
            }
        }
    }
}
