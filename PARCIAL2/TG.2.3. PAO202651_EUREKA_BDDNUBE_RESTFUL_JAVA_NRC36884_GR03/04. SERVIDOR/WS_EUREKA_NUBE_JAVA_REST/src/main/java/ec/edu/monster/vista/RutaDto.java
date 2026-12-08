package ec.edu.monster.vista;

import jakarta.json.bind.annotation.JsonbPropertyOrder;
import java.math.BigDecimal;
import java.util.List;

/**
 * Rutas hasta una agencia (RF-12). indiceMasRapida / indiceMasCorta: posición (desde 0) en alternativas.
 *
 * @author carlo
 */
@JsonbPropertyOrder({"agencia", "latitudOrigen", "longitudOrigen", "proveedor", "indiceMasRapida", "indiceMasCorta", "alternativas"})
public class RutaDto {

    public AgenciaDto agencia;
    public BigDecimal latitudOrigen;
    public BigDecimal longitudOrigen;
    public String proveedor;
    public int indiceMasRapida;
    public int indiceMasCorta;
    public List<AlternativaDto> alternativas;
}
