package ec.edu.monster.controller;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * Control de acceso de TODA la aplicación, para que ningún módulo tenga que repetirlo:
 * <ul>
 *   <li>Rutas públicas ({@link #PUBLICAS}): login, /dev/login, /estado y recursos estáticos.</li>
 *   <li>Rutas de administrador ({@link #SOLO_ADMIN}): /admin/* y /qr/imagen requieren rol ADMIN
 *       (403 si es un cliente).</li>
 *   <li>Todo lo demás requiere sesión: sin sesión, las páginas redirigen a /login y las rutas
 *       /api/* responden 401 en JSON.</li>
 * </ul>
 * Las páginas con sesión no se guardan en la caché del navegador (Atrás después de salir no
 * vuelve a mostrar saldos).
 */
@WebFilter(filterName = "FiltroSesion") // mapeo y orden en web.xml
public class FiltroSesion extends HttpFilter {

    static final List<String> PUBLICAS = List.of("/", "/login", "/dev/login", "/estado");
    static final List<String> SOLO_ADMIN = List.of("/admin/", "/qr/imagen");
    private static final List<String> ESTATICOS = List.of("/css/", "/js/", "/fuentes/", "/img/");

    static boolean esRecursoEstatico(String ruta) {
        return ESTATICOS.stream().anyMatch(ruta::startsWith) || "/favicon.ico".equals(ruta);
    }

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain cadena)
            throws IOException, ServletException {
        String ruta = req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());
        if (esRecursoEstatico(ruta) || PUBLICAS.contains(ruta)) {
            cadena.doFilter(req, resp);
            return;
        }
        SesionUsuario usuario = SesionUsuario.de(req);
        if (usuario == null) {
            if (ruta.startsWith("/api/")) {
                resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                resp.setContentType("application/json;charset=UTF-8");
                resp.getWriter().write("{\"error\":\"Sesión no iniciada\"}");
            } else {
                resp.sendRedirect(req.getContextPath() + "/login");
            }
            return;
        }
        if (SOLO_ADMIN.stream().anyMatch(ruta::startsWith) && !usuario.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Solo para administradores.");
            return;
        }
        resp.setHeader("Cache-Control", "no-store");
        cadena.doFilter(req, resp);
    }
}
