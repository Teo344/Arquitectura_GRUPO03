package ec.edu.monster.modelo;

/** QR leído y el comercio a quien se paga, para confirmar el pago (RF-15). */
public class QRValidadoModelo {

    private final CodigoQRModelo qr;
    private final EstablecimientoModelo establecimiento;

    public QRValidadoModelo(CodigoQRModelo qr, EstablecimientoModelo establecimiento) {
        this.qr = qr;
        this.establecimiento = establecimiento;
    }

    public CodigoQRModelo getQr() {
        return qr;
    }

    public EstablecimientoModelo getEstablecimiento() {
        return establecimiento;
    }
}
