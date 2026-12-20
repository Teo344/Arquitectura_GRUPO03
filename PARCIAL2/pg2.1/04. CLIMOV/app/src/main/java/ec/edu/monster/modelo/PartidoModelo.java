package ec.edu.monster.modelo;

/**
 * Partido. De la FIFA llega con lugar (estadio, ciudad); del catálogo, con codEstadio,
 * estadio y ciudad. fecha: AAAA-MM-DDTHH:MM.
 *
 * @author Antonio Revilla
 */
public class PartidoModelo {

    private final String codigo;
    private final String equipoLocal;
    private final String equipoVisita;
    private final String fecha;
    private final String lugar;
    private final String codEstadio;
    private final String estadio;
    private final String ciudad;

    public PartidoModelo(String codigo, String equipoLocal, String equipoVisita, String fecha, String lugar,
            String codEstadio, String estadio, String ciudad) {
        this.codigo = codigo;
        this.equipoLocal = equipoLocal;
        this.equipoVisita = equipoVisita;
        this.fecha = fecha;
        this.lugar = lugar;
        this.codEstadio = codEstadio;
        this.estadio = estadio;
        this.ciudad = ciudad;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getEquipoLocal() {
        return equipoLocal;
    }

    public String getEquipoVisita() {
        return equipoVisita;
    }

    public String getFecha() {
        return fecha;
    }

    public String getLugar() {
        return lugar;
    }

    public String getCodEstadio() {
        return codEstadio;
    }

    public String getEstadio() {
        return estadio;
    }

    public String getCiudad() {
        return ciudad;
    }

    /** Ecuador vs Brasil */
    public String getNombre() {
        return equipoLocal + " vs " + equipoVisita;
    }

    /** Solo la fecha: AAAA-MM-DD */
    public String getDia() {
        return fecha == null || fecha.length() < 10 ? "" : fecha.substring(0, 10);
    }

    /** Solo la hora: HH:MM */
    public String getHora() {
        return fecha == null || fecha.length() < 16 ? "" : fecha.substring(11, 16);
    }
}
