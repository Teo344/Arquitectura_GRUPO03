package ec.edu.monster.controlador;

import android.os.Handler;
import android.os.Looper;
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
import ec.edu.monster.modelo.Reserva;
import ec.edu.monster.modelo.Sesion;
import ec.edu.monster.modelo.ZonaEstadio;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Controlador de la app: ejecuta cada llamada REST en un hilo aparte
 * (Thread) y entrega el resultado en el hilo de la interfaz (Handler). Los
 * errores van a la vista con su código; AUTH-003 la devuelve al login.
 *
 * @author Mateo Criollo
 */
public class TicketControlador {

    /** Lo que el controlador necesita de la vista. */
    public interface Vista {

        void setProcesando(boolean procesando);

        void mostrarMensaje(String texto, boolean esError);

        void volverAlLogin(String mensaje);
    }

    /** Mapa del estadio ya agrupado por zonas. */
    public static final class Estadio {

        public final MapaEstadio mapa;
        public final List<ZonaEstadio> zonas;

        Estadio(MapaEstadio mapa, List<ZonaEstadio> zonas) {
            this.mapa = mapa;
            this.zonas = zonas;
        }
    }

    /** Pantalla de pago: cotización, evaluación del banco (crédito) y total en otra moneda. */
    public static final class Calculo {

        public final Cotizacion cotizacion;
        public final EvaluacionBanco evaluacion;
        public final Conversion conversion;

        Calculo(Cotizacion cotizacion, EvaluacionBanco evaluacion, Conversion conversion) {
            this.cotizacion = cotizacion;
            this.evaluacion = evaluacion;
            this.conversion = conversion;
        }
    }

    /** Factura con lo que se muestra junto a ella. */
    public static final class DetalleFactura {

        public final Factura factura;
        public final CreditoBanco credito;
        public final byte[] qr;
        public final List<CuentaBanco> cuentas;

        DetalleFactura(Factura factura, CreditoBanco credito, byte[] qr, List<CuentaBanco> cuentas) {
            this.factura = factura;
            this.credito = credito;
            this.qr = qr;
            this.cuentas = cuentas;
        }
    }

    private final ClienteRESTTicketPremium rest = new ClienteRESTTicketPremium();
    private final Handler hiloPrincipal = new Handler(Looper.getMainLooper());
    private final Vista vista;

    public TicketControlador(Vista vista) {
        this.vista = vista;
    }

    public Sesion sesion() {
        return rest.getSesion();
    }

    public void iniciarSesion(String usuario, String clave, Consumer<Sesion> alTerminar) {
        if (usuario.trim().isEmpty() || clave.isEmpty()) {
            vista.mostrarMensaje("Ingrese su cédula o correo y su clave.", true);
            return;
        }
        ejecutar(() -> rest.iniciarSesion(usuario.trim(), clave), alTerminar);
    }

    public void cerrarSesion(Runnable alTerminar) {
        ejecutar(() -> {
            rest.cerrarSesion();
            return true;
        }, r -> alTerminar.run());
    }

    public void partidos(Consumer<List<PartidoDisponible>> alTerminar) {
        ejecutar(rest::partidosDisponibles, alTerminar);
    }

    public void estadio(String partido, Consumer<Estadio> alTerminar) {
        ejecutar(() -> {
            MapaEstadio mapa = rest.mapaEstadio(partido);
            return new Estadio(mapa, ZonaEstadio.agrupar(mapa, rest.localidades(partido)));
        }, alTerminar);
    }

    public void reservar(List<String> asientos, Consumer<List<Reserva>> alTerminar) {
        if (asientos.isEmpty()) {
            vista.mostrarMensaje("Elija al menos un asiento libre.", true);
            return;
        }
        ejecutar(() -> rest.reservar(asientos), alTerminar);
    }

    public void reservas(Consumer<List<Reserva>> alTerminar) {
        ejecutar(rest::reservas, alTerminar);
    }

    public void liberar(String asiento, Consumer<List<Reserva>> alTerminar) {
        ejecutar(() -> {
            rest.liberar(asiento);
            return rest.reservas();
        }, alTerminar);
    }

    /** moneda: MXN, CAD, EUR o null (solo USD). */
    public void calcular(String metodo, Integer plazo, List<ItemCompra> items, String moneda, Consumer<Calculo> alTerminar) {
        ejecutar(() -> {
            Cotizacion c = rest.cotizar(metodo, plazo, items);
            return new Calculo(c, "CREDITO".equals(metodo) ? rest.evaluacionCredito() : null,
                    moneda == null ? null : rest.convertir(c.total(), moneda));
        }, alTerminar);
    }

    public void pagar(String metodo, Integer plazo, List<ItemCompra> items, Consumer<Factura> alTerminar) {
        ejecutar(() -> rest.facturar(metodo, plazo, items), alTerminar);
    }

    public void compras(Consumer<List<Factura>> alTerminar) {
        ejecutar(rest::facturas, alTerminar);
    }

    public void detalle(String numero, Consumer<DetalleFactura> alTerminar) {
        ejecutar(() -> {
            Factura f = rest.factura(numero);
            boolean pendiente = "PENDIENTE".equals(f.estado()) && !rest.getSesion().esAdmin();
            return new DetalleFactura(f, f.creditoCodigo() == null ? null : rest.amortizacion(numero),
                    "ANULADA".equals(f.estado()) ? null : rest.qr(numero),
                    pendiente ? rest.cuentas() : new ArrayList<>());
        }, alTerminar);
    }

    public void pagarQr(String numero, String cuenta, Consumer<DetalleFactura> alTerminar) {
        ejecutar(() -> rest.pagarFacturaQr(numero, cuenta), f -> detalle(numero, alTerminar));
    }

    private <T> void ejecutar(Supplier<T> llamada, Consumer<T> alTerminar) {
        vista.setProcesando(true);
        new Thread(() -> {
            try {
                T resultado = llamada.get();
                hiloPrincipal.post(() -> {
                    vista.setProcesando(false);
                    alTerminar.accept(resultado);
                });
            } catch (RuntimeException ex) {
                hiloPrincipal.post(() -> {
                    vista.setProcesando(false);
                    if (ex instanceof ErrorServicio e && e.requiereNuevoLogin()) {
                        vista.volverAlLogin("Su sesión venció; inicie sesión otra vez.");
                    } else {
                        vista.mostrarMensaje(ex instanceof ErrorServicio e ? e.mensajeCompleto()
                                : "Error inesperado: " + ex.getMessage(), true);
                    }
                });
            }
        }).start();
    }
}
