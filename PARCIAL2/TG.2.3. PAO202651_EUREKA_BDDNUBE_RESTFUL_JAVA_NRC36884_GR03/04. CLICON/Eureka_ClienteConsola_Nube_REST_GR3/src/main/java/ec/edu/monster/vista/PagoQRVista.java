package ec.edu.monster.vista;

import ec.edu.monster.controlador.CuentaControlador;
import ec.edu.monster.controlador.PagoQRControlador;
import ec.edu.monster.modelo.CobrosModelo;
import ec.edu.monster.modelo.CodigoQRModelo;
import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.modelo.PagoModelo;
import ec.edu.monster.modelo.QRValidadoModelo;
import ec.edu.monster.util.EntradaUtil;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

/**
 * Pagos con código QR en la consola.
 * <ul>
 *   <li>CAJERO: comercios y sus QR (generar, activar o desactivar, guardar la imagen PNG) y los
 *       cobros de todos los comercios.</li>
 *   <li>CLIENTE: pagar (el QR se pega como texto: EUREKABANK|PAY|... o solo el token), historial,
 *       comprobante y cobros si es dueño de un comercio.</li>
 * </ul>
 * La clave de idempotencia se genera al confirmar y se reutiliza si hay que reintentar el envío:
 * el servidor devuelve el mismo comprobante y no cobra dos veces.
 */
public class PagoQRVista {

    private final MensajesVista mensajes = new MensajesVista();
    private final PagoQRControlador controlador;
    private final CuentaControlador cuentas;

    public PagoQRVista(PagoQRControlador controlador, CuentaControlador cuentas) {
        this.controlador = controlador;
        this.cuentas = cuentas;
    }

    // ---------------------------------------------------------------- Cajero

    public void administrarComercios() {
        while (true) {
            mensajes.mostrarTitulo("COMERCIOS Y CODIGOS QR");
            List<EstablecimientoModelo> comercios = controlador.listarEstablecimientos();
            for (EstablecimientoModelo e : comercios) {
                mensajes.mostrarMensaje(String.format("[%d] %-28s RUC %s  Cuenta %s (%s)  %s", e.id(), e.nombre(),
                        e.ruc(), e.cuentaReceptora(), e.moneda(), e.estado()));
                for (CodigoQRModelo qr : e.codigos()) {
                    mensajes.mostrarMensaje(String.format("      QR %-4d %s  %-8s%s", qr.id(), qr.token(),
                            qr.estado(), qr.expirado() ? "  EXPIRADO" : qr.fechaExpiracion() == null ? ""
                            : "  vence " + qr.fechaExpiracion()));
                }
            }
            mensajes.mostrarMensaje("  1. Generar QR   2. Activar QR   3. Desactivar QR   4. Guardar imagen PNG   0. Volver");
            int opcion = EntradaUtil.leerEntero("Opcion: ");
            try {
                switch (opcion) {
                    case 1 -> {
                        CodigoQRModelo qr = controlador.generarQR(EntradaUtil.leerEntero("Id del establecimiento: "));
                        mensajes.mostrarExito("QR " + qr.id() + " generado. Contenido: " + qr.contenido());
                    }
                    case 2, 3 -> {
                        CodigoQRModelo qr = controlador.cambiarEstadoQR(EntradaUtil.leerEntero("Id del QR: "), opcion == 2);
                        mensajes.mostrarExito("QR " + qr.id() + " ahora esta " + qr.estado() + ".");
                    }
                    case 4 -> guardarImagen();
                    case 0 -> {
                        return;
                    }
                    default -> mensajes.mostrarError("Opcion no valida.");
                }
            } catch (ErrorServicioModelo ex) {
                mensajes.mostrarErrorServicio(ex);
                if (ex.requiereNuevoLogin()) {
                    throw ex;
                }
            } catch (IllegalArgumentException ex) {
                mensajes.mostrarError(ex.getMessage());
            }
        }
    }

    private void guardarImagen() {
        int id = EntradaUtil.leerEntero("Id del QR: ");
        String carpeta = EntradaUtil.leerTextoOpcional("Carpeta donde guardar (Enter = carpeta actual): ");
        try {
            Path archivo = controlador.guardarImagenQR(id, carpeta);
            mensajes.mostrarExito("Imagen del QR guardada en: " + archivo);
            mensajes.mostrarMensaje("Abrala e imprimala para el comercio; el cliente la escanea para pagar.");
        } catch (IOException ex) {
            mensajes.mostrarError("No se pudo guardar la imagen: " + ex.getMessage());
        }
    }

    // ---------------------------------------------------------------- Cliente

