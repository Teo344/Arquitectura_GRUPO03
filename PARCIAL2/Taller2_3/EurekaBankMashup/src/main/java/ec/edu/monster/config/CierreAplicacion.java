package ec.edu.monster.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Cierra la fábrica de JPA (y su pool de conexiones) al replegar o redesplegar la aplicación. */
@WebListener
public class CierreAplicacion implements ServletContextListener {

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        JpaUtil.cerrar();
    }
}
