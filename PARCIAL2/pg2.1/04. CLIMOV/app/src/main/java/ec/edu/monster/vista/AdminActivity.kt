package ec.edu.monster.vista

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ec.edu.monster.R
import ec.edu.monster.controlador.AdminControlador
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.modelo.ClienteModelo
import ec.edu.monster.modelo.EstadioModelo
import ec.edu.monster.modelo.LocalidadModelo
import ec.edu.monster.modelo.PaisModelo
import ec.edu.monster.modelo.PartidoModelo
import ec.edu.monster.servicio.AdministracionRestService

/**
 * Administración: CRUD de partidos, estadios, localidades, países y clientes. La lista de la sección
 * y, al tocar un registro o "Nuevo", su formulario con Guardar, Eliminar y Cancelar.
 *
 * @author Antonio Revilla
 */
class AdminActivity : ActividadBase() {

    companion object {
        const val EXTRA_SECCION = "seccion"
    }

    private lateinit var controlador: AdminControlador
    private var seccion by mutableStateOf("partidos")
    private var lista by mutableStateOf<List<Any>>(emptyList())
    private var estadios by mutableStateOf<List<EstadioModelo>>(emptyList())
    private var paises by mutableStateOf<List<PaisModelo>>(emptyList())
    private var filtroEstadio by mutableStateOf<String?>(null)

    // Formulario abierto: null = solo la lista
    private var editando by mutableStateOf(false)
    private var nuevo by mutableStateOf(true)
    private val valores = mutableStateMapOf<String, String>()
    private var confirmarEliminar by mutableStateOf(false)

    override fun crearControlador(): ControladorBase {
        seccion = intent.getStringExtra(EXTRA_SECCION) ?: "partidos"
        controlador = AdminControlador(this, AdministracionRestService(), sesion)
        return controlador
    }

    override fun alIniciar() = controlador.cargar(seccion)

    fun mostrarSeccion(nombre: String, registros: List<*>, listaEstadios: List<EstadioModelo>,
                       listaPaises: List<PaisModelo>) {
        seccion = nombre
        lista = registros.filterNotNull()
        estadios = listaEstadios
        paises = listaPaises
        editando = false
    }

    private fun elegirSeccion(nombre: String) {
        when (nombre) {
            "ventas" -> ir(VentasActivity::class.java)
            "plano" -> ir(PlanoAdminActivity::class.java)
            "qr" -> ir(AdminQRActivity::class.java)
            else -> if (nombre != seccion) {
                seccion = nombre
                lista = emptyList()
                editando = false
                filtroEstadio = null
                controlador.cargar(nombre)
            }
        }
    }

    private fun abrirFormulario(registro: Any?) {
        valores.clear()
        valores.putAll(valoresDe(registro))
        if (registro == null && seccion == "localidades") {
            filtroEstadio?.let { valores["codEstadio"] = it }
        }
        nuevo = registro == null
        editando = true
        mensaje = null
    }

    @Composable
    override fun Pantalla() {
        Marco("Administración", "Catálogo y clientes") {
            MenuAdmin(seccion) { elegirSeccion(it) }
            if (editando) Formulario() else ListaRegistros()
        }
        if (confirmarEliminar) {
            val clave = clave()
            DialogoConfirmacion(
                titulo = "¿Eliminar $clave?",
                filas = listOf("Sección" to titulo(), "Registro" to clave),
                textoConfirmar = "Eliminar",
                alConfirmar = {
                    confirmarEliminar = false
                    controlador.eliminar(seccion, clave)
                },
                alCancelar = { confirmarEliminar = false }
            )
        }
    }

    // ---- Lista ----

