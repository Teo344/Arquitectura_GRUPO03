package ec.edu.monster.modelo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Factura de boletos. creditoCodigo es del Banco (forma CREDITO) y tokenQr el de su cobro (forma QR).
 *
 * @author carlo
 */
public record Factura(String numero, LocalDateTime fecha, Totales totales, String metodoPago, String clienteCedula, String cliente,
        String estado, Integer creditoCodigo, Integer plazoMeses, String tokenQr, LocalDateTime venceQr, String vendedorCedula,
        List<DetalleFactura> detalles) {

    public static final String EFECTIVO = "EFECTIVO";
    public static final String CREDITO = "CREDITO";
    public static final String QR = "QR";

    public static final String PAGADA = "PAGADA";
    public static final String PENDIENTE_QR = "PENDIENTE_QR";
    public static final String ANULADA = "ANULADA";

    public Factura conDetalles(List<DetalleFactura> lista) {
        return new Factura(numero, fecha, totales, metodoPago, clienteCedula, cliente, estado, creditoCodigo, plazoMeses, tokenQr,
                venceQr, vendedorCedula, lista);
    }

    public boolean pendiente() {
        return PENDIENTE_QR.equals(estado);
    }
}
