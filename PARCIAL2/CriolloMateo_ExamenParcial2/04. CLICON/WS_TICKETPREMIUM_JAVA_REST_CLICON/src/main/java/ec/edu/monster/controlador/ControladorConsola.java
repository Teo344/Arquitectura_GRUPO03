package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AsientoMapa;
import ec.edu.monster.modelo.Conversion;
import ec.edu.monster.modelo.Cotizacion;
import ec.edu.monster.modelo.CreditoBanco;
import ec.edu.monster.modelo.CuentaBanco;
import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.modelo.EvaluacionBanco;
import ec.edu.monster.modelo.Factura;
import ec.edu.monster.modelo.ItemCompra;
import ec.edu.monster.modelo.MapaEstadio;
import ec.edu.monster.modelo.PartidoDisponible;
import ec.edu.monster.modelo.ReporteVentas;
import ec.edu.monster.modelo.Reserva;
import ec.edu.monster.modelo.ZonaEstadio;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.ConsolaVista;
import ec.edu.monster.vista.Formato;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Flujo del cliente de consola: inicio de sesión, partidos, mapa del estadio
 * y reserva, carrito y pago (EFECTIVO, CREDITO o QR), compras, conversión de
 * monedas y, para el ADMIN, el reporte de ventas.
 *
 * @author Mateo Criollo
 */
public class ControladorConsola {

    private static final String[] MONEDAS = {"MXN", "CAD", "EUR"};

    private final ConsolaVista vista;
    private final ClienteRESTTicketPremium rest;

    public ControladorConsola(ConsolaVista vista, ClienteRESTTicketPremium rest) {
        this.vista = vista;
        this.rest = rest;
    }

    public void iniciar() {
        vista.titulo("TicketPremium · Mundial 2026");
        while (iniciarSesion()) {
            menuPrincipal();
        }
        vista.linea("Hasta pronto.");
    }

    /** Devuelve false si el usuario decide salir. */
    private boolean iniciarSesion() {
        while (true) {
            vista.titulo("Iniciar sesión (Enter para salir)");
            String usuario = vista.leer("Cédula o correo");
            if (usuario.isEmpty()) {
                return false;
            }
            try {
                rest.iniciarSesion(usuario, vista.leer("Clave"));
                vista.exito("Bienvenido, " + rest.getSesion().nombre() + " (" + rest.getSesion().rol() + ")");
                return true;
            } catch (ErrorServicio ex) {
                vista.error(ex.mensajeCompleto());
            }
        }
    }

    private void menuPrincipal() {
        boolean admin = rest.getSesion().esAdmin();
        List<String> opciones = new ArrayList<>(List.of("Partidos disponibles y compra de asientos", "Carrito y pago",
                admin ? "Facturas" : "Mis compras", "Conversión de monedas"));
        if (admin) {
            opciones.add("Reporte de ventas de un partido");
        }
        while (rest.getSesion() != null) {
            int opcion = vista.menu("Menú principal", opciones.toArray(String[]::new));
            try {
                switch (opcion) {
                    case 0 -> {
                        rest.cerrarSesion();
                        vista.exito("Sesión cerrada.");
                        return;
                    }
                    case 1 -> partidos();
                    case 2 -> carrito();
                    case 3 -> compras();
                    case 4 -> conversion();
                    case 5 -> reporte();
                    default -> {
                    }
                }
            } catch (ErrorServicio ex) {
                vista.error(ex.mensajeCompleto());
                if (ex.requiereNuevoLogin()) {
                    return;
                }
            }
        }
    }

    // ---------------------------------------------------------------- Partidos y asientos

