package ec.edu.monster.controlador;

import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.AdminVista;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Administración: CRUD de partidos, estadios, localidades, países y clientes. Las reglas (códigos repetidos,
 * registros con ventas) las valida el servidor.
 *
 * @author Antonio Revilla
 */
public class AdminControlador extends ControladorBase {

    private final AdminVista vista;
    private final ClienteRESTTicketPremium clienteRest;

    public AdminControlador(AdminVista vista, ClienteRESTTicketPremium clienteRest) {
        this.vista = vista;
        this.clienteRest = clienteRest;
    }

    /** Lista de la sección y las listas de apoyo de su formulario (estadios, países). */
    public void cargar(String seccion) {
        llamar(vista, () -> switch (seccion) {
            case "paises" -> new AdminVista.Datos(clienteRest.listarPaises(), null, null);
            case "estadios" -> new AdminVista.Datos(clienteRest.listarEstadios(), null, clienteRest.listarPaises());
            case "localidades" -> new AdminVista.Datos(clienteRest.listarLocalidadesCatalogo(""),
                    clienteRest.listarEstadios(), null);
            case "partidos" -> new AdminVista.Datos(clienteRest.listarPartidosCatalogo(), clienteRest.listarEstadios(),
                    null);
            default -> new AdminVista.Datos(clienteRest.listarClientes(), null, null);
        }, datos -> vista.mostrarDatos(seccion, datos));
    }

    public void guardar(String seccion, boolean nuevo, Map<String, String> v) {
        if ("partidos".equals(seccion) && !validar(vista, () -> fechaFutura(v.get("fecha")))) {
            return;
        }
        llamar(vista, () -> {
            switch (seccion) {
                case "paises" -> clienteRest.guardarPais(nuevo, v.get("codigo"), v.get("nombre"), v.get("continente"));
                case "estadios" -> clienteRest.guardarEstadio(nuevo, v.get("codigo"), v.get("nombre"), v.get("ciudad"),
                        entero(v.get("capacidad")), v.get("codPais"), decimal(v.get("latitud")),
                        decimal(v.get("longitud")));
                case "localidades" -> clienteRest.guardarLocalidad(nuevo, v.get("codigo"), v.get("codEstadio"),
                        v.get("descripcion"), entero(v.get("capacidad")), decimal(v.get("precio")));
                case "partidos" -> clienteRest.guardarPartido(nuevo, v.get("codigo"), v.get("equipoLocal"),
                        v.get("equipoVisita"), v.get("fecha"), v.get("codEstadio"));
                default -> clienteRest.guardarCliente(nuevo, v.get("cedula"), v.get("nombre"), v.get("apellido"),
                        v.get("fechaNacimiento"), v.get("genero"), v.get("telefono"), v.get("email"), v.get("rol"),
                        v.get("estado"), v.get("clave"));
            }
            return nuevo;
        }, n -> {
            vista.mostrarMensaje(n ? "Registro creado." : "Cambios guardados.", false);
            cargar(seccion);
        });
    }

    public void eliminar(String seccion, String codigo) {
        llamar(vista, () -> {
            switch (seccion) {
                case "paises" -> clienteRest.eliminarPais(codigo);
                case "estadios" -> clienteRest.eliminarEstadio(codigo);
                case "localidades" -> clienteRest.eliminarLocalidad(codigo);
                case "partidos" -> clienteRest.eliminarPartido(codigo);
                default -> clienteRest.eliminarCliente(codigo);
            }
            return codigo;
        }, c -> {
            vista.mostrarMensaje("Registro eliminado.", false);
            cargar(seccion);
        });
    }

    /** Solo se programan partidos que todavía no se juegan. */
    private static void fechaFutura(String fecha) {
        boolean futura;
        try {
            futura = LocalDateTime.parse(fecha).isAfter(LocalDateTime.now());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Escribe la fecha y la hora del partido, por ejemplo 2027-06-11T13:00.");
        }
        if (!futura) {
            throw new IllegalArgumentException("La fecha del partido debe ser posterior a este momento.");
        }
    }

    private static Integer entero(String texto) {
        try {
            return texto == null || texto.isBlank() ? null : Integer.valueOf(texto.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static BigDecimal decimal(String texto) {
        try {
            return texto == null || texto.isBlank() ? null : new BigDecimal(texto.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
