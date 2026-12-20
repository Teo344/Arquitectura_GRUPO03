package ec.edu.monster.modelo;

import java.util.List;

/**
 * Una localidad del plano con sus asientos ordenados por fila, para dibujarla como un bloque
 * del estadio.
 *
 * @author Antonio Revilla
 */
public class SectorModelo {

    private final String codLocalidad;
    private final String codigoFifa;
    private final String nombre;
    private final List<List<AsientoModelo>> filas;

    public SectorModelo(String codLocalidad, String codigoFifa, String nombre, List<List<AsientoModelo>> filas) {
        this.codLocalidad = codLocalidad;
        this.codigoFifa = codigoFifa;
        this.nombre = nombre;
        this.filas = filas;
    }

    public String getCodLocalidad() {
        return codLocalidad;
    }

    public String getCodigoFifa() {
        return codigoFifa;
    }

    public String getNombre() {
        return nombre;
    }

    public List<List<AsientoModelo>> getFilas() {
        return filas;
    }

    public int getTotal() {
        return filas.stream().mapToInt(List::size).sum();
    }

    public long getLibres() {
        return filas.stream().flatMap(List::stream).filter(AsientoModelo::isLibre).count();
    }

    public long getVendidos() {
        return filas.stream().flatMap(List::stream).filter(AsientoModelo::isVendido).count();
    }
}
