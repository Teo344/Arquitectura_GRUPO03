package ec.edu.monster.vista;

import java.util.List;

/**
 * Mapa de un partido; aviso indica que faltan los datos de la Federación.
 *
 * @author carlo
 */
public class MapaDto {

    public PartidoVentaDto partido;
    public List<LocalidadMapaDto> localidades;
    public String aviso;
}
