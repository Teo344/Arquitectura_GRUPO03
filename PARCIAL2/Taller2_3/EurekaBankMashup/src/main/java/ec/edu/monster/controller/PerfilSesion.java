package ec.edu.monster.controller;

import ec.edu.monster.service.CobrosService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Datos de la sesión que solo usa la navegación (menú lateral), calculados UNA vez al iniciar
 * sesión para no consultar la base en cada página. Lo llaman el login real y /dev/login después
 * de SesionUsuario.iniciar.
 *
 * <ul>
 *   <li>{@value #ES_COMERCIO}: Boolean, el cliente es dueño de un establecimiento que cobra con
 *       QR (muestra "Mi comercio → Cobros recibidos").</li>
 * </ul>
 */
public final class PerfilSesion {

    public static final String ES_COMERCIO = "esComercio";

    private static final Logger LOG = Logger.getLogger(PerfilSesion.class.getName());
    private static final CobrosService COBROS = new CobrosService();

    private PerfilSesion() {
    }

    public static void completar(HttpServletRequest req, String codigoCliente) {
        boolean esComercio = false;
        try {
            esComercio = COBROS.esComercio(codigoCliente);
        } catch (RuntimeException e) {
            // Sin el módulo de pagos QR en la base, simplemente no se muestra la opción.
            LOG.log(Level.WARNING, "No se pudo saber si el cliente es un comercio", e);
        }
        req.getSession().setAttribute(ES_COMERCIO, esComercio);
    }
}
