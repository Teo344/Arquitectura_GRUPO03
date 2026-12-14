package ec.edu.monster.controlador;

import com.google.gson.JsonObject;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Campos de cada catálogo del CRUD (el primero es el código), los mismos del
 * cliente web, y la conversión del formulario al JSON que espera el servidor.
 *
 * @author Mateo Criollo
 */
public final class CatalogosAdmin {

    /** tipo: texto, numero, fecha (aaaa-mm-dd), fechaHora (aaaa-mm-ddThh:mm) o clave. */
    public record Campo(String nombre, String etiqueta, String tipo) {
    }

    public static final Map<String, List<Campo>> CATALOGOS = new LinkedHashMap<>();

    static {
        CATALOGOS.put("paises", List.of(new Campo("codigo", "Código", "texto"), new Campo("nombre", "Nombre", "texto"),
                new Campo("continente", "Continente", "texto")));
        CATALOGOS.put("estadios", List.of(new Campo("codigo", "Código", "texto"), new Campo("nombre", "Nombre", "texto"),
                new Campo("ciudad", "Ciudad", "texto"), new Campo("capacidadTotal", "Capacidad", "numero"),
                new Campo("paisCodigo", "País", "texto"), new Campo("latitud", "Latitud", "numero"),
                new Campo("longitud", "Longitud", "numero")));
        CATALOGOS.put("localidades", List.of(new Campo("codigo", "Código", "texto"),
                new Campo("descripcion", "Descripción", "texto"), new Campo("capacidad", "Capacidad", "numero"),
                new Campo("precioBase", "Precio base", "numero"), new Campo("estadioCodigo", "Estadio", "texto")));
        CATALOGOS.put("partidos", List.of(new Campo("codigo", "Código", "texto"), new Campo("equipoLocal", "Local", "texto"),
                new Campo("equipoVisitante", "Visitante", "texto"), new Campo("fechaHora", "Fecha y hora", "fechaHora"),
                new Campo("estadioCodigo", "Estadio", "texto")));
        CATALOGOS.put("clientes", List.of(new Campo("cedula", "Cédula", "texto"), new Campo("nombre", "Nombre", "texto"),
                new Campo("apellido", "Apellido", "texto"), new Campo("fechaNacimiento", "Nacimiento", "fecha"),
                new Campo("genero", "Género", "texto"), new Campo("telefono", "Teléfono", "texto"),
                new Campo("email", "Correo", "texto"), new Campo("rol", "Rol", "texto"), new Campo("clave", "Clave", "clave")));
    }

    private CatalogosAdmin() {
    }

    /** Los vacíos se omiten (el servidor responde DATA-001 si falta uno obligatorio). */
    public static JsonObject datos(List<Campo> campos, Map<String, String> valores) {
        JsonObject datos = new JsonObject();
        for (Campo campo : campos) {
            String valor = valores.getOrDefault(campo.nombre(), "").trim();
            if (valor.isEmpty()) {
                continue;
            }
            switch (campo.tipo()) {
                case "numero" -> datos.addProperty(campo.nombre(), new BigDecimal(valor));
                // LocalDateTime del servidor espera los segundos
                case "fechaHora" -> datos.addProperty(campo.nombre(), valor.length() == 16 ? valor + ":00" : valor);
                default -> datos.addProperty(campo.nombre(), valor);
            }
        }
        return datos;
    }
}
