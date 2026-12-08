package ec.edu.monster.servicios;

import ec.edu.monster.datos.ComercioDao;
import ec.edu.monster.integracion.GeneradorQR;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.CodigoQR;
import ec.edu.monster.modelo.Establecimiento;
import ec.edu.monster.modelo.Rol;
import ec.edu.monster.seguridad.ServicioAutorizacion;
import ec.edu.monster.seguridad.Sesion;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Administración de comercios y sus códigos QR (RF-13) e imagen del QR (RF-14). Solo el CAJERO.
 * <ul>
 *   <li>Un QR nuevo solo se genera para un comercio ACTIVO (QR-003 si no); su token es un UUID
 *       aleatorio.</li>
 *   <li>La imagen solo se entrega de un QR activo y vigente (QR-002); si no existe, QR-001.</li>
 * </ul>
 *
 * @author carlo
 */
@ApplicationScoped
public class ServicioComercio {

    /** Establecimiento con sus códigos QR. */
    public record EstablecimientoConQR(Establecimiento establecimiento, List<CodigoQR> codigos) {
    }

    private final ComercioDao comercioDao = new ComercioDao();
    private final GeneradorQR generador = new GeneradorQR();
    private final ServicioAutorizacion autorizacion = new ServicioAutorizacion();

    public List<EstablecimientoConQR> listarEstablecimientos(Sesion sesion) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO);
        return Transacciones.consultar(cn -> {
            List<EstablecimientoConQR> lista = new ArrayList<>();
            for (Establecimiento e : comercioDao.listar(cn)) {
                lista.add(new EstablecimientoConQR(e, comercioDao.listarQR(cn, e.id())));
            }
            return lista;
        });
    }

    public CodigoQR generarQR(Sesion sesion, Long idEstablecimiento) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO);
        if (idEstablecimiento == null) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        return Transacciones.enTransaccion(cn -> {
            Establecimiento comercio = comercioDao.buscar(cn, idEstablecimiento)
                    .orElseThrow(() -> new ExcepcionServicio(CodigoError.DATA_001));
            if (!comercio.activo()) {
                throw new ExcepcionServicio(CodigoError.QR_003);
            }
            long id = comercioDao.insertarQR(cn, comercio.id(), UUID.randomUUID().toString());
            return comercioDao.buscarQR(cn, id).orElseThrow();
        });
    }

    /** estado: ACTIVO o INACTIVO. */
    public CodigoQR cambiarEstadoQR(Sesion sesion, Long idQr, String estado) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO);
        String nuevo = estado == null ? "" : estado.trim().toUpperCase(Locale.ROOT);
        if (idQr == null || !(nuevo.equals("ACTIVO") || nuevo.equals("INACTIVO"))) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        return Transacciones.enTransaccion(cn -> {
            if (comercioDao.cambiarEstadoQR(cn, idQr, nuevo) == 0) {
                throw new ExcepcionServicio(CodigoError.QR_001);
            }
            return comercioDao.buscarQR(cn, idQr).orElseThrow();
        });
    }

    /** PNG de 300×300 en base64 con el contenido EUREKABANK|PAY|&lt;token&gt;. */
    public String obtenerImagenQR(Sesion sesion, Long idQr) throws ExcepcionServicio {
        autorizacion.exigir(sesion, Rol.CAJERO);
        if (idQr == null) {
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
        CodigoQR qr = Transacciones.consultar(cn -> comercioDao.buscarQR(cn, idQr))
                .orElseThrow(() -> new ExcepcionServicio(CodigoError.QR_001));
        if (!qr.activo() || qr.expirado()) {
            throw new ExcepcionServicio(CodigoError.QR_002);
        }
        return generador.pngBase64(qr.contenido());
    }
}
