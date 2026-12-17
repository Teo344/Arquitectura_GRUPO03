package ec.edu.monster.modelo;

/**
 * Asiento de un partido. reservadoPor es la cédula de quien lo tiene en el carrito o el número de la
 * factura que se está pagando. La venta solo se carga en el mapa.
 *
 * @author carlo
 */
public record Asiento(String codigo, String fila, int numero, String estado, String localidadCodigo, String localidad,
        String partidoCodigo, String reservadoPor, Venta venta) {

    public static final String LIBRE = "LIBRE";
    public static final String RESERVADO = "RESERVADO";

    /** Quién compró el asiento y quién lo ocupará. */
    public record Venta(String factura, String clienteCedula, String cliente, String ocupanteNombre, String ocupanteCedula) {
    }

    public boolean reservadoPor(String cedula) {
        return RESERVADO.equals(estado) && cedula.equals(reservadoPor);
    }

    public String localidadFifa() {
        return Localidad.codigoFifa(partidoCodigo, localidadCodigo);
    }
}
