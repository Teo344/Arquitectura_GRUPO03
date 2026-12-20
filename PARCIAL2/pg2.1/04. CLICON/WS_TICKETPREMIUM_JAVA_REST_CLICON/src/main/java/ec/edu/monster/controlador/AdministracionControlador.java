package ec.edu.monster.controlador;

import ec.edu.monster.modelo.ClienteModelo;
import ec.edu.monster.modelo.CobrosQRModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PaisModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.VistaConsola;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

/** CRUD de los cinco catálogos de la administración. El servidor autoriza cada llamada. */
public final class AdministracionControlador {
    private final ClienteRESTTicketPremium servicio;
    private final VistaConsola vista;
    private final CompraControlador compra;

    public AdministracionControlador(ClienteRESTTicketPremium servicio, VistaConsola vista, CompraControlador compra) {
        this.servicio = servicio;
        this.vista = vista;
        this.compra = compra;
    }

    public void iniciar() {
        while (servicio.getSesion() != null && servicio.getSesion().isAdmin()) {
            int entidad = vista.menu("Catálogos", "Países", "Estadios", "Localidades", "Partidos", "Clientes");
            if (entidad == 0) return;
            int accion = vista.menu("Acción", "Listar", "Crear", "Actualizar", "Eliminar / desactivar");
            if (accion == 0) continue;
            try {
                if (accion == 1) listar(entidad);
                else if (accion == 4) eliminar(entidad);
                else guardar(entidad, accion == 2);
            } catch (ErrorServicioModelo ex) {
                vista.error(ex);
            }
        }
    }

    /** Pagos QR: dashboard de los cobros y, al abrir uno, su comprobante o la cancelación si sigue pendiente. */
    public void pagosQR() {
        CobrosQRModelo cobros = servicio.cobrosQR();
        vista.cobrosQR(cobros);
        if (cobros.getPagos().isEmpty()) {
            return;
        }
        int n = vista.entero("N.º del cobro que quieres abrir o cancelar (0 = volver)", 0, cobros.getPagos().size());
        if (n != 0) {
            compra.cobroQR(cobros.getPagos().get(n - 1).getReferencia());
        }
    }

    private void listar(int entidad) {
        switch (entidad) {
            case 1 -> vista.filas("Código | País | Continente", servicio.listarPaises().stream()
                    .map(p -> p.getCodigo() + " | " + p.getNombre() + " | " + p.getContinente()).toList());
            case 2 -> vista.filas("Código | Estadio | Ciudad | Capacidad | País | Latitud, longitud",
                    servicio.listarEstadios().stream().map(e -> e.getCodigo() + " | " + e.getNombre() + " | "
                            + e.getCiudad() + " | " + e.getCapacidad() + " | " + e.getCodPais() + " | "
                            + e.getLatitud() + ", " + e.getLongitud()).toList());
            case 3 -> vista.filas("Código | Localidad | Estadio | Capacidad | Precio base",
                    servicio.listarLocalidadesCatalogo(vista.texto("Código de estadio (vacío: todos)")).stream()
                            .map(l -> l.getCodigo() + " | " + l.getDescripcion() + " | " + l.getCodEstadio()
                                    + " | " + l.getCapacidad() + " | "
                                    + l.getPrecio()).toList());
            case 4 -> vista.partidos(servicio.listarPartidosCatalogo());
            case 5 -> vista.filas("Cédula | Nombre | Correo | Rol | Estado", servicio.listarClientes().stream()
                    .map(c -> c.getCedula() + " | " + c.getNombre() + " " + c.getApellido() + " | "
                            + c.getEmail() + " | " + c.getRol() + " | " + c.getEstado()).toList());
            default -> { }
        }
    }

    private void eliminar(int entidad) {
        String codigo = vista.obligatorio(entidad == 5 ? "Cédula" : "Código");
        if (!vista.confirmar("¿Confirmar la eliminación o desactivación de " + codigo + "?")) return;
        switch (entidad) {
            case 1 -> servicio.eliminarPais(codigo);
            case 2 -> servicio.eliminarEstadio(codigo);
            case 3 -> servicio.eliminarLocalidad(codigo);
            case 4 -> servicio.eliminarPartido(codigo);
            case 5 -> servicio.eliminarCliente(codigo);
            default -> { return; }
        }
        vista.mensaje(servicio.getUltimoMensaje());
    }

    private void guardar(int entidad, boolean nuevo) {
        switch (entidad) {
            case 1 -> pais(nuevo);
            case 2 -> estadio(nuevo);
            case 3 -> localidad(nuevo);
            case 4 -> partido(nuevo);
            case 5 -> cliente(nuevo);
            default -> { }
        }
    }

    private boolean confirmarGuardado() {
        return vista.confirmar("¿Guardar estos datos?");
    }

    /** El registro que se edita; si no existe lo avisa y devuelve null. */
    private <T> T buscar(List<T> registros, Predicate<T> esEl) {
        T registro = registros.stream().filter(esEl).findFirst().orElse(null);
        vista.mensaje(registro == null ? "No existe un registro con ese código."
                : "Enter conserva el valor que aparece entre corchetes.");
        return registro;
    }

    private void pais(boolean nuevo) {
        String codigo = vista.obligatorio("Código");
        PaisModelo a = nuevo ? new PaisModelo(codigo, null, null) : buscar(servicio.listarPaises(),
                p -> p.getCodigo().equalsIgnoreCase(codigo));
        if (a == null) return;
        String nombre = vista.obligatorio("Nombre", a.getNombre());
        String continente = vista.opcional("Continente", a.getContinente());
        if (confirmarGuardado()) {
            servicio.guardarPais(nuevo, codigo, nombre, continente);
            vista.mensaje(servicio.getUltimoMensaje());
        }
    }

