package ec.edu.monster.vista

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.text.input.KeyboardType
import ec.edu.monster.modelo.AsistenteModelo
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.IntentCompat
import ec.edu.monster.R
import ec.edu.monster.controlador.CarritoControlador
import ec.edu.monster.controlador.ControladorBase
import ec.edu.monster.modelo.ItemCarritoModelo
import ec.edu.monster.servicio.CompraRestService
import java.math.BigDecimal

/**
 * Paso 3: asientos reservados, quién se sienta en cada uno y el subtotal.
 *
 * @author Antonio Revilla
 */
class CarritoActivity : ActividadBase() {

    private lateinit var controlador: CarritoControlador
    private var items by mutableStateOf<List<ItemCarritoModelo>?>(null)
    private var confirmarVaciar by mutableStateOf(false)
    private val asistentes = mutableStateMapOf<String, AsistenteModelo>()

    override fun crearControlador(): ControladorBase {
        // Al volver del pago se conservan los datos ya escritos
        @Suppress("UNCHECKED_CAST")
        (IntentCompat.getSerializableExtra(intent, PagoActivity.EXTRA_ASISTENTES, HashMap::class.java)
            as? HashMap<String, AsistenteModelo>)?.let { asistentes.putAll(it) }
        controlador = CarritoControlador(this, CompraRestService(), sesion)
        return controlador
    }

    override fun onResume() {
        super.onResume()
        if (::controlador.isInitialized) {
            controlador.cargar()
        }
    }

    fun mostrarCarrito(lista: List<ItemCarritoModelo>) {
        items = lista
        // Conserva lo escrito de los asientos que siguen en el carrito
        asistentes.keys.retainAll(lista.map { it.asiento.codigo }.toSet())
        // En el primer asiento libre de cada partido se propone a quien compra
        val conComprador = lista.filter { asistentes[it.asiento.codigo]?.cedula == sesion.cedula }
            .map { it.fecha }.toMutableSet()
        lista.forEach {
            if (it.asiento.codigo !in asistentes && conComprador.add(it.fecha)) {
                asistentes[it.asiento.codigo] = AsistenteModelo(sesion.nombre, sesion.cedula)
            }
        }
    }

    fun abrirPago(nombres: HashMap<String, AsistenteModelo>) {
        ir(PagoActivity::class.java) { putExtra(PagoActivity.EXTRA_ASISTENTES, nombres) }
    }

    @Composable
    override fun Pantalla() {
        Marco("Tu carrito", "Paso 3 · Carrito") {
            PasosCompra(3)
            val lista = items ?: return@Marco
            if (lista.isEmpty()) {
                EstadoVacio(R.drawable.ic_carrito, "Tu carrito está vacío",
                    "Elige un partido y toca los asientos que quieras en el plano del estadio.")
                BotonPrimario("Ver partidos", { ir(PartidosActivity::class.java) }, icono = R.drawable.ic_balon)
                return@Marco
            }
            Text("Cada asiento queda reservado 10 minutos y es para una persona distinta: escribe su nombre y cédula.",
                color = TextoSecundario, style = MaterialTheme.typography.bodyMedium)
            lista.groupBy { it.asiento.codPartido }.values.forEach { asientos ->
                TituloSeccion("${Formato.fecha(asientos[0].fecha)} · ${Formato.valorO(asientos[0].estadio)}",
                    Formato.valorO(asientos[0].partido))
                asientos.forEach { item -> Boleto(item) }
            }
            Tarjeta {
                Sobretitulo("Resumen")
                Spacer(Modifier.height(Espacio.xs))
                FilaDato("Asientos", "${lista.size}")
                lista.mapNotNull { it.venceEn }.minOrNull()?.let { v -> FilaVence("Reservado", v) { controlador.cargar() } }
                FilaDato("Subtotal", Formato.importe(lista.fold(BigDecimal.ZERO) { s, i -> s.add(i.precio ?: BigDecimal.ZERO) }),
                    destacado = true)
                Spacer(Modifier.height(Espacio.xs))
                Text("El IVA y el descuento por pago en efectivo se calculan en el siguiente paso.",
                    color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(Espacio.m))
                BotonPrimario("Continuar al pago", { controlador.continuar(lista, asistentes) },
                    cargando = cargando, icono = R.drawable.ic_siguiente)
                Spacer(Modifier.height(Espacio.xs))
                BotonSecundario("Seguir eligiendo", { ir(PartidosActivity::class.java) }, icono = R.drawable.ic_balon)
                Spacer(Modifier.height(Espacio.xs))
                BotonPeligro("Vaciar carrito", { confirmarVaciar = true }, Modifier.fillMaxWidth(),
                    icono = R.drawable.ic_borrar, habilitado = !cargando)
            }
        }
        if (confirmarVaciar) {
            DialogoConfirmacion(
                titulo = "¿Vaciar el carrito?",
                filas = listOf("Asientos que quedan libres" to "${items?.size ?: 0}"),
                textoConfirmar = "Vaciar",
                alConfirmar = {
                    confirmarVaciar = false
                    controlador.vaciar()
                },
                alCancelar = { confirmarVaciar = false }
            )
        }
    }

    @Composable
    private fun Boleto(item: ItemCarritoModelo) {
        val a = item.asiento
        Tarjeta {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoEnCaja(R.drawable.ic_ticket, VerdeSuave, VerdeAccion)
                Spacer(Modifier.width(Espacio.s))
                androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
                    Text("Asiento ${a.etiqueta} · Fila ${a.fila}", color = Texto,
                        style = MaterialTheme.typography.labelLarge)
                    Text(Formato.valorO(a.localidad), color = TextoSecundario,
                        style = MaterialTheme.typography.bodySmall)
                }
                Text(Formato.importe(item.precio), color = Bosque, style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(Espacio.s))
            val asistente = asistentes[a.codigo] ?: AsistenteModelo("", "")
            CampoTexto(
                etiqueta = "¿Quién se sienta aquí?",
                valor = asistente.nombre,
                alCambiar = { asistentes[a.codigo] = AsistenteModelo(it, asistente.cedula) },
                marcador = "Nombre y apellido",
                habilitado = !cargando
            )
            Spacer(Modifier.height(Espacio.s))
            CampoTexto(
                etiqueta = "Su cédula",
                valor = asistente.cedula,
                alCambiar = { asistentes[a.codigo] = AsistenteModelo(asistente.nombre, it) },
                marcador = "10 dígitos",
                tipoTeclado = KeyboardType.Number,
                habilitado = !cargando
            )
            Spacer(Modifier.height(Espacio.s))
            BotonPeligro("Quitar", { controlador.quitar(a.codigo, a.etiqueta) }, icono = R.drawable.ic_borrar,
                habilitado = !cargando)
        }
    }
}
