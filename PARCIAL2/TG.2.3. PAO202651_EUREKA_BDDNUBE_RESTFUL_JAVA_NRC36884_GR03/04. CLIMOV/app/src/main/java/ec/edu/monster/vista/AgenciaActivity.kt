package ec.edu.monster.vista

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.view.MotionEvent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.toColorInt
import ec.edu.monster.R
import ec.edu.monster.controlador.AgenciaControlador
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.modelo.AgenciaModelo
import ec.edu.monster.modelo.RutaModelo
import ec.edu.monster.servicio.AgenciaRestService
import java.io.File
import java.util.Locale
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

/**
 * Agencias (RF-11) y ruta hasta una agencia (RF-12). El mapa (osmdroid con mosaicos de
 * OpenStreetMap) solo dibuja lo que devuelve el servidor: las agencias y la línea de cada ruta.
 * El origen sale del GPS (LocationManager), de un toque en el mapa, de un punto conocido de Quito
 * o se escribe a mano. Si se niega el permiso de ubicación, la pantalla sigue funcionando.
 */
class AgenciaActivity : ActividadBase() {

    private lateinit var controlador: AgenciaControlador
    private var agencias by mutableStateOf<List<AgenciaModelo>>(emptyList())
    private var agencia by mutableStateOf<AgenciaModelo?>(null)
    private var latitud by mutableStateOf("")
    private var longitud by mutableStateOf("")
    private var ruta by mutableStateOf<RutaModelo?>(null)
    private var alternativa by mutableStateOf(0)
    private var mapa: MapView? = null
    // Ruta y alternativa que ya se encuadraron en el mapa (para no volver a encuadrar al escribir)
    private var encuadrada: Pair<RutaModelo, Int>? = null

    private val QUITO = GeoPoint(-0.2, -78.5)

