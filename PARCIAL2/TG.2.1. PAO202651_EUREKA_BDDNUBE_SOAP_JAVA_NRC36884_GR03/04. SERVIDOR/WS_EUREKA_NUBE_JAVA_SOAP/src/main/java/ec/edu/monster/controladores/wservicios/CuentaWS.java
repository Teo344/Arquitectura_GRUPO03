package ec.edu.monster.controladores.wservicios;

import ec.edu.monster.seguridad.ManejadorAutenticacion;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioCuenta;
import ec.edu.monster.vista.RespuestaDto;
import ec.edu.monster.vista.RespuestaMapeador;
import jakarta.annotation.Resource;
import jakarta.inject.Inject;
import jakarta.jws.HandlerChain;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.xml.ws.WebServiceContext;

/**
 * Web Service protegido por ManejadorAutenticacion: consulta de cuenta (RF-03), de movimientos
 * (RF-04) y "mis cuentas" del cliente (RF-08). El parámetro token solo sirve para publicar la
 * cabecera en el WSDL; lo valida el handler, que deja la sesión (con el rol) en el contexto.
 *
 * @author carlo
 */
@WebService(serviceName = "CuentaWS")
@HandlerChain(file = "Eureka_handler.xml")
public class CuentaWS {

    @Resource
    private WebServiceContext contexto;

    @Inject
    private ServicioCuenta servicioCuenta;

    @Inject
    private RespuestaMapeador mapeador;

    @WebMethod(operationName = "consultarCuenta")
    public RespuestaDto consultarCuenta(
            @WebParam(name = "token", header = true) String token,
            @WebParam(name = "cuenta") String cuenta) throws ExcepcionServicio {
        return mapeador.deCuenta(servicioCuenta.consultarCuenta(sesion(), cuenta));
    }

    @WebMethod(operationName = "consultarMovimientos")
    public RespuestaDto consultarMovimientos(
            @WebParam(name = "token", header = true) String token,
            @WebParam(name = "cuenta") String cuenta) throws ExcepcionServicio {
        return mapeador.deMovimientos(servicioCuenta.consultarMovimientos(sesion(), cuenta));
    }

    /** RF-08, solo CLIENTE: sus cuentas y el total por moneda de las activas. */
    @WebMethod(operationName = "listarMisCuentas")
    public RespuestaDto listarMisCuentas(
            @WebParam(name = "token", header = true) String token) throws ExcepcionServicio {
        return mapeador.deMisCuentas(servicioCuenta.listarMisCuentas(sesion()));
    }

    private Sesion sesion() {
        return (Sesion) contexto.getMessageContext().get(ManejadorAutenticacion.PROPIEDAD_SESION);
    }
}
