package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ClienteModelo;
import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PaisModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Administración (solo ADMIN): CRUD de partidos, estadios, localidades, países y clientes en una
 * sola pantalla con pestañas. A la izquierda la lista; a la derecha el formulario para crear o
 * editar. Si el servidor rechaza los datos, el formulario vuelve con lo escrito.
 *
 * @author Antonio Revilla
 */
@WebServlet("/admin")
public class AdminControlador extends ControladorBase {

    private static final List<String> SECCIONES = List.of("partidos", "estadios", "localidades", "paises",
            "clientes");

    /** Campos de cada formulario, en el orden de la vista. */
    private static final Map<String, List<String>> CAMPOS = Map.of(
            "paises", List.of("codigo", "nombre", "continente"),
            "estadios", List.of("codigo", "nombre", "ciudad", "capacidad", "codPais", "latitud", "longitud"),
            "localidades", List.of("codigo", "codEstadio", "descripcion", "capacidad", "precio"),
            "partidos", List.of("codigo", "equipoLocal", "equipoVisita", "fecha", "codEstadio"),
            "clientes", List.of("cedula", "nombre", "apellido", "fechaNacimiento", "genero", "telefono", "email",
                    "rol", "estado"));

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        tomarAviso(req);
        String seccion = seccion(req);
        try {
            cargar(req, seccion, parametro(req, "editar"));
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            mostrarMensaje(req, mensajeDe(ex), true);
        }
        mostrar("admin", req, resp);
    }

    /** accion: guardar (nuevo=true crea, false actualiza) o eliminar. */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String seccion = seccion(req);
        boolean eliminar = "eliminar".equals(parametro(req, "accion"));
        boolean nuevo = "true".equals(parametro(req, "nuevo"));
        try {
            if (eliminar) {
                eliminar(cliente(req), seccion, parametro(req, "codigo"));
                avisar(req, "Registro eliminado.", false);
            } else {
                guardar(cliente(req), seccion, nuevo, req);
                avisar(req, nuevo ? "Registro creado." : "Cambios guardados.", false);
            }
            redirigir("/admin?seccion=" + seccion + filtro(req), req, resp);
        } catch (RuntimeException ex) {
            if (volverAlLoginSiCaduco(ex, req, resp)) {
                return;
            }
            if (eliminar) {
                avisar(req, mensajeDe(ex), true);
                redirigir("/admin?seccion=" + seccion + filtro(req), req, resp);
                return;
            }
            // El formulario vuelve con lo escrito y el mensaje del servidor
            mostrarMensaje(req, mensajeDe(ex), true);
            try {
                cargar(req, seccion, "");
            } catch (RuntimeException ignorada) {
                // Se muestra al menos el formulario
            }
            Map<String, String> valores = new HashMap<>();
            for (String campo : CAMPOS.get(seccion)) {
                valores.put(campo, parametro(req, campo));
            }
            req.setAttribute("valores", valores);
            req.setAttribute("formNuevo", nuevo);
            req.setAttribute("formAbierto", true);
            mostrar("admin", req, resp);
        }
    }

    private static String seccion(HttpServletRequest req) {
        String seccion = parametro(req, "seccion");
        return SECCIONES.contains(seccion) ? seccion : SECCIONES.get(0);
    }

    private static String filtro(HttpServletRequest req) {
        String estadio = parametro(req, "filtroEstadio");
        return estadio.isEmpty() ? "" : "&estadio=" + URLEncoder.encode(estadio, StandardCharsets.UTF_8);
    }

    /** Lista de la sección, listas de apoyo para los formularios y el registro a editar. */
    private void cargar(HttpServletRequest req, String seccion, String editar) {
        ClienteRESTTicketPremium ws = cliente(req);
        req.setAttribute("seccion", seccion);
        Map<String, String> valores = new HashMap<>();
        boolean encontrado = false;
        switch (seccion) {
            case "paises" -> {
                List<PaisModelo> paises = ws.listarPaises();
                req.setAttribute("paises", paises);
                for (PaisModelo p : paises) {
                    if (p.getCodigo().equals(editar)) {
                        valores = Map.of("codigo", p.getCodigo(), "nombre", p.getNombre(),
                                "continente", texto(p.getContinente()));
                        encontrado = true;
                    }
                }
            }
            case "estadios" -> {
                List<EstadioModelo> estadios = ws.listarEstadios();
                req.setAttribute("estadios", estadios);
                req.setAttribute("paises", ws.listarPaises());
                for (EstadioModelo e : estadios) {
                    if (e.getCodigo().equals(editar)) {
                        valores = Map.of("codigo", e.getCodigo(), "nombre", e.getNombre(), "ciudad", e.getCiudad(),
                                "capacidad", String.valueOf(e.getCapacidad()), "codPais", e.getCodPais(),
                                "latitud", e.getLatitud() == null ? "" : e.getLatitud().toPlainString(),
                                "longitud", e.getLongitud() == null ? "" : e.getLongitud().toPlainString());
                        encontrado = true;
                    }
                }
            }
            case "localidades" -> {
                String estadio = parametro(req, "estadio");
                req.setAttribute("estadio", estadio);
                List<LocalidadModelo> localidades = ws.listarLocalidadesCatalogo(estadio);
                req.setAttribute("localidades", localidades);
                req.setAttribute("estadios", ws.listarEstadios());
                for (LocalidadModelo l : localidades) {
                    if (l.getCodigo().equals(editar)) {
                        valores = Map.of("codigo", l.getCodigo(), "codEstadio", l.getCodEstadio(),
                                "descripcion", l.getDescripcion(),
                                "capacidad", String.valueOf(l.getCapacidad()), "precio", l.getPrecio().toPlainString());
                        encontrado = true;
                    }
                }
            }
            case "partidos" -> {
                List<PartidoModelo> partidos = ws.listarPartidosCatalogo();
                req.setAttribute("partidos", partidos);
                req.setAttribute("estadios", ws.listarEstadios());
                for (PartidoModelo p : partidos) {
                    if (p.getCodigo().equals(editar)) {
                        valores = Map.of("codigo", p.getCodigo(), "equipoLocal", p.getEquipoLocal(),
                                "equipoVisita", p.getEquipoVisita(), "fecha", p.getFecha(),
                                "codEstadio", p.getCodEstadio());
                        encontrado = true;
                    }
                }
            }
            default -> {
                List<ClienteModelo> clientes = ws.listarClientes();
                req.setAttribute("clientes", clientes);
                for (ClienteModelo c : clientes) {
                    if (c.getCedula().equals(editar)) {
                        valores = new HashMap<>(Map.of("cedula", c.getCedula(), "nombre", c.getNombre(),
                                "apellido", c.getApellido(), "fechaNacimiento", c.getFechaNacimiento(),
                                "genero", c.getGenero(), "email", c.getEmail(), "rol", c.getRol(),
                                "estado", c.getEstado()));
                        valores.put("telefono", texto(c.getTelefono()));
                        encontrado = true;
                    }
                }
            }
        }
        req.setAttribute("valores", valores);
        req.setAttribute("formNuevo", !encontrado);
        req.setAttribute("formAbierto", encontrado || "1".equals(parametro(req, "nuevo")));
    }

    private static void guardar(ClienteRESTTicketPremium ws, String seccion, boolean nuevo, HttpServletRequest req) {
        switch (seccion) {
            case "paises" -> ws.guardarPais(nuevo, parametro(req, "codigo"), parametro(req, "nombre"),
                    parametro(req, "continente"));
            case "estadios" -> ws.guardarEstadio(nuevo, parametro(req, "codigo"), parametro(req, "nombre"),
                    parametro(req, "ciudad"), entero(req, "capacidad"), parametro(req, "codPais"),
                    decimal(parametro(req, "latitud")), decimal(parametro(req, "longitud")));
            case "localidades" -> ws.guardarLocalidad(nuevo, parametro(req, "codigo"), parametro(req, "codEstadio"),
                    parametro(req, "descripcion"), entero(req, "capacidad"), decimal(parametro(req, "precio")));
            case "partidos" -> ws.guardarPartido(nuevo, parametro(req, "codigo"), parametro(req, "equipoLocal"),
                    parametro(req, "equipoVisita"), fechaFutura(parametro(req, "fecha")),
                    parametro(req, "codEstadio"));
            default -> ws.guardarCliente(nuevo, parametro(req, "cedula"), parametro(req, "nombre"),
                    parametro(req, "apellido"), parametro(req, "fechaNacimiento"), parametro(req, "genero"),
                    parametro(req, "telefono"), parametro(req, "email"), parametro(req, "rol"),
                    parametro(req, "estado"), req.getParameter("clave"));
        }
    }

    private static void eliminar(ClienteRESTTicketPremium ws, String seccion, String codigo) {
        switch (seccion) {
            case "paises" -> ws.eliminarPais(codigo);
            case "estadios" -> ws.eliminarEstadio(codigo);
            case "localidades" -> ws.eliminarLocalidad(codigo);
            case "partidos" -> ws.eliminarPartido(codigo);
            default -> ws.eliminarCliente(codigo);
        }
    }

    /** Solo se programan partidos que todavía no se juegan. */
    private static String fechaFutura(String fecha) {
        try {
            if (LocalDateTime.parse(fecha).isAfter(LocalDateTime.now())) {
                return fecha;
            }
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Escribe la fecha y la hora del partido.");
        }
        throw new IllegalArgumentException("La fecha del partido debe ser posterior a este momento.");
    }

    /** Un precio mal escrito llega como null y el servidor responde DATA-001. */
    private static BigDecimal decimal(String texto) {
        try {
            return new BigDecimal(texto.replace(',', '.'));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }
}
