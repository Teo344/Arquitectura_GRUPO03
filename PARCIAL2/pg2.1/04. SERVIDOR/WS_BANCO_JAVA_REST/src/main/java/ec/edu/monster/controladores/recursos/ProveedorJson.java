package ec.edu.monster.controladores.recursos;

import com.google.gson.JsonParseException;
import ec.edu.monster.modelo.CodigoError;
import ec.edu.monster.servicios.ExcepcionServicio;
import ec.edu.monster.vista.ConversorJson;
import ec.edu.monster.vista.RespuestaDto;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.NotSupportedException;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.ext.MessageBodyReader;
import jakarta.ws.rs.ext.MessageBodyWriter;
import jakarta.ws.rs.ext.Provider;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lee y escribe los cuerpos JSON con {@link ConversorJson} en lugar de JSON-B, que aceptaría "5"
 * como número. Un JSON inválido responde DATA-001, otro tipo de contenido HTTP-415 y un cuerpo vacío
 * llega al recurso como null.
 *
 * @author carlo
 */
@Provider
@Consumes({MediaType.APPLICATION_JSON, MediaType.WILDCARD})
@Produces(MediaType.APPLICATION_JSON)
public class ProveedorJson implements MessageBodyReader<Object>, MessageBodyWriter<Object> {

    private static final Logger LOG = Logger.getLogger(ProveedorJson.class.getName());
    private static final String PAQUETE = RespuestaDto.class.getPackageName();

    @Override
    public boolean isReadable(Class<?> tipo, Type generico, Annotation[] anotaciones, MediaType medio) {
        return tipo.getPackageName().equals(PAQUETE);
    }

    @Override
    public Object readFrom(Class<Object> tipo, Type generico, Annotation[] anotaciones, MediaType medio,
            MultivaluedMap<String, String> cabeceras, InputStream entrada) throws IOException {
        String texto = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        if (texto.isBlank()) {
            return null;
        }
        if (cabeceras.getFirst(HttpHeaders.CONTENT_TYPE) == null || !esJson(medio)) {
            throw new NotSupportedException();
        }
        try {
            return ConversorJson.leer(texto, tipo);
        } catch (JsonParseException e) {
            LOG.log(Level.FINE, "JSON inválido: {0}", e.getMessage());
            throw new ExcepcionServicio(CodigoError.DATA_001);
        }
    }

    @Override
    public boolean isWriteable(Class<?> tipo, Type generico, Annotation[] anotaciones, MediaType medio) {
        return tipo == RespuestaDto.class || tipo == ExcepcionServicio.ErrorServicio.class;
    }

    @Override
    public void writeTo(Object valor, Class<?> tipo, Type generico, Annotation[] anotaciones, MediaType medio,
            MultivaluedMap<String, Object> cabeceras, OutputStream salida) throws IOException {
        cabeceras.putSingle(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON + ";charset=utf-8");
        salida.write(ConversorJson.escribir(valor).getBytes(StandardCharsets.UTF_8));
    }

    private static boolean esJson(MediaType medio) {
        return medio.getSubtype().equals("json") || medio.getSubtype().endsWith("+json");
    }
}
