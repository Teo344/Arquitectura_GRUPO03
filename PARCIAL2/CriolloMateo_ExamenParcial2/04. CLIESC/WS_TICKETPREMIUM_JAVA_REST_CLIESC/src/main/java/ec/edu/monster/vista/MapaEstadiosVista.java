package ec.edu.monster.vista;

import ec.edu.monster.modelo.Estadio;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.io.File;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.cache.FileBasedLocalCache;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;

/**
 * Mapa de estadios sedes sobre OpenStreetMap (mashup, JXMapViewer2 como
 * TG.2.3). Se arrastra para moverlo y la rueda acerca; el nombre de cada
 * estadio aparece junto a su marcador.
 *
 * @author Mateo Criollo
 */
public class MapaEstadiosVista extends JPanel {

    private List<Estadio> estadios = List.of();
    private final JXMapViewer mapa;

    public MapaEstadiosVista() {
        super(new BorderLayout());
        JXMapViewer mapa = new JXMapViewer();
        DefaultTileFactory teselas = new DefaultTileFactory(
                new OSMTileFactoryInfo("OpenStreetMap", "https://tile.openstreetmap.org"));
        teselas.setThreadPoolSize(4);
        teselas.setUserAgent("TicketPremium-Escritorio/1.0 (proyecto universitario)");
        // Política de uso de OSM: no volver a descargar las teselas ya vistas
        teselas.setLocalCache(new FileBasedLocalCache(
                new File(System.getProperty("user.home"), ".ticketpremium/teselas"), false));
        mapa.setTileFactory(teselas);
        mapa.setZoom(15); // en JXMapViewer el número crece al alejarse: 15 muestra Norteamérica
        mapa.setAddressLocation(new GeoPosition(37, -98));
        MouseInputListener arrastre = new PanMouseInputListener(mapa);
        mapa.addMouseListener(arrastre);
        mapa.addMouseMotionListener(arrastre);
        mapa.addMouseWheelListener(new ZoomMouseWheelListenerCursor(mapa));
        mapa.setOverlayPainter((Graphics2D g, JXMapViewer m, int w, int h) -> {
            var vista = m.getViewportBounds();
            for (Estadio e : estadios) {
                if (e.latitud() == null) {
                    continue;
                }
                Point2D p = m.getTileFactory().geoToPixel(
                        new GeoPosition(e.latitud().doubleValue(), e.longitud().doubleValue()), m.getZoom());
                int x = (int) (p.getX() - vista.getX());
                int y = (int) (p.getY() - vista.getY());
                g.setColor(Tema.ORO);
                g.fillOval(x - 7, y - 7, 14, 14);
                g.setColor(Tema.FONDO);
                g.drawOval(x - 7, y - 7, 14, 14);
                var fm = g.getFontMetrics();
                g.setColor(new Color(10, 22, 48, 200));
                g.fillRoundRect(x + 9, y - 9, fm.stringWidth(e.nombre()) + 8, 18, 8, 8);
                g.setColor(Tema.TEXTO);
                g.drawString(e.nombre(), x + 13, y + 4);
            }
        });
        mapa.getAccessibleContext().setAccessibleName("Mapa de estadios sedes del Mundial 2026");
        add(mapa);
        setPreferredSize(new Dimension(100, 420));
        this.mapa = mapa;
    }

    /** InicioVista entrega los estadios (los usa también para las cifras). */
    public void mostrar(List<Estadio> lista) {
        estadios = lista;
        mapa.repaint();
    }
}
