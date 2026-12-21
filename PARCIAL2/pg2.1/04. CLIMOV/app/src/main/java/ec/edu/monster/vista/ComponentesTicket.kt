package ec.edu.monster.vista

import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.Duration
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import ec.edu.monster.modelo.MonedaModelo
import ec.edu.monster.modelo.ConversionModelo
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ec.edu.monster.R
import ec.edu.monster.modelo.AsientoModelo
import ec.edu.monster.modelo.CuotaModelo
import ec.edu.monster.modelo.FacturaModelo
import ec.edu.monster.modelo.PartidoModelo
import ec.edu.monster.modelo.PlanoModelo
import ec.edu.monster.modelo.SectorModelo
import java.math.BigDecimal

// Componentes propios de TicketPremium, los mismos del cliente web: pasos de la compra, tarjeta de
// partido, plano del estadio, tabla de amortización, menú de administración y fila de factura.

/** Pasos de la compra: 1 Partido, 2 Asientos, 3 Carrito, 4 Pago. */
@Composable
fun PasosCompra(actual: Int) {
    PasosFlujo(listOf("Partido", "Asientos", "Carrito", "Pago"), actual)
}

/** Iniciales del equipo en un círculo verde pastel. */
@Composable
fun Avatar(texto: String, fondo: Color = VerdePastel, color: Color = VerdeHover, tamano: Int = 40) {
    Box(Modifier.size(tamano.dp).background(fondo, CircleShape), contentAlignment = Alignment.Center) {
        Text(texto, color = color, fontWeight = FontWeight.ExtraBold, fontSize = (tamano / 3).sp)
    }
}

/** Partido con la fecha, los dos equipos, el estadio y el botón para elegir asientos. */
@Composable
fun TarjetaPartido(partido: PartidoModelo, alPulsar: () -> Unit, modifier: Modifier = Modifier) {
    Tarjeta(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(
                Modifier.background(VerdeSuave, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(Formato.numeroDia(partido.fecha), color = Bosque, style = MaterialTheme.typography.titleLarge)
                Text(Formato.mes(partido.fecha), color = VerdeHover, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.width(Espacio.s))
            Column(Modifier.weight(1f)) {
                Text(Formato.diaLargo(partido.fecha), color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
                Chip(partido.hora, Durazno, DuraznoTexto, icono = R.drawable.ic_calendario)
            }
        }
        Spacer(Modifier.height(Espacio.m))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Equipo(partido.equipoLocal, Modifier.weight(1f))
            Text("vs", color = TextoSecundario, style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = Espacio.xs))
            Equipo(partido.equipoVisita, Modifier.weight(1f))
        }
        Spacer(Modifier.height(Espacio.s))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_estadio), contentDescription = null, tint = TextoSecundario,
                modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("${Formato.valorO(partido.estadio)} · ${Formato.valorO(partido.ciudad)}", color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(Espacio.m))
        BotonPrimario("Elegir asientos", alPulsar, icono = R.drawable.ic_asiento)
    }
}

@Composable
private fun Equipo(nombre: String?, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Avatar(Formato.iniciales(nombre))
        Spacer(Modifier.height(4.dp))
        Text(Formato.valorO(nombre), color = Texto, style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center, maxLines = 2)
    }
}

// ================================================================ Plano del estadio

private val ORDEN_PLANO = listOf("GENERAL_NORTE", "PALCO_NORTE", "CANCHA", "TRIBUNA", "PALCO_SUR", "GENERAL_SUR")

/**
 * Plano del estadio: las localidades del norte, la cancha, la tribuna y las del sur, en ese orden;
 * una localidad con otro código FIFA va al final. Compra: libre o mío se pueden tocar. Administración:
 * solo los vendidos se pueden tocar para ver su detalle.
 */
@Composable
fun PlanoEstadio(
    plano: PlanoModelo,
    admin: Boolean,
    elegido: String?,
    precios: Map<String, BigDecimal> = emptyMap(),
    alTocar: (AsientoModelo) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(Espacio.s)) {
        ORDEN_PLANO.forEach { codigo ->
            if (codigo == "CANCHA") {
                Cancha()
            } else {
                plano.sector(codigo)?.let { Sector(it, admin, elegido, precios[it.codLocalidad], alTocar) }
            }
        }
        plano.sectores.filter { it.codigoFifa !in ORDEN_PLANO }.forEach {
            Sector(it, admin, elegido, precios[it.codLocalidad], alTocar)
        }
        Leyenda(admin)
    }
}

