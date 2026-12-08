package ec.edu.monster.vista;

import ec.edu.monster.modelo.AgenciaModelo;
import ec.edu.monster.modelo.AlternativaModelo;
import ec.edu.monster.modelo.PuntoModelo;
import ec.edu.monster.modelo.RutaModelo;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
import java.util.List;

/**
 * Datos del mapa de agencias (RF-11, RF-12) en JSON para js/mapa.js: las agencias con sus
 * coordenadas y, si se calculó, la ruta que devolvió el servidor (las líneas de cada alternativa,
 * cuál es la más rápida, la más corta y la elegida). El navegador solo dibuja estos datos sobre
 * los mosaicos de OpenStreetMap; no llama a OSRM. La JSP lo usa como ${e:datosMapa(...)}.
 */
public final class Mapa {

    private Mapa() {
    }

    public static String datosMapa(List<AgenciaModelo> agencias, RutaModelo ruta, int elegida) {
        JsonArrayBuilder listaAgencias = Json.createArrayBuilder();
        if (agencias != null) {
            for (AgenciaModelo agencia : agencias) {
                if (agencia.getLatitud() == null || agencia.getLongitud() == null) {
                    continue;
                }
                listaAgencias.add(Json.createObjectBuilder()
                        .add("codigo", Formato.valorO(agencia.getCodigo()))
                        .add("nombre", Formato.valorO(agencia.getNombre()))
                        .add("direccion", Formato.valorO(agencia.getDireccion()))
                        .add("lat", agencia.getLatitud())
                        .add("lon", agencia.getLongitud()));
            }
        }
        JsonObjectBuilder datos = Json.createObjectBuilder().add("agencias", listaAgencias);
        if (ruta != null) {
            JsonArrayBuilder alternativas = Json.createArrayBuilder();
            List<AlternativaModelo> lista = ruta.getAlternativas();
            for (int i = 0; i < lista.size(); i++) {
                JsonArrayBuilder puntos = Json.createArrayBuilder();
                for (PuntoModelo punto : lista.get(i).getPuntos()) {
                    puntos.add(Json.createArrayBuilder().add(punto.getLatitud()).add(punto.getLongitud()));
                }
                alternativas.add(Json.createObjectBuilder()
                        .add("puntos", puntos)
                        .add("rapida", i == ruta.getIndiceMasRapida())
                        .add("corta", i == ruta.getIndiceMasCorta()));
            }
            JsonObjectBuilder datosRuta = Json.createObjectBuilder()
                    .add("alternativas", alternativas)
                    .add("elegida", elegida);
            if (ruta.getAgencia() != null) {
                datosRuta.add("agencia", Formato.valorO(ruta.getAgencia().getCodigo()));
            }
            datos.add("ruta", datosRuta);
            if (ruta.getLatitudOrigen() != null && ruta.getLongitudOrigen() != null) {
                datos.add("origen", Json.createObjectBuilder()
                        .add("lat", ruta.getLatitudOrigen())
                        .add("lon", ruta.getLongitudOrigen()));
            }
        }
        // Va dentro de un <script type="application/json">: "</" no puede cerrar la etiqueta
        return datos.build().toString().replace("</", "<\\/");
    }
}
