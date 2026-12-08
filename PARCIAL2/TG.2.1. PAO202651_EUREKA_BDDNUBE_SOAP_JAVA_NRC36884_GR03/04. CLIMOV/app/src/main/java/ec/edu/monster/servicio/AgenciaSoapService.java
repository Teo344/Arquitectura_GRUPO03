package ec.edu.monster.servicio;

import ec.edu.monster.modelo.AgenciaModelo;
import ec.edu.monster.modelo.AlternativaModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.PasoModelo;
import ec.edu.monster.modelo.PuntoModelo;
import ec.edu.monster.modelo.RutaModelo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.w3c.dom.Element;

/**
 * Acceso al servicio SOAP de agencias (AgenciaWS): RF-11 y RF-12. La ruta la calcula el servidor
 * con OSRM; el celular solo dibuja en el mapa los puntos que devuelve.
 */
public class AgenciaSoapService {

    private static final String SERVICIO = "AgenciaWS";

    private final ClienteSoap cliente;

    public AgenciaSoapService() {
        this(new ClienteSoap());
    }

    public AgenciaSoapService(ClienteSoap cliente) {
        this.cliente = cliente;
    }

    public List<AgenciaModelo> listarAgencias(String token) {
        Element respuesta = cliente.invocar(SERVICIO, "listarAgencias", token, null);
        List<AgenciaModelo> agencias = new ArrayList<>();
        for (Element a : ClienteSoap.lista(respuesta, "agencias", "agencia")) {
            agencias.add(MapeoSoap.agencia(a));
        }
        return Collections.unmodifiableList(agencias);
    }

    public RutaModelo calcularRuta(String token, String codigoAgencia, BigDecimal latitud, BigDecimal longitud) {
        Element respuesta = cliente.invocar(SERVICIO, "calcularRuta", token,
                ClienteSoap.elemento("codigoAgencia", codigoAgencia)
                + ClienteSoap.elemento("latitud", latitud.toPlainString())
                + ClienteSoap.elemento("longitud", longitud.toPlainString()));
        Element r = ClienteSoap.hijo(respuesta, "ruta");
        if (r == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió la ruta.");
        }
        List<AlternativaModelo> alternativas = new ArrayList<>();
        for (Element a : ClienteSoap.lista(r, "alternativas", "alternativa")) {
            List<PuntoModelo> puntos = new ArrayList<>();
            for (Element p : ClienteSoap.lista(a, "puntos", "punto")) {
                puntos.add(new PuntoModelo(ClienteSoap.doble(p, "latitud"), ClienteSoap.doble(p, "longitud")));
            }
            List<PasoModelo> pasos = new ArrayList<>();
            for (Element p : ClienteSoap.lista(a, "pasos", "paso")) {
                pasos.add(new PasoModelo(ClienteSoap.texto(p, "instruccion"), ClienteSoap.doble(p, "distanciaMetros")));
            }
            alternativas.add(new AlternativaModelo(ClienteSoap.doble(a, "distanciaMetros"),
                    ClienteSoap.doble(a, "duracionSegundos"), Collections.unmodifiableList(puntos),
                    Collections.unmodifiableList(pasos)));
        }
        Element agencia = ClienteSoap.hijo(r, "agencia");
        Integer rapida = ClienteSoap.entero(r, "indiceMasRapida");
        Integer corta = ClienteSoap.entero(r, "indiceMasCorta");
        return new RutaModelo(agencia == null ? null : MapeoSoap.agencia(agencia),
                ClienteSoap.decimal(r, "latitudOrigen"), ClienteSoap.decimal(r, "longitudOrigen"),
                ClienteSoap.texto(r, "proveedor"), rapida == null ? 0 : rapida, corta == null ? 0 : corta,
                Collections.unmodifiableList(alternativas));
    }
}