    private void partidos() {
        String filtro = vista.leer("Buscar equipo, estadio o ciudad (Enter = todos)").toLowerCase(Locale.ROOT);
        List<PartidoDisponible> lista = rest.partidosDisponibles().stream()
                .filter(p -> (p.titulo() + " " + p.estadio() + " " + p.ciudad()).toLowerCase(Locale.ROOT).contains(filtro))
                .toList();
        vista.titulo("Partidos disponibles");
        for (int i = 0; i < lista.size(); i++) {
            PartidoDisponible p = lista.get(i);
            vista.linea("%3d. %-8s %-16s %-40s %s", i + 1, p.codigo(), Formato.fecha(p.fechaHora()), p.titulo(),
                    p.estadio());
        }
        if (lista.isEmpty()) {
            vista.linea("No hay partidos que coincidan.");
            return;
        }
        int elegido = vista.leerEntero("Número del partido (0 = volver)", 0, lista.size());
        if (elegido > 0) {
            asientos(lista.get(elegido - 1).codigo());
        }
    }

    private void asientos(String partido) {
        MapaEstadio mapa = rest.mapaEstadio(partido);
        List<ZonaEstadio> zonas = ZonaEstadio.agrupar(mapa, rest.localidades(partido));
        vista.titulo(mapa.partido() + " · " + mapa.estadio() + " · " + Formato.fecha(mapa.fechaHora()));
        vista.linea("o libre   R reservado   X vendido   M mío      (libres %d, reservados %d, vendidos %d)",
                mapa.libres(), mapa.reservados(), mapa.vendidos());
        for (ZonaEstadio z : zonas) {
            vista.linea("");
            vista.linea("[%d] %s · %s · %d libres", z.indice(), z.descripcion(),
                    z.precio() == null ? "agotada" : Formato.dinero(z.precio()), z.disponibilidad());
            Map<String, StringBuilder> filas = new LinkedHashMap<>();
            for (AsientoMapa a : z.asientos()) {
                filas.computeIfAbsent(a.fila(), f -> new StringBuilder()).append(simbolo(a));
            }
            filas.forEach((fila, s) -> vista.linea("    %s %s", fila, s));
        }
        if (rest.getSesion().esAdmin()) {
            vendidos(mapa);
        }
        vista.linea("");
        vista.linea("Escriba los asientos como zona-fila-número separados por espacio (ej.: 3-A5 3-A6).");
        String texto = vista.leer("Asientos a reservar (Enter = volver)");
        if (texto.isEmpty()) {
            return;
        }
        List<String> codigos = new ArrayList<>();
        for (String parte : texto.toUpperCase(Locale.ROOT).split("\\s+")) {
            String codigo = buscarAsiento(zonas, parte);
            if (codigo == null) {
                vista.error("No existe el asiento " + parte + ".");
                return;
            }
            codigos.add(codigo);
        }
        List<Reserva> carrito = rest.reservar(codigos);
        vista.exito(codigos.size() + " asiento(s) reservados por 10 minutos. Carrito: " + carrito.size() + " asiento(s).");
    }

    /** Punto obligatorio del caso: el ADMIN ve quién compró y quién se sienta en cada asiento vendido. */
    private void vendidos(MapaEstadio mapa) {
        List<AsientoMapa> vendidos = mapa.asientos().stream().filter(a -> a.factura() != null).toList();
        if (!vendidos.isEmpty() && vista.confirmar("¿Ver el detalle de los " + vendidos.size() + " asientos vendidos?")) {
            vendidos.forEach(a -> vista.linea("  %-22s %-12s %-24s ocupante: %s", a.codigo(), a.factura(),
                    a.cliente(), a.ocupante()));
        }
    }

    private static char simbolo(AsientoMapa a) {
        if (a.propio()) {
            return 'M';
        }
        return switch (a.estado()) {
            case "LIBRE" -> 'o';
            case "RESERVADO" -> 'R';
            default -> 'X';
        };
    }

