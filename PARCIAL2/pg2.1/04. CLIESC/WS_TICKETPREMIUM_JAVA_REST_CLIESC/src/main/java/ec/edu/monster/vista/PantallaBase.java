package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.ControladorBase;
import ec.edu.monster.controlador.PantallaOperacion;
import ec.edu.monster.vista.Componentes.Alerta;
import java.awt.BorderLayout;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Base de las pantallas: la barra de navegación del web (Inicio, Partidos, Carrito, Mis compras y Administración),
 * la alerta de mensajes y el regreso al login (AUTH-003). Cada pantalla solo muestra datos y delega las acciones en
 * su controlador.
 */
public abstract class PantallaBase extends JPanel implements PantallaOperacion {

    protected final MenuVista menu;
    protected final Alerta mensaje = new Alerta();
    private final List<ControladorBase> controladores = new ArrayList<>();

    protected PantallaBase(MenuVista menu, String activo) {
        super(new BorderLayout());
        this.menu = menu;
        setBackground(SUPERFICIE);
        add(menu.navegacion(activo, this::detener), BorderLayout.NORTH);
    }

    /** Los controladores registrados se detienen al salir: sus respuestas tardías se descartan. */
    protected <C extends ControladorBase> C registrar(C controlador) {
        controladores.add(controlador);
        return controlador;
    }

    /** Contenido desplazable y centrado con el ancho máximo del tema. */
    protected void contenido(JComponent contenido) {
        add(Componentes.desplazable(Componentes.centrado(contenido, ANCHO_CONTENIDO, L, false)), BorderLayout.CENTER);
    }

    /** Escritorio: contenido a la izquierda y resumen a la derecha. */
    protected static JPanel columnas(JComponent izquierda, JComponent derecha, double fraccion) {
        return Componentes.dosColumnas(izquierda, derecha, fraccion, L - 2 * Componentes.MARGEN_SOMBRA, false);
    }

    protected static void refrescar(JComponent componente) {
        componente.revalidate();
        componente.repaint();
    }

    @Override
    public void setProcesando(boolean procesando) {
        setCursor(procesando ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR) : null);
    }

    @Override
    public void mostrarMensaje(String texto, boolean esError) {
        mensaje.mostrar(texto, esError);
        if (esError || subirConAviso()) {
            // El mensaje sale arriba: se sube para que siempre se vea
            SwingUtilities.invokeLater(() -> mensaje.scrollRectToVisible(
                    new Rectangle(0, 0, mensaje.getWidth(), mensaje.getHeight())));
        }
    }

    /** Si los avisos que no son errores también llevan la pantalla arriba. */
    protected boolean subirConAviso() {
        return true;
    }

    @Override
    public void volverAlLogin(String texto) {
        detener();
        menu.volverAlLogin(texto + ". Inicia sesión nuevamente.", true);
    }

    /** Pasa a otra pantalla del flujo (Partidos → Asientos → Carrito → Pago → Factura). */
    protected void ir(JComponent pantalla) {
        detener();
        menu.abrir(pantalla);
    }

    /** Pasa a una opción de la barra de navegación. */
    protected void irA(String destino) {
        detener();
        menu.irA(destino);
    }

    /**
     * Pestañas de Administración (como menuAdmin.tag del web): los CRUD del catálogo, el reporte de ventas y el plano
     * del estadio. alSeccion cambia de CRUD sin salir de la pantalla; null abre la pantalla de Administración.
     */
    protected JComponent menuAdmin(String actual, java.util.function.Consumer<String> alSeccion) {
        List<String> claves = List.of("partidos", "estadios", "localidades", "paises", "clientes", "ventas", "plano",
                "qr");
        java.util.Map<String, String> textos = java.util.Map.of("partidos", "Partidos", "estadios", "Estadios",
                "localidades", "Localidades", "paises", "Países", "clientes", "Clientes", "ventas", "Ventas",
                "plano", "Plano", "qr", "Pagos QR");
        java.util.Map<String, Iconos.Nombre> iconos = java.util.Map.of("partidos", Iconos.Nombre.BALON,
                "estadios", Iconos.Nombre.ESTADIO, "localidades", Iconos.Nombre.ASIENTO, "paises",
                Iconos.Nombre.BANDERA, "clientes", Iconos.Nombre.USUARIO, "ventas", Iconos.Nombre.REPORTE,
                "plano", Iconos.Nombre.ESTADIO, "qr", Iconos.Nombre.QR);
        return new Componentes.SelectorSegmentado<>(claves, actual, textos::get, iconos::get, clave -> {
            if (clave.equals(actual)) {
                return;
            }
            boolean pantalla = clave.equals("ventas") || clave.equals("plano") || clave.equals("qr");
            if (alSeccion != null && !pantalla) {
                alSeccion.accept(clave);
            } else {
                irA(pantalla ? (clave.equals("qr") ? "adminqr" : clave) : "admin:" + clave);
            }
        });
    }

    /** Pestañas de Mis compras (como menuCompras.tag del web): facturas, créditos y pagos con QR. */
    protected JComponent menuCompras(String actual) {
        java.util.Map<String, String> textos = java.util.Map.of("compras", "Facturas", "creditos", "Créditos",
                "pagosqr", "Pagos con QR");
        java.util.Map<String, Iconos.Nombre> iconos = java.util.Map.of("compras", Iconos.Nombre.COMPROBANTE,
                "creditos", Iconos.Nombre.TARJETA, "pagosqr", Iconos.Nombre.QR);
        return new Componentes.SelectorSegmentado<>(List.of("compras", "creditos", "pagosqr"), actual, textos::get,
                iconos::get, clave -> {
            if (!clave.equals(actual)) {
                irA(clave);
            }
        });
    }

    private void detener() {
        controladores.forEach(ControladorBase::detener);
    }
}
