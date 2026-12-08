package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.modelo.AgenciaModelo;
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
import java.util.function.Consumer;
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
 * Mapa de agencias con JXMapViewer2. Solo dibuja: las teselas de OpenStreetMap (API de presentación) se guardan en
 * una caché local, y la ruta es la línea que calculó el servidor con OSRM. Se arrastra para moverlo, la rueda acerca y
 * un clic en un marcador elige la agencia.
 */
public class MapaAgencias extends JXMapViewer {

    private static final GeoPosition QUITO = new GeoPosition(-0.2, -78.49);
    private static final String AGENTE = "EurekaBank-GR03-Escritorio/1.0 (proyecto universitario ESPE)";
    private static final int RADIO_MARCADOR = 9;

    private List<AgenciaModelo> agencias = List.of();
    private AgenciaModelo elegida;
    private GeoPosition origen;
    private List<GeoPosition> linea = List.of();
    private Consumer<AgenciaModelo> alElegir = a -> {
    };

    public MapaAgencias() {
        OSMTileFactoryInfo info = new OSMTileFactoryInfo("OpenStreetMap", "https://tile.openstreetmap.org");
        DefaultTileFactory teselas = new DefaultTileFactory(info);
        teselas.setThreadPoolSize(4);
        teselas.setUserAgent(AGENTE);
        // Política de uso de OSM: no volver a descargar las teselas que ya se vieron
        teselas.setLocalCache(new FileBasedLocalCache(
                new File(System.getProperty("user.home"), ".eurekabank/teselas"), false));
        setTileFactory(teselas);
        setZoom(7);
        setAddressLocation(QUITO);

        MouseInputListener arrastre = new PanMouseInputListener(this);
        addMouseListener(arrastre);
        addMouseMotionListener(arrastre);
        addMouseWheelListener(new ZoomMouseWheelListenerCursor(this));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                AgenciaModelo agencia = agenciaEn(e.getPoint());
                if (agencia != null) {
                    alElegir.accept(agencia);
                }
            }
        });
        setOverlayPainter(new Capas());
        getAccessibleContext().setAccessibleName("Mapa de agencias de EurekaBank");
    }

    public void alElegirAgencia(Consumer<AgenciaModelo> accion) {
        this.alElegir = accion;
    }

    public void setAgencias(List<AgenciaModelo> agencias) {
        this.agencias = List.copyOf(agencias);
        ajustar(posiciones(this.agencias));
    }

    public void setElegida(AgenciaModelo agencia) {
        this.elegida = agencia;
        if (agencia != null && linea.isEmpty()) {
            setAddressLocation(posicion(agencia));
        }
        repaint();
    }

    /** Dibuja la alternativa indicada de la ruta y encuadra el origen y el destino. */
    public void setRuta(RutaModelo ruta, int alternativa) {
        origen = new GeoPosition(ruta.latitudOrigen().doubleValue(), ruta.longitudOrigen().doubleValue());
        List<GeoPosition> puntos = new ArrayList<>();
        if (alternativa >= 0 && alternativa < ruta.alternativas().size()) {
            for (RutaModelo.Punto p : ruta.alternativas().get(alternativa).puntos()) {
                puntos.add(new GeoPosition(p.latitud(), p.longitud()));
            }
        }
        linea = puntos;
        Set<GeoPosition> encuadre = new HashSet<>(puntos);
        encuadre.add(origen);
        if (ruta.agencia() != null) {
            encuadre.add(posicion(ruta.agencia()));
        }
        ajustar(encuadre);
    }

    public void limpiarRuta() {
        origen = null;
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

    private static Set<GeoPosition> posiciones(List<AgenciaModelo> agencias) {
        Set<GeoPosition> conjunto = new HashSet<>();
        agencias.forEach(a -> conjunto.add(posicion(a)));
        return conjunto;
    }

    private static GeoPosition posicion(AgenciaModelo agencia) {
        return new GeoPosition(agencia.latitud().doubleValue(), agencia.longitud().doubleValue());
    }

    /** Punto en la pantalla de una coordenada. */
    private Point2D enPantalla(GeoPosition posicion) {
        Point2D mundo = getTileFactory().geoToPixel(posicion, getZoom());
        Rectangle vista = getViewportBounds();
        return new Point2D.Double(mundo.getX() - vista.getX(), mundo.getY() - vista.getY());
    }

    private AgenciaModelo agenciaEn(Point punto) {
        for (AgenciaModelo agencia : agencias) {
            if (enPantalla(posicion(agencia)).distance(punto) <= RADIO_MARCADOR + 4) {
                return agencia;
            }
        }
        return null;
    }

    /** Ruta, origen y agencias, en ese orden (los marcadores quedan encima de la línea). */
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
                g.setColor(AZUL_ACCION);
                g.draw(trazo);
            }
            if (origen != null) {
                marcador(g, enPantalla(origen), CIAN, CIAN_TEXTO_OSCURO, "Origen");
            }
            for (AgenciaModelo agencia : agencias) {
                boolean esElegida = elegida != null && elegida.codigo().equals(agencia.codigo());
                marcador(g, enPantalla(posicion(agencia)), esElegida ? AZUL_ACCION : BLANCO,
                        esElegida ? AZUL_OSCURO : AZUL_ACCION, esElegida ? agencia.nombre() : null);
            }
            g.dispose();
        }

        /** Círculo con borde y, si se indica, una etiqueta en una píldora azul oscuro con texto blanco. */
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
                g.setColor(AZUL_OSCURO);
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
