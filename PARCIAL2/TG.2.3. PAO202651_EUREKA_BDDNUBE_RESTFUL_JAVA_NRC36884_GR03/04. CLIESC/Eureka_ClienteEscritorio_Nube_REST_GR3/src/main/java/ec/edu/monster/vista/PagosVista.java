package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.PagosControlador;
import ec.edu.monster.modelo.CobrosModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.modelo.PagoModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.FilaLista;
import java.util.ArrayList;
import java.util.List;

/**
 * Pagos con QR. En modo historial (cliente): sus pagos (RF-18), del más reciente al más antiguo, y el comprobante de
 * cualquiera de ellos o de una referencia escrita (RF-17). En modo cobros (RF-19): lo que recibieron los comercios; el
 * cajero ve todos y el cliente solo los suyos (sin comercios, la lista llega vacía).
 */
public class PagosVista extends PantallaBase {

    private final PagosControlador controlador;
    private final boolean cobros;

    private final CampoTexto referencia = new CampoTexto("Referencia del comprobante", "PQR-20261130-ABC123", null, false);
    private final Boton buscar = new Boton("Ver comprobante", EstiloBoton.PRIMARIO, Iconos.Nombre.BUSCAR);
    private final Boton actualizar = new Boton("Actualizar", EstiloBoton.SECUNDARIO, Iconos.Nombre.ACTUALIZAR);
    private final Pila izquierda = new Pila();
    private final Pila derecha = new Pila();
    private final List<FilaLista> filas = new ArrayList<>();
    private List<PagoModelo> pagos;
    private String elegida;

    public PagosVista(MenuVista menu, ClienteRESTEureka clienteRest, SesionModelo sesion, boolean cobros) {
        super(menu, cobros ? "Cobros recibidos" : "Historial y comprobantes", cobros
                ? (sesion.esCajero() ? "Pagos con QR recibidos por todos los comercios" : "Pagos con QR a tus comercios")
                : "Tus pagos con código QR");
        this.controlador = registrar(new PagosControlador(this, clienteRest));
        this.cobros = cobros;

        buscar.addActionListener(e -> controlador.consultarComprobante(referencia.getTexto()));
        referencia.alConfirmar(() -> controlador.consultarComprobante(referencia.getTexto()));
        actualizar.addActionListener(e -> cargar());

        if (cobros) {
            contenido(izquierda);
            izquierda.agregar(Componentes.estadoVacio(Iconos.Nombre.COMERCIO, "Cargando cobros...",
                    "Consultando los pagos recibidos."));
        } else {
            contenido(columnas(izquierda, derecha, 0.5));
            pintarHistorial();
            derecha.agregar(Componentes.estadoVacio(Iconos.Nombre.COMPROBANTE, "Sin comprobante",
                    "Pulsa un pago del historial o escribe una referencia para ver su comprobante."));
        }
        cargar();
    }

    private void cargar() {
        if (cobros) {
            controlador.cobrosRecibidos();
        } else {
            controlador.historial();
        }
    }

    // ---- Métodos que usa el controlador ----

    @Override
    public void setProcesando(boolean procesando) {
        buscar.setCargando(procesando);
        actualizar.setEnabled(!procesando);
        referencia.setHabilitado(!procesando);
        filas.forEach(f -> f.setEnabled(!procesando));
        if (procesando) {
            mensaje.ocultar();
        }
    }

    public void mostrarHistorial(List<PagoModelo> lista) {
        pagos = lista;
        pintarHistorial();
    }

    public void mostrarComprobante(PagoModelo pago) {
        elegida = pago.referencia();
        filas.forEach(f -> f.setElegida(false));
        if (pagos != null) {
            pintarHistorial();
        }
        derecha.vaciar();
        Caja tarjeta = Componentes.tarjetaResultado("Comprobante de pago", PagoQRVista.filasComprobante(pago));
        derecha.agregar(tarjeta);
        refrescar(derecha);
    }

