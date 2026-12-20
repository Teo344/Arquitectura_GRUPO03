package ec.edu.monster.vista

import android.content.Intent
import android.graphics.Color as ColorAndroid
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import ec.edu.monster.R
import ec.edu.monster.controlador.RegistroControlador
import ec.edu.monster.controlador.VistaOperacion
import ec.edu.monster.modelo.SesionModelo
import ec.edu.monster.servicio.AutenticacionRestService

/** Géneros que acepta el servidor. */
val GENEROS = listOf("MASCULINO" to "Masculino", "FEMENINO" to "Femenino", "OTRO" to "Otro")

/**
 * Registro de un cliente nuevo (mayor de edad); al crear la cuenta queda con la sesión iniciada.
 *
 * @author Antonio Revilla
 */
class RegistroActivity : ComponentActivity(), VistaOperacion {

    private lateinit var controlador: RegistroControlador
    private val valores = mutableStateMapOf<String, String>()
    private var mensaje by mutableStateOf<String?>(null)
    private var mensajeEsError by mutableStateOf(false)
    private var cargando by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.light(ColorAndroid.TRANSPARENT, ColorAndroid.TRANSPARENT))
        controlador = RegistroControlador(this, AutenticacionRestService())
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
        if (procesando) {
            mensaje = null
        }
    }

    override fun volverAlLogin(mensaje: String) {
        MenuActivity.abrirLogin(this, mensaje)
    }

    /** La cuenta quedó creada y con sesión: se abre el inicio sin dejar el login detrás. */
    fun abrirMenu(sesion: SesionModelo) {
        MenuActivity.abrir(this, MenuActivity::class.java, sesion) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        finish()
    }

    // ---- Interfaz ----

    @Composable
    private fun Pantalla() {
        Column(Modifier.fillMaxSize().background(Superficie)) {
            BarraSuperior("Crear una cuenta", "Cliente nuevo", alVolver = { finish() })
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(Espacio.m)
            ) {
                ContenidoCentrado(Ancho.ACCESO) {
                    Text("Para comprar tus boletos necesitas ser mayor de edad.", color = TextoSecundario,
                        style = MaterialTheme.typography.bodyMedium)
                    Tarjeta {
                        Campo("cedula", "Cédula", "10 dígitos", KeyboardType.Number)
                        Campo("nombre", "Nombre")
                        Campo("apellido", "Apellido")
                        Campo("fechaNacimiento", "Fecha de nacimiento", "1990-05-20", KeyboardType.Number)
                        CampoLista("Género", GENEROS, GENEROS.firstOrNull { it.first == valores["genero"] },
                            { it.second }, { valores["genero"] = it.first }, habilitado = !cargando)
                        Spacer(Modifier.height(Espacio.m))
                        Campo("telefono", "Teléfono (opcional)", tipo = KeyboardType.Phone)
                        Campo("email", "Correo", "nombre@correo.com", KeyboardType.Email)
                        Campo("clave", "Contraseña", "Mínimo 6 caracteres", clave = true)
                        Campo("clave2", "Repite la contraseña", clave = true, ultimo = true)
                        mensaje?.let {
                            Alerta(it, mensajeEsError)
                            Spacer(Modifier.height(Espacio.m))
                        }
                        BotonPrimario("Crear mi cuenta", { registrar() }, cargando = cargando,
                            icono = R.drawable.ic_exito)
                        Spacer(Modifier.height(Espacio.xs))
                        BotonSecundario("Ya tengo cuenta", { finish() }, habilitado = !cargando,
                            icono = R.drawable.ic_volver)
                    }
                }
            }
        }
    }

    private fun registrar() = controlador.registrar(HashMap(valores))

    @Composable
    private fun Campo(campo: String, etiqueta: String, marcador: String? = null,
                      tipo: KeyboardType = KeyboardType.Text, clave: Boolean = false, ultimo: Boolean = false) {
        CampoTexto(
            etiqueta = etiqueta,
            valor = valores[campo] ?: "",
            alCambiar = { valores[campo] = it },
            marcador = marcador,
            esClave = clave,
            tipoTeclado = tipo,
            accionTeclado = if (ultimo) ImeAction.Done else ImeAction.Next,
            alConfirmar = { if (ultimo) registrar() },
            habilitado = !cargando
        )
        Spacer(Modifier.height(Espacio.m))
    }
}
