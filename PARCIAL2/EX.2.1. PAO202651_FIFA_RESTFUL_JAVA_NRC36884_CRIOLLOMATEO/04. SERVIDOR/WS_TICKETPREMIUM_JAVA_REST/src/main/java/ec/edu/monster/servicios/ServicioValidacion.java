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

    /**
     * Código de catálogo, partido, asiento o factura: letras, dígitos y guiones.
     */
    public static String codigo(String codigo, String campo, int maximo) throws ExcepcionServicio {
        if (codigo == null || !codigo.trim().matches("[A-Za-z0-9-]{1," + maximo + "}")) {
            throw new ExcepcionServicio(CodigoError.DATA_001,
                    "El " + campo + " es obligatorio: letras, dígitos y guiones, hasta " + maximo);
        }
        return codigo.trim();
    }

    public static String texto(String valor, String campo, int maximo) throws ExcepcionServicio {
        if (valor == null || valor.isBlank() || valor.trim().length() > maximo) {
            throw new ExcepcionServicio(CodigoError.DATA_001,
                    "El campo " + campo + " es obligatorio y admite hasta " + maximo + " caracteres");
        }
        return valor.trim();
    }

    /**
     * Texto opcional: null si viene vacío.
     */
    public static String opcional(String valor, String campo, int maximo) throws ExcepcionServicio {
        return valor == null || valor.isBlank() ? null : texto(valor, campo, maximo);
    }

    public static BigDecimal positivo(BigDecimal valor, String campo) throws ExcepcionServicio {
        if (valor == null || valor.signum() <= 0 || valor.stripTrailingZeros().scale() > 2) {
            throw new ExcepcionServicio(CodigoError.DATA_001,
                    "El campo " + campo + " debe ser mayor que cero y tener como máximo dos decimales");
        }
        return valor.setScale(2);
    }

    public static int positivo(int valor, String campo) throws ExcepcionServicio {
        if (valor <= 0) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "El campo " + campo + " debe ser mayor que cero");
        }
        return valor;
    }

    public static <T> T requerido(T valor, String campo) throws ExcepcionServicio {
        if (valor == null) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "El campo " + campo + " es obligatorio");
        }
        return valor;
    }
}
