package ec.edu.monster.servicios;

import static ec.edu.monster.servicios.ServicioValidacion.vacio;

import ec.edu.monster.datos.ClienteDao;
import ec.edu.monster.datos.EstadioDao;
import ec.edu.monster.datos.LocalidadDao;
import ec.edu.monster.datos.PaisDao;
import ec.edu.monster.datos.PartidoDao;
import ec.edu.monster.integracion.ClienteFifaRest;
import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Estadio;
import ec.edu.monster.modelo.Localidad;
import ec.edu.monster.modelo.Pais;
import ec.edu.monster.modelo.Partido;
import ec.edu.monster.modelo.Roles;
import ec.edu.monster.vista.Mapeador;
import ec.edu.monster.vista.PartidoDto;
import ec.edu.monster.vista.SolicitudClienteDto;
import ec.edu.monster.vista.SolicitudEstadioDto;
import ec.edu.monster.vista.SolicitudLocalidadDto;
import ec.edu.monster.vista.SolicitudPaisDto;
import ec.edu.monster.vista.SolicitudPartidoDto;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * CRUD de TicketPremium (ADMIN): países, estadios, localidades, partidos y clientes. No se elimina un
 * registro del que dependen otros (REC-003), aunque las FK tengan ON DELETE CASCADE. Crear un partido
 * genera sus asientos con la misma distribución de los datos iniciales. En los métodos guardar, un
 * codigo null crea el registro y otro valor lo actualiza.
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioCatalogo {

    /** Filas y asientos por fila de una localidad. */
    private record Zona(String filas, int porFila) {

        int capacidad() {
            return filas.length() * porFila;
        }
    }

    /** Las localidades de un estadio en el orden de su código: dos palcos y tres tribunas. */
    private static final List<Zona> DISTRIBUCION = List.of(new Zona("A", 10), new Zona("A", 10), new Zona("ABCDE", 14),
            new Zona("ABCDE", 14), new Zona("ABCDE", 14));

    private final PaisDao paisDao = new PaisDao();
    private final EstadioDao estadioDao = new EstadioDao();
    private final LocalidadDao localidadDao = new LocalidadDao();
    private final PartidoDao partidoDao = new PartidoDao();
    private final ClienteDao clienteDao = new ClienteDao();
    private final ServicioValidacion validacion = new ServicioValidacion();

    @Inject
    private ClienteFifaRest fifa;

    // ---------------- Países ----------------

    public List<Pais> paises() {
        return Transaccion.consultar(paisDao::listar);
    }

    public Pais pais(String codigo) {
        String c = validacion.validarCodigo(codigo, 10);
        return Transaccion.consultar(cn -> existente(paisDao.buscar(cn, c)));
    }

    public Pais guardarPais(String codigo, SolicitudPaisDto s) {
        boolean nuevo = codigo == null;
        Pais pais = new Pais(validacion.validarCodigoNuevo(nuevo ? s.codigo : codigo, 10), validacion.validarTexto(s.nombre, 100),
                validacion.validarTextoOpcional(s.continente, 50));
        return guardar(nuevo, cn -> {
            if (nuevo) {
                paisDao.insertar(cn, pais);
            } else {
                exigirActualizado(paisDao.actualizar(cn, pais));
            }
            return paisDao.buscar(cn, pais.codigo());
        });
    }

    public void eliminarPais(String codigo) {
        String c = validacion.validarCodigo(codigo, 10);
        Transaccion.ejecutar(cn -> {
            existente(paisDao.buscar(cn, c));
            rechazarSi(paisDao.tieneEstadios(cn, c), "El país tiene estadios");
            paisDao.eliminar(cn, c);
            return null;
        });
    }

    // ---------------- Estadios ----------------

    public List<Estadio> estadios() {
        return Transaccion.consultar(estadioDao::listar);
    }

    public Estadio estadio(String codigo) {
        String c = validacion.validarCodigo(codigo, 10);
        return Transaccion.consultar(cn -> existente(estadioDao.buscar(cn, c)));
    }

    public Estadio guardarEstadio(String codigo, SolicitudEstadioDto s) {
        boolean nuevo = codigo == null;
        Estadio estadio = new Estadio(validacion.validarCodigoNuevo(nuevo ? s.codigo : codigo, 10), validacion.validarTexto(s.nombre, 100),
                validacion.validarTextoOpcional(s.ciudad, 100), validacion.validarEntero(s.capacidadTotal, 1, 500_000),
                validacion.validarCodigoNuevo(s.paisCodigo, 10), null, null, null);
        return guardar(nuevo, cn -> {
            relacionado(paisDao.buscar(cn, estadio.paisCodigo()), "País " + estadio.paisCodigo());
            if (nuevo) {
                estadioDao.insertar(cn, estadio);
            } else {
                exigirActualizado(estadioDao.actualizar(cn, estadio));
            }
            return estadioDao.buscar(cn, estadio.codigo());
        });
    }

    public void eliminarEstadio(String codigo) {
        String c = validacion.validarCodigo(codigo, 10);
        Transaccion.ejecutar(cn -> {
            existente(estadioDao.buscar(cn, c));
            rechazarSi(estadioDao.tieneDependientes(cn, c), "El estadio tiene localidades o partidos");
            estadioDao.eliminar(cn, c);
            return null;
        });
    }

    // ---------------- Localidades ----------------

    public List<Localidad> localidades(String estadio) {
        String e = vacio(estadio) ? null : validacion.validarCodigo(estadio, 10);
        return Transaccion.consultar(cn -> localidadDao.listar(cn, e));
    }

    public Localidad localidad(String codigo) {
        String c = validacion.validarCodigo(codigo, 10);
        return Transaccion.consultar(cn -> existente(localidadDao.buscar(cn, c)));
    }

    public Localidad guardarLocalidad(String codigo, SolicitudLocalidadDto s) {
        boolean nuevo = codigo == null;
        Localidad localidad = new Localidad(validacion.validarCodigoNuevo(nuevo ? s.codigo : codigo, 10),
                validacion.validarTexto(s.descripcion, 100), validacion.validarEntero(s.capacidad, 1, 500_000),
                validacion.validarImporte(s.precioBase), validacion.validarCodigoNuevo(s.estadioCodigo, 10));
        return guardar(nuevo, cn -> {
            relacionado(estadioDao.buscar(cn, localidad.estadioCodigo()), "Estadio " + localidad.estadioCodigo());
            if (nuevo) {
                localidadDao.insertar(cn, localidad);
            } else {
                Localidad anterior = existente(localidadDao.buscar(cn, localidad.codigo()));
                rechazarSi(!anterior.estadioCodigo().equals(localidad.estadioCodigo()) && localidadDao.tieneAsientos(cn, localidad.codigo()),
                        "La localidad tiene asientos; no puede cambiar de estadio");
                localidadDao.actualizar(cn, localidad);
            }
            return localidadDao.buscar(cn, localidad.codigo());
        });
    }

    public void eliminarLocalidad(String codigo) {
        String c = validacion.validarCodigo(codigo, 10);
        Transaccion.ejecutar(cn -> {
            existente(localidadDao.buscar(cn, c));
            rechazarSi(localidadDao.tieneAsientos(cn, c), "La localidad tiene asientos de partidos");
            localidadDao.eliminar(cn, c);
            return null;
        });
    }

    // ---------------- Partidos ----------------

    public List<Partido> partidos() {
        return Transaccion.consultar(partidoDao::listar);
    }

    /** El partido con su número de asientos. */
    public PartidoDto partido(String codigo) {
        String c = validacion.validarCodigo(codigo, 10);
        return Transaccion.consultar(cn -> {
            PartidoDto dto = Mapeador.partido(existente(partidoDao.buscar(cn, c)));
            dto.asientos = partidoDao.contarAsientos(cn, c);
            return dto;
        });
    }

    /**
     * El código del partido llega hasta 9 caracteres porque forma parte del código de cada asiento
     * (AS-L-PAR-001-1-A10, NVARCHAR(20)). Cambiar de estadio regenera los asientos si el partido
     * todavía no tiene ventas. Al final se sincroniza con la Federación para que quede a la venta.
     */
    public PartidoDto guardarPartido(String codigo, SolicitudPartidoDto s) {
        boolean nuevo = codigo == null;
        Partido partido = new Partido(validacion.validarCodigoNuevo(nuevo ? s.codigo : codigo, 9), validacion.validarTexto(s.equipoLocal, 100),
                validacion.validarTexto(s.equipoVisitante, 100), validacion.validarFechaHora(s.fechaHora),
                validacion.validarCodigoNuevo(s.estadioCodigo, 10), null, null);
        List<Localidad> localidades = guardar(nuevo, cn -> {
            relacionado(estadioDao.buscar(cn, partido.estadioCodigo()), "Estadio " + partido.estadioCodigo());
            List<Localidad> delEstadio = localidadDao.listar(cn, partido.estadioCodigo());
            relacionado(delEstadio.isEmpty() ? null : delEstadio, "El estadio no tiene localidades para generar los asientos");
            if (nuevo) {
                partidoDao.insertar(cn, partido);
                generarAsientos(cn, partido.codigo(), delEstadio);
            } else {
                if (!existente(partidoDao.buscar(cn, partido.codigo())).estadioCodigo().equals(partido.estadioCodigo())) {
                    rechazarSi(partidoDao.tieneVentas(cn, partido.codigo()),
                            "El partido tiene asientos vendidos o reservados; no puede cambiar de estadio");
                    partidoDao.eliminarAsientos(cn, partido.codigo());
                    generarAsientos(cn, partido.codigo(), delEstadio);
                }
                partidoDao.actualizar(cn, partido);
            }
            return delEstadio;
        });
        fifa.sincronizarPartido(partidoFifa(partido, localidades));
        return partido(partido.codigo());
    }

    public void eliminarPartido(String codigo) {
        String c = validacion.validarCodigo(codigo, 10);
        Transaccion.ejecutar(cn -> {
            existente(partidoDao.buscar(cn, c));
            rechazarSi(partidoDao.tieneVentas(cn, c), "El partido tiene asientos vendidos o reservados");
            partidoDao.eliminarAsientos(cn, c);
            partidoDao.eliminar(cn, c);
            return null;
        });
        fifa.eliminarPartido(c);
    }

    private void generarAsientos(Connection cn, String partido, List<Localidad> localidades) throws SQLException {
        for (int k = 0; k < Math.min(localidades.size(), DISTRIBUCION.size()); k++) {
            Zona zona = DISTRIBUCION.get(k);
            for (String fila : zona.filas().split("")) {
                for (int numero = 1; numero <= zona.porFila(); numero++) {
                    String codigo = "AS-L-" + partido + "-" + (k + 1) + "-" + fila + numero;
                    partidoDao.insertarAsiento(cn, codigo, fila, numero, localidades.get(k).codigo(), partido);
                }
            }
        }
    }

    private static Map<String, Object> partidoFifa(Partido partido, List<Localidad> localidades) {
        List<Map<String, Object>> zonas = new ArrayList<>();
        for (int k = 0; k < Math.min(localidades.size(), DISTRIBUCION.size()); k++) {
            zonas.add(Map.of("codigo", "L-" + partido.codigo() + "-" + (k + 1), "descripcion", localidades.get(k).descripcion(),
                    "capacidad", DISTRIBUCION.get(k).capacidad(), "precioBase", localidades.get(k).precioBase()));
        }
        return Map.of("codigo", partido.codigo(), "equipoLocal", partido.equipoLocal(), "equipoVisitante", partido.equipoVisitante(),
                "fechaHora", Mapeador.fecha(partido.fechaHora()), "estadioCodigo", partido.estadioCodigo(), "localidades", zonas);
    }

    // ---------------- Clientes ----------------

    public List<Cliente> clientes() {
        return Transaccion.consultar(clienteDao::listar);
    }

    public Cliente cliente(String cedula) {
        String c = validacion.validarCedula(cedula);
        return Transaccion.consultar(cn -> clienteExistente(clienteDao.buscar(cn, c)));
    }

    public Cliente guardarCliente(String cedula, SolicitudClienteDto s) {
        boolean nuevo = cedula == null;
        LocalDate nacimiento = validacion.validarFecha(s.fechaNacimiento);
        if (nacimiento.isAfter(LocalDate.now()) || nacimiento.getYear() < 1900) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        boolean sinClave = s.clave == null || s.clave.isEmpty();
        if (sinClave ? nuevo : s.clave.length() < 6 || s.clave.length() > 100) {
            throw new ExcepcionServicio(CodigoError.DATA_001, List.of("La contraseña debe tener entre 6 y 100 caracteres"));
        }
        Cliente cliente = new Cliente(validacion.validarCedula(nuevo ? s.cedula : cedula), validacion.validarTexto(s.nombre, 100),
                validacion.validarTexto(s.apellido, 100), nacimiento,
                vacio(s.genero) ? null : validacion.validarOpcion(s.genero, "MASCULINO", "FEMENINO", "OTRO"),
                validacion.validarTelefono(s.telefono), validacion.validarEmail(s.email),
                sinClave ? null : ServicioAutenticacion.hash(s.clave),
                vacio(s.rol) ? Roles.CLIENTE : validacion.validarOpcion(s.rol, Roles.ADMIN, Roles.CLIENTE));
        try {
            return Transaccion.ejecutar(cn -> {
                if (nuevo) {
                    clienteDao.insertar(cn, cliente);
                } else if (clienteDao.actualizar(cn, cliente) == 0) {
                    throw new ExcepcionServicio(CodigoError.CLI_001);
                }
                return clienteDao.buscar(cn, cliente.cedula());
            });
        } catch (Transaccion.ExcepcionDuplicado e) {
            throw new ExcepcionServicio(CodigoError.CLI_002);
        }
    }

    public void eliminarCliente(String cedula, String cedulaSesion) {
        String c = validacion.validarCedula(cedula);
        rechazarSi(c.equals(cedulaSesion), "No puede eliminar su propio usuario");
        Transaccion.ejecutar(cn -> {
            clienteExistente(clienteDao.buscar(cn, c));
            rechazarSi(clienteDao.tieneFacturas(cn, c), "El cliente tiene facturas o asientos reservados");
            clienteDao.eliminar(cn, c);
            return null;
        });
    }

    // ---------------- Reglas comunes ----------------

    /** Inserta o actualiza en una transacción; una clave repetida al crear responde REC-002. */
    private static <T> T guardar(boolean nuevo, Transaccion.Trabajo<T> trabajo) {
        try {
            return Transaccion.ejecutar(trabajo);
        } catch (Transaccion.ExcepcionDuplicado e) {
            throw new ExcepcionServicio(nuevo ? CodigoError.REC_002 : CodigoError.SYS_001);
        }
    }

    private static <T> T existente(T registro) {
        if (registro == null) {
            throw new ExcepcionServicio(CodigoError.REC_001);
        }
        return registro;
    }

    private static Cliente clienteExistente(Cliente cliente) {
        if (cliente == null) {
            throw new ExcepcionServicio(CodigoError.CLI_001);
        }
        return cliente;
    }

    private static void exigirActualizado(int filas) {
        if (filas == 0) {
            throw new ExcepcionServicio(CodigoError.REC_001);
        }
    }

    private static void relacionado(Object registro, String detalle) {
        if (registro == null) {
            throw new ExcepcionServicio(CodigoError.REC_004, List.of(detalle));
        }
    }

    private static void rechazarSi(boolean dependiente, String detalle) {
        if (dependiente) {
            throw new ExcepcionServicio(CodigoError.REC_003, List.of(detalle));
        }
    }
}
