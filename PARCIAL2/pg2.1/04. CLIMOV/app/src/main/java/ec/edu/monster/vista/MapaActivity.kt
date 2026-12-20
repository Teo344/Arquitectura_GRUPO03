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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.graphics.toColorInt
import ec.edu.monster.R
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.controlador.MapaControlador
import ec.edu.monster.modelo.EstadioModelo
import ec.edu.monster.modelo.RutaModelo
import ec.edu.monster.servicio.MapaRestService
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
 * Mashup del mapa: los 16 estadios en OpenStreetMap (osmdroid) y la mejor ruta en auto (OSRM, la calcula el
 * servidor) desde la ubicación del teléfono, el aeropuerto de la ciudad o un punto que se toca en el mapa, con sus
 * alternativas y los pasos de la navegación.
 *
 * @author Antonio Revilla
 */
class MapaActivity : ActividadBase() {

    private lateinit var controlador: MapaControlador
    private var estadios by mutableStateOf<List<EstadioModelo>>(emptyList())
    private var estadio by mutableStateOf<EstadioModelo?>(null)
    private var origen by mutableStateOf<Pair<Double, Double>?>(null)
    private var descripcionOrigen by mutableStateOf("")
    private var ruta by mutableStateOf<RutaModelo?>(null)
    private var alternativa by mutableIntStateOf(0)
    private var mapa: MapView? = null
    // Ruta y alternativa que ya se encuadraron (para no volver a encuadrar en cada dibujo)
    private var encuadrada: Pair<RutaModelo, Int>? = null
    private var estadiosEncuadrados = false

