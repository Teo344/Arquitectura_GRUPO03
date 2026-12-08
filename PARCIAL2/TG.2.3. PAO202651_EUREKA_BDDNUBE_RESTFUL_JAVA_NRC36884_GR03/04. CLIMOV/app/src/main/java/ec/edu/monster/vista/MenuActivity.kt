package ec.edu.monster.vista

import android.app.Activity
import android.content.Intent
import android.graphics.Color as ColorAndroid
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.IntentCompat
import ec.edu.monster.R
import ec.edu.monster.controlador.MenuControlador
import ec.edu.monster.controlador.OpcionMenu
import ec.edu.monster.modelo.SesionModelo
import ec.edu.monster.modelo.TipoTransaccion
import ec.edu.monster.servicio.AutenticacionRestService

/**
 * Vista del menú principal: muestra la sesión y las opciones del rol (cajero: ventanilla; cliente:
 * banca en línea) agrupadas por sección, y delega cada opción al MenuControlador.
 */
class MenuActivity : ComponentActivity() {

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
    private lateinit var sesion: SesionModelo
    private var cargando by mutableStateOf(false)
    private var mensaje by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val recibida = leerSesion(intent)
        if (recibida == null) {
            abrirLogin(this, "Inicia sesión para continuar.")
            return
        }
        sesion = recibida
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(ColorAndroid.TRANSPARENT))
        controlador = MenuControlador(this, AutenticacionRestService(), sesion)
        setContent { TemaEureka { Pantalla() } }
    }

    override fun onDestroy() {
        if (::controlador.isInitialized) {
            controlador.detener()
        }
        super.onDestroy()
    }

    // ---- Métodos que usa el controlador ----

    fun setProcesando(procesando: Boolean) {
        cargando = procesando
    }

    fun mostrarMensaje(texto: String, @Suppress("UNUSED_PARAMETER") esError: Boolean) {
        mensaje = texto
    }

    /** Abre la pantalla de la opción elegida. */
    fun mostrarOpcion(opcion: OpcionMenu) {
        mensaje = null
        when (opcion) {
            OpcionMenu.CONSULTAR_CUENTA -> abrir(this, CuentaActivity::class.java, sesion) {
                putExtra(CuentaActivity.EXTRA_MOVIMIENTOS, false)
            }
            OpcionMenu.MOVIMIENTOS -> abrir(this, CuentaActivity::class.java, sesion) {
                putExtra(CuentaActivity.EXTRA_MOVIMIENTOS, true)
            }
            OpcionMenu.MIS_CUENTAS -> abrir(this, MisCuentasActivity::class.java, sesion)
            OpcionMenu.DEPOSITO -> transaccion(TipoTransaccion.DEPOSITO)
            OpcionMenu.RETIRO -> transaccion(TipoTransaccion.RETIRO)
            OpcionMenu.TRANSFERENCIA -> transaccion(TipoTransaccion.TRANSFERENCIA)
            OpcionMenu.CONVERTIR_MONEDA -> abrir(this, ConversionActivity::class.java, sesion) {
                putExtra(ConversionActivity.EXTRA_SALDOS, false)
            }
            OpcionMenu.SALDOS_EN_OTRA_MONEDA -> abrir(this, ConversionActivity::class.java, sesion) {
                putExtra(ConversionActivity.EXTRA_SALDOS, true)
            }
            OpcionMenu.AGENCIAS -> abrir(this, AgenciaActivity::class.java, sesion)
            OpcionMenu.COMERCIOS_QR -> abrir(this, ComercioActivity::class.java, sesion)
            OpcionMenu.PAGAR_QR -> abrir(this, PagoQRActivity::class.java, sesion)
            OpcionMenu.HISTORIAL_PAGOS -> abrir(this, PagosActivity::class.java, sesion) {
                putExtra(PagosActivity.EXTRA_COMPROBANTE, false)
            }
            OpcionMenu.COMPROBANTE -> abrir(this, PagosActivity::class.java, sesion) {
                putExtra(PagosActivity.EXTRA_COMPROBANTE, true)
            }
            OpcionMenu.COBROS -> abrir(this, CobrosActivity::class.java, sesion)
        }
    }

    private fun transaccion(tipo: TipoTransaccion) {
        abrir(this, TransaccionActivity::class.java, sesion) { putExtra(TransaccionActivity.EXTRA_TIPO, tipo.name) }
    }

    fun volverAlLogin(mensaje: String, esError: Boolean) {
        abrirLogin(this, mensaje, esError)
    }

    // ---- Interfaz ----

    /** Texto, icono y sección de cada opción; el acento cian marca las acciones principales. */
    private class Presentacion(
        val titulo: String,
        val descripcion: String,
        val icono: Int,
        val seccion: String,
        val acento: Boolean = false
    )

    private fun presentacion(opcion: OpcionMenu): Presentacion {
        val cliente = sesion.isCliente
        return when (opcion) {
            OpcionMenu.CONSULTAR_CUENTA -> Presentacion("Consultar cuenta",
                "Titular, moneda, saldo y estado de una cuenta.", R.drawable.ic_cuenta, "Cuentas")
            OpcionMenu.MIS_CUENTAS -> Presentacion("Mis cuentas y saldos",
                "Todas tus cuentas y el total por moneda.", R.drawable.ic_cuenta, "Cuentas")
            OpcionMenu.MOVIMIENTOS -> Presentacion("Movimientos",
                if (cliente) "Historial de ingresos y salidas de una cuenta tuya."
                else "Historial de ingresos y salidas de una cuenta.", R.drawable.ic_movimientos, "Cuentas")
            OpcionMenu.DEPOSITO -> Presentacion("Depósito",
                "Suma un importe al saldo de una cuenta.", R.drawable.ic_deposito, "Transacciones")
            OpcionMenu.RETIRO -> Presentacion("Retiro",
                "Descuenta un importe con saldo suficiente.", R.drawable.ic_retiro, "Transacciones")
            OpcionMenu.TRANSFERENCIA -> Presentacion(if (cliente) "Transferir" else "Transferencia",
                if (cliente) "Envía dinero desde una de tus cuentas." else "Mueve fondos entre cuentas de la misma moneda.",
                R.drawable.ic_transferencia, if (cliente) "Cuentas" else "Transacciones", acento = true)
            OpcionMenu.CONVERTIR_MONEDA -> Presentacion("Convertir moneda",
                "Equivalencia de un importe con la tasa del día.", R.drawable.ic_conversion, "Servicios")
            OpcionMenu.SALDOS_EN_OTRA_MONEDA -> Presentacion("Mis saldos en otra moneda",
                "Cuánto suman tus cuentas en USD, PEN, EUR...", R.drawable.ic_conversion, "Servicios")
            OpcionMenu.AGENCIAS -> Presentacion("Agencias y ruta",
                "Mapa de agencias y cómo llegar desde donde estás.", R.drawable.ic_agencia, "Servicios")
            OpcionMenu.COMERCIOS_QR -> Presentacion("Comercios y códigos QR",
                "Genera, muestra, activa o desactiva los QR de cobro.", R.drawable.ic_qr, "Servicios", acento = true)
            OpcionMenu.PAGAR_QR -> Presentacion("Pagar con QR",
                "Escanea el código del comercio y paga.", R.drawable.ic_qr, "Pagos con QR", acento = true)
            OpcionMenu.HISTORIAL_PAGOS -> Presentacion("Historial de pagos",
                "Tus pagos con QR, del más reciente al más antiguo.", R.drawable.ic_historial, "Pagos con QR")
            OpcionMenu.COMPROBANTE -> Presentacion("Ver un comprobante",
                "Busca un pago por su referencia PQR-...", R.drawable.ic_movimientos, "Pagos con QR")
            OpcionMenu.COBROS -> Presentacion(if (cliente) "Cobros recibidos" else "Cobros de los comercios",
                if (cliente) "Pagos recibidos en los comercios de tus cuentas."
                else "Pagos con QR recibidos por todos los comercios.",
                R.drawable.ic_cobros, if (cliente) "Pagos con QR" else "Servicios")
        }
    }

    @Composable
    private fun Pantalla() {
        val subtitulo = if (sesion.isCajero) "Cajero · Sucursal ${sesion.codigoSucursal ?: "-"} · ${sesion.sucursal ?: "-"}"
        else "Cliente ${sesion.codigoCliente ?: "-"} · Banca en línea"
        // Secciones en el orden en que aparece su primera opción
        val secciones = controlador.opciones().groupBy { presentacion(it).seccion }

        PantallaBase(
            titulo = "Hola, ${sesion.nombreEmpleado ?: "usuario"}",
            subtitulo = subtitulo,
            alVolver = null,
            accion = {
                BotonPeligro("Salir", { controlador.cerrarSesion() }, icono = R.drawable.ic_salir,
                    habilitado = !cargando)
            }
        ) { clase ->
            val columnas = when (clase) {
                ClaseAncho.COMPACTO -> 1
                ClaseAncho.MEDIO -> 2
                ClaseAncho.AMPLIO -> 3
            }
            ContenidoCentrado(Ancho.CONTENIDO) {
                Column {
                    Sobretitulo(if (sesion.isCajero) "Panel de ventanilla" else "Mi banca en línea")
                    Text("¿Qué deseas hacer hoy?", color = Texto, style = MaterialTheme.typography.headlineSmall)
                }
                Row {
                    Chip(
                        "Sesión activa hasta las ${horaLocal(sesion.expiraEn)} · se renueva con cada operación",
                        CianSuave, CianTextoOscuro, icono = R.drawable.ic_info, colorIcono = CianTexto
                    )
                }
                mensaje?.let { Alerta(it, true) }
                secciones.forEach { (seccion, opciones) ->
                    Spacer(Modifier.height(Espacio.xs))
                    TituloSeccion(seccion, tituloDe(seccion))
                    Cuadricula(opciones, columnas)
                }
            }
        }
    }

    private fun tituloDe(seccion: String): String = when (seccion) {
        "Cuentas" -> if (sesion.isCliente) "Saldos, movimientos y transferencias" else "Información de cuentas"
        "Transacciones" -> "Registrar una operación"
        "Pagos con QR" -> "Paga en comercios"
        else -> if (sesion.isCajero) "Monedas, agencias y comercios" else "Monedas y agencias"
    }

    /** Distribuye las tarjetas en filas de n columnas del mismo ancho. */
    @Composable
    private fun Cuadricula(opciones: List<OpcionMenu>, columnas: Int) {
        Column(verticalArrangement = Arrangement.spacedBy(Espacio.m)) {
            opciones.chunked(columnas).forEach { fila ->
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.m)) {
                    fila.forEach { opcion ->
                        val p = presentacion(opcion)
                        TarjetaAccion(
                            titulo = p.titulo,
                            descripcion = p.descripcion,
                            icono = p.icono,
                            alPulsar = { controlador.abrir(opcion) },
                            modifier = Modifier.weight(1f),
                            acento = p.acento,
                            habilitado = !cargando
                        )
                    }
                    repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}