@Composable
private fun Cancha() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(Color(0xFF8FD3AE), RoundedCornerShape(22.dp))
            .border(2.dp, Blanco.copy(alpha = 0.8f), RoundedCornerShape(22.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("CANCHA", color = Blanco, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun Sector(
    sector: SectorModelo,
    admin: Boolean,
    elegido: String?,
    precio: BigDecimal?,
    alTocar: (AsientoModelo) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Blanco, RoundedCornerShape(22.dp))
            .border(1.dp, Divisor, RoundedCornerShape(22.dp))
            .padding(Espacio.s)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(sector.nombre, color = Texto, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            if (precio != null) {
                Chip(Formato.importe(precio), VerdeSuave, VerdeHover)
                Spacer(Modifier.width(6.dp))
            }
            Chip("${sector.libres} libres", Lavanda, LavandaTexto)
        }
        Spacer(Modifier.height(Espacio.xs))
        Column(Modifier.horizontalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            sector.filas.forEach { fila ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(fila.firstOrNull()?.fila ?: "", color = TextoSecundario, style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.width(18.dp))
                    fila.forEach { asiento -> Asiento(asiento, admin, asiento.codigo == elegido, alTocar) }
                }
            }
        }
    }
}

@Composable
private fun Asiento(asiento: AsientoModelo, admin: Boolean, elegido: Boolean, alTocar: (AsientoModelo) -> Unit) {
    val mio = !admin && asiento.isReservadoPorMi
    val (fondo, borde, texto) = when {
        mio -> Triple(VerdeAccion, VerdeAccion, Blanco)
        asiento.isVendido -> Triple(Vendido, if (elegido) ErrorTexto else Vendido, ErrorTexto)
        asiento.isOcupado || (admin && !asiento.isLibre) -> Triple(Ocupado, Ocupado, DeshabilitadoTexto)
        else -> Triple(Blanco, BordeSuave, VerdeHover)
    }
    val tocable = if (admin) asiento.isVendido else (asiento.isLibre || mio)
    Surface(
        onClick = { alTocar(asiento) },
        enabled = tocable,
        modifier = Modifier.size(34.dp),
        shape = RoundedCornerShape(10.dp),
        color = fondo,
        border = BorderStroke(if (elegido) 2.dp else 1.dp, borde)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text("${asiento.numero}", color = texto, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Leyenda(admin: Boolean) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
        ItemLeyenda(Blanco, BordeSuave, "Libre")
        if (!admin) {
            ItemLeyenda(VerdeAccion, VerdeAccion, "En mi carrito")
        }
        ItemLeyenda(Ocupado, Ocupado, "Reservado")
        ItemLeyenda(Vendido, Vendido, "Vendido")
    }
}

@Composable
private fun ItemLeyenda(fondo: Color, borde: Color, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(16.dp).background(fondo, RoundedCornerShape(5.dp)).border(1.dp, borde, RoundedCornerShape(5.dp)))
        Spacer(Modifier.width(6.dp))
        Text(texto, color = TextoSecundario, style = MaterialTheme.typography.bodySmall)
    }
}

/** Lista de usuarios que ocupan cada asiento vendido de un partido (solo administrador). */
@Composable
fun TarjetaOcupantes(plano: PlanoModelo, alAbrirFactura: (String) -> Unit) {
    val vendidos = plano.asientosVendidos
    Tarjeta {
        Sobretitulo("Solo administrador")
        Text("¿Quién está sentado en cada asiento vendido?", color = Texto, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(Espacio.xs))
        if (vendidos.isEmpty()) {
            Text("Todavía no hay asientos vendidos en este partido.", color = TextoSecundario,
                style = MaterialTheme.typography.bodyMedium)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(Espacio.s)) {
                vendidos.forEach { a ->
                    val factura = a.numFactura?.takeIf { it.isNotBlank() }
                    Surface(
                        onClick = { factura?.let(alAbrirFactura) },
                        enabled = factura != null,
                        shape = RoundedCornerShape(16.dp),
                        color = VerdeSuave.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, Divisor)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(Espacio.s)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(Formato.valorO(a.localidad), color = Texto,
                                    style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                Chip(a.etiqueta, Vendido, ErrorTexto)
                            }
                            Spacer(Modifier.height(Espacio.xs))
                            FilaDato("Factura", factura ?: "-", destacado = factura != null)
                            FilaDato("Cliente", personaOcupante(a.cliente, a.cedulaCliente))
                            FilaDato("Ocupante", personaOcupante(a.asistente, a.cedulaAsistente), destacado = true)
                        }
                    }
                }
            }
        }
    }
}

