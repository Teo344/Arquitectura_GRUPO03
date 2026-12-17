package ec.edu.monster.vista;

import java.util.List;

/**
 * Partido que TicketPremium crea o edita, con sus localidades.
 *
 * @author carlo
 */
public class SolicitudPartidoFifaDto {

    public String codigo;
    public String equipoLocal;
    public String equipoVisitante;
    public String fechaHora;
    public String estadioCodigo;
    public List<SolicitudLocalidadFifaDto> localidades;
}
