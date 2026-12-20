package ec.edu.monster.controlador;

import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.CobroQRModelo;
import ec.edu.monster.modelo.CotizacionModelo;
import ec.edu.monster.modelo.CreditoModelo;
import ec.edu.monster.modelo.CuentaBancoModelo;
import ec.edu.monster.modelo.CuotaModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.ItemCarritoModelo;
import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.servicio.LectorQR;
import ec.edu.monster.vista.VistaConsola;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Flujo de reserva y compra. Los precios, impuestos y crédito los calcula el servidor. */
public final class CompraControlador {
    private final ClienteRESTTicketPremium servicio;
    private final VistaConsola vista;

    public CompraControlador(ClienteRESTTicketPremium servicio, VistaConsola vista) {
        this.servicio = servicio;
        this.vista = vista;
    }

    public void reservar() {
        String codigo = vista.obligatorio("Código completo del asiento (consultar el plano)");
        if (vista.confirmar("¿Reservar " + codigo + " para tu carrito?")) {
            servicio.reservarAsiento(codigo);
            vista.mensaje(servicio.getUltimoMensaje());
        }
    }

    public void liberar() {
        List<ItemCarritoModelo> carrito = servicio.verCarrito();
        vista.carrito(carrito);
        if (carrito.isEmpty()) {
            return;
        }
        String codigo = vista.obligatorio("Código del asiento que deseas quitar");
        if (vista.confirmar("¿Quitar " + codigo + " del carrito?")) {
            servicio.liberarAsiento(codigo);
            vista.mensaje(servicio.getUltimoMensaje());
        }
    }

    public void vaciar() {
        if (vista.confirmar("¿Vaciar el carrito? Los asientos quedan libres")) {
            servicio.vaciarCarrito();
            vista.mensaje("Carrito vacío.");
        }
    }

    public void pagar() {
        List<ItemCarritoModelo> carrito = servicio.verCarrito();
        vista.carrito(carrito);
        if (carrito.isEmpty()) {
            return;
        }
        String comprador = servicio.getSesion().isAdmin()
                ? vista.texto("Cédula del cliente al que vendes (Enter = la compra es tuya)") : "";
        int opcion = vista.menu("Forma de pago", "Efectivo", "Crédito directo", "Pago con QR");
        if (opcion == 0) {
            return;
        }
        String forma = opcion == 1 ? "EFECTIVO" : opcion == 2 ? "CREDITO" : "QR";
        Integer cuotas = opcion == 2 ? vista.entero("Plazo en meses", 3, 18) : null;
        String moneda = vista.texto("Ver el total también en otra moneda, ej. EUR (Enter = solo dólares)")
                .toUpperCase(Locale.ROOT);
        CotizacionModelo cotizacion = servicio.cotizarCompra(forma, cuotas, comprador, moneda);
        vista.cotizacion(cotizacion);
        if (!cotizacion.isPagable()) {
            vista.mensaje("No se puede continuar con esta cotización.");
            return;
        }
        Map<String, AsistenteModelo> asistentes = asistentes(cotizacion);
        if (!vista.confirmar("¿Confirmar la compra por " + cotizacion.getTotal().toPlainString() + "?")) {
            vista.mensaje("Compra cancelada. Los asientos continúan sujetos a la vigencia de la reserva.");
            return;
        }
        FacturaModelo factura = servicio.comprar(forma, cuotas, asistentes, comprador);
        vista.mensaje(servicio.getUltimoMensaje());
        vista.factura(factura);
        if (factura.isPendiente() && factura.getTokenQR() != null) {
            cobroQR(factura.getTokenQR());
        }
    }

    /** Pagar el código QR de una compra: se pega su contenido o la ruta de una imagen (foto o captura) del código. */
    public void pagarCodigoQR() {
        String contenido = vista.obligatorio("Contenido del código QR o ruta de su imagen").replace("\"", "");
        File imagen = new File(contenido);
        if (imagen.isFile()) {
            try {
                contenido = LectorQR.leer(imagen);
            } catch (IllegalArgumentException ex) {
                vista.mensaje(ex.getMessage());
                return;
            }
        }
        String token = ClienteRESTTicketPremium.tokenDeQR(contenido);
        if (token == null) {
            vista.mensaje("Ese código no es un QR de pago de TicketPremium.");
            return;
        }
        cobroQR(token);
    }

