package ec.edu.monster.controladores.wservicios;

import ec.edu.monster.seguridad.ManejadorAutenticacion;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioAgencia;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.RespuestaMapeador;
import jakarta.annotation.Resource;
import jakarta.inject.Inject;
import jakarta.jws.HandlerChain;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.xml.ws.WebServiceContext;
import java.math.BigDecimal;

/**
 * Agencias activas (RF-11) y ruta desde la ubicación del cliente hasta una agencia (RF-12), las
 * dos para ambos roles. La ruta la calcula el servidor con OSRM y devuelve las alternativas, la
 * más rápida, la más corta y los pasos en español. Errores: AGE-001, EXT-002, DATA-001.
 *
 * @author carlo
 */
@WebService(serviceName = "AgenciaWS")
@HandlerChain(file = "Eureka_handler.xml")
public class AgenciaWS {

    @Resource
    private WebServiceContext contexto;

    @Inject
    private ServicioAgencia servicioAgencia;

    @Inject
    private RespuestaMapeador mapeador;

    @WebMethod(operationName = "listarAgencias")
    public RespuestaDto listarAgencias(
            @WebParam(name = "token", header = true) String token) throws ExcepcionServicio {
        return mapeador.deAgencias(servicioAgencia.listarAgencias(sesion()));
    }

    @WebMethod(operationName = "calcularRuta")
    public RespuestaDto calcularRuta(
            @WebParam(name = "token", header = true) String token,
            @WebParam(name = "codigoAgencia") String codigoAgencia,
            @WebParam(name = "latitud") BigDecimal latitud,
            @WebParam(name = "longitud") BigDecimal longitud) throws ExcepcionServicio {
        return mapeador.deRuta(servicioAgencia.calcularRuta(sesion(), codigoAgencia, latitud, longitud));
    }

    private Sesion sesion() {
        return (Sesion) contexto.getMessageContext().get(ManejadorAutenticacion.PROPIEDAD_SESION);
    }
}
