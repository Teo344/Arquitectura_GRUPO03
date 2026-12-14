package ec.edu.monster.servicios;

import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.Estadio;
import ec.edu.monster.modelo.Localidad;
import ec.edu.monster.modelo.Partido;
import ec.edu.monster.modelo.Pais;
import static ec.edu.monster.servicios.ServicioValidacion.cedula;
import static ec.edu.monster.servicios.ServicioValidacion.codigo;
import static ec.edu.monster.servicios.ServicioValidacion.opcional;
import static ec.edu.monster.servicios.ServicioValidacion.positivo;
import static ec.edu.monster.servicios.ServicioValidacion.requerido;
import static ec.edu.monster.servicios.ServicioValidacion.texto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Reglas de cada catálogo (las de la tabla: tamaños, CHECK y valores
 * permitidos), para responder 400 con un mensaje claro antes de ir a la base.
 *
 * @author Mateo Criollo
 */
public final class ValidadorCatalogo {

    private static final Set<String> GENEROS = Set.of("MASCULINO", "FEMENINO");
    private static final Set<String> ROLES = Set.of("ADMIN", "CLIENTE");

    private ValidadorCatalogo() {
    }

    public static Pais pais(Pais p, boolean nuevo) throws ExcepcionServicio {
        return new Pais(codigo(p.codigo(), "código", 10), texto(p.nombre(), "nombre", 100),
                opcional(p.continente(), "continente", 50));
    }

    public static Estadio estadio(Estadio e, boolean nuevo) throws ExcepcionServicio {
        return new Estadio(codigo(e.codigo(), "código", 10), texto(e.nombre(), "nombre", 100),
                opcional(e.ciudad(), "ciudad", 100), positivo(e.capacidadTotal(), "capacidadTotal"),
                codigo(e.paisCodigo(), "paisCodigo", 10), coordenada(e.latitud(), 90, "latitud"),
                coordenada(e.longitud(), 180, "longitud"));
    }

    public static Localidad localidad(Localidad l, boolean nuevo) throws ExcepcionServicio {
        return new Localidad(codigo(l.codigo(), "código", 10), opcional(l.descripcion(), "descripción", 100),
                positivo(l.capacidad(), "capacidad"), positivo(l.precioBase(), "precioBase"),
                codigo(l.estadioCodigo(), "estadioCodigo", 10));
    }

    public static Partido partido(Partido p, boolean nuevo) throws ExcepcionServicio {
        return new Partido(codigo(p.codigo(), "código", 10), texto(p.equipoLocal(), "equipoLocal", 100),
                texto(p.equipoVisitante(), "equipoVisitante", 100), requerido(p.fechaHora(), "fechaHora"),
                codigo(p.estadioCodigo(), "estadioCodigo", 10));
    }

    /**
     * Al crear la clave es obligatoria; al actualizar, opcional. Se devuelve
     * convertida en hash BCrypt, que es lo que guarda ClienteDao.
     */
    public static Cliente cliente(Cliente c, boolean nuevo) throws ExcepcionServicio {
        LocalDate nacimiento = requerido(c.fechaNacimiento(), "fechaNacimiento");
        if (!nacimiento.isBefore(LocalDate.now())) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "La fecha de nacimiento debe ser anterior a hoy");
        }
        String email = opcional(c.email(), "email", 200);
        if (email != null && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "El correo no es válido");
        }
        String clave = nuevo ? texto(c.clave(), "clave", 72) : opcional(c.clave(), "clave", 72);
        if (clave != null && clave.length() < 8) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "La clave debe tener al menos 8 caracteres");
        }
        return new Cliente(cedula(c.cedula()), texto(c.nombre(), "nombre", 100), texto(c.apellido(), "apellido", 100),
                nacimiento, valor(c.genero(), GENEROS, "genero"), opcional(c.telefono(), "telefono", 20), email,
                c.rol() == null ? "CLIENTE" : valor(c.rol(), ROLES, "rol"),
                clave == null ? null : BCrypt.hashpw(clave, BCrypt.gensalt(10)));
    }

    private static String valor(String valor, Set<String> permitidos, String campo) throws ExcepcionServicio {
        String v = valor == null ? null : valor.trim().toUpperCase();
        if (!permitidos.contains(v)) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "El campo " + campo + " debe ser uno de " + permitidos);
        }
        return v;
    }

    private static BigDecimal coordenada(BigDecimal valor, int limite, String campo) throws ExcepcionServicio {
        if (valor != null && valor.abs().compareTo(BigDecimal.valueOf(limite)) > 0) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "La " + campo + " está fuera de rango");
        }
        return valor;
    }
}
