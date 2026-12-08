package ec.edu.monster.servicio;

import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.MisCuentasModelo;
import ec.edu.monster.modelo.MovimientoModelo;
import ec.edu.monster.modelo.TotalMonedaModelo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.google.gson.JsonObject;
import static ec.edu.monster.servicio.ClienteRest.*;

/** Acceso al servicio REST protegido de consultas (CuentaWS): RF-03, RF-04 y RF-08. */
public class CuentaRestService {


    private final ClienteRest cliente;

    public CuentaRestService() {
        this(new ClienteRest());
    }

    public CuentaRestService(ClienteRest cliente) {
        this.cliente = cliente;
    }

    public CuentaModelo consultarCuenta(String token, String cuenta) {
        JsonObject respuesta = cliente.solicitar("GET", "/cuentas/" + cod(cuenta), token, null);
        JsonObject datos = ClienteRest.hijo(respuesta, "cuenta");
        if (datos == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió los datos de la cuenta.");
        }
        return MapeoRest.cuenta(datos);
    }

    /** Una cuenta sin movimientos devuelve una lista vacía. */
    public List<MovimientoModelo> consultarMovimientos(String token, String cuenta) {
        JsonObject respuesta = cliente.solicitar("GET", "/cuentas/" + cod(cuenta) + "/movimientos", token, null);

        List<MovimientoModelo> movimientos = new ArrayList<>();
        for (JsonObject elemento : ClienteRest.lista(respuesta, "movimientos")) {
            Integer numero = ClienteRest.entero(elemento, "numero");
            movimientos.add(new MovimientoModelo(numero == null ? 0 : numero,
                    ClienteRest.texto(elemento, "fecha"), ClienteRest.texto(elemento, "tipo"),
                    ClienteRest.texto(elemento, "accion"), ClienteRest.decimal(elemento, "importe"),
                    ClienteRest.texto(elemento, "cuentaReferencia")));
        }
        return Collections.unmodifiableList(movimientos);
    }

    /** RF-08 (cliente): sus cuentas y el total por moneda de las activas. */
    public MisCuentasModelo listarMisCuentas(String token) {
        JsonObject respuesta = cliente.solicitar("GET", "/cuentas/mias", token, null);
        List<CuentaModelo> cuentas = new ArrayList<>();
        for (JsonObject elemento : ClienteRest.lista(respuesta, "cuentas")) {
            cuentas.add(MapeoRest.cuenta(elemento));
        }
        List<TotalMonedaModelo> totales = new ArrayList<>();
        for (JsonObject elemento : ClienteRest.lista(respuesta, "totales")) {
            totales.add(new TotalMonedaModelo(ClienteRest.texto(elemento, "moneda"),
                    ClienteRest.decimal(elemento, "total")));
        }
        return new MisCuentasModelo(Collections.unmodifiableList(cuentas), Collections.unmodifiableList(totales));
    }
}
