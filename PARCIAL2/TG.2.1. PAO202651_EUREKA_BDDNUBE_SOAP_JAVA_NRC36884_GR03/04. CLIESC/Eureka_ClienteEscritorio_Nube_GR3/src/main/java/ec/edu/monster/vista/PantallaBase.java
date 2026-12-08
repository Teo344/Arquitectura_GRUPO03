package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.ControladorBase;
import ec.edu.monster.controlador.PantallaOperacion;
import ec.edu.monster.vista.Componentes.Alerta;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Base de las pantallas de operación: barra superior con Volver, la alerta de mensajes y el regreso al menú o al
 * login (AUTH-003). Cada pantalla solo muestra datos y delega las acciones en su controlador.
 */
public abstract class PantallaBase extends JPanel implements PantallaOperacion {

    protected final MenuVista menu;
    protected final Alerta mensaje = new Alerta();
    private final List<ControladorBase> controladores = new ArrayList<>();

    protected PantallaBase(MenuVista menu, String titulo, String subtitulo) {
        super(new BorderLayout());
        this.menu = menu;
        setBackground(SUPERFICIE);
        add(Componentes.barraSuperior(titulo, subtitulo, this::volver, null), BorderLayout.NORTH);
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

    /** Escritorio: formulario a la izquierda y resultado a la derecha. */
    protected static JPanel columnas(JComponent izquierda, JComponent derecha, double fraccion) {
        return Componentes.dosColumnas(izquierda, derecha, fraccion, L - 2 * Componentes.MARGEN_SOMBRA, false);
    }

    protected static void refrescar(JComponent componente) {
        componente.revalidate();
        componente.repaint();
    }

    @Override
    public void mostrarMensaje(String texto, boolean esError) {
        mensaje.mostrar(texto, esError);
    }

    @Override
    public void volverAlLogin(String texto) {
        detener();
        menu.volverAlLogin(texto + ". Inicia sesión nuevamente.", true);
    }

    protected void volver() {
        detener();
        menu.regresar();
    }

    private void detener() {
        controladores.forEach(ControladorBase::detener);
    }
}
