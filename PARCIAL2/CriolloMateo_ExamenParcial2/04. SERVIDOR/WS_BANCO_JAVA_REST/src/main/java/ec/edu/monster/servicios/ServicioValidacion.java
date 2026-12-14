package ec.edu.monster.servicios;

import ec.edu.monster.modelo.CodigoError;
import java.math.BigDecimal;

/**
 * Validaciones de entrada comunes (frontera de confianza del servicio).
 *
 * @author Mateo Criollo
 */
public final class ServicioValidacion {

    private ServicioValidacion() {
    }

    /**
     * Cédula o RUC ecuatoriano: 10 o 13 dígitos.
     */
    public static String cedula(String cedula) throws ExcepcionServicio {
        if (cedula == null || !cedula.trim().matches("\\d{10}|\\d{13}")) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "La cédula debe tener 10 dígitos");
        }
        return cedula.trim();
    }

    public static BigDecimal monto(BigDecimal monto) throws ExcepcionServicio {
        if (monto == null || monto.signum() <= 0 || monto.stripTrailingZeros().scale() > 2) {
            throw new ExcepcionServicio(CodigoError.CRE_005);
        }
        return monto.setScale(2);
    }

    public static String texto(String valor, String campo, int maximo) throws ExcepcionServicio {
        if (valor == null || valor.isBlank() || valor.trim().length() > maximo) {
            throw new ExcepcionServicio(CodigoError.DATA_001,
                    "El campo " + campo + " es obligatorio y admite hasta " + maximo + " caracteres");
        }
        return valor.trim();
    }
}