private fun personaOcupante(nombre: String?, cedula: String?): String {
    val n = nombre?.trim().orEmpty()
    val c = cedula?.trim().orEmpty()
    return when {
        n.isNotEmpty() && c.isNotEmpty() -> "$n · $c"
        n.isNotEmpty() -> n
        c.isNotEmpty() -> c
        else -> "-"
    }
}

// ================================================================ Pago y facturas

/** Tabla de amortización del crédito: cuota, valor, interés, capital y saldo. */
@Composable
fun TablaAmortizacion(cuotas: List<CuotaModelo>, conEstado: Boolean = false) {
    Column(Modifier.horizontalScroll(rememberScrollState())) {
        FilaTabla(listOf("N.º", "Vence", "Cuota", "Interés", "Capital", "Saldo") +
            (if (conEstado) listOf("Estado") else emptyList()), encabezado = true)
        cuotas.forEach { c ->
            FilaTabla(listOf("${c.numero}", Formato.valorO(c.fechaPago), Formato.importe(c.valorCuota),
                Formato.importe(c.interes), Formato.importe(c.capital), Formato.importe(c.saldo)) +
                (if (conEstado) listOf(if (c.isPagada) "Pagada" else "Pendiente") else emptyList()))
        }
    }
}

@Composable
private fun FilaTabla(celdas: List<String>, encabezado: Boolean = false) {
    Row(
        Modifier
            .background(if (encabezado) VerdeSuave else Blanco, RoundedCornerShape(10.dp))
            .padding(vertical = 8.dp)
    ) {
        celdas.forEachIndexed { i, c ->
            Text(c, modifier = Modifier.width(if (i == 0) 40.dp else 92.dp).padding(horizontal = 4.dp),
                color = if (encabezado) VerdeHover else Texto,
                style = if (encabezado) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodyMedium,
                textAlign = if (i == 0) TextAlign.Center else TextAlign.End)
        }
    }
}

/** Estado de la factura: pagada, pendiente de pagar su QR o anulada. */
@Composable
fun ChipFactura(factura: FacturaModelo) {
    if (factura.isPagada) Chip(factura.estadoTexto, ExitoFondo, ExitoTexto, icono = R.drawable.ic_exito)
    else Chip(factura.estadoTexto, AdvertenciaFondo, AdvertenciaTexto, icono = R.drawable.ic_advertencia)
}

/** Total en la moneda elegida: lista de monedas y, si se eligió una, el importe convertido con su tasa. */
@Composable
fun TotalEnMoneda(monedas: List<MonedaModelo>, elegida: String?, conversion: ConversionModelo?, habilitado: Boolean,
                  alElegir: (String?) -> Unit) {
    if (monedas.isEmpty()) {
        return
    }
    Spacer(Modifier.height(Espacio.s))
    CampoLista(
        etiqueta = "Ver el total en otra moneda",
        opciones = listOf<MonedaModelo?>(null) + monedas.filter { it.codigo != "USD" },
        seleccionada = monedas.firstOrNull { it.codigo == elegida },
        texto = { if (it == null) "Solo dólares (USD)" else "${it.codigo} · ${it.nombre}" },
        alSeleccionar = { alElegir(it?.codigo) },
        marcador = "Solo dólares (USD)",
        habilitado = habilitado
    )
    conversion?.let { c ->
        if (c.importeConvertido != null) {
            FilaDato("Equivale a", "${Formato.cantidad(c.importeConvertido)} ${c.monedaDestino}", destacado = true)
            Text("Tasa del ${Formato.valorO(c.fechaTasa)} · ${Formato.valorO(c.proveedor)}", color = TextoSecundario,
                style = MaterialTheme.typography.bodySmall)
        }
        c.advertencia?.takeIf { it.isNotBlank() }?.let {
            Spacer(Modifier.height(Espacio.xs))
            Alerta(it, false)
        }
    }
}