    @Composable
    private fun ListaRegistros() {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(titulo(), color = Texto, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
            BotonPrimario("Nuevo", { abrirFormulario(null) }, modifier = Modifier.width(140.dp),
                icono = R.drawable.ic_agregar)
        }
        if (seccion == "localidades") {
            CampoLista(
                etiqueta = "Filtrar por estadio",
                opciones = listOf<EstadioModelo?>(null) + estadios,
                seleccionada = estadios.firstOrNull { it.codigo == filtroEstadio },
                texto = { it?.nombre ?: "Todos los estadios" },
                alSeleccionar = { filtroEstadio = it?.codigo }
            )
        }
        val visibles = lista.filter { r ->
            seccion != "localidades" || filtroEstadio == null || (r as LocalidadModelo).codEstadio == filtroEstadio
        }
        if (visibles.isEmpty() && !cargando) {
            EstadoVacio(R.drawable.ic_info, "Sin registros", "Usa \"Nuevo\" para crear el primero.")
        }
        visibles.forEach { r ->
            val (titulo, detalle) = resumen(r)
            Surface(onClick = { abrirFormulario(r) }, shape = RoundedCornerShape(22.dp), color = Blanco,
                border = BorderStroke(1.dp, Divisor)) {
                Row(Modifier.fillMaxWidth().padding(Espacio.m), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(titulo, color = Texto, style = MaterialTheme.typography.labelLarge, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                        Text(detalle, color = TextoSecundario, style = MaterialTheme.typography.bodySmall, maxLines = 2,
                            overflow = TextOverflow.Ellipsis)
                    }
                    Icon(painterResource(R.drawable.ic_editar), contentDescription = "Editar", tint = VerdeAccion)
                }
            }
        }
    }

    private fun titulo(): String = SECCIONES_ADMIN.first { it.first == seccion }.second

    /** Título y detalle de un registro en la lista (las mismas columnas del cliente web). */
    private fun resumen(r: Any): Pair<String, String> = when (r) {
        is PartidoModelo -> "${r.codigo} · ${r.nombre}" to "${Formato.fecha(r.fecha)} · ${Formato.valorO(r.estadio)}"
        is EstadioModelo -> "${r.codigo} · ${r.nombre}" to "${r.ciudad} · ${Formato.valorO(r.pais)} · ${r.capacidad ?: 0} personas"
        is LocalidadModelo -> "${r.codigo} · ${Formato.valorO(r.descripcion)}" to
            "${r.codEstadio} · ${r.capacidad ?: 0} asientos · ${Formato.importe(r.precio)}"
        is PaisModelo -> "${r.codigo} · ${r.nombre}" to Formato.valorO(r.continente)
        is ClienteModelo -> "${r.cedula} · ${r.nombreCompleto}" to "${Formato.valorO(r.email)} · ${r.rol} · ${r.estado}"
        else -> r.toString() to ""
    }

    // ---- Formulario ----

    private fun clave(): String = valores[if (seccion == "clientes") "cedula" else "codigo"] ?: ""

