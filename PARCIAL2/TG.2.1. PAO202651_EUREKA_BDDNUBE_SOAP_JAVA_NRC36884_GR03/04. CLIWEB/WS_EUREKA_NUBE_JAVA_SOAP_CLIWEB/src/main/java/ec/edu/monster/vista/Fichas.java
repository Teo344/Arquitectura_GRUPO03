package ec.edu.monster.vista;

import ec.edu.monster.modelo.PagoModelo;
import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.modelo.ResultadoTransaccionModelo;
import ec.edu.monster.modelo.TipoTransaccion;
import ec.edu.monster.modelo.TransaccionModelo;
import java.util.List;

/**
 * Filas etiqueta / valor del resumen de confirmación y del comprobante, las
 * mismas de TransaccionVista del cliente de escritorio, y las del pago con QR.
 * La primera fila del comprobante es la destacada.
 */
public final class Fichas {

    private Fichas() {
    }

    public static List<String[]> comprobante(TransaccionModelo registrada, ResultadoTransaccionModelo resultado) {
        String origen = Formato.valorO(registrada.getCuenta()).trim();
        if (registrada.getTipo() == TipoTransaccion.TRANSFERENCIA) {
            return List.of(
                    new String[]{"Nuevo saldo de origen", Formato.importe(resultado.getNuevoSaldo())},
                    new String[]{"Cuenta de origen", origen},
                    new String[]{"Cuenta de destino", Formato.valorO(registrada.getCuentaDestino()).trim()},
                    new String[]{"Importe", Formato.importe(registrada.getImporte())},
                    new String[]{"Movimiento en origen", "N.º " + numero(resultado.getNumeroMovimiento())},
                    new String[]{"Movimiento en destino", "N.º " + numero(resultado.getNumeroMovimientoDestino())});
        }
        return List.of(
                new String[]{"Nuevo saldo", Formato.importe(resultado.getNuevoSaldo())},
                new String[]{"Cuenta", origen},
                new String[]{"Importe", Formato.importe(registrada.getImporte())},
                new String[]{"Movimiento", "N.º " + numero(resultado.getNumeroMovimiento())});
    }

    public static List<String[]> resumen(TransaccionModelo modelo) {
        if (modelo.getTipo() == TipoTransaccion.TRANSFERENCIA) {
            return List.of(
                    new String[]{"Cuenta de origen", Formato.valorO(modelo.getCuenta()).trim()},
                    new String[]{"Cuenta de destino", Formato.valorO(modelo.getCuentaDestino()).trim()},
                    new String[]{"Importe", Formato.importe(modelo.getImporte())});
        }
        return List.of(
                new String[]{"Operación", modelo.getTipo().getNombreVisible()},
                new String[]{"Cuenta", Formato.valorO(modelo.getCuenta()).trim()},
                new String[]{"Importe", Formato.importe(modelo.getImporte())});
    }

    /** Resumen antes de pagar con QR (RF-16). */
    public static List<String[]> resumenPago(PagoQRModelo pago) {
        return List.of(
                new String[]{"Comercio", Formato.valorO(pago.getEstablecimiento().getNombre())},
                new String[]{"Cuenta del comercio", Formato.valorO(pago.getEstablecimiento().getCuentaReceptora())},
                new String[]{"Cuenta de origen", pago.getCuentaOrigen()},
                new String[]{"Importe", Formato.importe(pago.getImporte()) + " "
                    + Formato.valorO(pago.getEstablecimiento().getMoneda())});
    }

    /** Comprobante de un pago con QR (RF-17); la primera fila es la destacada (el importe). */
    public static List<String[]> comprobantePago(PagoModelo pago) {
        return List.of(
                new String[]{"Importe pagado", Formato.importe(pago.getImporte()) + " " + Formato.valorO(pago.getMoneda())},
                new String[]{"Referencia", Formato.valorO(pago.getReferencia())},
                new String[]{"Fecha", Formato.fecha(pago.getFechaPago())},
                new String[]{"Estado", Formato.valorO(pago.getEstado())},
                new String[]{"Cliente", Formato.valorO(pago.getCliente())},
                new String[]{"Cuenta de origen", Formato.valorO(pago.getCuentaOrigen())},
                new String[]{"Comercio", Formato.valorO(pago.getNombreEstablecimiento())},
                new String[]{"Cuenta del comercio", Formato.valorO(pago.getCuentaDestino())},
                new String[]{"Movimiento de débito", "N.º " + numero(pago.getMovDebito())},
                new String[]{"Movimiento de crédito", "N.º " + numero(pago.getMovCredito())});
    }

    private static String numero(Integer valor) {
        return valor == null ? "-" : valor.toString();
    }
}
