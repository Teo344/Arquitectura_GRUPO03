package ec.edu.monster.integracion;

import ec.edu.monster.servicios.ExcepcionServicio;
import java.util.List;

/**
 * Error de negocio de la Federación o del Banco (FIFA-003, CRE-001, QR-003...): llega al cliente con
 * su mismo código, mensaje, estado HTTP y detalles.
 *
 * @author carlo
 */
public class ExcepcionRemota extends ExcepcionServicio {

    public ExcepcionRemota(String codigo, String mensaje, int estadoHttp, List<String> detalles) {
        super(codigo, mensaje, estadoHttp, detalles);
    }
}