    @Composable
    private fun Formulario() {
        Tarjeta {
            Sobretitulo(titulo())
            Text(if (nuevo) "Nuevo registro" else "Editar ${clave()}", color = Texto,
                style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(Espacio.m))
            when (seccion) {
                "partidos" -> {
                    CampoAdmin("codigo", "Código", "Ej. PAR-001", clave = true)
                    CampoAdmin("equipoLocal", "Equipo local")
                    CampoAdmin("equipoVisita", "Equipo visitante")
                    CampoAdmin("fecha", "Fecha y hora", "2027-06-11T13:00")
                    OpcionAdmin("codEstadio", "Estadio", estadios.map { it.codigo to it.nombre })
                    if (nuevo) {
                        Text("Al crear el partido se generan los asientos de todas las localidades del estadio.",
                            color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                    }
                }
                "estadios" -> {
                    CampoAdmin("codigo", "Código", clave = true)
                    CampoAdmin("nombre", "Nombre")
                    CampoAdmin("ciudad", "Ciudad")
                    CampoAdmin("capacidad", "Capacidad")
                    OpcionAdmin("codPais", "País", paises.map { it.codigo to it.nombre })
                    CampoAdmin("latitud", "Latitud para el mapa (opcional)")
                    CampoAdmin("longitud", "Longitud para el mapa (opcional)")
                }
                "localidades" -> {
                    CampoAdmin("codigo", "Código", "Ej. L-001-3", clave = true)
                    Text("El último número ubica la localidad en el plano: 1 palco norte, 2 palco sur, 3 tribuna, " +
                        "4 general norte, 5 general sur.", color = TextoSecundario,
                        style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(Espacio.m))
                    OpcionAdmin("codEstadio", "Estadio", estadios.map { it.codigo to it.nombre })
                    CampoAdmin("descripcion", "Descripción")
                    CampoAdmin("capacidad", "Capacidad")
                    CampoAdmin("precio", "Precio base")
                }
                "paises" -> {
                    CampoAdmin("codigo", "Código", "Ej. ECU", clave = true)
                    CampoAdmin("nombre", "Nombre")
                    CampoAdmin("continente", "Continente")
                }
                else -> {
                    CampoAdmin("cedula", "Cédula", clave = true)
                    CampoAdmin("nombre", "Nombre")
                    CampoAdmin("apellido", "Apellido")
                    CampoAdmin("fechaNacimiento", "Fecha de nacimiento", "1990-05-20")
                    OpcionAdmin("genero", "Género", GENEROS)
                    CampoAdmin("telefono", "Teléfono")
                    CampoAdmin("email", "Correo")
                    OpcionAdmin("rol", "Rol", listOf("CLIENTE" to "Cliente", "ADMIN" to "Administrador"))
                    OpcionAdmin("estado", "Estado", listOf("ACTIVO" to "Activo", "INACTIVO" to "Inactivo"))
                    CampoTexto(
                        etiqueta = "Contraseña",
                        valor = valores["clave"] ?: "",
                        alCambiar = { valores["clave"] = it },
                        esClave = true,
                        ayuda = if (nuevo) "Obligatoria para un cliente nuevo." else "Déjala vacía para no cambiarla.",
                        habilitado = !cargando
                    )
                    Spacer(Modifier.height(Espacio.m))
                }
            }
            Spacer(Modifier.height(Espacio.s))
            BotonPrimario(if (nuevo) "Crear" else "Guardar cambios",
                { controlador.guardar(seccion, nuevo, HashMap(valores)) }, cargando = cargando,
                icono = R.drawable.ic_exito)
            if (!nuevo) {
                Spacer(Modifier.height(Espacio.xs))
                BotonPeligro("Eliminar", { confirmarEliminar = true }, Modifier.fillMaxWidth(),
                    icono = R.drawable.ic_borrar, habilitado = !cargando)
            }
            Spacer(Modifier.height(Espacio.xs))
            BotonSecundario("Cancelar", { editando = false }, icono = R.drawable.ic_volver)
        }
    }

    @Composable
    private fun CampoAdmin(campo: String, etiqueta: String, marcador: String? = null, clave: Boolean = false) {
        CampoTexto(
            etiqueta = etiqueta,
            valor = valores[campo] ?: "",
            alCambiar = { valores[campo] = it },
            marcador = marcador,
            // La clave del registro no se cambia al editar
            habilitado = !cargando && (!clave || nuevo)
        )
        Spacer(Modifier.height(Espacio.m))
    }

    @Composable
    private fun OpcionAdmin(campo: String, etiqueta: String, opciones: List<Pair<String, String>>) {
        CampoLista(
            etiqueta = etiqueta,
            opciones = opciones,
            seleccionada = opciones.firstOrNull { it.first == valores[campo] },
            texto = { it.second },
            alSeleccionar = { valores[campo] = it.first },
            habilitado = !cargando
        )
        Spacer(Modifier.height(Espacio.m))
    }

    /** Valores del formulario de un registro (vacíos si es nuevo). */
    private fun valoresDe(r: Any?): Map<String, String> = when (r) {
        is PartidoModelo -> mapOf("codigo" to r.codigo, "equipoLocal" to r.equipoLocal, "equipoVisita" to r.equipoVisita,
            "fecha" to r.fecha, "codEstadio" to r.codEstadio)
        is EstadioModelo -> mapOf("codigo" to r.codigo, "nombre" to r.nombre, "ciudad" to r.ciudad,
            "capacidad" to (r.capacidad?.toString() ?: ""), "codPais" to r.codPais,
            "latitud" to (r.latitud?.toPlainString() ?: ""), "longitud" to (r.longitud?.toPlainString() ?: ""))
        is LocalidadModelo -> mapOf("codigo" to r.codigo, "codEstadio" to r.codEstadio,
            "descripcion" to r.descripcion, "capacidad" to (r.capacidad?.toString() ?: ""),
            "precio" to (r.precio?.toPlainString() ?: ""))
        is PaisModelo -> mapOf("codigo" to r.codigo, "nombre" to r.nombre, "continente" to r.continente)
        is ClienteModelo -> mapOf("cedula" to r.cedula, "nombre" to r.nombre, "apellido" to r.apellido,
            "fechaNacimiento" to r.fechaNacimiento, "genero" to r.genero, "telefono" to r.telefono,
            "email" to r.email, "rol" to r.rol, "estado" to r.estado)
        else -> if (seccion == "clientes") mapOf("rol" to "CLIENTE", "estado" to "ACTIVO") else emptyMap()
    }.mapValues { it.value ?: "" }
}