    /** Muestra el cobro y, mientras sigue pendiente, permite pagarlo desde una cuenta del banco o cancelarlo. */
    void cobroQR(String token) {
        boolean propia = esPropia(servicio.consultarCobroQR(token).getFactura());
        while (true) {
            CobroQRModelo cobro = servicio.consultarCobroQR(token);
            vista.cobroQR(cobro);
            if (cobro.isPagado()) {
                vista.comprobanteQR(servicio.consultarComprobanteQR(token));
            }
            if (!cobro.isPendiente()) {
                return;
            }
            List<String> opciones = new ArrayList<>(List.of("Pagar desde mi cuenta del banco",
                    "Actualizar estado (si se pagó desde otro equipo)", "Guardar el código QR como imagen"));
            if (propia) {
                opciones.add("Cancelar la compra");
            }
            switch (vista.menu("Cobro con QR pendiente", opciones.toArray(String[]::new))) {
                case 0 -> {
                    vista.mensaje("El código sigue pendiente: ábrelo en \"Mis pagos QR\" antes de que venza.");
                    return;
                }
                case 1 -> pagarQR(cobro);
                case 3 -> guardarImagen(cobro);
                case 4 -> {
                    if (vista.confirmar("¿Cancelar la compra? La factura se anula")) {
                        servicio.cancelarQR(token);
                        vista.mensaje("Compra cancelada: la factura quedó anulada y los asientos, libres.");
                    }
                }
                default -> { }
            }
        }
    }

    private void pagarQR(CobroQRModelo cobro) {
        CuentaBancoModelo cuenta = cuenta(cobro.getImporte());
        if (cuenta != null && vista.confirmar("¿Pagar " + cobro.getImporte().toPlainString() + " a "
                + cobro.getBeneficiario() + " desde la cuenta " + cuenta.getNumCuenta() + "?")) {
            // La clave evita un doble débito si se repite el mismo intento de pago
            servicio.pagarQR(cobro.getToken(), cuenta.getNumCuenta(), UUID.randomUUID().toString());
            vista.mensaje("¡Pago realizado! La factura " + cobro.getFactura() + " quedó pagada.");
        }
    }

    /** La compra es de quien abre el cobro (o es el administrador): solo entonces se puede cancelar. */
    private boolean esPropia(String factura) {
        try {
            return servicio.consultarFactura(factura, null) != null;
        } catch (ErrorServicioModelo ex) {
            if (ex.requiereNuevoLogin()) {
                throw ex;
            }
            return false;
        }
    }

    /** Guarda en Descargas la imagen del código, para pagarlo desde otro equipo o con el celular. */
    private void guardarImagen(CobroQRModelo cobro) {
        Path descargas = Path.of(System.getProperty("user.home"), "Downloads");
        Path archivo = (Files.isDirectory(descargas) ? descargas : descargas.getParent())
                .resolve("qr-" + cobro.getFactura() + ".png");
        try {
            Files.write(archivo, servicio.imagenQR(cobro.getToken()));
            vista.mensaje("Código guardado en " + archivo);
        } catch (IOException ex) {
            vista.mensaje("No se pudo guardar la imagen del código.");
        }
    }

    /** Historial de pagos con QR y, si se quiere, el comprobante de uno (o pagarlo si sigue pendiente). */
    public void pagosQR() {
        List<PagoQRModelo> pagos = servicio.misPagosQR();
        vista.pagosQR(pagos, false);
        if (pagos.isEmpty()) {
            return;
        }
        int n = vista.entero("N.º del pago que quieres abrir (0 = volver)", 0, pagos.size());
        if (n == 0) {
            return;
        }
        PagoQRModelo pago = pagos.get(n - 1);
        if (pago.isCompletado()) {
            vista.comprobanteQR(servicio.consultarComprobanteQR(pago.getReferencia()));
        } else {
            cobroQR(pago.getReferencia());
        }
    }

