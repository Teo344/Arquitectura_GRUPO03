package ec.edu.monster.controlador;

import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.PaisModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.AdministracionRestService;
import ec.edu.monster.vista.AdminActivity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * CRUD del sistema de facturación (solo ADMIN): partidos, estadios, localidades, países y clientes.
 *
 * @author Antonio Revilla
 */
public class AdminControlador extends ControladorBase {

    private final AdminActivity vista;
    private final AdministracionRestService administracion;
    private final SesionModelo sesion;

    public AdminControlador(AdminActivity vista, AdministracionRestService administracion, SesionModelo sesion) {
        this.vista = vista;
        this.administracion = administracion;
        this.sesion = sesion;
    }

    /** Registros de la sección y las listas que usan sus formularios (estadios y países). */
    private static final class Datos {
        final List<?> lista;
        final List<EstadioModelo> estadios;
        final List<PaisModelo> paises;

        Datos(List<?> lista, List<EstadioModelo> estadios, List<PaisModelo> paises) {
            this.lista = lista;
            this.estadios = estadios;
            this.paises = paises;
        }
    }

    public void cargar(String seccion) {
        llamar(vista, () -> leer(seccion), d -> vista.mostrarSeccion(seccion, d.lista, d.estadios, d.paises));
    }

    private Datos leer(String seccion) {
        String token = sesion.getToken();
        List<?> lista;
        switch (seccion) {
            case "estadios":
                lista = administracion.listarEstadios(token);
                break;
            case "localidades":
                lista = administracion.listarLocalidadesCatalogo(token, "");
                break;
            case "paises":
                lista = administracion.listarPaises(token);
                break;
            case "clientes":
                lista = administracion.listarClientes(token);
                break;
            default:
                lista = administracion.listarPartidosCatalogo(token);
        }
        List<EstadioModelo> estadios = "partidos".equals(seccion) || "localidades".equals(seccion)
                ? administracion.listarEstadios(token) : new ArrayList<>();
        List<PaisModelo> paises = "estadios".equals(seccion) ? administracion.listarPaises(token) : new ArrayList<>();
        return new Datos(lista, estadios, paises);
    }

    public void guardar(String seccion, boolean nuevo, Map<String, String> v) {
        final Integer capacidad;
        final BigDecimal precio;
        final BigDecimal latitud;
        final BigDecimal longitud;
        try {
            capacidad = entero(v.get("capacidad"));
            precio = decimal(v.get("precio"));
            latitud = decimal(v.get("latitud"));
            longitud = decimal(v.get("longitud"));
        } catch (NumberFormatException ex) {
            vista.mostrarMensaje("Capacidad, precio, latitud y longitud deben ser números.", true);
            return;
        }
        if ("partidos".equals(seccion)) {
            String problema = problemaDeFecha(v.get("fecha"));
            if (problema != null) {
                vista.mostrarMensaje(problema, true);
                return;
            }
        }
        String token = sesion.getToken();
        llamar(vista, () -> {
            switch (seccion) {
                case "paises":
                    administracion.guardarPais(token, nuevo, v.get("codigo"), v.get("nombre"), v.get("continente"));
                    break;
                case "estadios":
                    administracion.guardarEstadio(token, nuevo, v.get("codigo"), v.get("nombre"), v.get("ciudad"),
                            capacidad, v.get("codPais"), latitud, longitud);
                    break;
                case "localidades":
                    administracion.guardarLocalidad(token, nuevo, v.get("codigo"), v.get("codEstadio"),
                            v.get("descripcion"), capacidad, precio);
                    break;
                case "partidos":
                    administracion.guardarPartido(token, nuevo, v.get("codigo"), v.get("equipoLocal"),
                            v.get("equipoVisita"), v.get("fecha"), v.get("codEstadio"));
                    break;
                default:
                    administracion.guardarCliente(token, nuevo, v.get("cedula"), v.get("nombre"), v.get("apellido"),
                            v.get("fechaNacimiento"), v.get("genero"), v.get("telefono"), v.get("email"),
                            v.get("rol"), v.get("estado"), v.get("clave"));
            }
            return leer(seccion);
        }, d -> {
            vista.mostrarSeccion(seccion, d.lista, d.estadios, d.paises);
            vista.mostrarMensaje(nuevo ? "Registro creado." : "Cambios guardados.", false);
        });
    }

    public void eliminar(String seccion, String codigo) {
        llamar(vista, () -> {
            administracion.eliminar(sesion.getToken(), seccion, codigo);
            return leer(seccion);
        }, d -> {
            vista.mostrarSeccion(seccion, d.lista, d.estadios, d.paises);
            vista.mostrarMensaje("Registro eliminado.", false);
        });
    }

    /** Solo se programan partidos que todavía no se juegan; null si la fecha es válida. */
    private static String problemaDeFecha(String fecha) {
        try {
            return LocalDateTime.parse(fecha == null ? "" : fecha.trim()).isAfter(LocalDateTime.now()) ? null
                    : "La fecha del partido debe ser posterior a este momento.";
        } catch (DateTimeParseException ex) {
            return "Escribe la fecha y la hora del partido, por ejemplo 2027-06-11T13:00.";
        }
    }

    private static Integer entero(String texto) {
        return texto == null || texto.trim().isEmpty() ? null : Integer.valueOf(texto.trim());
    }

    private static BigDecimal decimal(String texto) {
        return texto == null || texto.trim().isEmpty() ? null : new BigDecimal(texto.trim().replace(',', '.'));
    }
}
