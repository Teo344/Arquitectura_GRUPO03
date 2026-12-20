package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.RutaModelo;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import javax.swing.event.MouseInputListener;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.cache.FileBasedLocalCache;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;

/**
 * Mashup del mapa en Swing: mosaicos de OpenStreetMap con JXMapViewer2 (como en el Taller 2.3). Dibuja los estadios,
 * el punto de partida y la línea de la ruta que calculó el servidor (OSRM). Tocar un estadio lo elige; tocar el mapa
 * fija el punto de partida. Arrastrar mueve el mapa y la rueda del ratón hace zoom.
 *
 * @author Antonio Revilla
 */
public class MapaEstadios extends JXMapViewer {

    private static final GeoPosition NORTEAMERICA = new GeoPosition(37.5, -97);
    private static final String AGENTE = "TicketPremium-GR03-Escritorio/1.0 (proyecto universitario ESPE)";
    private static final int RADIO_MARCADOR = 9;

    private List<EstadioModelo> estadios = List.of();
    private EstadioModelo elegido;
    private GeoPosition origen;
    private List<GeoPosition> linea = List.of();
    private Consumer<EstadioModelo> alElegir = e -> {
    };
    private BiConsumer<Double, Double> alMarcarOrigen = (lat, lon) -> {
    };

