package ec.edu.monster.vista;

import ec.edu.monster.controlador.LoginControlador;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.modelo.TipoTransaccion;
import ec.edu.monster.util.EntradaUtil;

/**
 * Menú de operaciones según el rol de la sesión (el mismo menú que el escritorio, en texto).
 * <ul>
 *   <li>CAJERO: cualquier cuenta, depósito, retiro, transferencia, conversión, agencias, comercios
 *       y QR, y los cobros de todos los comercios.</li>
 *   <li>CLIENTE: sus cuentas, transferencia desde una cuenta propia, conversión y saldos
 *       convertidos, agencias, pago con QR, historial, comprobante y cobros si tiene comercio.</li>
 * </ul>
 * Solo se muestra mientras hay una sesión válida.
 */
public class MenuVista {

    private final MensajesVista mensajes = new MensajesVista();
    private final LoginControlador loginControlador;
    private final CuentaVista cuentaVista;
    private final TransaccionVista transaccionVista;
    private final ConversionVista conversionVista;
    private final AgenciaVista agenciaVista;
    private final PagoQRVista pagoQRVista;

    public MenuVista(LoginControlador loginControlador) {
        this.loginControlador = loginControlador;
        this.cuentaVista = new CuentaVista(loginControlador.crearControladorCuenta());
        this.transaccionVista = new TransaccionVista(loginControlador.crearControladorTransaccion());
        this.conversionVista = new ConversionVista(loginControlador.crearControladorConversion());
        this.agenciaVista = new AgenciaVista(loginControlador.crearControladorAgencia());
        this.pagoQRVista = new PagoQRVista(loginControlador.crearControladorPagoQR(),
                loginControlador.crearControladorCuenta());
    }

    // Devuelve true si el usuario cierra sesión (vuelve al login) y false si sale del programa
    public boolean ejecutarMenu() {
        while (true) {
            SesionModelo sesion = loginControlador.getSesion();
            if (sesion == null) {
                return true;
            }
            int opcion = sesion.esCajero() ? menuCajero(sesion) : menuCliente(sesion);
            try {
                Boolean resultado = sesion.esCajero() ? ejecutarCajero(opcion) : ejecutarCliente(opcion);
                if (resultado != null) {
                    return resultado;
                }
            } catch (ErrorServicioModelo ex) {
                mensajes.mostrarErrorServicio(ex);
                if (ex.requiereNuevoLogin()) {
                    return true;
                }
            } catch (IllegalArgumentException ex) {
                mensajes.mostrarError(ex.getMessage());
            }
        }
    }

    private int menuCajero(SesionModelo sesion) {
        mensajes.mostrarTitulo("VENTANILLA  |  " + sesion.getNombreEmpleado() + "  |  Sucursal " + sesion.getSucursal());
        mensajes.mostrarMensaje("  Cuentas");
        mensajes.mostrarMensaje("     1. Consultar cuenta            2. Consultar movimientos");
        mensajes.mostrarMensaje("  Transacciones");
        mensajes.mostrarMensaje("     3. Deposito    4. Retiro    5. Transferencia");
        mensajes.mostrarMensaje("  Servicios");
        mensajes.mostrarMensaje("     6. Convertir moneda            7. Agencias y ruta");
        mensajes.mostrarMensaje("  Comercios y pagos QR");
        mensajes.mostrarMensaje("     8. Comercios y codigos QR      9. Cobros de todos los comercios");
        mensajes.mostrarMensaje("  Sesion");
        mensajes.mostrarMensaje("    10. Cerrar sesion               0. Salir");
        return EntradaUtil.leerEntero("Seleccione una opcion: ");
    }

    /** null: seguir en el menú; true: volver al login; false: salir del programa. */
    private Boolean ejecutarCajero(int opcion) {
        switch (opcion) {
            case 1 -> cuentaVista.consultarCuenta();
            case 2 -> cuentaVista.consultarMovimientos();
            case 3 -> transaccionVista.procesar(TipoTransaccion.DEPOSITO);
            case 4 -> transaccionVista.procesar(TipoTransaccion.RETIRO);
            case 5 -> transaccionVista.procesar(TipoTransaccion.TRANSFERENCIA);
            case 6 -> conversionVista.convertir();
            case 7 -> agenciaVista.agencias();
            case 8 -> pagoQRVista.administrarComercios();
            case 9 -> pagoQRVista.cobrosRecibidos();
            case 10 -> {
                return true;
            }
            case 0 -> {
                return false;
            }
            default -> mensajes.mostrarError("Opcion no valida. Intente nuevamente.");
        }
        return null;
    }

    private int menuCliente(SesionModelo sesion) {
        mensajes.mostrarTitulo("BANCA EN LINEA  |  " + sesion.getNombreEmpleado() + "  |  Cliente " + sesion.getCodigoCliente());
        mensajes.mostrarMensaje("  Mis cuentas");
        mensajes.mostrarMensaje("     1. Mis cuentas y saldos        2. Movimientos de una cuenta");
        mensajes.mostrarMensaje("     3. Transferir desde una cuenta propia");
        mensajes.mostrarMensaje("  Servicios");
        mensajes.mostrarMensaje("     4. Convertir moneda            5. Mis saldos en otra moneda");
        mensajes.mostrarMensaje("     6. Agencias y ruta");
        mensajes.mostrarMensaje("  Pagos con QR");
        mensajes.mostrarMensaje("     7. Pagar con QR                8. Historial de pagos");
        mensajes.mostrarMensaje("     9. Ver un comprobante         10. Cobros recibidos (si tiene comercio)");
        mensajes.mostrarMensaje("  Sesion");
        mensajes.mostrarMensaje("    11. Cerrar sesion               0. Salir");
        return EntradaUtil.leerEntero("Seleccione una opcion: ");
    }

    private Boolean ejecutarCliente(int opcion) {
        switch (opcion) {
            case 1 -> cuentaVista.misCuentas();
            case 2 -> cuentaVista.consultarMovimientos();
            case 3 -> transaccionVista.procesar(TipoTransaccion.TRANSFERENCIA);
            case 4 -> conversionVista.convertir();
            case 5 -> conversionVista.convertirSaldos();
            case 6 -> agenciaVista.agencias();
            case 7 -> pagoQRVista.pagar();
            case 8 -> pagoQRVista.historial();
            case 9 -> pagoQRVista.comprobante();
            case 10 -> pagoQRVista.cobrosRecibidos();
            case 11 -> {
                return true;
            }
            case 0 -> {
                return false;
            }
            default -> mensajes.mostrarError("Opcion no valida. Intente nuevamente.");
        }
        return null;
    }
}