    /** Créditos del cliente: tabla de amortización y pago de la siguiente cuota. */
    public void creditos() {
        List<CreditoModelo> creditos = servicio.listarCreditos();
        vista.creditos(creditos);
        if (creditos.isEmpty()) {
            return;
        }
        int codigo = vista.entero("Código del crédito que quieres abrir (0 = volver)", 0, Integer.MAX_VALUE);
        if (codigo != 0) {
            credito(codigo);
        }
    }

    /** Un crédito: su tabla de amortización y el pago de las cuotas en orden. */
    void credito(int codigo) {
        CreditoModelo credito = servicio.consultarCredito(codigo);
        vista.credito(credito);
        CuotaModelo proxima = credito.getProximaCuota();
        while (credito.isActivo() && proxima != null && vista.confirmar("¿Pagar la cuota " + proxima.getNumero()
                + " por " + proxima.getValorCuota().toPlainString() + "?")) {
            CuentaBancoModelo cuenta = cuenta(proxima.getValorCuota());
            if (cuenta == null) {
                return;
            }
            credito = servicio.pagarCuota(codigo, proxima.getNumero(), cuenta.getNumCuenta());
            vista.mensaje(credito.isActivo() ? "Cuota " + proxima.getNumero() + " pagada desde la cuenta "
                    + cuenta.getNumCuenta() + "." : "Pagaste la última cuota: tu crédito quedó cancelado.");
            vista.credito(credito);
            proxima = credito.getProximaCuota();
        }
    }

    /** Elige una cuenta del banco que alcance para el importe, o null. */
    private CuentaBancoModelo cuenta(BigDecimal importe) {
        List<CuentaBancoModelo> cuentas = servicio.listarCuentasBanco();
        if (cuentas.isEmpty()) {
            vista.mensaje("No tienes cuentas en el banco.");
            return null;
        }
        vista.cuentas(cuentas);
        CuentaBancoModelo cuenta = cuentas.get(vista.entero("Cuenta que se debita", 1, cuentas.size()) - 1);
        if (!cuenta.alcanza(importe)) {
            vista.mensaje("Saldo insuficiente: la cuenta " + cuenta.getNumCuenta() + " no alcanza para "
                    + importe.toPlainString() + ".");
            return null;
        }
        return cuenta;
    }

    /** Nombre y cédula de quien ocupa cada asiento: una persona distinta por partido. */
    private Map<String, AsistenteModelo> asistentes(CotizacionModelo cotizacion) {
        Map<String, AsistenteModelo> asistentes = new LinkedHashMap<>();
        Set<String> presentes = new HashSet<>();
        String cedula = servicio.getSesion().getCedula();
        for (ItemCarritoModelo item : cotizacion.getItems()) {
            String codigo = item.getAsiento().getCodigo();
            while (!asistentes.containsKey(codigo)) {
                AsistenteModelo asistente = asistente(codigo, !presentes.contains(cedula + item.getFecha()));
                if (!asistente.isCedulaValida()) {
                    vista.mensaje("La cédula debe tener de 10 a 13 dígitos.");
                } else if (!presentes.add(asistente.getCedula() + item.getFecha())) {
                    vista.mensaje("Esa cédula ya está en otro asiento de " + item.getPartido()
                            + ": cada asiento es para una persona distinta.");
                } else {
                    asistentes.put(codigo, asistente);
                }
            }
        }
        return asistentes;
    }

    /** Quién ocupa un asiento; se propone a quien compra si todavía no tiene asiento en ese partido. */
    private AsistenteModelo asistente(String asiento, boolean sugerirComprador) {
        SesionModelo sesion = servicio.getSesion();
        String etiqueta = "Nombre de quien ocupará " + asiento;
        String nombre = sugerirComprador ? vista.texto(etiqueta + " (Enter = " + sesion.getNombre() + ")")
                : vista.obligatorio(etiqueta);
        return nombre.isEmpty() ? new AsistenteModelo(sesion.getNombre(), sesion.getCedula())
                : new AsistenteModelo(nombre, vista.obligatorio("Cédula de quien ocupará " + asiento));
    }
}
