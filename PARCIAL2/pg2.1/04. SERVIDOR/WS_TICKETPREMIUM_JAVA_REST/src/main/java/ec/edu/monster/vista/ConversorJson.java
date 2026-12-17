package ec.edu.monster.vista;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.google.gson.Strictness;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * JSON con las reglas del servidor .NET: no escribe los campos nulos y, al leer, los tipos son
 * estrictos: "5" no es un número, 5 no es un texto y 2.5 no es un entero. Los nombres se aceptan
 * sin distinguir mayúsculas y los campos desconocidos se ignoran.
 *
 * @author carlo
 */
public final class ConversorJson {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private ConversorJson() {
    }

    public static String escribir(Object valor) {
        return GSON.toJson(valor);
    }

    /** Lee un DTO; un JSON mal formado o un tipo equivocado lanza JsonParseException. */
    public static <T> T leer(String texto, Class<T> tipo) {
        return leer(analizar(texto), tipo);
    }

    /** Igual, desde un JSON ya analizado; el tipo puede ser una lista (TypeToken.getType()). */
    public static <T> T leer(JsonElement valor, Type tipo) {
        return GSON.fromJson(validar(valor, tipo), tipo);
    }

    /** Analiza un documento JSON completo, sin las tolerancias de Gson (comillas simples, comentarios...). */
    public static JsonElement analizar(String texto) {
        try {
            JsonReader lector = new JsonReader(new StringReader(texto));
            lector.setStrictness(Strictness.STRICT);
            JsonElement raiz = JsonParser.parseReader(lector);
            if (lector.peek() != JsonToken.END_DOCUMENT) {
                throw new JsonParseException("Hay contenido después del JSON");
            }
            return raiz;
        } catch (IOException | IllegalStateException e) {
            throw new JsonParseException(e);
        }
    }

    private static JsonElement validar(JsonElement valor, Type tipo) {
        if (tipo instanceof ParameterizedType lista && lista.getRawType() == List.class) {
            return valor.isJsonNull() ? valor : validarLista(valor, lista.getActualTypeArguments()[0]);
        }
        Class<?> clase = (Class<?>) tipo;
        if (valor.isJsonNull()) {
            exigir(!clase.isPrimitive(), valor, clase);
            return valor;
        }
        if (clase == String.class) {
            exigir(valor instanceof JsonPrimitive p && p.isString(), valor, clase);
        } else if (clase == boolean.class || clase == Boolean.class) {
            exigir(valor instanceof JsonPrimitive p && p.isBoolean(), valor, clase);
        } else if (clase == int.class || clase == Integer.class) {
            exigir(esNumero(valor) && esEntero(valor.getAsString()), valor, clase);
        } else if (clase == BigDecimal.class || clase == double.class) {
            exigir(esNumero(valor), valor, clase);
        } else {
            return validarObjeto(valor, clase);
        }
        return valor;
    }

    private static JsonElement validarLista(JsonElement valor, Type elemento) {
        exigir(valor.isJsonArray(), valor, List.class);
        JsonArray lista = new JsonArray();
        valor.getAsJsonArray().forEach(e -> lista.add(validar(e, elemento)));
        return lista;
    }

    private static JsonElement validarObjeto(JsonElement valor, Class<?> clase) {
        exigir(valor.isJsonObject(), valor, clase);
        JsonObject objeto = new JsonObject();
        for (Map.Entry<String, JsonElement> campo : valor.getAsJsonObject().entrySet()) {
            Field destino = campo(clase, campo.getKey());
            if (destino != null) {
                objeto.add(destino.getName(), validar(campo.getValue(), destino.getGenericType()));
            }
        }
        return objeto;
    }

    private static Field campo(Class<?> clase, String nombre) {
        for (Field campo : clase.getFields()) {
            if (!Modifier.isStatic(campo.getModifiers()) && campo.getName().equalsIgnoreCase(nombre)) {
                return campo;
            }
        }
        return null;
    }

    private static boolean esNumero(JsonElement valor) {
        return valor instanceof JsonPrimitive p && p.isNumber();
    }

    private static boolean esEntero(String texto) {
        try {
            Integer.parseInt(texto);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static void exigir(boolean correcto, JsonElement valor, Class<?> clase) {
        if (!correcto) {
            throw new JsonParseException("Se esperaba " + clase.getSimpleName() + " y llegó " + valor);
        }
    }
}
