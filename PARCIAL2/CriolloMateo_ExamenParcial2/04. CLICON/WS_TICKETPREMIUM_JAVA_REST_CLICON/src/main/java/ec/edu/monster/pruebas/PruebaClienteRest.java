package ec.edu.monster.pruebas;

import ec.edu.monster.modelo.Cotizacion;
import ec.edu.monster.modelo.ErrorServicio;
import ec.edu.monster.modelo.ItemCompra;
import ec.edu.monster.modelo.LocalidadFifa;
import ec.edu.monster.modelo.MapaEstadio;
import ec.edu.monster.modelo.PartidoDisponible;
import ec.edu.monster.modelo.ZonaEstadio;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Formato;
import java.util.List;

/**
 * Prueba contra el servidor en marcha: sesión, catálogo, mapa, reserva,
 * cotización en efectivo (12 % de descuento, IVA 15 %) y liberación. No
 * factura, así no deja datos. Ejecutar con: mvn compile exec:java
 * -Dexec.mainClass=ec.edu.monster.pruebas.PruebaClienteRest
 *
 * @author Mateo Criollo
 */
public class PruebaClienteRest {

    public static void main(String[] args) {
        ClienteRESTTicketPremium cliente = new ClienteRESTTicketPremium();
        try {
            cliente.iniciarSesion("x", "y");
            throw new AssertionError("una clave errónea debe fallar");
        } catch (ErrorServicio ex) {
            comprobar("AUTH-001".equals(ex.getCodigo()), "clave errónea → AUTH-001");
        }
        cliente.iniciarSesion("ana@email.com", "Cliente123*");
        comprobar(!cliente.getSesion().esAdmin(), "Ana inicia sesión como CLIENTE");

        List<PartidoDisponible> partidos = cliente.partidosDisponibles();
        comprobar(!partidos.isEmpty(), partidos.size() + " partidos disponibles");
        String partido = partidos.get(0).codigo();
        List<LocalidadFifa> localidades = cliente.localidades(partido);
        MapaEstadio mapa = cliente.mapaEstadio(partido);
        List<ZonaEstadio> zonas = ZonaEstadio.agrupar(mapa, localidades);
        comprobar(zonas.size() == localidades.size(), zonas.size() + " zonas en el mapa de " + partido);

        ZonaEstadio zona = zonas.get(0);
        String asiento = zona.asientos().stream().filter(a -> a.libre()).findFirst().orElseThrow().codigo();
        cliente.reservar(List.of(asiento));
        comprobar(cliente.reservas().stream().anyMatch(r -> r.asientoCodigo().equals(asiento)), "reservado " + asiento);

        Cotizacion c = cliente.cotizar("EFECTIVO", null, List.of(new ItemCompra(asiento, "Invitado")));
        comprobar(c.descuento().compareTo(zona.precio().multiply(new java.math.BigDecimal("0.12"))) == 0,
                "descuento en efectivo " + Formato.dinero(c.descuento()) + ", total " + Formato.dinero(c.total()));
        cliente.liberar(asiento);
        comprobar(cliente.reservas().stream().noneMatch(r -> r.asientoCodigo().equals(asiento)), "liberado " + asiento);
        cliente.cerrarSesion();
        System.out.println("Todas las pruebas pasaron.");
    }

    private static void comprobar(boolean condicion, String descripcion) {
        if (!condicion) {
            throw new AssertionError("FALLÓ: " + descripcion);
        }
        System.out.println("OK  " + descripcion);
    }
}
