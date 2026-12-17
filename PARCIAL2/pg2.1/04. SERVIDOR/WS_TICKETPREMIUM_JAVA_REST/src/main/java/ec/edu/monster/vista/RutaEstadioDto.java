package ec.edu.monster.vista;

import java.math.BigDecimal;
import java.util.List;

/**
 * Rutas hasta un estadio, con los índices de la más rápida y la más corta.
 *
 * @author carlo
 */
public class RutaEstadioDto {

    public EstadioMapaDto estadio;
    public BigDecimal origenLatitud;
    public BigDecimal origenLongitud;
    public List<AlternativaRutaDto> alternativas;
    public int indiceMasRapida;
    public int indiceMasCorta;
    public String proveedor;
}
