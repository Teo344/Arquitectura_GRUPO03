package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.util.EntradaUtil.FinEntrada;
import ec.edu.monster.vista.VistaConsola;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Navegación por rol. La vista maneja entrada/salida y el servicio maneja REST. */
public final class MenuControlador {
    /** Las mismas opciones para el cliente y para el administrador, que también compra o vende a un cliente. */
    private static final String[] OPCIONES_COMPRA = {"Partidos disponibles", "Localidades y precios",
        "Plano del estadio", "Reservar asiento", "Ver carrito", "Quitar asiento del carrito", "Vaciar carrito",
        "Pagar carrito", "Mis compras", "Consultar factura", "Mis créditos y pago de cuotas", "Pagar un código QR",
        "Mis pagos QR y comprobantes"};
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault());

    private final ClienteRESTTicketPremium servicio;
    private final VistaConsola vista;
    private final CompraControlador compra;
    private final AdministracionControlador administracion;
    private final MashupControlador mashups;

    public MenuControlador(ClienteRESTTicketPremium servicio, VistaConsola vista) {
        this.servicio = servicio;
        this.vista = vista;
        compra = new CompraControlador(servicio, vista);
        administracion = new AdministracionControlador(servicio, vista, compra);
        mashups = new MashupControlador(servicio, vista);
    }

    public void iniciar() {
        vista.mensaje("TICKETPREMIUM — RESTFUL JAVA — GRUPO 03");
        boolean continuar = true;
        try {
            while (continuar) {
                try {
                    if (servicio.getSesion() == null) {
                        continuar = publico();
                    } else if (servicio.getSesion().isAdmin()) {
                        continuar = administrador();
                    } else {
                        continuar = cliente();
                    }
                } catch (ErrorServicioModelo ex) {
                    vista.error(ex);
                }
            }
        } catch (FinEntrada ex) {
            vista.mensaje("Fin de la entrada.");
        } finally {
            try {
                servicio.cerrarSesion();
            } catch (ErrorServicioModelo ex) {
                vista.error(ex);
            }
        }
    }

    private boolean publico() {
        switch (vista.menu("Bienvenida", "Iniciar sesión", "Registrarme")) {
            case 0: return false;
            case 1:
                servicio.iniciarSesion(vista.obligatorio("Cédula o correo"), vista.clave("Contraseña"));
                bienvenida("Bienvenido/a, ");
                break;
            case 2: registrar(); break;
            default: break;
        }
        return true;
    }

    private boolean cliente() {
        List<String> opciones = new ArrayList<>(List.of(OPCIONES_COMPRA));
        opciones.addAll(List.of("Estadios y cómo llegar", "Conversor de moneda", "Cerrar sesión"));
        int opcion = vista.menu("Cliente: " + servicio.getSesion().getNombre(), opciones.toArray(String[]::new));
        return opcion != 0 && comprar(opcion);
    }

    /** El administrador también compra y vende a un cliente: además de las opciones de compra, las de gestión. */
    private boolean administrador() {
        switch (vista.menu("Administración: " + servicio.getSesion().getNombre(), "Comprar o vender boletos",
                "Administrar catálogos", "Plano detallado: factura, comprador y asistente", "Listar facturas",
                "Resumen de ventas de un partido", "Consultar factura", "Cobros con QR",
                "Estadios y cómo llegar", "Conversor de moneda", "Cerrar sesión")) {
            case 0: return false;
            case 1: venta(); break;
            case 2: administracion.iniciar(); break;
            case 3: plano(); break;
            case 4: facturas(servicio.listarFacturas()); break;
            case 5: ventas(); break;
            case 6: factura(); break;
            case 7: administracion.pagosQR(); break;
            case 8: mashups.rutaEstadio(); break;
            case 9: mashups.conversor(null); break;
            case 10: servicio.cerrarSesion(); break;
            default: break;
        }
        return true;
    }

    private void venta() {
        while (servicio.getSesion() != null) {
            int opcion = vista.menu("Comprar o vender boletos", OPCIONES_COMPRA);
            if (opcion == 0) {
                return;
            }
            try {
                comprar(opcion);
            } catch (ErrorServicioModelo ex) {
                vista.error(ex);
            }
        }
    }

    private boolean comprar(int opcion) {
        switch (opcion) {
            case 1: vista.partidos(servicio.listarPartidos()); break;
            case 2: localidades(); break;
            case 3: plano(); break;
            case 4: compra.reservar(); break;
            case 5: vista.carrito(servicio.verCarrito()); break;
            case 6: compra.liberar(); break;
            case 7: compra.vaciar(); break;
            case 8: compra.pagar(); break;
            case 9: facturas(servicio.misCompras()); break;
            case 10: factura(); break;
            case 11: compra.creditos(); break;
            case 12: compra.pagarCodigoQR(); break;
            case 13: compra.pagosQR(); break;
            case 14: mashups.rutaEstadio(); break;
            case 15: mashups.conversor(null); break;
            case 16: servicio.cerrarSesion(); break;
            default: break;
        }
        return true;
    }

    private void localidades() {
        vista.localidades(servicio.listarLocalidades(vista.obligatorio("Código del partido")));
    }

    private void plano() {
        vista.plano(servicio.consultarPlano(vista.obligatorio("Código del partido")),
                servicio.getSesion() != null && servicio.getSesion().isAdmin());
    }

    private void ventas() {
        String partido = vista.obligatorio("Código del partido");
        vista.reporte(servicio.resumenVentas(partido));
        if (vista.confirmar("¿Ver el plano del estadio de este partido?")) {
            vista.plano(servicio.consultarPlano(partido),
                    servicio.getSesion() != null && servicio.getSesion().isAdmin());
        }
    }

    /** Lista de facturas y, si se quiere, el detalle de una. */
    private void facturas(List<FacturaModelo> facturas) {
        vista.facturas(facturas);
        String numero = facturas.isEmpty() ? "" : vista.texto("Número de factura para abrirla (Enter = volver)");
        if (!numero.isEmpty()) {
            factura(numero);
        }
    }

    private void factura() {
        factura(vista.obligatorio("Número de factura (FAC-...)"));
    }

    /** Detalle de una factura; si falta pagar su código QR o tiene cuotas, se puede pasar a pagarlas. */
    private void factura(String numero) {
        FacturaModelo factura = servicio.consultarFactura(numero,
                vista.texto("Ver el total en otra moneda, ej. EUR (Enter = solo dólares)").toUpperCase(Locale.ROOT));
        vista.factura(factura);
        boolean propia = servicio.getSesion().getCedula().equals(factura.getCedula());
        if (factura.isPendiente() && factura.getTokenQR() != null && vista.confirmar("¿Abrir el código para pagarlo?")) {
            compra.cobroQR(factura.getTokenQR());
        } else if (propia && factura.isConCredito() && factura.getCredito() != null
                && vista.confirmar("¿Ver el crédito y pagar cuotas?")) {
            compra.credito(factura.getCredito().getCodigo());
        }
    }

    private void registrar() {
        String cedula = vista.obligatorio("Cédula (10 dígitos)");
        String nombre = vista.obligatorio("Nombre");
        String apellido = vista.obligatorio("Apellido");
        String fecha = vista.obligatorio("Fecha de nacimiento (AAAA-MM-DD)");
        String genero = vista.genero();
        String telefono = vista.texto("Teléfono (opcional)");
        String email = vista.obligatorio("Correo");
        String clave = vista.clave("Contraseña (mínimo 6 caracteres)");
        if (!vista.confirmar("¿Registrar al cliente?")) {
            vista.mensaje("Registro cancelado.");
            return;
        }
        servicio.registrarCliente(cedula, nombre, apellido, fecha, genero, telefono, email, clave);
        bienvenida("Registro completado. Bienvenido/a, ");
    }

    /** Como el inicio del web: cuántos partidos hay y hasta cuándo dura la sesión. */
    private void bienvenida(String saludo) {
        vista.mensaje(saludo + servicio.getSesion().getNombre());
        vista.mensaje("Hay " + servicio.listarPartidos().size() + " partidos con boletos a la venta. Tu sesión está "
                + "activa hasta las " + HORA.format(servicio.getSesion().getExpiraEn()) + ".");
    }
}
