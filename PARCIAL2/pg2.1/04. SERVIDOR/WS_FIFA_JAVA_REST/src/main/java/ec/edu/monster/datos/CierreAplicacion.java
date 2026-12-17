package ec.edu.monster.datos;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Cierra el pool de conexiones al replegar o redesplegar la aplicación (si no, las conexiones a
 * SQL Server quedarían abiertas hasta que el servidor se reinicie).
 *
 * @author carlo
 */
@WebListener
public class CierreAplicacion implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        ConexionBD.getInstancia().cerrar();
    }
}