    private void estadio(boolean nuevo) {
        String codigo = vista.obligatorio("Código");
        EstadioModelo a = nuevo ? new EstadioModelo(codigo, null, null, null, null, null, null, null, null, null, null) : buscar(servicio.listarEstadios(),
                e -> e.getCodigo().equalsIgnoreCase(codigo));
        if (a == null) return;
        String nombre = vista.obligatorio("Nombre", a.getNombre());
        String ciudad = vista.opcional("Ciudad", a.getCiudad());
        int capacidad = vista.entero("Capacidad", 1, Integer.MAX_VALUE, a.getCapacidad());
        String pais = vista.obligatorio("Código de país", a.getCodPais());
        BigDecimal latitud = vista.coordenada("Latitud para el mapa (opcional)", 90, true, a.getLatitud());
        BigDecimal longitud = latitud == null ? null
                : vista.coordenada("Longitud para el mapa", 180, false, a.getLongitud());
        if (confirmarGuardado()) {
            servicio.guardarEstadio(nuevo, codigo, nombre, ciudad, capacidad, pais, latitud, longitud);
            vista.mensaje(servicio.getUltimoMensaje());
        }
    }

    private void localidad(boolean nuevo) {
        if (nuevo) {
            vista.mensaje("El último número del código ubica la localidad en el plano: 1 palco norte, 2 palco sur,");
            vista.mensaje("3 tribuna, 4 general norte, 5 general sur.");
        }
        String codigo = vista.obligatorio("Código (ej. L-001-3)");
        LocalidadModelo a = nuevo ? new LocalidadModelo(codigo, null, null, null, null, null, null, null) : buscar(servicio.listarLocalidadesCatalogo(""),
                l -> l.getCodigo().equalsIgnoreCase(codigo));
        if (a == null) return;
        String estadio = vista.obligatorio("Código de estadio", a.getCodEstadio());
        String descripcion = vista.obligatorio("Descripción", a.getDescripcion());
        int capacidad = vista.entero("Capacidad", 1, Integer.MAX_VALUE, a.getCapacidad());
        BigDecimal precio = vista.decimal("Precio base", a.getPrecio());
        if (confirmarGuardado()) {
            servicio.guardarLocalidad(nuevo, codigo, estadio, descripcion, capacidad, precio);
            vista.mensaje(servicio.getUltimoMensaje());
        }
    }

    private void partido(boolean nuevo) {
        String codigo = vista.obligatorio("Código");
        PartidoModelo a = nuevo ? new PartidoModelo(codigo, null, null, null, null, null, null, null) : buscar(servicio.listarPartidosCatalogo(),
                p -> p.getCodigo().equalsIgnoreCase(codigo));
        if (a == null) return;
        String local = vista.obligatorio("Equipo local", a.getEquipoLocal());
        String visita = vista.obligatorio("Equipo visitante", a.getEquipoVisita());
        String fecha = fechaFutura(a.getFecha());
        String estadio = vista.obligatorio("Código de estadio", a.getCodEstadio());
        if (confirmarGuardado()) {
            servicio.guardarPartido(nuevo, codigo, local, visita, fecha, estadio);
            vista.mensaje(servicio.getUltimoMensaje());
        }
    }

    /** Solo se programan partidos que todavía no se juegan. */
    private String fechaFutura(String actual) {
        while (true) {
            String fecha = vista.obligatorio("Fecha y hora (AAAA-MM-DDTHH:MM)", actual);
            try {
                if (LocalDateTime.parse(fecha).isAfter(LocalDateTime.now())) {
                    return fecha;
                }
                vista.mensaje("La fecha del partido debe ser posterior a este momento.");
            } catch (DateTimeParseException ex) {
                vista.mensaje("Escribe la fecha y la hora del partido, por ejemplo 2027-06-11T13:00.");
            }
        }
    }

    private void cliente(boolean nuevo) {
        String cedula = vista.obligatorio("Cédula");
        ClienteModelo a = nuevo ? new ClienteModelo(cedula, null, null, null, null, null, null, null, null) : buscar(servicio.listarClientes(),
                c -> c.getCedula().equals(cedula));
        if (a == null) return;
        String nombre = vista.obligatorio("Nombre", a.getNombre());
        String apellido = vista.obligatorio("Apellido", a.getApellido());
        String fecha = vista.obligatorio("Fecha de nacimiento (AAAA-MM-DD)", a.getFechaNacimiento());
        String genero = vista.genero(a.getGenero());
        String telefono = vista.opcional("Teléfono", a.getTelefono());
        String email = vista.obligatorio("Correo", a.getEmail());
        String rol = vista.obligatorio("Rol (ADMIN/CLIENTE)", nuevo ? "CLIENTE" : a.getRol()).toUpperCase(Locale.ROOT);
        String estado = vista.obligatorio("Estado (ACTIVO/INACTIVO)", nuevo ? "ACTIVO" : a.getEstado())
                .toUpperCase(Locale.ROOT);
        String clave = vista.clave(nuevo ? "Contraseña" : "Contraseña (vacía: conservar)");
        if (confirmarGuardado()) {
            servicio.guardarCliente(nuevo, cedula, nombre, apellido, fecha, genero, telefono, email, rol, estado, clave);
            vista.mensaje(servicio.getUltimoMensaje());
        }
    }
}
