package ec.edu.monster.controlador;

import com.google.gson.JsonObject;
import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Administración (solo ADMIN): CRUD de países, estadios, localidades,
 * partidos y clientes con una sola pantalla. Cada catálogo es una lista de
 * campos; el primero es el código.
 *
 * @author Mateo Criollo
 */
@WebServlet("/admin")
public class AdminControlador extends ControladorBase {

    /** tipo: text, number, date, datetime-local o password (la clave solo se envía si se escribe). */
    public record Campo(String nombre, String etiqueta, String tipo) {
    }

    public static final Map<String, List<Campo>> CATALOGOS = Map.of(
            "paises", List.of(new Campo("codigo", "Código", "text"), new Campo("nombre", "Nombre", "text"),
                    new Campo("continente", "Continente", "text")),
            "estadios", List.of(new Campo("codigo", "Código", "text"), new Campo("nombre", "Nombre", "text"),
                    new Campo("ciudad", "Ciudad", "text"), new Campo("capacidadTotal", "Capacidad", "number"),
                    new Campo("paisCodigo", "País", "text"), new Campo("latitud", "Latitud", "number"),
                    new Campo("longitud", "Longitud", "number")),
            "localidades", List.of(new Campo("codigo", "Código", "text"), new Campo("descripcion", "Descripción", "text"),
                    new Campo("capacidad", "Capacidad", "number"), new Campo("precioBase", "Precio base", "number"),
                    new Campo("estadioCodigo", "Estadio", "text")),
            "partidos", List.of(new Campo("codigo", "Código", "text"), new Campo("equipoLocal", "Local", "text"),
                    new Campo("equipoVisitante", "Visitante", "text"),
                    new Campo("fechaHora", "Fecha y hora", "datetime-local"),
                    new Campo("estadioCodigo", "Estadio", "text")),
            "clientes", List.of(new Campo("cedula", "Cédula", "text"), new Campo("nombre", "Nombre", "text"),
                    new Campo("apellido", "Apellido", "text"), new Campo("fechaNacimiento", "Nacimiento", "date"),
                    new Campo("genero", "Género", "text"), new Campo("telefono", "Teléfono", "text"),
                    new Campo("email", "Correo", "text"), new Campo("rol", "Rol", "text"),
                    new Campo("clave", "Clave", "password")));

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String catalogo = catalogo(req);
        req.setAttribute("catalogo", catalogo);
        req.setAttribute("catalogos", List.of("paises", "estadios", "localidades", "partidos", "clientes"));
        req.setAttribute("campos", CATALOGOS.get(catalogo));
        try {
            List<Map<String, String>> filas = cliente(req).catalogo(catalogo);
            req.setAttribute("filas", filas);
            String editar = parametro(req, "editar");
            String clave = CATALOGOS.get(catalogo).get(0).nombre();
            filas.stream().filter(f -> f.get(clave).equals(editar)).findFirst()
                    .ifPresent(f -> req.setAttribute("edicion", f));
        } catch (ErrorServicio ex) {
            if (manejar(ex, req, resp)) {
                return;
            }
        }
        mostrar("admin", req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String catalogo = catalogo(req);
        ClienteRESTTicketPremium rest = cliente(req);
        String original = parametro(req, "original");
        try {
            if ("eliminar".equals(parametro(req, "accion"))) {
                rest.eliminar(catalogo, original);
                avisar(req, "Registro " + original + " eliminado.", false);
            } else {
                JsonObject datos = datos(req, CATALOGOS.get(catalogo));
                if (original.isEmpty()) {
                    rest.crear(catalogo, datos);
                    avisar(req, "Registro creado.", false);
                } else {
                    rest.actualizar(catalogo, original, datos);
                    avisar(req, "Registro " + original + " actualizado.", false);
                }
            }
        } catch (NumberFormatException ex) {
            avisar(req, "Revise los campos numéricos.", true);
        } catch (ErrorServicio ex) {
            if (ex.requiereNuevoLogin()) {
                manejar(ex, req, resp);
                return;
            }
            avisar(req, ex.mensajeCompleto(), true);
        }
        redirigir("/admin?c=" + catalogo, req, resp);
    }

    private static String catalogo(HttpServletRequest req) {
        String c = parametro(req, "c");
        return CATALOGOS.containsKey(c) ? c : "partidos";
    }

    /** JSON con el tipo que espera el servidor; los vacíos se omiten (el servidor responde DATA-001). */
    private static JsonObject datos(HttpServletRequest req, List<Campo> campos) {
        JsonObject datos = new JsonObject();
        for (Campo campo : campos) {
            String valor = parametro(req, campo.nombre());
            if (valor.isEmpty()) {
                continue;
            }
            switch (campo.tipo()) {
                case "number" -> datos.addProperty(campo.nombre(), new BigDecimal(valor));
                // datetime-local envía "2026-06-11T18:00"; LocalDateTime del servidor espera los segundos
                case "datetime-local" -> datos.addProperty(campo.nombre(), valor.length() == 16 ? valor + ":00" : valor);
                default -> datos.addProperty(campo.nombre(), valor);
            }
        }
        return datos;
    }
}