    public void pagar() {
        mensajes.mostrarTitulo("PAGAR CON CODIGO QR");
        mensajes.mostrarMensaje("Pegue el contenido del QR (EUREKABANK|PAY|...) o solo su token.");
        String contenido = EntradaUtil.leerTextoNoVacio("QR: ");
        QRValidadoModelo validado = controlador.validarQR(contenido);
        mensajes.mostrarRecuadro(List.of("Comercio : " + validado.comercio().nombre(),
                "RUC      : " + validado.comercio().ruc(),
                "Cobra en : " + validado.comercio().moneda()));

        List<CuentaModelo> activas = cuentas.listarMisCuentas().cuentas().stream()
                .filter(c -> "ACTIVO".equals(c.getEstado())).toList();
        if (activas.isEmpty()) {
            mensajes.mostrarError("No tiene cuentas activas para pagar.");
            return;
        }
        mensajes.mostrarMensaje("Sus cuentas activas:");
        for (CuentaModelo c : activas) {
            mensajes.mostrarMensaje("  " + c.getCodigo() + "  " + c.getMoneda() + "  saldo "
                    + MensajesVista.formatoImporte(c.getSaldo()));
        }
        String cuenta = EntradaUtil.leerTextoNoVacio("Cuenta de origen: ");
        BigDecimal importe = EntradaUtil.leerImporte("Importe         : ");

        String clave = controlador.nuevaClaveIdempotencia();
        mensajes.mostrarRecuadro(List.of("Pagar " + MensajesVista.formatoImporte(importe) + " a "
                + validado.comercio().nombre(), "Desde la cuenta " + cuenta));
        if (!EntradaUtil.leerConfirmacion("Confirmar el pago?")) {
            mensajes.mostrarMensaje("Pago cancelado.");
            return;
        }
        while (true) {
            try {
                mostrarComprobante(controlador.pagar(validado.qr().token(), cuenta, importe, clave), "PAGO REALIZADO");
                return;
            } catch (ErrorServicioModelo ex) {
                mensajes.mostrarErrorServicio(ex);
                // Sin código = no se supo si llegó al servidor: reintentar con la MISMA clave es seguro
                if (ex.getCodigo() != null || !EntradaUtil.leerConfirmacion("Reintentar el mismo pago?")) {
                    return;
                }
            }
        }
    }

    public void historial() {
        mensajes.mostrarTitulo("HISTORIAL DE PAGOS CON QR");
        List<PagoModelo> pagos = controlador.historialPagos();
        if (pagos.isEmpty()) {
            mensajes.mostrarMensaje("Todavia no ha pagado con codigo QR.");
            return;
        }
        tablaPagos(pagos, false);
    }

    public void comprobante() {
        mensajes.mostrarTitulo("COMPROBANTE DE PAGO");
        mostrarComprobante(controlador.consultarComprobante(
                EntradaUtil.leerTextoNoVacio("Referencia (PQR-...): ")), "COMPROBANTE");
    }

    // ---------------------------------------------------------------- Ambos

    public void cobrosRecibidos() {
        mensajes.mostrarTitulo("COBROS RECIBIDOS POR QR");
        CobrosModelo cobros = controlador.cobrosRecibidos();
        if (cobros.establecimientos().isEmpty()) {
            mensajes.mostrarMensaje("No tiene establecimientos que cobren con QR.");
            return;
        }
        for (EstablecimientoModelo e : cobros.establecimientos()) {
            mensajes.mostrarMensaje(String.format("  %-28s %-8s  %3d cobros  %s %s", e.nombre(), e.estado(),
                    e.cobros() == null ? 0 : e.cobros(), e.moneda(), MensajesVista.formatoImporte(e.totalCobrado())));
        }
        mensajes.mostrarExito("Total: " + cobros.cantidad() + " cobros por " + MensajesVista.formatoImporte(cobros.total()));
        if (!cobros.pagos().isEmpty()) {
            tablaPagos(cobros.pagos(), true);
        }
    }

    private void tablaPagos(List<PagoModelo> pagos, boolean conPagador) {
        String formato = "%-19s  %-20s  %-24s  %14s  %-10s";
        String encabezado = String.format(formato, "Fecha", "Referencia", conPagador ? "Pagado por" : "Comercio",
                "Importe", "Estado");
        mensajes.mostrarMensaje(encabezado);
        mensajes.mostrarMensaje("-".repeat(encabezado.length()));
        for (PagoModelo p : pagos) {
            String quien = conPagador ? p.cliente() + " (" + p.establecimiento() + ")" : p.establecimiento();
            mensajes.mostrarMensaje(String.format(formato, p.fechaPago() == null ? "" : p.fechaPago().replace('T', ' '),
                    p.referencia(), quien.length() > 24 ? quien.substring(0, 23) + "." : quien,
                    p.moneda() + " " + MensajesVista.formatoImporte(p.importe()), p.estado()));
        }
    }

    private void mostrarComprobante(PagoModelo p, String titulo) {
        mensajes.mostrarExito(titulo);
        mensajes.mostrarRecuadro(List.of(
                "Referencia : " + p.referencia(),
                "Fecha      : " + (p.fechaPago() == null ? "" : p.fechaPago().replace('T', ' ')),
                "Comercio   : " + p.establecimiento(),
                "Pagado por : " + p.cliente(),
                "Cuenta     : ****" + p.cuentaOrigen().substring(4),
                "Importe    : " + p.moneda() + " " + MensajesVista.formatoImporte(p.importe()),
                "Estado     : " + p.estado(),
                "Movimientos: debito N." + p.movDebito() + " / credito N." + p.movCredito()));
    }
}
