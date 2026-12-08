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
import org.w3c.dom.Element;

/**
 * Convierte los elementos XML que se repiten en varias respuestas (cuenta, agencia, código QR,
 * comercio y pago) en objetos del modelo. Los nombres son los del contrato del servidor
 * (README_EUREKABANK_JAVA_BDDNUBE.md, 4.4).
 */
final class MapeoSoap {

    private MapeoSoap() {
    }

    static CuentaModelo cuenta(Element d) {
        return new CuentaModelo(ClienteSoap.texto(d, "codigo"), ClienteSoap.texto(d, "titular"),
                ClienteSoap.texto(d, "moneda"), ClienteSoap.decimal(d, "saldo"), ClienteSoap.texto(d, "estado"),
                ClienteSoap.texto(d, "sucursal"), ClienteSoap.texto(d, "fechaCreacion"));
    }

    static AgenciaModelo agencia(Element a) {
        return new AgenciaModelo(ClienteSoap.texto(a, "codigo"), ClienteSoap.texto(a, "nombre"),
                ClienteSoap.texto(a, "direccion"), ClienteSoap.texto(a, "ciudad"), ClienteSoap.texto(a, "telefono"),
                ClienteSoap.texto(a, "correo"), ClienteSoap.decimal(a, "latitud"), ClienteSoap.decimal(a, "longitud"),
                ClienteSoap.texto(a, "horario"), ClienteSoap.texto(a, "servicios"));
    }

    static CodigoQRModelo qr(Element q) {
        if (q == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el código QR.");
        }
        return new CodigoQRModelo(ClienteSoap.largo(q, "id"), ClienteSoap.largo(q, "idEstablecimiento"),
                ClienteSoap.texto(q, "token"), ClienteSoap.texto(q, "contenido"), ClienteSoap.texto(q, "estado"),
                ClienteSoap.texto(q, "fechaCreacion"), ClienteSoap.texto(q, "fechaExpiracion"),
                ClienteSoap.booleano(q, "expirado"));
    }

    static EstablecimientoModelo establecimiento(Element e) {
        List<CodigoQRModelo> codigos = new ArrayList<>();
        for (Element q : ClienteSoap.lista(e, "codigos", "codigoQR")) {
            codigos.add(qr(q));
        }
        return new EstablecimientoModelo(ClienteSoap.largo(e, "id"), ClienteSoap.texto(e, "nombre"),
                ClienteSoap.texto(e, "ruc"), ClienteSoap.texto(e, "direccion"), ClienteSoap.texto(e, "telefono"),
                ClienteSoap.texto(e, "correo"), ClienteSoap.texto(e, "cuentaReceptora"),
                ClienteSoap.texto(e, "moneda"), ClienteSoap.texto(e, "estado"),
                Collections.unmodifiableList(codigos), ClienteSoap.entero(e, "cobros"),
                ClienteSoap.decimal(e, "totalCobrado"));
    }

    static PagoModelo pago(Element p) {
        if (p == null) {
            throw new ErrorServicioModelo(null, "El servidor no devolvió el comprobante del pago.");
        }
        return new PagoModelo(ClienteSoap.texto(p, "referencia"), ClienteSoap.texto(p, "fechaPago"),
                ClienteSoap.texto(p, "codigoCliente"), ClienteSoap.texto(p, "cliente"),
                ClienteSoap.texto(p, "cuentaOrigen"), ClienteSoap.largo(p, "idEstablecimiento"),
                ClienteSoap.texto(p, "nombreEstablecimiento"), ClienteSoap.texto(p, "cuentaDestino"),
                ClienteSoap.texto(p, "token"), ClienteSoap.decimal(p, "importe"), ClienteSoap.texto(p, "moneda"),
                ClienteSoap.texto(p, "estado"), ClienteSoap.entero(p, "movDebito"), ClienteSoap.entero(p, "movCredito"));
    }

    static List<EstablecimientoModelo> establecimientos(List<Element> elementos) {
        List<EstablecimientoModelo> lista = new ArrayList<>();
        for (Element e : elementos) {
            lista.add(establecimiento(e));
        }
        return Collections.unmodifiableList(lista);
    }

    static List<PagoModelo> pagos(List<Element> elementos) {
        List<PagoModelo> lista = new ArrayList<>();
        for (Element p : elementos) {
            lista.add(pago(p));
        }
        return Collections.unmodifiableList(lista);
    }
}
