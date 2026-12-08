package ec.edu.monster.modelo;

/** Código QR de un comercio (RF-13). contenido: EUREKABANK|PAY|<token>. */
public record CodigoQRModelo(long id, long idEstablecimiento, String token, String contenido, String estado,
        String fechaExpiracion, boolean expirado) {
}
