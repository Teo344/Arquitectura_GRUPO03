package ec.edu.monster.vista

import android.graphics.Color as ColorAndroid
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.VistaOperacion
import ec.edu.monster.modelo.SesionModelo

/**
 * Base de las pantallas que necesitan sesión: lee la sesión (o vuelve al login), aplica el tema,
 * crea el controlador y lo detiene al cerrar, y ofrece al controlador lo que pide VistaOperacion
 * (espera, mensaje y regreso al login). Una pantalla nueva solo crea su controlador y dibuja su
 * contenido.
 */
abstract class ActividadBase : ComponentActivity(), VistaOperacion {

    protected lateinit var sesion: SesionModelo
    protected var mensaje by mutableStateOf<String?>(null)
    protected var mensajeEsError by mutableStateOf(false)
    protected var cargando by mutableStateOf(false)
    private var controladorBase: ControladorBase? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val recibida = MenuActivity.leerSesion(intent)
        if (recibida == null) {
            MenuActivity.abrirLogin(this, "Inicia sesión para continuar.")
            return
        }
        sesion = recibida
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(ColorAndroid.TRANSPARENT))
        controladorBase = crearControlador()
        setContent { TemaEureka { Pantalla() } }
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
    }

    override fun volverAlLogin(mensaje: String) {
        MenuActivity.abrirLogin(this, "$mensaje. Inicia sesión nuevamente.")
    }

    /** Alerta con el último mensaje, si hay. */
    @Composable
    protected fun MensajeActual() {
        mensaje?.let {
            Spacer(Modifier.height(Espacio.m))
            Alerta(it, mensajeEsError)
        }
    }
}
