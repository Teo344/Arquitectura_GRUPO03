package ec.edu.monster.servicios;

import ec.edu.monster.datos.ConexionBD;
import ec.edu.monster.datos.CrudDao;
import ec.edu.monster.modelo.CodigoError;
import java.util.List;

/**
 * Lógica del CRUD de un catálogo: valida la entrada y ejecuta cada operación
 * en una transacción. Clave repetida, registro en uso o referencia inexistente
 * los informa ConexionBD (REG-002, REG-003, REG-004).
 *
 * @param <T> la entidad del catálogo
 * @author Mateo Criollo
 */
public class ServicioCrud<T> {

    /**
     * Valida y normaliza una entidad; nuevo indica si es para crear.
     */
    @FunctionalInterface
    public interface Validador<T> {

        T validar(T entidad, boolean nuevo) throws ExcepcionServicio;
    }

    private final ConexionBD bd = ConexionBD.getInstancia();
    private final CrudDao<T> dao;
    private final Validador<T> validador;

    public ServicioCrud(CrudDao<T> dao, Validador<T> validador) {
        this.dao = dao;
        this.validador = validador;
    }

    public List<T> listar() throws ExcepcionServicio {
        return bd.transaccion(dao::listar);
    }

    public T buscar(String codigo) throws ExcepcionServicio {
        return bd.transaccion(cn -> dao.buscar(cn, codigo).orElseThrow(() -> new ExcepcionServicio(CodigoError.REG_001)));
    }

    public T crear(T entidad) throws ExcepcionServicio {
        T valida = validador.validar(ServicioValidacion.requerido(entidad, "cuerpo"), true);
        bd.transaccion(cn -> {
            dao.crear(cn, valida);
            return null;
        });
        return buscar(dao.clave(valida));
    }

    /**
     * El código de la ruta manda: si el cuerpo trae otro, se rechaza.
     */
    public T actualizar(String codigo, T entidad) throws ExcepcionServicio {
        T valida = validador.validar(ServicioValidacion.requerido(entidad, "cuerpo"), false);
        if (!dao.clave(valida).equals(codigo)) {
            throw new ExcepcionServicio(CodigoError.DATA_001, "El código del cuerpo no coincide con el de la ruta");
        }
        bd.transaccion(cn -> {
            if (!dao.actualizar(cn, valida)) {
                throw new ExcepcionServicio(CodigoError.REG_001);
            }
            return null;
        });
        return buscar(codigo);
    }

    public void eliminar(String codigo) throws ExcepcionServicio {
        bd.transaccion(cn -> {
            if (!dao.eliminar(cn, codigo)) {
                throw new ExcepcionServicio(CodigoError.REG_001);
            }
            return null;
        });
    }
}
