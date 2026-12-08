package ec.edu.monster.servicio;

import ec.edu.monster.modelo.AgenciaModelo;
import ec.edu.monster.modelo.CodigoQRModelo;
import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.modelo.PagoModelo;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.google.gson.JsonObject;
import static ec.edu.monster.servicio.ClienteRest.*;

/**
 * Convierte los objetos JSON que se repiten en varias respuestas (cuenta, agencia, código QR,
 * comercio y pago) en objetos del modelo. Los nombres son los del contrato del servidor
 * (README_EUREKABANK_JAVA_BDDNUBE.md, 4.4).
 */
final class MapeoRest {

    private MapeoRest() {
    }

    static CuentaModelo cuenta(JsonObject d) {
        return new CuentaModelo(ClienteRest.texto(d, "codigo"), ClienteRest.texto(d, "titular"),
                ClienteRest.texto(d, "moneda"), ClienteRest.decimal(d, "saldo"), ClienteRest.texto(d, "estado"),
                ClienteRest.texto(d, "sucursal"), ClienteRest.texto(d, "fechaCreacion"));
    }

    static AgenciaModelo agencia(JsonObject a) {
        return new AgenciaModelo(ClienteRest.texto(a, "codigo"), ClienteRest.texto(a, "nombre"),
                ClienteRest.texto(a, "direccion"), ClienteRest.texto(a, "ciudad"), ClienteRest.texto(a, "telefono"),
                ClienteRest.texto(a, "correo"), ClienteRest.decimal(a, "latitud"), ClienteRest.decimal(a, "longitud"),
                ClienteRest.texto(a, "horario"), ClienteRest.texto(a, "servicios"));
    }

    static CodigoQRModelo qr(JsonObject q) {
        if (q == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el código QR.");
        }
        return new CodigoQRModelo(ClienteRest.largo(q, "id"), ClienteRest.largo(q, "idEstablecimiento"),
                ClienteRest.texto(q, "token"), ClienteRest.texto(q, "contenido"), ClienteRest.texto(q, "estado"),
                ClienteRest.texto(q, "fechaCreacion"), ClienteRest.texto(q, "fechaExpiracion"),
                ClienteRest.booleano(q, "expirado"));
    }

    static EstablecimientoModelo establecimiento(JsonObject e) {
        List<CodigoQRModelo> codigos = new ArrayList<>();
        for (JsonObject q : ClienteRest.lista(e, "codigos")) {
            codigos.add(qr(q));
        }
        return new EstablecimientoModelo(ClienteRest.largo(e, "id"), ClienteRest.texto(e, "nombre"),
                ClienteRest.texto(e, "ruc"), ClienteRest.texto(e, "direccion"), ClienteRest.texto(e, "telefono"),
                ClienteRest.texto(e, "correo"), ClienteRest.texto(e, "cuentaReceptora"),
                ClienteRest.texto(e, "moneda"), ClienteRest.texto(e, "estado"),
                Collections.unmodifiableList(codigos), ClienteRest.entero(e, "cobros"),
                ClienteRest.decimal(e, "totalCobrado"));
    }

    static PagoModelo pago(JsonObject p) {
        if (p == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el comprobante del pago.");
        }
        return new PagoModelo(ClienteRest.texto(p, "referencia"), ClienteRest.texto(p, "fechaPago"),
                ClienteRest.texto(p, "codigoCliente"), ClienteRest.texto(p, "cliente"),
                ClienteRest.texto(p, "cuentaOrigen"), ClienteRest.largo(p, "idEstablecimiento"),
                ClienteRest.texto(p, "nombreEstablecimiento"), ClienteRest.texto(p, "cuentaDestino"),
                ClienteRest.texto(p, "token"), ClienteRest.decimal(p, "importe"), ClienteRest.texto(p, "moneda"),
                ClienteRest.texto(p, "estado"), ClienteRest.entero(p, "movDebito"), ClienteRest.entero(p, "movCredito"));
    }

    static List<EstablecimientoModelo> establecimientos(List<JsonObject> elementos) {
        List<EstablecimientoModelo> lista = new ArrayList<>();
        for (JsonObject e : elementos) {
            lista.add(establecimiento(e));
        }
        return Collections.unmodifiableList(lista);
    }

    static List<PagoModelo> pagos(List<JsonObject> elementos) {
        List<PagoModelo> lista = new ArrayList<>();
        for (JsonObject p : elementos) {
            lista.add(pago(p));
        }
        return Collections.unmodifiableList(lista);
    }
}
