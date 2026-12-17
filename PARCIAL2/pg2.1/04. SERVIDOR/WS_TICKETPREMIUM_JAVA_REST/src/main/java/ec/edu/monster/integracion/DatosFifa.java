package ec.edu.monster.integracion;

import java.math.BigDecimal;

/**
 * Lo que responde la Federación (los campos de su JSON).
 *
 * @author carlo
 */
public final class DatosFifa {

    private DatosFifa() {
    }

    public static class Partido {

        public String codigo;
        public String equipoLocal;
        public String equipoVisitante;
        public String fechaHora;
        public String estadioCodigo;
    }

    public static class Localidad {

        public String codigo;
        public String descripcion;
        public String partidoCodigo;
        public int disponibilidad;
        public BigDecimal precio;
    }
}