    private val pedirUbicacion =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permisos ->
            if (permisos.values.any { it }) {
                buscarUbicacion()
            } else {
                mostrarMensaje("Sin permiso de ubicación. Toca el mapa o usa el aeropuerto.", false)
            }
        }

    override fun crearControlador(): ControladorBase {
        // osmdroid guarda los mosaicos en la caché de la app (no pide permiso de almacenamiento)
        Configuration.getInstance().apply {
            userAgentValue = packageName
            osmdroidBasePath = File(cacheDir, "osmdroid")
            osmdroidTileCache = File(cacheDir, "osmdroid/mosaicos")
        }
        controlador = MapaControlador(this, MapaRestService(), sesion)
        return controlador
    }

    override fun alIniciar() = controlador.cargar()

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

    fun mostrarEstadios(lista: List<EstadioModelo>) {
        estadios = lista.filter { it.latitud != null && it.longitud != null }
        if (estadio == null) estadio = estadios.firstOrNull()
    }

    fun mostrarRuta(resultado: RutaModelo) {
        ruta = resultado
        alternativa = resultado.indiceMasRapida.coerceIn(0, maxOf(0, resultado.alternativas.size - 1))
    }

    // ---- Punto de partida ----

    private fun fijarOrigen(lat: Double, lon: Double, descripcion: String) {
        origen = lat to lon
        descripcionOrigen = descripcion
        ruta = null
    }

    private fun usarAeropuerto() {
        val e = estadio ?: return
        val lat = e.latitudPartida
        val lon = e.longitudPartida
        if (lat == null || lon == null) {
            mostrarMensaje("Este estadio no tiene un aeropuerto registrado; toca el mapa o usa tu ubicación.", true)
            return
        }
        fijarOrigen(lat.toDouble(), lon.toDouble(), Formato.valorO(e.puntoPartida))
        calcular()
    }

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
            mostrarMensaje("La ubicación del teléfono está apagada. Actívala, toca el mapa o usa el aeropuerto.", true)
            return
        }
        mostrarMensaje("Buscando tu ubicación...", false)
        val alObtener: (Location?) -> Unit = { ubicacion ->
            if (ubicacion == null) {
                mostrarMensaje("No se pudo obtener tu ubicación. Toca el mapa o usa el aeropuerto.", true)
            } else {
                fijarOrigen(ubicacion.latitude, ubicacion.longitude, "Tu ubicación")
                mostrarMensaje("Ubicación encontrada. Ahora pulsa Cómo llegar.", false)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            gestor.getCurrentLocation(proveedor, null, mainExecutor) { alObtener(it) }
        } else {
            @Suppress("DEPRECATION")
            gestor.requestSingleUpdate(proveedor, object : LocationListener {
                override fun onLocationChanged(location: Location) = alObtener(location)

                // En Android 8 a 10 estos métodos no tienen implementación por defecto
                override fun onProviderEnabled(provider: String) {}

                override fun onProviderDisabled(provider: String) {}

                @Deprecated("Solo se llama en Android 10 o anterior")
                override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            }, Looper.getMainLooper())
        }
    }

    private fun calcular() {
        val e = estadio
        val o = origen
        when {
            e == null -> mostrarMensaje("Elige un estadio.", true)
            o == null -> mostrarMensaje("Fija el punto de partida: tu ubicación, el aeropuerto o toca el mapa.", true)
            else -> controlador.calcularRuta(e.codigo, o.first, o.second)
        }
    }

    // ---- Interfaz ----

    @Composable
    override fun Pantalla() {
        Marco("Estadios", "Cómo llegar al estadio", alVolver = { finish() }) {
            Tarjeta {
                CampoLista("Estadio", estadios, estadio, { "${it.nombre} · ${it.ciudad}" }, {
                    estadio = it
                    ruta = null
                    encuadrada = null
                    mapa?.controller?.animateTo(GeoPoint(it.latitud.toDouble(), it.longitud.toDouble()), 12.0, 600L)
                })
                Spacer(Modifier.height(Espacio.s))
                Text(
                    origen?.let { "Partida: $descripcionOrigen (${String.format(Locale.US, "%.5f, %.5f", it.first, it.second)})" }
                        ?: "Toca el mapa para fijar el punto de partida, usa tu ubicación o el aeropuerto.",
                    color = TextoSecundario, style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(Espacio.s))
                BotonSecundario("Usar mi ubicación", { usarMiUbicacion() }, icono = R.drawable.ic_ubicacion)
                Spacer(Modifier.height(Espacio.xs))
                BotonSecundario("Desde el aeropuerto", { usarAeropuerto() }, icono = R.drawable.ic_siguiente)
                Spacer(Modifier.height(Espacio.xs))
                BotonPrimario("Cómo llegar", { calcular() }, cargando = cargando, icono = R.drawable.ic_estadio)
            }
            Mapa()
            Text("© colaboradores de OpenStreetMap · Rutas: OSRM", color = TextoSecundario,
                style = MaterialTheme.typography.bodySmall)
            ruta?.let { Resultado(it) }
        }
    }

    @Composable
    private fun Resultado(r: RutaModelo) {
        Tarjeta {
            Sobretitulo("Alternativas")
            Spacer(Modifier.height(Espacio.xs))
            r.alternativas.forEachIndexed { i, a ->
                val elegida = i == alternativa
                Surface(
                    onClick = { alternativa = i },
                    shape = RoundedCornerShape(16.dp),
                    color = if (elegida) VerdeSuave else Blanco,
                    border = BorderStroke(if (elegida) 2.dp else 1.dp, if (elegida) VerdeAccion else Divisor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(Espacio.s)) {
                        Text("Ruta ${i + 1} · ${formatoDistancia(a.distanciaMetros)} · ${formatoDuracion(a.duracionSegundos)}",
                            color = Texto, style = MaterialTheme.typography.labelLarge)
                        Row {
                            if (i == r.indiceMasRapida) Chip("Más rápida", VerdePastel, Bosque)
                            if (i == r.indiceMasRapida && i == r.indiceMasCorta) Spacer(Modifier.width(Espacio.xs))
                            if (i == r.indiceMasCorta) Chip("Más corta", Durazno, DuraznoTexto)
                        }
                    }
                }
                Spacer(Modifier.height(Espacio.xs))
            }
        }
        r.alternativas.getOrNull(alternativa)?.let { a ->
            Tarjeta {
                Sobretitulo("Pasos")
                Spacer(Modifier.height(Espacio.xs))
                a.pasos.forEachIndexed { n, p ->
                    Text("${n + 1}. ${p.instruccion}" +
                        if (p.distanciaMetros > 0) " · ${formatoDistancia(p.distanciaMetros)}" else "",
                        color = Texto, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }

    /** Mapa osmdroid: estadios (marcadores), punto de partida y las rutas del servidor (la elegida en verde). */
    @SuppressLint("ClickableViewAccessibility")
    @Composable
    private fun Mapa() {
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(16.dp)),
            factory = { contexto ->
                MapView(contexto).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(3.5)
                    controller.setCenter(GeoPoint(37.5, -97.0))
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
            update = { vista -> dibujar(vista, estadios, estadio, ruta, alternativa, origen) }
        )
    }

    private fun dibujar(
        vista: MapView,
        lista: List<EstadioModelo>,
        elegido: EstadioModelo?,
        rutaActual: RutaModelo?,
        elegida: Int,
        partida: Pair<Double, Double>?
    ) {
        vista.overlays.clear()
        // Tocar el mapa fija el punto de partida
        vista.overlays.add(MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                fijarOrigen(p.latitude, p.longitude, "Punto elegido en el mapa")
                return true
            }

            override fun longPressHelper(p: GeoPoint): Boolean = false
        }))
        rutaActual?.alternativas?.forEachIndexed { indice, alt ->
            if (alt.puntos.size < 2) return@forEachIndexed
            val linea = Polyline(vista).apply {
                setPoints(alt.puntos.map { GeoPoint(it[0], it[1]) })
                outlinePaint.color = if (indice == elegida) "#2F9E6E".toColorInt() else "#9DB8AC".toColorInt()
                outlinePaint.strokeWidth = if (indice == elegida) 12f else 7f
            }
            // La elegida se dibuja encima de las demás
            if (indice == elegida) vista.overlays.add(linea) else vista.overlays.add(1, linea)
        }
        lista.forEach { e ->
            vista.overlays.add(Marker(vista).apply {
                position = GeoPoint(e.latitud.toDouble(), e.longitud.toDouble())
                title = e.nombre
                snippet = "${e.ciudad} · ${e.capacidad ?: 0} personas"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                if (elegido?.codigo == e.codigo) {
                    getDrawable(R.drawable.ic_estadio)?.mutate()?.let {
                        it.setTint("#1D3B30".toColorInt())
                        setIcon(it)
                    }
                }
                setOnMarkerClickListener { marcador, _ ->
                    estadio = e
                    ruta = null
                    marcador.showInfoWindow()
                    true
                }
            })
        }
        if (partida != null) {
            vista.overlays.add(Marker(vista).apply {
                position = GeoPoint(partida.first, partida.second)
                title = "Punto de partida"
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                getDrawable(R.drawable.ic_ubicacion)?.mutate()?.let {
                    it.setTint("#C2571A".toColorInt())
                    setIcon(it)
                }
            })
        }
        if (!estadiosEncuadrados && lista.size > 1) {
            estadiosEncuadrados = true
            vista.post {
                vista.zoomToBoundingBox(BoundingBox.fromGeoPoints(lista.map {
                    GeoPoint(it.latitud.toDouble(), it.longitud.toDouble())
                }), false, 40)
            }
        }
        val lineaElegida = rutaActual?.alternativas?.getOrNull(elegida)?.puntos
        if (rutaActual != null && lineaElegida != null && lineaElegida.size >= 2 && encuadrada != Pair(rutaActual, elegida)) {
            encuadrada = Pair(rutaActual, elegida)
            vista.post {
                vista.zoomToBoundingBox(BoundingBox.fromGeoPoints(lineaElegida.map { GeoPoint(it[0], it[1]) }), true, 60)
            }
        }
        vista.invalidate()
    }
}