/** Factura en una lista: número, fecha, cliente, forma de pago y total; al tocarla se abre su detalle. */
@Composable
fun FilaFactura(factura: FacturaModelo, mostrarCliente: Boolean, alPulsar: () -> Unit) {
    Surface(onClick = alPulsar, shape = RoundedCornerShape(22.dp), color = Blanco, border = BorderStroke(1.dp, Divisor)) {
        Row(Modifier.fillMaxWidth().padding(Espacio.m), verticalAlignment = Alignment.CenterVertically) {
            IconoEnCaja(R.drawable.ic_factura, VerdeSuave, VerdeAccion)
            Spacer(Modifier.width(Espacio.s))
            Column(Modifier.weight(1f)) {
                Text(factura.numero, color = Texto, style = MaterialTheme.typography.labelLarge)
                Text(
                    if (mostrarCliente) "${Formato.fecha(factura.fecha)} · ${Formato.valorO(factura.cliente)}"
                    else Formato.fecha(factura.fecha),
                    color = TextoSecundario, style = MaterialTheme.typography.bodySmall, maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                if (factura.isConCredito) {
                    Chip("Crédito · ${factura.numCuotas} cuotas", Lavanda, LavandaTexto, icono = R.drawable.ic_tarjeta)
                } else if (factura.isQr) {
                    Chip("Pago QR", VerdePastel, Bosque, icono = R.drawable.ic_qr)
                } else {
                    Chip("Efectivo", Durazno, DuraznoTexto, icono = R.drawable.ic_efectivo)
                }
                if (!factura.isPagada) {
                    Spacer(Modifier.height(4.dp))
                    ChipFactura(factura)
                }
            }
            Spacer(Modifier.width(Espacio.xs))
            Text(Formato.importe(factura.total), color = Bosque, style = MaterialTheme.typography.titleLarge)
        }
    }
}

// ================================================================ Administración

/** Secciones de la administración, las mismas pestañas del cliente web. */
val SECCIONES_ADMIN = listOf(
    "partidos" to "Partidos", "estadios" to "Estadios", "localidades" to "Localidades", "paises" to "Países",
    "clientes" to "Clientes", "ventas" to "Ventas", "plano" to "Plano", "qr" to "Pagos QR"
)

/** Pestañas de la administración. */
@Composable
fun MenuAdmin(actual: String, alElegir: (String) -> Unit) = Pestanas(SECCIONES_ADMIN, actual, alElegir)

/** Pestañas de Mis compras: facturas, créditos del banco y pagos con QR. */
@Composable
fun MenuCompras(actual: String, alElegir: (String) -> Unit) =
    Pestanas(listOf("facturas" to "Facturas", "creditos" to "Créditos", "qr" to "Pagos con QR"), actual, alElegir)

/** Pestañas en píldoras que se desplazan a lo ancho. */
@Composable
private fun Pestanas(secciones: List<Pair<String, String>>, actual: String, alElegir: (String) -> Unit) {
    // La pestaña elegida siempre queda a la vista
    val aLaVista = remember { BringIntoViewRequester() }
    LaunchedEffect(actual) { aLaVista.bringIntoView() }
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Espacio.xs)) {
        secciones.forEach { (clave, texto) ->
            val elegida = clave == actual
            Surface(
                onClick = { alElegir(clave) },
                modifier = if (elegida) Modifier.bringIntoViewRequester(aLaVista) else Modifier,
                shape = RoundedCornerShape(50),
                color = if (elegida) VerdeAccion else Blanco,
                border = BorderStroke(1.dp, if (elegida) VerdeAccion else BordeSuave)
            ) {
                Text(texto, Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    color = if (elegida) Blanco else VerdeHover, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/**
 * Cuenta regresiva de una reserva o de un cobro con QR, como en el web: el tiempo que falta y, al terminar, alTerminar.
 */
@Composable
fun FilaVence(etiqueta: String, vence: String, alTerminar: () -> Unit) {
    var texto by remember(vence) { mutableStateOf("hasta ${Formato.fecha(vence)}") }
    LaunchedEffect(vence) {
        val fin = runCatching { LocalDateTime.parse(vence) }.getOrNull() ?: return@LaunchedEffect
        if (!fin.isAfter(LocalDateTime.now())) return@LaunchedEffect
        while (true) {
            val faltan = Duration.between(LocalDateTime.now(), fin).seconds
            if (faltan <= 0) break
            texto = "%d:%02d min".format(faltan / 60, faltan % 60)
            delay(1000)
        }
        alTerminar()
    }
    FilaDato(etiqueta, texto)
}
