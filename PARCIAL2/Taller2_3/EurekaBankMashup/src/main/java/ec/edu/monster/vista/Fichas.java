package ec.edu.monster.vista;

import ec.edu.monster.service.ResultadoTransaccion;
import ec.edu.monster.service.SolicitudTransaccion;
import java.util.List;

/**
 * Filas etiqueta / valor del resumen de confirmación y del comprobante de un depósito o retiro
 * (funciones EL e:resumen y e:comprobante de eureka.tld). La primera fila del comprobante es la
 * destacada: el nuevo saldo.
 */
public final class Fichas {

    private Fichas() {
    }

    public static List<String[]> resumen(SolicitudTransaccion solicitud) {
        return List.of(
                new String[]{"Operación", solicitud.tipo().getNombreVisible()},
                new String[]{"Cuenta", solicitud.cuenta()},
                new String[]{"Importe", solicitud.moneda() + " " + Formato.importe(solicitud.importe())});
    }

    public static List<String[]> comprobante(ResultadoTransaccion resultado) {
        String moneda = resultado.moneda() + " ";
        return List.of(
                new String[]{"Nuevo saldo", moneda + Formato.importe(resultado.saldoNuevo())},
                new String[]{"Operación", resultado.tipo().getNombreVisible()},
                new String[]{"Cuenta", resultado.cuenta()},
                new String[]{"Importe", moneda + Formato.importe(resultado.importe())},
                new String[]{"Saldo anterior", moneda + Formato.importe(resultado.saldoAnterior())},
                new String[]{"Movimiento", "N.º " + resultado.numeroMovimiento()},
                new String[]{"Fecha", Formato.fecha(resultado.fecha())});
    }
}