    public MapaEstadios() {
        OSMTileFactoryInfo info = new OSMTileFactoryInfo("OpenStreetMap", "https://tile.openstreetmap.org");
        DefaultTileFactory teselas = new DefaultTileFactory(info);
        teselas.setThreadPoolSize(4);
        teselas.setUserAgent(AGENTE);
        // Política de uso de OSM: no volver a descargar las teselas que ya se vieron
        teselas.setLocalCache(new FileBasedLocalCache(
                new File(System.getProperty("user.home"), ".ticketpremium/teselas"), false));
        setTileFactory(teselas);
        setZoom(13);
        setAddressLocation(NORTEAMERICA);

        MouseInputListener arrastre = new PanMouseInputListener(this);
        addMouseListener(arrastre);
        addMouseMotionListener(arrastre);
        addMouseWheelListener(new ZoomMouseWheelListenerCursor(this));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                EstadioModelo estadio = estadioEn(e.getPoint());
                if (estadio != null) {
                    alElegir.accept(estadio);
                } else {
                    GeoPosition punto = convertPointToGeoPosition(e.getPoint());
                    setOrigen(punto.getLatitude(), punto.getLongitude());
                    alMarcarOrigen.accept(punto.getLatitude(), punto.getLongitude());
                }
            }
        });
        setOverlayPainter(new Capas());
        getAccessibleContext().setAccessibleName("Mapa de estadios del Mundial");
    }

    public void alElegirEstadio(Consumer<EstadioModelo> accion) {
        this.alElegir = accion;
    }

    public void alMarcarOrigen(BiConsumer<Double, Double> accion) {
        this.alMarcarOrigen = accion;
    }

    public void setEstadios(List<EstadioModelo> estadios) {
        this.estadios = estadios.stream().filter(e -> e.getLatitud() != null && e.getLongitud() != null).toList();
        Set<GeoPosition> todas = new HashSet<>();
        this.estadios.forEach(e -> todas.add(posicion(e)));
        ajustar(todas);
    }

    public void setElegido(EstadioModelo estadio) {
        this.elegido = estadio;
        if (estadio != null && linea.isEmpty() && estadio.getLatitud() != null) {
            setZoom(7);
            setAddressLocation(posicion(estadio));
        }
        repaint();
    }

    public void setOrigen(double latitud, double longitud) {
        origen = new GeoPosition(latitud, longitud);
        repaint();
    }

    /** Dibuja la alternativa indicada de la ruta y encuadra el origen y el destino. */
    public void setRuta(RutaModelo ruta, int alternativa) {
        origen = new GeoPosition(ruta.getLatitudOrigen().doubleValue(), ruta.getLongitudOrigen().doubleValue());
        List<GeoPosition> puntos = new ArrayList<>();
        if (alternativa >= 0 && alternativa < ruta.getAlternativas().size()) {
            for (double[] p : ruta.getAlternativas().get(alternativa).getPuntos()) {
                puntos.add(new GeoPosition(p[0], p[1]));
            }
        }
        linea = puntos;
        Set<GeoPosition> encuadre = new HashSet<>(puntos);
        encuadre.add(origen);
        ajustar(encuadre);
    }

    public void limpiarRuta() {
        linea = List.of();
        repaint();
    }

    private void ajustar(Set<GeoPosition> posiciones) {
        if (posiciones.size() == 1) {
            setAddressLocation(posiciones.iterator().next());
        } else if (!posiciones.isEmpty()) {
            zoomToBestFit(posiciones, 0.75);
        }
        repaint();
    }

    private static GeoPosition posicion(EstadioModelo e) {
        return new GeoPosition(e.getLatitud().doubleValue(), e.getLongitud().doubleValue());
    }

    /** Punto en la pantalla de una coordenada. */
    private Point2D enPantalla(GeoPosition posicion) {
        Point2D mundo = getTileFactory().geoToPixel(posicion, getZoom());
        Rectangle vista = getViewportBounds();
        return new Point2D.Double(mundo.getX() - vista.getX(), mundo.getY() - vista.getY());
    }

    private EstadioModelo estadioEn(Point punto) {
        for (EstadioModelo e : estadios) {
            if (enPantalla(posicion(e)).distance(punto) <= RADIO_MARCADOR + 4) {
                return e;
            }
        }
        return null;
    }

    /** Ruta, origen y estadios, en ese orden (los marcadores quedan encima de la línea). */
    private final class Capas implements Painter<JXMapViewer> {

        @Override
        public void paint(Graphics2D original, JXMapViewer mapa, int ancho, int alto) {
            Graphics2D g = (Graphics2D) original.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (linea.size() > 1) {
                Path2D.Double trazo = new Path2D.Double();
                for (int i = 0; i < linea.size(); i++) {
                    Point2D p = enPantalla(linea.get(i));
                    if (i == 0) {
                        trazo.moveTo(p.getX(), p.getY());
                    } else {
                        trazo.lineTo(p.getX(), p.getY());
                    }
                }
                g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(BLANCO);
                g.draw(trazo);
                g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(VERDE_ACCION);
                g.draw(trazo);
            }
            if (origen != null) {
                marcador(g, enPantalla(origen), DURAZNO, DURAZNO_TEXTO, "Partida");
            }
            for (EstadioModelo e : estadios) {
                boolean esElegido = elegido != null && elegido.getCodigo().equals(e.getCodigo());
                marcador(g, enPantalla(posicion(e)), esElegido ? VERDE_ACCION : BLANCO,
                        esElegido ? BOSQUE : VERDE_ACCION, esElegido ? e.getNombre() : null);
            }
            g.dispose();
        }

        /** Círculo con borde y, si se indica, una etiqueta en una píldora verde bosque con texto blanco. */
        private void marcador(Graphics2D g, Point2D p, Color relleno, Color borde, String etiqueta) {
            double r = RADIO_MARCADOR;
            Ellipse2D circulo = new Ellipse2D.Double(p.getX() - r, p.getY() - r, 2 * r, 2 * r);
            g.setColor(relleno);
            g.fill(circulo);
            g.setStroke(new BasicStroke(3f));
            g.setColor(borde);
            g.draw(circulo);
            if (etiqueta != null) {
                g.setFont(LEYENDA);
                int anchoTexto = g.getFontMetrics().stringWidth(etiqueta);
                int x = (int) p.getX() - anchoTexto / 2 - XS;
                int y = (int) (p.getY() - r - 28);
                g.setColor(BOSQUE);
                g.fillRoundRect(x, y, anchoTexto + 2 * XS, 22, 2 * RADIO_CHIP, 2 * RADIO_CHIP);
                g.setColor(BLANCO);
                g.drawString(etiqueta, x + XS, y + 15);
            }
        }
    }

    /** Aviso de atribución que exige la licencia de OpenStreetMap. */
    public static String atribucion() {
        return "© colaboradores de OpenStreetMap";
    }
}
