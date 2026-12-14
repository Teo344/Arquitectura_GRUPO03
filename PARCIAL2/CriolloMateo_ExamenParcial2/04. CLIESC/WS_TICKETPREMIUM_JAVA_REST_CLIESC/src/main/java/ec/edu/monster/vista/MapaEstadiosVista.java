package ec.edu.monster.vista;

import ec.edu.monster.controlador.Tarea;
import ec.edu.monster.modelo.Estadio;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import java.awt.BorderLayout;
import java.awt.Color;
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

    public MapaEstadiosVista(ClienteRESTTicketPremium rest) {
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
                g.setColor(new Color(0x0a1630));
                g.drawString(e.nombre(), x + 10, y + 5);
            }
        });
        mapa.getAccessibleContext().setAccessibleName("Mapa de estadios sedes del Mundial 2026");
        add(Tema.seccion("Mapa de estadios", mapa));
        Tarea.ejecutar(this, rest::estadios, lista -> {
            estadios = lista;
            mapa.repaint();
        });
    }
}
