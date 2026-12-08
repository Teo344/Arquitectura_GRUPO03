package ec.edu.monster.controlador;

/**
 * Opciones del menú principal y quién puede usarlas, las mismas de la consola. Para agregar una
 * opción basta con declararla aquí y darle título, icono y pantalla en MenuActivity.
 */
public enum OpcionMenu {
    CONSULTAR_CUENTA(true, false),
    MIS_CUENTAS(false, true),
    MOVIMIENTOS(true, true),
    DEPOSITO(true, false),
    RETIRO(true, false),
    TRANSFERENCIA(true, true),
    CONVERTIR_MONEDA(true, true),
    SALDOS_EN_OTRA_MONEDA(false, true),
    AGENCIAS(true, true),
    COMERCIOS_QR(true, false),
    PAGAR_QR(false, true),
    HISTORIAL_PAGOS(false, true),
    COMPROBANTE(false, true),
    COBROS(true, true);

    private final boolean cajero;
    private final boolean cliente;

    OpcionMenu(boolean cajero, boolean cliente) {
        this.cajero = cajero;
        this.cliente = cliente;
    }

    public boolean disponiblePara(boolean esCajero) {
        return esCajero ? cajero : cliente;
    }
}
