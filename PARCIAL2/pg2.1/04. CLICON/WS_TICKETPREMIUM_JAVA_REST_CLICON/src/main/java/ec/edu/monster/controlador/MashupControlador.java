package ec.edu.monster.controlador;

import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.RutaModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.VistaConsola;
import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * Mashups públicos: conversión de moneda (Frankfurter) y la mejor ruta en auto hasta un estadio (OSRM). Ambos los
 * consulta el servidor.
 *
 * @author Antonio Revilla
 */
public final class MashupControlador {

    private final ClienteRESTTicketPremium servicio;
    private final VistaConsola vista;

    public MashupControlador(ClienteRESTTicketPremium servicio, VistaConsola vista) {
        this.servicio = servicio;
        this.vista = vista;
    }

    /** Conversor de moneda; importeInicial (el total de la compra) puede ser null. */
    public void conversor(BigDecimal importeInicial) {
        while (true) {
            int opcion = vista.menu("Conversor de moneda (los boletos se cobran en USD)", "Convertir un importe",
                    "Ver monedas disponibles");
            if (opcion == 0) {
                return;
            }
            if (opcion == 2) {
                vista.monedas(servicio.listarMonedas());
                continue;
            }
            BigDecimal importe = importeInicial != null ? importeInicial : vista.decimal("Importe");
            importeInicial = null;
            String origen = moneda("Moneda de origen (Enter = USD)", "USD");
            String destino = moneda("Moneda de destino, ej. MXN, CAD, EUR, COP o PEN (Enter = MXN)", "MXN");
            vista.conversion(servicio.convertirMoneda(importe, origen, destino));
        }
    }

    /** Mapa de estadios y la mejor ruta en auto desde el aeropuerto de la ciudad o desde unas coordenadas. */
    public void rutaEstadio() {
        List<EstadioModelo> estadios = servicio.listarEstadiosMapa();
        vista.estadiosMapa(estadios);
        String codigo = vista.obligatorio("Código del estadio").toUpperCase(Locale.ROOT);
        EstadioModelo estadio = estadios.stream().filter(e -> e.getCodigo().equalsIgnoreCase(codigo)).findFirst()
                .orElse(null);
        BigDecimal latitud;
        BigDecimal longitud;
        int origen = vista.menu("Punto de partida", "Aeropuerto de la ciudad"
                + (estadio != null && estadio.getPuntoPartida() != null ? " (" + estadio.getPuntoPartida() + ")" : ""),
                "Mis coordenadas (latitud y longitud)");
        if (origen == 0) {
            return;
        }
        if (origen == 1) {
            if (estadio == null || estadio.getLatitudPartida() == null) {
                vista.mensaje("Ese estadio no tiene un aeropuerto registrado; ingresa tus coordenadas.");
                return;
            }
            latitud = estadio.getLatitudPartida();
            longitud = estadio.getLongitudPartida();
        } else {
            latitud = vista.coordenada("Latitud (ej. 19.436100)", 90, false);
            longitud = vista.coordenada("Longitud (ej. -99.071900)", 180, false);
        }
        RutaModelo ruta = servicio.calcularRutaEstadio(codigo, latitud, longitud);
        vista.ruta(ruta);
        if (ruta.getAlternativas().isEmpty()) {
            return;
        }
        vista.pasosRuta(ruta, ruta.getIndiceMasRapida());
        while (ruta.getAlternativas().size() > 1) {
            int n = vista.entero("Ver los pasos de otra ruta (1-" + ruta.getAlternativas().size() + ", 0 = salir)",
                    0, ruta.getAlternativas().size());
            if (n == 0) {
                return;
            }
            vista.pasosRuta(ruta, n - 1);
        }
    }

    private String moneda(String etiqueta, String porDefecto) {
        String codigo = vista.texto(etiqueta).toUpperCase(Locale.ROOT);
        return codigo.isEmpty() ? porDefecto : codigo;
    }
}
