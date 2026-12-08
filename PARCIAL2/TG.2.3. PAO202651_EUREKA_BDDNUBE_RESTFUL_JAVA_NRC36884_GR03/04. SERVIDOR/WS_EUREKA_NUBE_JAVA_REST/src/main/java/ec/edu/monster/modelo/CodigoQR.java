package ec.edu.monster.modelo;

import java.time.LocalDateTime;

/**
 * Código QR de un establecimiento (tabla codigos_qr). El QR impreso contiene solo
 * {@code EUREKABANK|PAY|<token>}: el comercio, el estado y la vigencia se leen de la base, así
 * nadie puede alterar el destino del pago editando el QR.
 *
 * @author carlo
 */
public record CodigoQR(long id, long idEstablecimiento, String token, String estado,
        LocalDateTime fechaCreacion, LocalDateTime fechaExpiracion) {

    public static final String PREFIJO = "EUREKABANK|PAY|";

    public boolean activo() {
        return Estado.esActivo(estado);
    }

    public boolean expirado() {
        return fechaExpiracion != null && fechaExpiracion.isBefore(LocalDateTime.now());
    }

    public String contenido() {
        return PREFIJO + token;
    }
}
