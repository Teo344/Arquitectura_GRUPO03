package ec.edu.monster.vista

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ec.edu.monster.controlador.TicketControlador
import ec.edu.monster.modelo.AsientoMapa
import ec.edu.monster.modelo.Factura
import ec.edu.monster.modelo.ItemCompra
import ec.edu.monster.modelo.PartidoDisponible
import ec.edu.monster.modelo.Reserva
import ec.edu.monster.modelo.ZonaEstadio
import java.math.BigDecimal

// ---------------------------------------------------------------- Componentes

@Composable
private fun Titulo(texto: String) = Text(texto.uppercase(), color = Colores.oro, fontSize = 24.sp,
    fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 10.dp))

@Composable
private fun Tenue(texto: String) = Text(texto, color = Colores.tenue, fontSize = 13.sp)

@Composable
private fun Tarjeta(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, contenido: @Composable () -> Unit) {
    val m = modifier.fillMaxWidth().padding(vertical = 6.dp)
    Card(
        modifier = if (onClick != null) m.clickable(onClick = onClick) else m,
        colors = CardDefaults.cardColors(containerColor = Colores.tarjeta),
        border = BorderStroke(1.dp, Colores.borde), shape = RoundedCornerShape(16.dp)
    ) { Column(Modifier.padding(14.dp)) { contenido() } }
}

@Composable
private fun Fila(etiqueta: String, valor: String, destacado: Boolean = false) = Row(Modifier.fillMaxWidth()) {
    Text(etiqueta, Modifier.weight(1f), color = if (destacado) Colores.oro else Colores.texto)
    Text(valor, color = if (destacado) Colores.oro else Colores.texto,
        fontWeight = if (destacado) FontWeight.Bold else FontWeight.Normal)
}

// ---------------------------------------------------------------- Login

