package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Mejor ruta hasta un estadio (OSRM): alternativas, la más rápida y la más corta.
 *
 * @author Antonio Revilla
 */
public class RutaModelo {

    private final EstadioModelo estadio;
    private final BigDecimal latitudOrigen;
    private final BigDecimal longitudOrigen;
    private final String proveedor;
    private final int indiceMasRapida;
    private final int indiceMasCorta;
    private final List<AlternativaRutaModelo> alternativas;

    public RutaModelo(EstadioModelo estadio, BigDecimal latitudOrigen, BigDecimal longitudOrigen, String proveedor, int indiceMasRapida, int indiceMasCorta, List<AlternativaRutaModelo> alternativas) {
        this.estadio = estadio;
        this.latitudOrigen = latitudOrigen;
        this.longitudOrigen = longitudOrigen;
        this.proveedor = proveedor;
        this.indiceMasRapida = indiceMasRapida;
        this.indiceMasCorta = indiceMasCorta;
        this.alternativas = alternativas;
    }

    public EstadioModelo getEstadio() {
        return estadio;
    }

    public BigDecimal getLatitudOrigen() {
        return latitudOrigen;
    }

    public BigDecimal getLongitudOrigen() {
        return longitudOrigen;
    }

    public String getProveedor() {
        return proveedor;
    }

    public int getIndiceMasRapida() {
        return indiceMasRapida;
    }

    public int getIndiceMasCorta() {
        return indiceMasCorta;
    }

    public List<AlternativaRutaModelo> getAlternativas() {
        return alternativas;
    }
}
