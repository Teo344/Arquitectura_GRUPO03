package ec.edu.monster.vista

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import ec.edu.monster.controlador.TicketControlador

/** Pantallas de la app; la navegación es el estado "pantalla". */
sealed interface Pantalla {
    data object Login : Pantalla
    data object Partidos : Pantalla
    data class Asientos(val partido: String) : Pantalla
    data object Carrito : Pantalla
    data object Compras : Pantalla
    data class Factura(val numero: String) : Pantalla
}

/**
 * Única actividad: guarda el controlador (Java) y muestra la pantalla actual
 * (Compose). configChanges en el manifiesto evita recrearla al girar.
 */
class MainActivity : ComponentActivity(), TicketControlador.Vista {

    private var pantalla by mutableStateOf<Pantalla>(Pantalla.Login)
    private var cargando by mutableStateOf(false)
    private val controlador = TicketControlador(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaTicket {
                BackHandler(enabled = pantalla !is Pantalla.Login && pantalla != Pantalla.Partidos) {
                    pantalla = Pantalla.Partidos
                }
                Scaffold(
                    containerColor = Colores.fondo,
                    bottomBar = { if (pantalla != Pantalla.Login) BarraInferior() }
                ) { margen ->
                    Box(Modifier.padding(margen).fillMaxSize()) {
                        when (val p = pantalla) {
                            Pantalla.Login -> LoginPantalla(cargando, ::ingresar)
                            Pantalla.Partidos -> PartidosPantalla(controlador) { pantalla = Pantalla.Asientos(it) }
                            is Pantalla.Asientos -> AsientosPantalla(controlador, p.partido, cargando) {
                                pantalla = Pantalla.Carrito
                            }
                            Pantalla.Carrito -> CarritoPantalla(controlador, cargando) { pantalla = Pantalla.Factura(it) }
                            Pantalla.Compras -> ComprasPantalla(controlador) { pantalla = Pantalla.Factura(it) }
                            is Pantalla.Factura -> FacturaPantalla(controlador, p.numero, cargando)
                        }
                        if (cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }

    @Composable
    private fun BarraInferior() {
        val admin = controlador.sesion()?.esAdmin() == true
        NavigationBar(containerColor = Colores.tarjeta) {
            Item("Partidos", android.R.drawable.ic_menu_today, pantalla is Pantalla.Partidos || pantalla is Pantalla.Asientos) {
                pantalla = Pantalla.Partidos
            }
            Item("Carrito", android.R.drawable.ic_menu_agenda, pantalla == Pantalla.Carrito) { pantalla = Pantalla.Carrito }
            Item(if (admin) "Facturas" else "Mis compras", android.R.drawable.ic_menu_recent_history,
                pantalla == Pantalla.Compras || pantalla is Pantalla.Factura) { pantalla = Pantalla.Compras }
            Item("Salir", android.R.drawable.ic_lock_power_off, false) {
                controlador.cerrarSesion { volverAlLogin("Sesión cerrada.") }
            }
        }
    }

    @Composable
    private fun RowScope.Item(texto: String, icono: Int, activo: Boolean, accion: () -> Unit) {
        NavigationBarItem(selected = activo, onClick = accion, label = { Text(texto) },
            icon = { Icon(painterResource(icono), contentDescription = null) })
    }

    private var credenciales = "" to ""

    // Android 17+ bloquea la red local (donde está el servidor) sin este permiso
    private val permisoRedLocal = registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) ingresar(credenciales.first, credenciales.second)
        else mostrarMensaje("Permita el acceso a la red local para conectar con el servidor.", true)
    }

    private fun ingresar(usuario: String, clave: String) {
        val permiso = "android.permission.ACCESS_LOCAL_NETWORK"
        if (Build.VERSION.SDK_INT >= 37 && checkSelfPermission(permiso) != PackageManager.PERMISSION_GRANTED) {
            credenciales = usuario to clave
            permisoRedLocal.launch(permiso)
            return
        }
        controlador.iniciarSesion(usuario, clave) { pantalla = Pantalla.Partidos }
    }

    override fun setProcesando(procesando: Boolean) {
        cargando = procesando
    }

    override fun mostrarMensaje(texto: String, esError: Boolean) {
        Toast.makeText(this, texto, if (esError) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()
    }

    override fun volverAlLogin(mensaje: String) {
        pantalla = Pantalla.Login
        mostrarMensaje(mensaje, false)
    }
}