    private static String buscarAsiento(List<ZonaEstadio> zonas, String texto) {
        String[] partes = texto.split("-");
        if (partes.length != 2) {
            return null;
        }
        for (ZonaEstadio z : zonas) {
            if (String.valueOf(z.indice()).equals(partes[0])) {
                for (AsientoMapa a : z.asientos()) {
                    if ((a.fila() + a.numero()).equals(partes[1])) {
                        return a.codigo();
                    }
                }
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- Carrito y pago

    private void carrito() {
        List<Reserva> reservas = rest.reservas();
        vista.titulo("Carrito");
        if (reservas.isEmpty()) {
            vista.linea("Su carrito está vacío.");
            return;
        }
        for (int i = 0; i < reservas.size(); i++) {
            Reserva r = reservas.get(i);
            vista.linea("%2d. %-36s %-24s %s%-3d vence en %s", i + 1, r.partido(), r.localidad(), r.fila(),
                    r.numero(), Formato.minutos(r.segundosRestantes()));
        }
        int opcion = vista.menu("Carrito", "Pagar", "Quitar un asiento");
        if (opcion == 2) {
            int n = vista.leerEntero("Número del asiento a quitar", 1, reservas.size());
            rest.liberar(reservas.get(n - 1).asientoCodigo());
            vista.exito("Asiento liberado.");
        } else if (opcion == 1) {
            pagar(reservas);
        }
    }

    private void pagar(List<Reserva> reservas) {
        List<ItemCompra> items = new ArrayList<>();
        for (Reserva r : reservas) {
            items.add(new ItemCompra(r.asientoCodigo(),
                    vista.leer("Ocupante de " + r.localidad() + " " + r.fila() + r.numero() + " (Enter = usted)")));
        }
        int forma = vista.menu("Forma de pago", "Efectivo (12 % de descuento)", "Crédito del banco (3 a 18 meses)",
                "Código QR");
        if (forma == 0) {
            return;
        }
        String metodo = new String[]{"EFECTIVO", "CREDITO", "QR"}[forma - 1];
        Integer plazo = null;
        if (metodo.equals("CREDITO")) {
            EvaluacionBanco ev = rest.evaluacionCredito();
            if (!ev.sujetoCredito()) {
                vista.error("No es sujeto de crédito: " + String.join("; ", ev.motivos()));
                return;
            }
            vista.linea("Es sujeto de crédito. Monto máximo: %s", Formato.dinero(ev.montoMaximo()));
            plazo = vista.leerEntero("Plazo en meses", 3, 18);
        }
        Cotizacion c = rest.cotizar(metodo, plazo, items);
        vista.titulo("Resumen (" + metodo + ")");
        c.boletos().forEach(b -> vista.linea("  %-24s %-26s %10s  %s", b.asiento(), b.localidad(),
                Formato.dinero(b.precio()), b.ocupante()));
        vista.linea("  Subtotal %12s", Formato.dinero(c.subtotal()));
        vista.linea("  Descuento %11s", "-" + Formato.dinero(c.descuento()));
        vista.linea("  IVA 15 %% %12s", Formato.dinero(c.iva()));
        vista.linea("  TOTAL %15s", Formato.dinero(c.total()));
        if (!vista.confirmar("¿Confirmar la compra?")) {
            return;
        }
        Factura f = rest.facturar(metodo, plazo, items);
        vista.exito("Factura " + f.numero() + " · " + f.estado() + " · " + Formato.dinero(f.total()));
        mostrarFactura(f.numero());
    }

    // ---------------------------------------------------------------- Compras

    private void compras() {
        List<Factura> facturas = rest.facturas();
        vista.titulo(rest.getSesion().esAdmin() ? "Facturas" : "Mis compras");
        if (facturas.isEmpty()) {
            vista.linea("Aún no hay compras.");
            return;
        }
        for (int i = 0; i < facturas.size(); i++) {
            Factura f = facturas.get(i);
            vista.linea("%3d. %-20s %-16s %-9s %-10s %10s %s", i + 1, f.numero(), Formato.fecha(f.fecha()),
                    f.metodoPago(), f.estado(), Formato.dinero(f.total()), f.clienteNombre());
        }
        int n = vista.leerEntero("Número de la factura a ver (0 = volver)", 0, facturas.size());
        if (n > 0) {
            mostrarFactura(facturas.get(n - 1).numero());
        }
    }

    private void mostrarFactura(String numero) {
        Factura f = rest.factura(numero);
        vista.titulo("Factura " + f.numero() + " · " + f.estado());
        vista.linea("%s (%s) · %s · %s%s", f.clienteNombre(), f.clienteCedula(), Formato.fecha(f.fecha()),
                f.metodoPago(), f.plazoMeses() == null ? "" : " a " + f.plazoMeses() + " meses");
        f.detalles().forEach(d -> vista.linea("  %-34s %-22s %s%-3d %10s  %s", d.partido(), d.localidad(), d.fila(),
                d.numero(), Formato.dinero(d.precioUnitario()), d.nombreOcupante()));
        vista.linea("  Subtotal %s · Descuento %s · IVA %s · TOTAL %s", Formato.dinero(f.subtotal()),
                Formato.dinero(f.descuento()), Formato.dinero(f.iva()), Formato.dinero(f.total()));
        if (f.creditoCodigo() != null) {
            CreditoBanco cr = rest.amortizacion(numero);
            vista.linea("");
            vista.linea("Tabla de amortización · crédito %d · %s al %s %% anual", cr.codigo(), Formato.dinero(cr.monto()),
                    cr.tasaAnual());
            vista.linea("  %-8s %12s %12s %12s %12s", "# Cuota", "Valor cuota", "Interés", "Capital", "Saldo");
            cr.cuotas().forEach(q -> vista.linea("  %-8d %12s %12s %12s %12s", q.numero(), Formato.dinero(q.valorCuota()),
                    Formato.dinero(q.interes()), Formato.dinero(q.capital()), Formato.dinero(q.saldo())));
        }
        if (!"ANULADA".equals(f.estado()) && vista.confirmar("¿Mostrar el código QR?")) {
            vista.qr(rest.qr(numero));
        }
        if ("PENDIENTE".equals(f.estado()) && !rest.getSesion().esAdmin()) {
            pagarQr(numero);
        }
    }

    private void pagarQr(String numero) {
        List<CuentaBanco> cuentas = rest.cuentas();
        if (cuentas.isEmpty()) {
            vista.error("No tiene cuentas en el banco para pagar con QR.");
            return;
        }
        vista.titulo("Pago con QR");
        for (int i = 0; i < cuentas.size(); i++) {
            CuentaBanco c = cuentas.get(i);
            vista.linea("%2d. %-14s %-10s %12s", i + 1, c.numero(), c.tipo(), Formato.dinero(c.saldo()));
        }
        int n = vista.leerEntero("Cuenta de origen (0 = pagar después)", 0, cuentas.size());
        if (n > 0) {
            Factura f = rest.pagarFacturaQr(numero, cuentas.get(n - 1).numero());
            vista.exito("Pago confirmado. Factura " + f.numero() + " " + f.estado() + ".");
        }
    }

    // ---------------------------------------------------------------- Conversión y reporte

    private void conversion() {
        BigDecimal monto;
        try {
            monto = new BigDecimal(vista.leer("Monto en USD"));
        } catch (NumberFormatException ex) {
            vista.error("Monto inválido.");
            return;
        }
        int m = vista.menu("Moneda", MONEDAS);
        if (m > 0) {
            Conversion c = rest.convertir(monto, MONEDAS[m - 1]);
            vista.exito(String.format("%s USD = %s %s (tasa %s del %s%s)", c.monto(), c.convertido(), c.a(), c.tasa(),
                    c.fechaTasa(), c.desdeCache() ? ", en caché" : ""));
        }
    }

    private void reporte() {
        ReporteVentas r = rest.reporteVentas(vista.leer("Código del partido (ej.: PAR-001)").toUpperCase(Locale.ROOT));
        vista.titulo("Resumen de ventas · " + r.partido());
        vista.linea("%s · %s", r.estadio(), Formato.fecha(r.fechaHora()));
        vista.linea("  %-28s %10s %16s", "Localidad", "Vendidos", "Total recaudado");
        r.localidades().forEach(l -> vista.linea("  %-28s %10d %16s", l.localidad(), l.vendidos(),
                Formato.dinero(l.totalRecaudado())));
        vista.linea("  %-28s %10d %16s", "TOTAL", r.totalVendidos(), Formato.dinero(r.totalRecaudado()));
    }
}
