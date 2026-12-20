package ec.edu.monster.vista

import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as ColorAndroid
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ec.edu.monster.R
import ec.edu.monster.controlador.LoginControlador
import ec.edu.monster.controlador.VistaOperacion
import ec.edu.monster.modelo.SesionModelo
import ec.edu.monster.servicio.AutenticacionRestService

/**
 * Vista de acceso: la foto de portada con el velo verde y el formulario de cédula o correo y
 * contraseña. Solo muestra datos y delega al LoginControlador.
 *
 * @author Antonio Revilla
 */
class LoginActivity : ComponentActivity(), VistaOperacion {

    private lateinit var controlador: LoginControlador

    private var usuario by mutableStateOf("")
    private var clave by mutableStateOf("")
    private var mensaje by mutableStateOf<String?>(null)
    private var mensajeEsError by mutableStateOf(false)
    private var cargando by mutableStateOf(false)

    private var alConceder: () -> Unit = {}

    // Android 17+ bloquea la red local (donde está el servidor) sin este permiso
    private val solicitarPermisoRedLocal =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
            if (concedido) {
                alConceder()
            } else {
                mostrarMensaje("Permite el acceso a la red local para conectar con el servidor.", true)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(ColorAndroid.TRANSPARENT))
        controlador = LoginControlador(this, AutenticacionRestService())
        intent.getStringExtra(MenuActivity.EXTRA_MENSAJE)?.let {
            mostrarMensaje(it, intent.getBooleanExtra(MenuActivity.EXTRA_ES_ERROR, true))
        }
        setContent { TemaTicket { Pantalla() } }
    }

    override fun onDestroy() {
        controlador.detener()
        super.onDestroy()
    }

    // ---- Métodos que usa el controlador ----

    override fun mostrarMensaje(texto: String, esError: Boolean) {
        mensaje = texto
        mensajeEsError = esError
    }

    override fun setProcesando(procesando: Boolean) {
        cargando = procesando
    }

    override fun volverAlLogin(mensaje: String) {
        mostrarMensaje(mensaje, true)
    }

    fun limpiarClave() {
        clave = ""
    }

    fun abrirMenu(sesion: SesionModelo) {
        MenuActivity.abrir(this, MenuActivity::class.java, sesion)
        finish()
    }

    private fun iniciarSesion() = conRedLocal { controlador.iniciarSesion(usuario, clave) }

    private fun abrirRegistro() = conRedLocal { startActivity(Intent(this, RegistroActivity::class.java)) }

    /** Ejecuta la acción cuando la app ya puede usar la red local. */
    private fun conRedLocal(accion: () -> Unit) {
        if (Build.VERSION.SDK_INT >= 37 &&
            checkSelfPermission(PERMISO_RED_LOCAL) != PackageManager.PERMISSION_GRANTED
        ) {
            alConceder = accion
            solicitarPermisoRedLocal.launch(PERMISO_RED_LOCAL)
            return
        }
        accion()
    }

    private companion object {
        const val PERMISO_RED_LOCAL = "android.permission.ACCESS_LOCAL_NETWORK"
    }

    // ---- Interfaz ----

    @Composable
    private fun Pantalla() {
        ConAncho(Modifier.fillMaxSize().background(Superficie)) { clase ->
            if (clase == ClaseAncho.COMPACTO) {
                // Teléfono: foto arriba y la tarjeta de acceso montada sobre su borde inferior
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .imePadding()
                        .navigationBarsPadding()
                ) {
                    PanelFoto(Modifier.fillMaxWidth().height(340.dp), compacto = true)
                    Box(Modifier.offset(y = (-40).dp).padding(horizontal = Espacio.m)) {
                        Tarjeta { FormularioAcceso() }
                    }
                    PiePagina(Modifier.offset(y = (-24).dp))
                }
            } else {
                // Tablet: la foto a la izquierda y el formulario a la derecha
                Row(Modifier.fillMaxSize()) {
                    PanelFoto(Modifier.weight(1.1f).fillMaxHeight(), compacto = false)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .imePadding()
                            .navigationBarsPadding()
                            .statusBarsPadding()
                            .padding(Espacio.xl),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(Modifier.widthIn(max = Ancho.ACCESO)) {
                            Tarjeta { FormularioAcceso() }
                            PiePagina()
                        }
                    }
                }
            }
        }
    }

    /** Foto de portada con un velo verde bosque y los textos de marca, como el login web. */
    @Composable
    private fun PanelFoto(modifier: Modifier, compacto: Boolean) {
        Box(modifier.background(Bosque)) {
            Image(
                painter = painterResource(R.drawable.foto_login),
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, -0.35f)
            )
            Box(
                Modifier.matchParentSize().background(
                    Brush.verticalGradient(listOf(Bosque.copy(alpha = 0.35f), Bosque.copy(alpha = 0.85f)))
                )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(
                        start = Espacio.l, end = Espacio.l, top = Espacio.l,
                        bottom = if (compacto) Espacio.xxxl else Espacio.xl
                    ),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(36.dp).background(Blanco, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(painterResource(R.drawable.ic_ticket), contentDescription = null,
                            tint = VerdeAccion, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(Espacio.s))
                    Text("TICKETPREMIUM", color = Blanco, style = MaterialTheme.typography.labelMedium)
                }
                Column {
                    Chip("Copa Mundial FIFA 2026", VerdePastel, Bosque, icono = R.drawable.ic_balon)
                    Spacer(Modifier.height(Espacio.s))
                    Text(
                        "Vive el Mundial\ndesde tu asiento",
                        color = Blanco,
                        style = if (compacto) MaterialTheme.typography.headlineSmall
                        else MaterialTheme.typography.headlineMedium
                    )
                    Spacer(Modifier.height(Espacio.xs))
                    Text(
                        "Elige el partido, escoge tus asientos en el plano del estadio y paga en efectivo, con QR o con crédito directo.",
                        color = VerdePastel,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (!compacto) {
                        Spacer(Modifier.height(Espacio.m))
                        Row(horizontalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                            Chip("RESTful", Durazno, DuraznoTexto)
                            Chip("Java", VerdeSuave, VerdeHover)
                            Chip("BD en la nube", VerdeSuave, VerdeHover)
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun FormularioAcceso() {
        Sobretitulo("Bienvenido")
        Spacer(Modifier.height(Espacio.xs))
        Text("Iniciar sesión", color = Texto, style = MaterialTheme.typography.headlineSmall)
        Text("Ingresa con tu cédula o tu correo.", color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(Espacio.l))
        CampoTexto(
            etiqueta = "Cédula o correo",
            valor = usuario,
            alCambiar = { usuario = it },
            marcador = "Ej. 1712345678",
            habilitado = !cargando
        )
        Spacer(Modifier.height(Espacio.m))
        CampoTexto(
            etiqueta = "Contraseña",
            valor = clave,
            alCambiar = { clave = it },
            esClave = true,
            accionTeclado = ImeAction.Done,
            alConfirmar = { iniciarSesion() },
            habilitado = !cargando
        )
        Spacer(Modifier.height(Espacio.l))
        BotonPrimario("Ingresar", { iniciarSesion() }, cargando = cargando, icono = R.drawable.ic_siguiente)
        Spacer(Modifier.height(Espacio.xs))
        BotonSecundario("Crear una cuenta", { abrirRegistro() }, habilitado = !cargando, icono = R.drawable.ic_usuario)
        mensaje?.let {
            Spacer(Modifier.height(Espacio.m))
            Alerta(it, mensajeEsError)
        }
    }

    @Composable
    private fun PiePagina(modifier: Modifier = Modifier) {
        Text(
            "Cliente móvil · TicketPremium RESTful · Grupo 03",
            modifier = modifier.fillMaxWidth().padding(Espacio.m),
            color = TextoSecundario,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