@Composable
fun LoginPantalla(procesando: Boolean, alIngresar: (String, String) -> Unit) {
    var usuario by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.Center) {
        Text("TICKET PREMIUM", color = Colores.oro, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("Mundial de Fútbol 2026", color = Colores.texto, fontSize = 18.sp)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(usuario, { usuario = it }, label = { Text("Cédula o correo") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        OutlinedTextField(clave, { clave = it }, label = { Text("Clave") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        Spacer(Modifier.height(16.dp))
        Button({ alIngresar(usuario, clave) }, Modifier.fillMaxWidth(), enabled = !procesando) {
            Text("INGRESAR")
        }
    }
}

// ---------------------------------------------------------------- Partidos

@Composable
fun PartidosPantalla(c: TicketControlador, alElegir: (String) -> Unit) {
    var partidos by remember { mutableStateOf<List<PartidoDisponible>>(emptyList()) }
    var filtro by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { c.partidos { partidos = it } }
    Column(Modifier.padding(16.dp)) {
        Titulo("Partidos disponibles")
        OutlinedTextField(filtro, { filtro = it }, label = { Text("Equipo, estadio o ciudad") }, singleLine = true,
            modifier = Modifier.fillMaxWidth())
        val f = filtro.trim().lowercase()
        LazyColumn {
            items(partidos.filter { "${it.titulo()} ${it.estadio()} ${it.ciudad()}".lowercase().contains(f) }) { p ->
                Tarjeta(onClick = { alElegir(p.codigo()) }) {
                    Tenue(p.codigo())
                    Text(p.titulo(), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Tenue("${p.estadio()} · ${p.ciudad()}")
                    Text(Formato.fecha(p.fechaHora()), fontFamily = FontFamily.Monospace, color = Colores.oro)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Asientos

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AsientosPantalla(c: TicketControlador, partido: String, procesando: Boolean, alReservar: () -> Unit) {
    var estadio by remember { mutableStateOf<TicketControlador.Estadio?>(null) }
    val elegidos = remember { mutableStateListOf<AsientoMapa>() }
    LaunchedEffect(partido) { c.estadio(partido) { estadio = it } }
    val e = estadio ?: return
    val admin = c.sesion()?.esAdmin() == true
    val precios = e.zonas.flatMap { z -> z.asientos().map { it.codigo() to z.precio() } }.toMap()
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Titulo(e.mapa.partido())
            Tenue("${e.mapa.estadio()} · ${Formato.fecha(e.mapa.fechaHora())}")
            Tenue("Libres ${e.mapa.libres()} · reservados ${e.mapa.reservados()} · vendidos ${e.mapa.vendidos()}")
            Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Libre" to Colores.libre, "Reservado" to Colores.reservado, "Vendido" to Colores.vendido,
                    "Míos" to Colores.propio, "Elegido" to Colores.elegido).forEach { (t, col) ->
                    Box(Modifier.size(10.dp).background(col)); Text(t, fontSize = 11.sp)
                }
            }
            // En el celular las zonas van una debajo de otra, con la cancha entre las cabeceras (como el web angosto)
            val orden = listOf(1, 4, 0, 5, 2, 3)
            orden.forEach { indice ->
                if (indice == 0) Cancha() else e.zonas.filter { it.indice() == indice }.forEach { z ->
                    Zona(z, admin, elegidos)
                }
            }
            if (admin) Tenue("Como ADMIN, toque un asiento vendido para ver la factura, el cliente y el ocupante.")
        }
        val total = elegidos.mapNotNull { precios[it.codigo()] }.fold(BigDecimal.ZERO, BigDecimal::add)
        Row(Modifier.fillMaxWidth().background(Colores.tarjeta).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("${elegidos.size} asiento(s) · ${Formato.dinero(total)}", Modifier.weight(1f), color = Colores.oro)
            Button({ c.reservar(elegidos.map { it.codigo() }) { alReservar() } }, enabled = !procesando) {
                Text("RESERVAR")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Zona(z: ZonaEstadio, admin: Boolean, elegidos: MutableList<AsientoMapa>) {
    var detalle by remember { mutableStateOf<String?>(null) }
    Tarjeta {
        Text("${z.descripcion()} · ${z.precio()?.let { Formato.dinero(it) } ?: "agotada"}", color = Colores.oro)
        Tenue("${z.disponibilidad()} libres")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            z.asientos().forEach { a ->
                val elegido = a in elegidos
                val color = when {
                    elegido -> Colores.elegido
                    a.propio() -> Colores.propio
                    a.estado() == "LIBRE" -> Colores.libre
                    a.estado() == "RESERVADO" -> Colores.reservado
                    else -> Colores.vendido
                }
                Box(Modifier.size(22.dp).background(color, RoundedCornerShape(3.dp))
                    .semantics { contentDescription = "${z.descripcion()} ${a.fila()}${a.numero()} ${a.estado()}" }
                    .clickable {
                        when {
                            a.libre() -> if (elegido) elegidos.remove(a) else elegidos.add(a)
                            admin && a.factura() != null ->
                                detalle = "${a.fila()}${a.numero()} · ${a.factura()} · ${a.cliente()} · ocupante: ${a.ocupante()}"
                            else -> detalle = "${a.fila()}${a.numero()} · ${a.estado()}"
                        }
                    })
            }
        }
        detalle?.let { Text(it, color = Colores.texto, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp)) }
    }
}

@Composable
private fun Cancha() = Canvas(Modifier.fillMaxWidth().height(150.dp).padding(vertical = 6.dp)) {
    drawRect(Colores.cancha)
    val linea = Color(0xFFE8EFE8)
    drawRect(linea, style = Stroke(4f))
    drawLine(linea, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), 3f)
    drawCircle(linea, radius = size.height / 5, style = Stroke(3f))
}

// ---------------------------------------------------------------- Carrito y pago

@Composable
fun CarritoPantalla(c: TicketControlador, procesando: Boolean, alComprar: (String) -> Unit) {
    var reservas by remember { mutableStateOf<List<Reserva>>(emptyList()) }
    val ocupantes = remember { mutableStateMapOf<String, String>() }
    var metodo by remember { mutableStateOf("EFECTIVO") }
    var plazo by remember { mutableStateOf(6) }
    var moneda by remember { mutableStateOf<String?>(null) }
    var calculo by remember { mutableStateOf<TicketControlador.Calculo?>(null) }
    LaunchedEffect(Unit) { c.reservas { reservas = it } }
    fun items() = reservas.map { ItemCompra(it.asientoCodigo(), ocupantes[it.asientoCodigo()].orEmpty().trim()) }
    val plazoEnviado = if (metodo == "CREDITO") plazo else null

    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        Titulo("Carrito")
        if (reservas.isEmpty()) {
            Tenue("Su carrito está vacío.")
            return@Column
        }
        reservas.forEach { r ->
            Tarjeta {
                Text(r.partido(), fontWeight = FontWeight.Bold)
                Tenue("${r.localidad()} · ${r.fila()}${r.numero()} · vence en ${Formato.minutos(r.segundosRestantes())}")
                OutlinedTextField(ocupantes[r.asientoCodigo()].orEmpty(), { ocupantes[r.asientoCodigo()] = it },
                    label = { Text("Ocupante (vacío = usted)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedButton({ c.liberar(r.asientoCodigo()) { reservas = it; calculo = null } }) { Text("Quitar") }
            }
        }
        Tarjeta {
            Text("Forma de pago", color = Colores.oro)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("EFECTIVO" to "Efectivo -12 %", "CREDITO" to "Crédito", "QR" to "QR").forEach { (v, t) ->
                    FilterChip(metodo == v, { metodo = v; calculo = null }, label = { Text(t) })
                }
            }
            if (metodo == "CREDITO") Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Plazo: $plazo meses", Modifier.weight(1f))
                OutlinedButton({ if (plazo > 3) plazo-- }) { Text("−") }
                OutlinedButton({ if (plazo < 18) plazo++ }) { Text("+") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(null, "MXN", "CAD", "EUR").forEach { m ->
                    FilterChip(moneda == m, { moneda = m }, label = { Text(m ?: "USD") })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton({ c.calcular(metodo, plazoEnviado, items(), moneda) { calculo = it } }, enabled = !procesando) {
                    Text("Calcular")
                }
                Button({ c.pagar(metodo, plazoEnviado, items()) { alComprar(it.numero()) } }, enabled = !procesando) {
                    Text("PAGAR")
                }
            }
        }
        calculo?.let { k ->
            Tarjeta {
                Fila("Subtotal", Formato.dinero(k.cotizacion.subtotal()))
                Fila("Descuento", "-" + Formato.dinero(k.cotizacion.descuento()))
                Fila("IVA 15 %", Formato.dinero(k.cotizacion.iva()))
                Fila("TOTAL", Formato.dinero(k.cotizacion.total()), destacado = true)
                k.conversion?.let { Tenue("Equivale a ${it.convertido()} ${it.a()} (tasa ${it.tasa()}, Frankfurter)") }
                k.evaluacion?.let { ev ->
                    Text(if (ev.sujetoCredito()) "Es sujeto de crédito · máximo ${Formato.dinero(ev.montoMaximo())}"
                    else "No es sujeto de crédito: ${ev.motivos().joinToString("; ")}",
                        color = if (ev.sujetoCredito()) Colores.libre else Colores.vendido)
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Compras y factura

@Composable
fun ComprasPantalla(c: TicketControlador, alAbrir: (String) -> Unit) {
    var facturas by remember { mutableStateOf<List<Factura>>(emptyList()) }
    LaunchedEffect(Unit) { c.compras { facturas = it } }
    Column(Modifier.padding(16.dp)) {
        Titulo(if (c.sesion()?.esAdmin() == true) "Facturas" else "Mis compras")
        if (facturas.isEmpty()) Tenue("Aún no hay compras.")
        LazyColumn {
            items(facturas) { f ->
                Tarjeta(Modifier.border(0.dp, Color.Transparent), onClick = { alAbrir(f.numero()) }) {
                    Text("#${f.numero()}", color = Colores.oro, fontFamily = FontFamily.Monospace)
                    if (c.sesion()?.esAdmin() == true) Text(f.clienteNombre())
                    Tenue(Formato.fecha(f.fecha()))
                    Fila("${f.metodoPago()} · ${f.estado()}", Formato.dinero(f.total()), destacado = true)
                }
            }
        }
    }
}

@Composable
fun FacturaPantalla(c: TicketControlador, numero: String, procesando: Boolean) {
    var detalle by remember { mutableStateOf<TicketControlador.DetalleFactura?>(null) }
    var cuenta by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(numero) { c.detalle(numero) { detalle = it } }
    val d = detalle ?: return
    val f = d.factura
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        Titulo("Factura ${f.numero()}")
        Text(f.estado(), color = if (f.estado() == "ANULADA") Colores.vendido else Colores.oro, fontWeight = FontWeight.Bold)
        Tenue("${f.clienteNombre()} · ${Formato.fecha(f.fecha())} · ${f.metodoPago()}" +
                (f.plazoMeses()?.let { " a $it meses" } ?: ""))
        f.detalles().forEach { x ->
            Tarjeta {
                Text(x.partido(), fontWeight = FontWeight.Bold)
                Tenue("${x.localidad()} · ${x.fila()}${x.numero()} · ${x.nombreOcupante()}")
                Text(Formato.dinero(x.precioUnitario()), color = Colores.oro)
            }
        }
        Tarjeta {
            Fila("Subtotal", Formato.dinero(f.subtotal()))
            Fila("Descuento", "-" + Formato.dinero(f.descuento()))
            Fila("IVA", Formato.dinero(f.iva()))
            Fila("TOTAL", Formato.dinero(f.total()), destacado = true)
        }
        d.qr?.let { png ->
            val bitmap = remember(png) { BitmapFactory.decodeByteArray(png, 0, png.size)?.asImageBitmap() }
            Tarjeta {
                Text(if (f.estado() == "PENDIENTE") "Pague con este código QR" else "Código QR del boleto", color = Colores.oro)
                bitmap?.let {
                    Image(it, contentDescription = "Código QR de la factura ${f.numero()}",
                        modifier = Modifier.size(240.dp).align(Alignment.CenterHorizontally).background(Color.White))
                }
            }
        }
        if (d.cuentas.isNotEmpty()) Tarjeta {
            Text("Cuenta de origen", color = Colores.oro)
            d.cuentas.forEach { cu ->
                FilterChip(cuenta == cu.numero(), { cuenta = cu.numero() },
                    label = { Text("${cu.numero()} · ${cu.tipo()} · ${Formato.dinero(cu.saldo())}") })
            }
            Button({ cuenta?.let { cta -> c.pagarQr(numero, cta) { detalle = it } } },
                enabled = cuenta != null && !procesando, modifier = Modifier.fillMaxWidth()) { Text("CONFIRMAR PAGO") }
        }
        d.credito?.let { cr ->
            Tarjeta {
                Text("Amortización · crédito ${cr.codigo()} · ${cr.tasaAnual()} % anual", color = Colores.oro)
                Row { listOf("#", "Cuota", "Interés", "Capital", "Saldo").forEach { Text(it, Modifier.weight(1f), color = Colores.oro, fontSize = 12.sp) } }
                cr.cuotas().forEach { q ->
                    Row {
                        listOf(q.numero().toString(), Formato.dinero(q.valorCuota()), Formato.dinero(q.interes()),
                            Formato.dinero(q.capital()), Formato.dinero(q.saldo())).forEach {
                            Text(it, Modifier.weight(1f), fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}
