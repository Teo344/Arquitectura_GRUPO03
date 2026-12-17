package ec.edu.monster.vista;

import java.util.List;

/**
 * Partido a la venta.
 *
 * @author carlo
 */
public class PartidoVentaDto {

    public String codigo;
    public String equipoLocal;
    public String equipoVisitante;
    public String fechaHora;
    public String estadioCodigo;
    public String estadio;
    public String ciudad;
    public List<LocalidadVentaDto> localidades;
}