    private val pedirUbicacion =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permisos ->
            if (permisos.values.any { it }) {
                buscarUbicacion()
            } else {
                mostrarMensaje("Sin permiso de ubicación. Toca el mapa o elige un punto conocido.", false)
            }
        }

    override fun crearControlador(): ControladorBase {
        // osmdroid guarda los mosaicos en la caché de la app (no pide permiso de almacenamiento)
        Configuration.getInstance().apply {
            userAgentValue = packageName
            osmdroidBasePath = File(cacheDir, "osmdroid")
            osmdroidTileCache = File(cacheDir, "osmdroid/mosaicos")
        }
        controlador = AgenciaControlador(this, AgenciaRestService(), sesion)
        return controlador
    }

    override fun alIniciar() {
        controlador.cargarAgencias()
    }

    override fun onResume() {
        super.onResume()
        mapa?.onResume()
    }

    override fun onPause() {
        mapa?.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        mapa?.onDetach()
        mapa = null
        super.onDestroy()
    }

    // ---- Métodos que usa el controlador ----

    fun mostrarAgencias(lista: List<AgenciaModelo>) {
        agencias = lista
    }

    fun mostrarRuta(resultado: RutaModelo) {
        ruta = resultado
        alternativa = resultado.indiceMasRapida.coerceIn(0, maxOf(0, resultado.alternativas.size - 1))
    }

    // ---- Ubicación ----

    private fun usarMiUbicacion() {
        val concedido = checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (concedido) {
            buscarUbicacion()
        } else {
            pedirUbicacion.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    @SuppressLint("MissingPermission")
    private fun buscarUbicacion() {
        val gestor = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val proveedor = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .firstOrNull { gestor.isProviderEnabled(it) }
        if (proveedor == null) {
            mostrarMensaje("La ubicación del teléfono está apagada. Actívala, toca el mapa o elige un punto conocido.", true)
            return
        }
        mostrarMensaje("Buscando tu ubicación...", false)
        val alObtener: (Location?) -> Unit = { ubicacion ->
            if (ubicacion == null) {
                mostrarMensaje("No se pudo obtener tu ubicación. Toca el mapa o elige un punto conocido.", true)
            } else {
                fijarOrigen(ubicacion.latitude, ubicacion.longitude)
                mostrarMensaje("Ubicación encontrada. Ahora pulsa Calcular ruta.", false)
                mapa?.controller?.animateTo(GeoPoint(ubicacion.latitude, ubicacion.longitude), 14.0, 600L)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            gestor.getCurrentLocation(proveedor, null, mainExecutor) { alObtener(it) }
        } else {
            @Suppress("DEPRECATION")
            gestor.requestSingleUpdate(proveedor, object : LocationListener {
                override fun onLocationChanged(location: Location) = alObtener(location)

                // En Android 7 a 10 estos métodos no tienen implementación por defecto
                override fun onProviderEnabled(provider: String) {}

                override fun onProviderDisabled(provider: String) {}

                @Deprecated("Solo se llama en Android 10 o anterior")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            }, Looper.getMainLooper())
        }
    }

    private fun fijarOrigen(lat: Double, lon: Double) {
        latitud = String.format(Locale.US, "%.6f", lat)
        longitud = String.format(Locale.US, "%.6f", lon)
    }

    private fun calcular() {
        controlador.calcularRuta(agencia?.codigo, latitud, longitud)
    }

    // ---- Interfaz ----

    @Composable
    override fun Pantalla() {
        PantallaBase("Agencias y ruta", "Encuentra una agencia y cómo llegar", alVolver = { finish() }) { clase ->
            if (clase == ClaseAncho.AMPLIO) {
                ContenidoCentrado(Ancho.CONTENIDO) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Espacio.l)) {
                        Column(Modifier.weight(0.42f)) { Formulario() }
                        Column(Modifier.weight(0.58f), verticalArrangement = Arrangement.spacedBy(Espacio.m)) {
                            Mapa()
                            Resultado()
                        }
                    }
                }
            } else {
                ContenidoCentrado(Ancho.FORMULARIO) {
                    Mapa()
                    Formulario()
                    Resultado()
                }
            }
        }
    }

    @Composable
    private fun Formulario() {
        Tarjeta {
            Sobretitulo("Cómo llegar")
            Text("Calcular la ruta", color = Texto, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(Espacio.m))
            CampoLista(
                etiqueta = "1. Agencia de destino",
                opciones = agencias,
                seleccionada = agencia,
                texto = { "${it.nombre} (${it.codigo})" },
                alSeleccionar = { agencia = it },
                ayuda = "También puedes tocar una agencia en el mapa",
                marcador = "Elige una agencia",
                habilitado = !cargando
            )
            Spacer(Modifier.height(Espacio.m))
            Text("2. ¿Desde dónde sales?", color = Texto, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(Espacio.xs))
            BotonSecundario("Usar mi ubicación actual", { usarMiUbicacion() }, habilitado = !cargando,
                icono = R.drawable.ic_ubicacion)
            Text("O toca el mapa, elige un punto conocido o escribe las coordenadas.", color = TextoSecundario,
                style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(Espacio.m))
            CampoLista(
                etiqueta = "Punto conocido de Quito",
                opciones = AgenciaControlador.PUNTOS_QUITO,
                seleccionada = AgenciaControlador.PUNTOS_QUITO.firstOrNull { it[1] == latitud && it[2] == longitud },
                texto = { it[0] },
                alSeleccionar = {
                    latitud = it[1]
                    longitud = it[2]
                    mapa?.controller?.animateTo(GeoPoint(it[1].toDouble(), it[2].toDouble()))
                },
                marcador = "Ninguno (uso las coordenadas)",
                habilitado = !cargando
            )
            Spacer(Modifier.height(Espacio.m))
            Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
                CampoTexto("Latitud", latitud, { latitud = it }, Modifier.weight(1f), marcador = "-0.1807",
                    tipoTeclado = KeyboardType.Text, habilitado = !cargando)
                CampoTexto("Longitud", longitud, { longitud = it }, Modifier.weight(1f), marcador = "-78.4844",
                    tipoTeclado = KeyboardType.Text, habilitado = !cargando)
            }
            Spacer(Modifier.height(Espacio.l))
            BotonPrimario("Calcular ruta", { calcular() }, cargando = cargando, icono = R.drawable.ic_agencia)
            MensajeActual()
        }
    }

    /** Mapa osmdroid: agencias (marcadores), origen y la ruta del servidor (la elegida en azul). */
    @SuppressLint("ClickableViewAccessibility")
    @Composable
    private fun Mapa() {
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(320.dp).clip(RoundedCornerShape(16.dp)),
            factory = { contexto ->
                MapView(contexto).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(12.0)
                    controller.setCenter(QUITO)
                    // Dentro de una pantalla con desplazamiento: los gestos sobre el mapa mueven el mapa
                    setOnTouchListener { vista, evento ->
                        if (evento.action == MotionEvent.ACTION_DOWN || evento.action == MotionEvent.ACTION_MOVE) {
                            vista.parent?.requestDisallowInterceptTouchEvent(true)
                        }
                        false
                    }
                    mapa = this
                }
            },
            update = { vista -> dibujar(vista, agencias, ruta, alternativa, latitud, longitud) }
        )
    }

    private fun dibujar(
        vista: MapView,
        lista: List<AgenciaModelo>,
        rutaActual: RutaModelo?,
        elegida: Int,
        lat: String,
        lon: String
    ) {
        vista.overlays.clear()
        // Tocar el mapa fija el punto de partida
        vista.overlays.add(MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                fijarOrigen(p.latitude, p.longitude)
                mostrarMensaje("Punto de partida marcado en el mapa.", false)
                return true
            }

            override fun longPressHelper(p: GeoPoint): Boolean = false
        }))
        val puntosAgencias = mutableListOf<GeoPoint>()
        lista.forEach { a ->
            val la = a.latitud ?: return@forEach
            val lo = a.longitud ?: return@forEach
            val punto = GeoPoint(la.toDouble(), lo.toDouble())
            puntosAgencias.add(punto)
            vista.overlays.add(Marker(vista).apply {
                position = punto
                title = a.nombre
                snippet = a.direccion
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                setOnMarkerClickListener { marcador, _ ->
                    agencia = a
                    marcador.showInfoWindow()
                    true
                }
            })
        }
        rutaActual?.alternativas?.forEachIndexed { indice, alt ->
            if (alt.puntos.size < 2) return@forEachIndexed
            val linea = Polyline(vista).apply {
                setPoints(alt.puntos.map { GeoPoint(it.latitud, it.longitud) })
                outlinePaint.color = if (indice == elegida) "#1D56CC".toColorInt() else "#8798B3".toColorInt()
                outlinePaint.strokeWidth = if (indice == elegida) 12f else 7f
            }
            // La elegida se dibuja encima de las demás
            if (indice == elegida) vista.overlays.add(linea) else vista.overlays.add(1, linea)
        }
        val laOrigen = lat.replace(',', '.').toDoubleOrNull()
        val loOrigen = lon.replace(',', '.').toDoubleOrNull()
        if (laOrigen != null && loOrigen != null) {
            vista.overlays.add(Marker(vista).apply {
                position = GeoPoint(laOrigen, loOrigen)
                title = "Tu punto de partida"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                getDrawable(R.drawable.ic_ubicacion)?.mutate()?.let {
                    it.setTint("#0B6B83".toColorInt())
                    setIcon(it)
                }
            })
        }
        val lineaElegida = rutaActual?.alternativas?.getOrNull(elegida)?.puntos
        if (rutaActual != null && lineaElegida != null && lineaElegida.size >= 2 &&
            encuadrada != Pair(rutaActual, elegida)
        ) {
            encuadrada = Pair(rutaActual, elegida)
            vista.post {
                vista.zoomToBoundingBox(
                    BoundingBox.fromGeoPoints(lineaElegida.map { GeoPoint(it.latitud, it.longitud) }), true, 60
                )
            }
        }
        vista.invalidate()
    }

    @Composable
    private fun Resultado() {
        val r = ruta
        if (r == null) {
            ListaAgencias()
            return
        }
        val alt = r.alternativas.getOrNull(alternativa)
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoEnCaja(R.drawable.ic_agencia, AzulSuave, AzulAccion)
                Spacer(Modifier.width(Espacio.s))
                Column {
                    Sobretitulo("Ruta hasta")
                    Text(r.agencia?.nombre ?: "-", color = Texto, style = MaterialTheme.typography.titleLarge)
                    Text(r.agencia?.direccion ?: "", color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                }
            }
            if (r.alternativas.size > 1) {
                Spacer(Modifier.height(Espacio.m))
                SelectorSegmentado(
                    opciones = r.alternativas.indices.toList(),
                    seleccionada = alternativa,
                    alSeleccionar = { alternativa = it },
                    texto = { i ->
                        "Ruta ${i + 1}" + when (i) {
                            r.indiceMasRapida -> " · rápida"
                            r.indiceMasCorta -> " · corta"
                            else -> ""
                        }
                    }
                )
            }
            if (alt != null) {
                Spacer(Modifier.height(Espacio.m))
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
                    TarjetaCifra("Distancia", formatoDistancia(alt.distanciaMetros), Modifier.weight(1f))
                    TarjetaCifra("Tiempo en auto", formatoDuracion(alt.duracionSegundos), Modifier.weight(1f))
                }
                Spacer(Modifier.height(Espacio.s))
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                    if (alternativa == r.indiceMasRapida) {
                        Chip("Más rápida", ExitoFondo, ExitoTexto, R.drawable.ic_exito, ExitoRelleno)
                    }
                    if (alternativa == r.indiceMasCorta) {
                        Chip("Más corta", CianSuave, CianTextoOscuro, R.drawable.ic_info, CianTexto)
                    }
                    Chip("Calculada con ${r.proveedor ?: "-"}", AzulSuave, AzulHover)
                }
                if (alt.pasos.isNotEmpty()) {
                    Spacer(Modifier.height(Espacio.m))
                    LineaDivisoria()
                    Spacer(Modifier.height(Espacio.s))
                    Sobretitulo("Indicaciones")
                    alt.pasos.forEachIndexed { i, paso ->
                        Text("${i + 1}. ${paso.instruccion ?: "-"} · ${formatoDistancia(paso.distanciaMetros)}",
                            color = Texto, style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = Espacio.xxs))
                    }
                }
            }
            Spacer(Modifier.height(Espacio.m))
            BotonTexto("Ver la lista de agencias", { ruta = null })
        }
    }

    @Composable
    private fun ListaAgencias() {
        TituloSeccion("Agencias activas", "${agencias.size} agencias")
        agencias.forEach { a ->
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoEnCaja(R.drawable.ic_agencia, AzulSuave, AzulAccion)
                    Spacer(Modifier.width(Espacio.s))
                    Column(Modifier.weight(1f)) {
                        Sobretitulo("${a.codigo} · ${a.ciudad ?: "-"}")
                        Text(a.nombre ?: "-", color = Texto, style = MaterialTheme.typography.titleLarge)
                    }
                }
                FilaDato("Dirección", a.direccion ?: "-")
                FilaDato("Horario", a.horario ?: "-")
                FilaDato("Teléfono", a.telefono ?: "-")
                FilaDato("Correo", a.correo ?: "-")
                FilaDato("Servicios", a.servicios ?: "-")
                Spacer(Modifier.height(Espacio.s))
                BotonSecundario("Ir a esta agencia", {
                    agencia = a
                    mostrarMensaje("Agencia elegida: ${a.nombre}. Indica desde dónde sales y pulsa Calcular ruta.", false)
                }, icono = R.drawable.ic_agencia)
            }
        }
    }
}
