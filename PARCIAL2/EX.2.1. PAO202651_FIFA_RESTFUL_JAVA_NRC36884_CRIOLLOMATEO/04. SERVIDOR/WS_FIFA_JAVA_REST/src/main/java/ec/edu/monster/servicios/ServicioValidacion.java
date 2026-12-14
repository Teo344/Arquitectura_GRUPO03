package ec.edu.monster.servicios;

import ec.edu.monster.modelo.CodigoError;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Validaciones de entrada comunes (frontera de confianza del servicio).
 *
 * @author Mateo Criollo
 */
public final class ServicioValidacion {

    /** Lo máximo que se vende de una localidad en una sola factura. */
    public static final int MAXIMO_ASIENTOS = 100;

    private ServicioValidacion() {
    }

    /**
     * Código de partido, localidad o asiento: letras, dígitos y guiones.
     */
    public static String codigo(String codigo, String campo) throws ExcepcionServicio {
        if (codigo == null || !codigo.trim().matches("[A-Za-z0-9-]{1,50}")) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "El " + campo + " no es válido");
        }
        return codigo.trim();
    }

    /**
     * Asientos de un decremento: entre 1 y MAXIMO_ASIENTOS, sin repetir, y la
     * cantidad (si viene) igual al número de asientos.
     */
    public static List<String> asientos(Integer cantidad, List<String> asientos) throws ExcepcionServicio {
        if (asientos == null || asientos.isEmpty() || asientos.size() > MAXIMO_ASIENTOS) {
            throw new ExcepcionServicio(CodigoError.DATA_001,
                    "Indique entre 1 y " + MAXIMO_ASIENTOS + " asientos");
        }
        Set<String> unicos = new LinkedHashSet<>();
        for (String asiento : asientos) {
            if (!unicos.add(codigo(asiento, "código de asiento"))) {
                throw new ExcepcionServicio(CodigoError.DATA_001, "El asiento " + asiento.trim() + " está repetido");
            }
        }
        if (cantidad != null && cantidad != unicos.size()) {
            throw new ExcepcionServicio(CodigoError.DATA_001,
                    "La cantidad no coincide con el número de asientos");
        }
        return new ArrayList<>(unicos);
    }
}