    public void mostrarCobros(CobrosModelo c) {
        izquierda.vaciar();
        Caja resumen = Componentes.tarjeta();
        resumen.agregar(ComponentesNube.encabezado("Resumen", "Cobros con QR", actualizar));
        resumen.agregar(ComponentesNube.filaIgual(S,
                ComponentesNube.datoDestacado("Pagos recibidos", String.valueOf(c.cantidad()), null),
                ComponentesNube.datoDestacado("Total cobrado", Componentes.formatoImporte(c.total()), null),
                ComponentesNube.datoDestacado("Comercios", String.valueOf(c.establecimientos().size()), null)), M);
        resumen.agregar(mensaje, M);
        Caja comercios = Componentes.tarjeta();
        comercios.agregar(ComponentesNube.encabezado("Por comercio", "Cobros de cada comercio", null));
        if (c.establecimientos().isEmpty()) {
            comercios.agregar(Componentes.etiqueta("No tienes comercios afiliados con cobros.", CUERPO,
                    TEXTO_SECUNDARIO), M);
        }
        for (EstablecimientoModelo e : c.establecimientos()) {
            comercios.agregar(new FilaLista(Iconos.Nombre.COMERCIO, false, e.nombre(),
                    "Cuenta " + Componentes.valorO(e.cuentaReceptora()) + " · " + plural(e.cobros() == null ? 0 : e.cobros(),
                    "cobro", "cobros"), Componentes.etiqueta(ComponentesNube.importeConMoneda(e.totalCobrado(), e.moneda()),
                            CUERPO_GRANDE_NEGRITA, AZUL_OSCURO), null), S);
        }
        Caja detalle = Componentes.tarjeta();
        detalle.agregar(ComponentesNube.encabezado("Detalle", "Pagos recibidos", Componentes.chip(
                plural(c.pagos().size(), "pago", "pagos"), AZUL_SUAVE, AZUL_HOVER)));
        for (PagoModelo pago : c.pagos()) {
            detalle.agregar(filaPago(pago, null), S);
        }
        izquierda.agregar(PantallaBase.columnas(new Pila().agregar(resumen).agregar(comercios, M), detalle, 0.45));
        refrescar(izquierda);
    }

    // ---- Interfaz ----

    private void pintarHistorial() {
        izquierda.vaciar();
        filas.clear();
        Caja busqueda = Componentes.tarjeta();
        busqueda.agregar(ComponentesNube.encabezado("Comprobante", "Buscar por referencia", null));
        busqueda.agregar(referencia, M);
        busqueda.agregar(buscar, M);
        busqueda.agregar(mensaje, M);
        izquierda.agregar(busqueda);

        Caja historial = Componentes.tarjeta();
        historial.agregar(ComponentesNube.encabezado("Historial", pagos == null ? "Cargando..."
                : plural(pagos.size(), "pago", "pagos"), actualizar));
        if (pagos != null && pagos.isEmpty()) {
            historial.agregar(Componentes.etiqueta("Todavía no has pagado con QR.", CUERPO, TEXTO_SECUNDARIO), M);
        }
        if (pagos != null) {
            for (PagoModelo pago : pagos) {
                FilaLista fila = filaPago(pago, () -> controlador.consultarComprobante(pago.referencia()));
                fila.setElegida(pago.referencia() != null && pago.referencia().equals(elegida));
                filas.add(fila);
                historial.agregar(fila, S);
            }
        }
        izquierda.agregar(historial, M);
        refrescar(izquierda);
    }

    private static String plural(int n, String uno, String varios) {
        return n + " " + (n == 1 ? uno : varios);
    }

    private static FilaLista filaPago(PagoModelo pago, Runnable accion) {
        return new FilaLista(Iconos.Nombre.COMPROBANTE, false, Componentes.valorO(pago.establecimiento()),
                Componentes.valorO(pago.referencia()) + " · " + ComponentesNube.formatoFecha(pago.fechaPago())
                + "\nDesde " + Componentes.valorO(pago.cuentaOrigen()),
                Componentes.etiqueta(ComponentesNube.importeConMoneda(pago.importe(), pago.moneda()),
                        CUERPO_GRANDE_NEGRITA, AZUL_OSCURO), accion);
    }
}
