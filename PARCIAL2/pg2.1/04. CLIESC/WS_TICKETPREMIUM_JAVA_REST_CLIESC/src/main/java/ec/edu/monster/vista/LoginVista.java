package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.LoginControlador;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Alerta;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.Componentes.Texto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Bienvenida (como /login del web): la foto de portada con la marca a la izquierda y el acceso a la derecha. Solo
 * muestra datos y delega en el LoginControlador.
 */
public class LoginVista extends JPanel {

    private static final String RUTA_FOTO = "/imagenes/fotoLogin.jpg";

    private final Ventana ventana;
    private final LoginControlador controlador;

    private final CampoTexto usuario = new CampoTexto("Cédula o correo", "Ej. 1712345678", null, false);
    private final CampoTexto clave = new CampoTexto("Contraseña", null, null, true);
    private final Boton ingresar = new Boton("Ingresar", EstiloBoton.PRIMARIO, Iconos.Nombre.SIGUIENTE);
    private final Alerta mensaje = new Alerta();

    public LoginVista(Ventana ventana) {
        super(new BorderLayout());
        this.ventana = ventana;
        this.controlador = new LoginControlador(this);
        setBackground(SUPERFICIE);

        ingresar.addActionListener(e -> iniciarSesion());
        usuario.alConfirmar(clave::enfocar);
        clave.alConfirmar(this::iniciarSesion);

        Pila derecha = new Pila()
                .agregar(formularioAcceso())
                .agregar(new Texto("Cliente de escritorio · TicketPremium RESTful · Grupo 03", LEYENDA,
                        TEXTO_SECUNDARIO, SwingConstants.CENTER), M);
        add(Componentes.dosColumnas(new PanelMarca(),
                Componentes.desplazable(Componentes.centrado(derecha, ANCHO_ACCESO, XL, true)),
                1.15 / 2.15, 0, true), BorderLayout.CENTER);
    }

    // ---- Métodos que usa el controlador ----

    public void mostrarMensaje(String texto, boolean esError) {
        mensaje.mostrar(texto, esError);
    }

    public void setProcesando(boolean procesando) {
        ingresar.setCargando(procesando);
        usuario.setHabilitado(!procesando);
        clave.setHabilitado(!procesando);
    }

    public void limpiarClave() {
        clave.setTexto("");
        clave.enfocar();
    }

    public void abrirMenu(ClienteRESTTicketPremium clienteRest, SesionModelo sesion) {
        controlador.detener();
        ventana.mostrar(new MenuVista(ventana, clienteRest, sesion));
    }

    public void enfocar() {
        usuario.enfocar();
    }

    private void iniciarSesion() {
        controlador.iniciarSesion(usuario.getTexto(), clave.getTexto());
    }

    // ---- Interfaz ----

    private Caja formularioAcceso() {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(Componentes.sobretitulo("Bienvenido"));
        tarjeta.agregar(Componentes.etiqueta("Iniciar sesión", TITULAR_PEQUENO, TEXTO), XXS);
        tarjeta.agregar(new Texto("Ingresa con tu cédula o tu correo.", CUERPO, TEXTO_SECUNDARIO), XXS);
        tarjeta.agregar(usuario, L);
        tarjeta.agregar(clave, M);
        tarjeta.agregar(ingresar, L);
        Boton registro = new Boton("Crear una cuenta", EstiloBoton.SECUNDARIO, Iconos.Nombre.USUARIO);
        registro.addActionListener(e -> {
            controlador.detener();
            ventana.mostrar(new RegistroVista(ventana));
        });
        tarjeta.agregar(registro, XS);
        tarjeta.agregar(mensaje, M);
        return tarjeta;
    }

    /** Foto de portada redondeada con un velo verde bosque y los textos de marca. */
    static final class PanelMarca extends JPanel {

        private final Image foto;

        PanelMarca() {
            super(new BorderLayout());
            URL recurso = LoginVista.class.getResource(RUTA_FOTO);
            foto = recurso == null ? null : new ImageIcon(recurso).getImage();
            setOpaque(false);
            setBorder(new EmptyBorder(M + XL, M + XL, M + XL, M + XL));
            add(ComponentesTicket.marca(BLANCO), BorderLayout.NORTH);
            Pila textos = new Pila()
                    .agregar(new Texto("Vive el Mundial\ndesde tu asiento", TITULAR_MEDIANO.deriveFont(44f), BLANCO))
                    .agregar(new Texto("Elige el partido, escoge tus asientos en el plano del estadio y paga en "
                            + "efectivo, con QR o con crédito directo.", CUERPO_GRANDE.deriveFont(17f), VERDE_PASTEL), S)
                    .agregar(Componentes.fila(XS,
                            Componentes.chip("RESTful", BLANCO, BOSQUE),
                            Componentes.chip("Java", BLANCO, BOSQUE),
                            Componentes.chip("BD en la nube", BLANCO, BOSQUE)), M);
            add(textos, BorderLayout.SOUTH);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int ancho = getWidth() - 2 * M;
            int alto = getHeight() - 2 * M;
            g.translate(M, M);
            g.setClip(new RoundRectangle2D.Float(0, 0, ancho, alto, 2f * RADIO_PANEL, 2f * RADIO_PANEL));
            g.setColor(BOSQUE);
            g.fillRect(0, 0, ancho, alto);
            if (foto != null && foto.getWidth(this) > 0) {
                double escala = Math.max((double) ancho / foto.getWidth(this), (double) alto / foto.getHeight(this));
                int anchoFoto = (int) Math.ceil(foto.getWidth(this) * escala);
                int altoFoto = (int) Math.ceil(foto.getHeight(this) * escala);
                g.drawImage(foto, (ancho - anchoFoto) / 2, (int) ((alto - altoFoto) * 0.3), anchoFoto, altoFoto, this);
            }
            g.setColor(new Color(BOSQUE.getRed(), BOSQUE.getGreen(), BOSQUE.getBlue(), 128));
            g.fillRect(0, 0, ancho, alto);
            g.dispose();
        }
    }
}
