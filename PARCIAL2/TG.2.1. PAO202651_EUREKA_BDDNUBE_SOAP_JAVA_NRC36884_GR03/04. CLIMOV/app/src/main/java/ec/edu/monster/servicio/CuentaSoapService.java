package ec.edu.monster.servicio;

import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.MisCuentasModelo;
import ec.edu.monster.modelo.MovimientoModelo;
import ec.edu.monster.modelo.TotalMonedaModelo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.w3c.dom.Element;

/** Acceso al servicio SOAP protegido de consultas (CuentaWS): RF-03, RF-04 y RF-08. */
public class CuentaSoapService {

    private static final String SERVICIO = "CuentaWS";

    private final ClienteSoap cliente;

    public CuentaSoapService() {
        this(new ClienteSoap());
    }

    public CuentaSoapService(ClienteSoap cliente) {
        this.cliente = cliente;
    }

    public CuentaModelo consultarCuenta(String token, String cuenta) {
        Element respuesta = cliente.invocar(SERVICIO, "consultarCuenta", token,
                ClienteSoap.elemento("cuenta", cuenta));
        Element datos = ClienteSoap.hijo(respuesta, "cuenta");
        if (datos == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió los datos de la cuenta.");
        }
        return MapeoSoap.cuenta(datos);
    }

    /** Una cuenta sin movimientos devuelve una lista vacía. */
    public List<MovimientoModelo> consultarMovimientos(String token, String cuenta) {
        Element respuesta = cliente.invocar(SERVICIO, "consultarMovimientos", token,
                ClienteSoap.elemento("cuenta", cuenta));

        List<MovimientoModelo> movimientos = new ArrayList<>();
        for (Element elemento : ClienteSoap.hijos(ClienteSoap.hijo(respuesta, "movimientos"), "movimiento")) {
            Integer numero = ClienteSoap.entero(elemento, "numero");
            movimientos.add(new MovimientoModelo(numero == null ? 0 : numero,
                    ClienteSoap.texto(elemento, "fecha"), ClienteSoap.texto(elemento, "tipo"),
                    ClienteSoap.texto(elemento, "accion"), ClienteSoap.decimal(elemento, "importe"),
                    ClienteSoap.texto(elemento, "cuentaReferencia")));
        }
        return Collections.unmodifiableList(movimientos);
    }

    /** RF-08 (cliente): sus cuentas y el total por moneda de las activas. */
    public MisCuentasModelo listarMisCuentas(String token) {
        Element respuesta = cliente.invocar(SERVICIO, "listarMisCuentas", token, null);
        List<CuentaModelo> cuentas = new ArrayList<>();
        for (Element elemento : ClienteSoap.lista(respuesta, "cuentas", "cuenta")) {
            cuentas.add(MapeoSoap.cuenta(elemento));
        }
        List<TotalMonedaModelo> totales = new ArrayList<>();
        for (Element elemento : ClienteSoap.lista(respuesta, "totales", "totalMoneda")) {
            totales.add(new TotalMonedaModelo(ClienteSoap.texto(elemento, "moneda"),
                    ClienteSoap.decimal(elemento, "total")));
        }
        return new MisCuentasModelo(Collections.unmodifiableList(cuentas), Collections.unmodifiableList(totales));
    }
}
