package ec.edu.monster.vista;

import ec.edu.monster.controlador.AppControlador;
import ec.edu.monster.modelo.Sesion;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

/**
 * Ventana principal: barra con el usuario y una pestaña por pantalla. El
 * ADMIN ve además la administración (CRUD) y el reporte.
 *
 * @author Mateo Criollo
 */
public class PrincipalVista extends JFrame {

    public PrincipalVista(AppControlador app) {
        super("TicketPremium · Mundial 2026");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Sesion s = app.rest().getSesion();

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        barra.add(Tema.titulo("Ticket Premium Monster"), BorderLayout.WEST);
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        JLabel usuario = new JLabel(s.nombre() + " (" + s.rol() + ")");
        usuario.setForeground(Tema.ORO);
        var salir = Tema.boton("Cerrar sesión", false);
        salir.addActionListener(e -> app.cerrarSesion());
        derecha.add(usuario);
        derecha.add(salir);
        barra.add(derecha, BorderLayout.EAST);

        CarritoVista carrito = new CarritoVista(app.rest());
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Partidos", new PartidosVista(app.rest(), carrito::recargar));
        pestanas.addTab("Carrito", carrito);
        ComprasVista compras = new ComprasVista(app.rest());
        pestanas.addTab(s.esAdmin() ? "Facturas" : "Mis compras", compras);
        pestanas.addTab("Mapa de estadios", new MapaEstadiosVista(app.rest()));
        if (s.esAdmin()) {
            pestanas.addTab("Administración", new AdminVista(app.rest()));
            pestanas.addTab("Reporte", new ReporteVista(app.rest()));
        }
        // Al entrar a Carrito o Compras se recargan (pudieron cambiar desde otra pestaña)
        pestanas.addChangeListener(e -> {
            if (pestanas.getSelectedComponent() == carrito) {
                carrito.recargar();
            } else if (pestanas.getSelectedComponent() == compras) {
                compras.recargar();
            }
        });
        carrito.alComprar(numero -> {
            pestanas.setSelectedComponent(compras);
            compras.abrir(numero);
        });

        add(barra, BorderLayout.NORTH);
        add(pestanas, BorderLayout.CENTER);
        setMinimumSize(new Dimension(1100, 720));
        setLocationRelativeTo(null);
    }
}
