package ec.edu.monster.modelo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Rutas hasta una agencia calculadas por el servidor con OSRM (RF-12). Los índices de la más rápida
 * y la más corta empiezan en 0.
 */
public class RutaModelo {

    private final AgenciaModelo agencia;
    private final BigDecimal latitudOrigen;
    private final BigDecimal longitudOrigen;
    private final String proveedor;
    private final int indiceMasRapida;
    private final int indiceMasCorta;
    private final List<AlternativaModelo> alternativas;

    public RutaModelo(AgenciaModelo agencia, BigDecimal latitudOrigen, BigDecimal longitudOrigen,
            String proveedor, int indiceMasRapida, int indiceMasCorta, List<AlternativaModelo> alternativas) {
        this.agencia = agencia;
        this.latitudOrigen = latitudOrigen;
        this.longitudOrigen = longitudOrigen;
        this.proveedor = proveedor;
        this.indiceMasRapida = indiceMasRapida;
        this.indiceMasCorta = indiceMasCorta;
        this.alternativas = alternativas;
    }

    public AgenciaModelo getAgencia() {
        return agencia;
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

    public List<AlternativaModelo> getAlternativas() {
        return alternativas;
    }
}
