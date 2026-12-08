package ec.edu.monster.modelo;

/** QR leído y su comercio, para confirmar el pago (RF-15). */
public record QRValidadoModelo(CodigoQRModelo qr, EstablecimientoModelo comercio) {
}
