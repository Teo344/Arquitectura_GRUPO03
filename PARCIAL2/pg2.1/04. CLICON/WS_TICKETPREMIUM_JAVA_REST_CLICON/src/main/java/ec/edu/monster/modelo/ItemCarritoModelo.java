package ec.edu.monster.modelo;

import java.math.BigDecimal;

/**
 * Asiento del carrito con el partido, el precio oficial de la FIFA y hasta cuándo queda reservado.
 *
 * @author Antonio Revilla
 */
public class ItemCarritoModelo {

    private final AsientoModelo asiento;
    private final String partido;
    private final String fecha;
    private final String estadio;
    private final BigDecimal precio;
    private final String venceEn;

    public ItemCarritoModelo(AsientoModelo asiento, String partido, String fecha, String estadio, BigDecimal precio,
            String venceEn) {
        this.asiento = asiento;
        this.partido = partido;
        this.fecha = fecha;
        this.estadio = estadio;
        this.precio = precio;
        this.venceEn = venceEn;
    }

    public AsientoModelo getAsiento() {
        return asiento;
    }

    public String getPartido() {
        return partido;
    }

    public String getFecha() {
        return fecha;
    }

    public String getEstadio() {
        return estadio;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public String getVenceEn() {
        return venceEn;
    }
}
