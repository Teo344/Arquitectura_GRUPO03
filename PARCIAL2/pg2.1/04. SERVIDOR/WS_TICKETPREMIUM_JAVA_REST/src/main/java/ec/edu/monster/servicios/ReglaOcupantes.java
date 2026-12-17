package ec.edu.monster.servicios;

import ec.edu.monster.datos.FacturaDao;
import ec.edu.monster.modelo.Cliente;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.modelo.ItemCarrito;
import ec.edu.monster.modelo.Partido;
import ec.edu.monster.vista.OcupanteDto;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Una persona no ocupa dos asientos a la vez: en una compra se pueden facturar varios asientos, pero
 * cada cédula es ocupante de uno solo por partido (o entre partidos que se juegan a la misma hora).
 * Cuentan la compra actual y las facturas PAGADA y PENDIENTE_QR; las ANULADA no.
 *
 * @author carlo
 */
class ReglaOcupantes {

    /** Una persona a una hora: solo puede haber un asiento. */
    private record Presencia(String cedula, LocalDateTime fechaHora) {
    }

    private final FacturaDao facturaDao = new FacturaDao();

    /** El ocupante de cada asiento del carrito: el indicado o, si falta, el comprador. */
    static Map<String, OcupanteDto> completar(List<ItemCarrito> items, Map<String, OcupanteDto> indicados, Cliente comprador) {
        Map<String, OcupanteDto> ocupantes = new HashMap<>();
        for (ItemCarrito item : items) {
            String asiento = item.asiento().codigo();
            OcupanteDto ocupante = indicados.get(asiento);
            if (ocupante == null) {
                ocupante = new OcupanteDto();
                ocupante.asiento = asiento;
                ocupante.nombre = comprador.nombreCompleto();
                ocupante.cedula = comprador.cedula();
            }
            ocupantes.put(asiento, ocupante);
        }
        return ocupantes;
    }

    /** Responde FAC-007 si alguien queda con dos asientos a la vez. */
    void exigir(Connection cn, List<ItemCarrito> items, Map<String, OcupanteDto> ocupantes) throws SQLException {
        Map<Presencia, List<ItemCarrito>> presencias = items.stream().collect(Collectors.groupingBy(
                i -> new Presencia(ocupantes.get(i.asiento().codigo()).cedula, i.partido().fechaHora()), LinkedHashMap::new,
                Collectors.toList()));
        List<String> detalles = new ArrayList<>();
        for (Map.Entry<Presencia, List<ItemCarrito>> e : presencias.entrySet()) {
            String cedula = e.getKey().cedula();
            List<ItemCarrito> asientos = e.getValue();
            if (asientos.size() > 1) {
                detalles.add("La cédula " + cedula + " está en " + asientos.size() + " asientos de esta compra: "
                        + asientos.stream().map(ReglaOcupantes::describir).collect(Collectors.joining(", ")));
            }
            for (Partido ocupado : facturaDao.partidosDelOcupante(cn, cedula, e.getKey().fechaHora())) {
                boolean mismoPartido = asientos.stream().anyMatch(i -> i.partido().codigo().equals(ocupado.codigo()));
                detalles.add("La cédula " + cedula + " ya tiene un asiento en " + ocupado.equipos()
                        + (mismoPartido ? "" : ", que se juega a la misma hora"));
            }
        }
        if (!detalles.isEmpty()) {
            detalles.add("Indique un ocupante distinto para cada asiento; los que no tienen quedan a nombre del comprador");
            throw new ExcepcionServicio(CodigoError.FAC_007, detalles);
        }
    }

    /**
     * La misma comprobación al guardar la factura, con las cédulas bloqueadas hasta el fin de la
     * transacción: si dos compras simultáneas asignan a la misma persona, solo una se completa.
     * Va antes de escribir la factura; si no, cada compra esperaría a la otra (deadlock).
     */
    void exigirBloqueando(Connection cn, List<ItemCarrito> items, Map<String, OcupanteDto> ocupantes) throws SQLException {
        // Siempre en el mismo orden, para que dos compras no se bloqueen entre sí
        for (String cedula : ocupantes.values().stream().map(o -> o.cedula).distinct().sorted().toList()) {
            facturaDao.bloquearOcupante(cn, cedula);
        }
        exigir(cn, items, ocupantes);
    }

    private static String describir(ItemCarrito item) {
        return item.asiento().fila() + item.asiento().numero() + " de " + item.partido().equipos();
    }
}
