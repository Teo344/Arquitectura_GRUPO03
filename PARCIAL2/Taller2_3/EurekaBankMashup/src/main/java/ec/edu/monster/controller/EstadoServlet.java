package ec.edu.monster.controller;

import ec.edu.monster.config.Configuracion;
import ec.edu.monster.config.JpaUtil;
import jakarta.persistence.metamodel.EntityType;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.stream.Collectors;

/**
 * Diagnóstico rápido (texto plano, sin sesión): a qué base está conectada la aplicación, si
 * Hibernate validó todas las entidades contra las tablas y cuáles detectó. Si falla, muestra la
 * causa (tabla faltante, clave incorrecta, túnel de AWS cerrado...). Nunca muestra la clave.
 */
@WebServlet("/estado")
public class EstadoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        resp.setHeader("Cache-Control", "no-store");
        PrintWriter salida = resp.getWriter();
        salida.println("EurekaBank Mashup - estado");
        salida.println("Base de datos: " + Configuracion.urlSinCredenciales());
        salida.println("Usuario BD:    " + Configuracion.usuarioBaseDatos());
        salida.println("Modo desarrollo (/dev/login): " + Configuracion.modoDesarrollo());
        try {
            String version = JpaUtil.consultar(em ->
                    String.valueOf(em.createNativeQuery("select version()").getSingleResult()));
            String entidades = JpaUtil.fabrica().getMetamodel().getEntities().stream()
                    .map(EntityType::getName).sorted().collect(Collectors.joining(", "));
            salida.println("Conexión:      OK (MySQL " + version + ")");
            salida.println("Esquema:       OK (Hibernate validate)");
            salida.println("Entidades:     " + entidades);
        } catch (RuntimeException e) {
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            salida.println("Conexión:      ERROR");
            Throwable causa = e;
            while (causa != null) {
                salida.println("  - " + causa.getClass().getSimpleName() + ": " + causa.getMessage());
                causa = causa.getCause() == causa ? null : causa.getCause();
            }
        }
    }
}
