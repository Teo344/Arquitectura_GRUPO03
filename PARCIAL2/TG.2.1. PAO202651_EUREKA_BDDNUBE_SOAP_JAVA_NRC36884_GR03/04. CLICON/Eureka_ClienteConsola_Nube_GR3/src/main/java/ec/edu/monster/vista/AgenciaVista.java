package ec.edu.monster.vista;

import ec.edu.monster.controlador.AgenciaControlador;
import ec.edu.monster.controlador.AgenciaControlador.PuntoConocido;
import ec.edu.monster.modelo.AgenciaModelo;
import ec.edu.monster.modelo.RutaModelo;
import ec.edu.monster.util.EntradaUtil;
import java.math.BigDecimal;
import java.util.List;

/**
 * Agencias (RF-11) como tabla y ruta hasta una de ellas (RF-12). La consola no dibuja mapas: el
 * origen se elige de una lista de puntos conocidos de Quito o se escribe (latitud y longitud), y
 * la ruta se muestra con sus alternativas (distancia y duración), cuál es la más rápida y la más
 * corta, y los pasos en español.
 */
public class AgenciaVista {

    private final MensajesVista mensajes = new MensajesVista();
    private final AgenciaControlador controlador;

    public AgenciaVista(AgenciaControlador controlador) {
        this.controlador = controlador;
    }

    public void agencias() {
        mensajes.mostrarTitulo("AGENCIAS EUREKABANK EN QUITO");
        List<AgenciaModelo> agencias = controlador.listarAgencias();
        if (agencias.isEmpty()) {
            mensajes.mostrarMensaje("No hay agencias disponibles.");
            return;
        }
        String formato = "%-7s  %-30s  %-38s  %-12s";
        String encabezado = String.format(formato, "Codigo", "Agencia", "Direccion", "Telefono");
        mensajes.mostrarMensaje(encabezado);
        mensajes.mostrarMensaje("-".repeat(encabezado.length()));
        for (AgenciaModelo a : agencias) {
            mensajes.mostrarMensaje(String.format(formato, a.codigo(), recortar(a.nombre(), 30),
                    recortar(a.direccion(), 38), a.telefono() == null ? "" : a.telefono()));
            mensajes.mostrarMensaje("         Horario: " + a.horario() + "  |  " + a.servicios());
        }
        if (EntradaUtil.leerConfirmacion("Calcular la ruta a una agencia?")) {
            ruta();
        }
    }

    private void ruta() {
        String codigo = EntradaUtil.leerTextoNoVacio("Codigo de la agencia (por ejemplo AGE001): ");
        mensajes.mostrarMensaje("Punto de partida:");
        for (int i = 0; i < AgenciaControlador.PUNTOS_QUITO.size(); i++) {
            mensajes.mostrarMensaje("  " + (i + 1) + ". " + AgenciaControlador.PUNTOS_QUITO.get(i).nombre());
        }
        mensajes.mostrarMensaje("  0. Escribir latitud y longitud");
        int opcion = EntradaUtil.leerEntero("Opcion: ");
        BigDecimal latitud;
        BigDecimal longitud;
        if (opcion >= 1 && opcion <= AgenciaControlador.PUNTOS_QUITO.size()) {
            PuntoConocido punto = AgenciaControlador.PUNTOS_QUITO.get(opcion - 1);
            latitud = punto.latitud();
            longitud = punto.longitud();
        } else {
            latitud = EntradaUtil.leerImporte("Latitud  (por ejemplo -0.1807) : ");
            longitud = EntradaUtil.leerImporte("Longitud (por ejemplo -78.4844): ");
        }
        mensajes.mostrarMensaje("Calculando la ruta en el servidor (OSRM)...");
        RutaModelo ruta = controlador.calcularRuta(codigo, latitud, longitud);

        mensajes.mostrarRecuadro(List.of("Destino : " + ruta.agencia().nombre(),
                "Direccion: " + ruta.agencia().direccion(), "Fuente  : " + ruta.proveedor()));
        String formato = "%-3s  %10s  %10s  %s";
        mensajes.mostrarMensaje(String.format(formato, "N.", "Distancia", "Duracion", ""));
        for (int i = 0; i < ruta.alternativas().size(); i++) {
            RutaModelo.Alternativa a = ruta.alternativas().get(i);
            String marca = (i == ruta.indiceMasRapida() ? "MAS RAPIDA " : "") + (i == ruta.indiceMasCorta() ? "MAS CORTA" : "");
            mensajes.mostrarMensaje(String.format(formato, i + 1, kilometros(a.distanciaMetros()),
                    minutos(a.duracionSegundos()), marca));
        }
        mensajes.mostrarMensaje("Criterio: 1. Mas rapida   2. Mas corta");
        int criterio = EntradaUtil.leerEntero("Opcion: ");
        int elegida = criterio == 2 ? ruta.indiceMasCorta() : ruta.indiceMasRapida();
        RutaModelo.Alternativa alternativa = ruta.alternativas().get(elegida);
        mensajes.mostrarTitulo("INDICACIONES (" + kilometros(alternativa.distanciaMetros()) + ", "
                + minutos(alternativa.duracionSegundos()) + ")");
        int n = 1;
        for (RutaModelo.Paso paso : alternativa.pasos()) {
            mensajes.mostrarMensaje(String.format("%3d. %s (%s)", n++, paso.instruccion(), metros(paso.distanciaMetros())));
        }
    }

    private static String kilometros(double metros) {
        return String.format(java.util.Locale.US, "%.1f km", metros / 1000);
    }

    private static String minutos(double segundos) {
        return String.format(java.util.Locale.US, "%.0f min", Math.ceil(segundos / 60));
    }

    private static String metros(double metros) {
        return metros >= 1000 ? kilometros(metros) : String.format(java.util.Locale.US, "%.0f m", metros);
    }

    private static String recortar(String texto, int maximo) {
        return texto == null ? "" : texto.length() <= maximo ? texto : texto.substring(0, maximo - 1) + ".";
    }
}
