package ec.edu.monster.controladores.wservicios;

import ec.edu.monster.seguridad.ManejadorAutenticacion;
import ec.edu.monster.seguridad.Sesion;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.servicios.ServicioConversion;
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
 * Conversión de monedas con la API Frankfurter (RF-09, ambos roles) y equivalente de los saldos
 * del cliente en otra moneda (RF-10, solo CLIENTE). Monedas en código ISO de 3 letras (USD, PEN,
 * EUR...). Errores: CNV-001 moneda no admitida, EXT-001 servicio de tasas no disponible.
 *
 * @author carlo
 */
@WebService(serviceName = "ConversionWS")
@HandlerChain(file = "Eureka_handler.xml")
public class ConversionWS {

    @Resource
    private WebServiceContext contexto;

    @Inject
    private ServicioConversion servicioConversion;

    @Inject
    private RespuestaMapeador mapeador;

    @WebMethod(operationName = "convertir")
    public RespuestaDto convertir(
            @WebParam(name = "token", header = true) String token,
            @WebParam(name = "importe") BigDecimal importe,
            @WebParam(name = "monedaOrigen") String monedaOrigen,
            @WebParam(name = "monedaDestino") String monedaDestino) throws ExcepcionServicio {
        return mapeador.deConversion(servicioConversion.convertir(sesion(), importe, monedaOrigen, monedaDestino));
    }

    @WebMethod(operationName = "convertirSaldos")
    public RespuestaDto convertirSaldos(
            @WebParam(name = "token", header = true) String token,
            @WebParam(name = "monedaDestino") String monedaDestino) throws ExcepcionServicio {
        return mapeador.deSaldosConvertidos(servicioConversion.convertirSaldos(sesion(), monedaDestino));
    }

    private Sesion sesion() {
        return (Sesion) contexto.getMessageContext().get(ManejadorAutenticacion.PROPIEDAD_SESION);
    }
}
