package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.MenuControlador;
import ec.edu.monster.controlador.PantallaOperacion;
import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Alerta;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.BotonIcono;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.Componentes.TarjetaAccion;
import ec.edu.monster.vista.Componentes.Texto;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Inicio: portada con la foto, accesos directos y los próximos partidos (como /inicio del web). Además arma la barra
 * de navegación de todas las pantallas y guarda quién se sienta en cada asiento mientras dura la sesión.
 */
public class MenuVista extends JPanel implements PantallaOperacion {

    private static final String RUTA_FOTO = "/imagenes/fotoLogin.jpg";

    private final Ventana ventana;
    private final ClienteRESTTicketPremium clienteRest;
    private final SesionModelo sesion;
    private final MenuControlador controlador;
    private final Map<String, AsistenteModelo> asistentes = new HashMap<>();
    private final Alerta mensaje = new Alerta();
    private final Texto resumen = new Texto("", CUERPO_GRANDE, VERDE_PASTEL);
    private final JPanel proximos = new JPanel(new GridLayout(0, 3, M - 2 * Componentes.MARGEN_SOMBRA, 0));
    private final Pila seccionProximos = new Pila();

    public MenuVista(Ventana ventana, ClienteRESTTicketPremium clienteRest, SesionModelo sesion) {
        super(new BorderLayout());
        this.ventana = ventana;
        this.clienteRest = clienteRest;
        this.sesion = sesion;
        this.controlador = new MenuControlador(this, clienteRest);
        setBackground(SUPERFICIE);
        ventana.setAlCerrar(controlador::salir);
        add(navegacion("inicio", () -> {
        }), BorderLayout.NORTH);

        Pila contenido = new Pila().agregar(mensaje);
        contenido.agregar(heroe(), M);
        contenido.agregar(Componentes.sobretitulo("¿Qué deseas hacer?"), XL);
        JPanel cuadricula = new JPanel(new GridLayout(0, 3, M - 2 * Componentes.MARGEN_SOMBRA,
                M - 2 * Componentes.MARGEN_SOMBRA));
        cuadricula.setOpaque(false);
        cuadricula.add(new TarjetaAccion("Selección de partidos", "Partidos disponibles con su fecha y estadio.",
                Iconos.Nombre.BALON, false, () -> irA("partidos")));
        cuadricula.add(new TarjetaAccion("Carrito", "Tus asientos reservados y quién se sienta.",
                Iconos.Nombre.CARRITO, true, () -> irA("carrito")));
        cuadricula.add(new TarjetaAccion("Mis compras", "Tus facturas y boletos.",
                Iconos.Nombre.COMPROBANTE, false, () -> irA("compras")));
        if (sesion.isAdmin()) {
            cuadricula.add(new TarjetaAccion("Administración", "Catálogo, clientes, ventas y reporte.",
                    Iconos.Nombre.AJUSTES, false, () -> irA("admin")));
        }
        cuadricula.add(new TarjetaAccion("Estadios y cómo llegar", "Mapa de los 16 estadios y la mejor ruta en auto.",
                Iconos.Nombre.RUTA, false, () -> irA("mapa")));
        cuadricula.add(new TarjetaAccion("Conversor de moneda", "El precio de tus boletos en tu moneda.",
                Iconos.Nombre.CONVERSION, true, () -> irA("conversion")));
        cuadricula.add(new TarjetaAccion("Mis créditos", "Revisa tus cuotas y paga la siguiente.",
                Iconos.Nombre.TARJETA, false, () -> irA("creditos")));
        cuadricula.add(new TarjetaAccion("Mis pagos QR", "Pagos con código QR y sus comprobantes.",
                Iconos.Nombre.HISTORIAL, true, () -> irA("pagosqr")));
        cuadricula.add(new TarjetaAccion("Leer un código QR", "Paga el código de una compra desde tu cuenta.",
                Iconos.Nombre.QR, false, () -> irA("cobroqr")));
        if (sesion.isAdmin()) {
            cuadricula.add(new TarjetaAccion("Cobros con QR", "Cobros recibidos, pendientes y anulados.",
                    Iconos.Nombre.COMERCIO, true, () -> irA("adminqr")));
        }
        contenido.agregar(cuadricula, M);
        proximos.setOpaque(false);
        seccionProximos.setVisible(false);
        seccionProximos.agregar(Componentes.sobretitulo("Próximos partidos"))
                .agregar(Componentes.etiqueta("No te quedes sin tu lugar", TITULO, TEXTO), XXS)
                .agregar(proximos, M);
        contenido.agregar(seccionProximos, XL);
        add(Componentes.desplazable(Componentes.centrado(contenido, ANCHO_CONTENIDO, L, false)), BorderLayout.CENTER);
        controlador.cargar();
    }

    // ---- Métodos que usan el controlador y las pantallas ----

    public void mostrarProximos(List<PartidoModelo> lista, int total) {
        resumen.setTexto("Hay " + total + " partidos con boletos a la venta. Tu sesión está activa hasta las "
                + Componentes.horaLocal(sesion.getExpiraEn()) + ".");
        proximos.removeAll();
        for (PartidoModelo partido : lista) {
            proximos.add(ComponentesTicket.tarjetaPartido(partido,
                    () -> abrir(new AsientosVista(this, clienteRest, partido))));
        }
        seccionProximos.setVisible(!lista.isEmpty());
        revalidate();
        repaint();
    }

    @Override
    public void setProcesando(boolean procesando) {
        setCursor(procesando ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR) : null);
    }

    @Override
    public void mostrarMensaje(String texto, boolean esError) {
        mensaje.mostrar(texto, esError);
    }

    @Override
    public void volverAlLogin(String texto) {
        volverAlLogin(texto + ". Inicia sesión nuevamente.", true);
    }

    public void volverAlLogin(String texto, boolean esError) {
        controlador.detener();
        ventana.abrirLogin(texto, esError);
    }

    public void cerrarAplicacion() {
        ventana.cerrar();
    }

    public SesionModelo getSesion() {
        return sesion;
    }

    /** Quién se sienta en cada asiento del carrito (código del asiento → nombre y cédula), mientras dura la sesión. */
    public Map<String, AsistenteModelo> getAsistentes() {
        return asistentes;
    }

    /** Cliente REST con la sesión abierta, para las pantallas de detalle. */
    ClienteRESTTicketPremium getClienteRest() {
        return clienteRest;
    }

    void abrir(JComponent pantalla) {
        ventana.mostrar(pantalla);
    }

    void regresar() {
        ventana.mostrar(this);
    }

    /** Opciones de la barra de navegación. */
    void irA(String destino) {
        switch (destino) {
            case "partidos" -> abrir(new PartidosVista(this, clienteRest));
            case "carrito" -> abrir(new CarritoVista(this, clienteRest));
            case "compras" -> abrir(new ComprasVista(this, clienteRest));
            case "admin" -> abrir(new AdminVista(this, clienteRest, "partidos"));
            case "admin:partidos", "admin:estadios", "admin:localidades", "admin:paises", "admin:clientes" ->
                abrir(new AdminVista(this, clienteRest, destino.substring(6)));
            case "ventas" -> abrir(new VentasVista(this, clienteRest));
            case "plano" -> abrir(new PlanoAdminVista(this, clienteRest, null));
            case "mapa" -> abrir(new MapaVista(this, clienteRest));
            case "conversion" -> abrir(new ConversionVista(this, clienteRest, null));
            case "pagosqr" -> abrir(new PagosQRVista(this, clienteRest));
            case "creditos" -> abrir(new CreditosVista(this, clienteRest, null));
            case "cobroqr" -> abrir(new CobroQRVista(this, clienteRest, null));
            case "adminqr" -> abrir(new AdminQRVista(this, clienteRest));
            default -> {
                controlador.cargar();
                regresar();
            }
        }
    }

    // ---- Interfaz ----

    /** Barra superior blanca del web: marca, opciones según el rol (la actual resaltada), usuario y Cerrar sesión. */
    JPanel navegacion(String activo, Runnable antes) {
        JPanel enlaces = new JPanel(new FlowLayout(FlowLayout.CENTER, XXS, 0));
        enlaces.setOpaque(false);
        enlaces.add(enlace("Inicio", Iconos.Nombre.INICIO, "inicio", activo, antes));
        enlaces.add(enlace("Partidos", Iconos.Nombre.BALON, "partidos", activo, antes));
        enlaces.add(enlace("Carrito", Iconos.Nombre.CARRITO, "carrito", activo, antes));
        enlaces.add(enlace("Mis compras", Iconos.Nombre.COMPROBANTE, "compras", activo, antes));
        enlaces.add(enlace("Estadios", Iconos.Nombre.RUTA, "mapa", activo, antes));
        enlaces.add(enlace("Conversor", Iconos.Nombre.CONVERSION, "conversion", activo, antes));
        if (sesion.isAdmin()) {
            enlaces.add(enlace("Administración", Iconos.Nombre.AJUSTES, "admin", activo, antes));
        }
        BotonIcono salir = new BotonIcono(Iconos.Nombre.SALIR, PLACEHOLDER, 22, FONDO_SECCION, "Cerrar sesión");
        salir.addActionListener(e -> {
            antes.run();
            controlador.cerrarSesion();
        });
        Pila usuario = new Pila()
                .agregar(Componentes.etiqueta(Componentes.valorO(sesion.getNombre()), CUERPO_GRANDE_SEMINEGRITA
                        .deriveFont(14f), TEXTO))
                .agregar(Componentes.etiqueta(sesion.isAdmin() ? "Administrador" : "Cliente", LEYENDA,
                        TEXTO_SECUNDARIO));
        JPanel fila = new JPanel(new BorderLayout(M, 0));
        fila.setOpaque(false);
        fila.setBorder(new EmptyBorder(S, 0, S, 0));
        fila.add(ComponentesTicket.marca(BOSQUE), BorderLayout.WEST);
        fila.add(Componentes.enCentro(enlaces), BorderLayout.CENTER);
        fila.add(Componentes.fila(XS, ComponentesTicket.avatar(sesion.getNombre()), usuario, salir), BorderLayout.EAST);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(BLANCO);
        barra.setBorder(new MatteBorder(0, 0, 1, 0, DIVISOR));
        // Más ancha que el contenido: con el administrador son siete opciones
        barra.add(Componentes.centrado(fila, 1280, M, false), BorderLayout.CENTER);
        return barra;
    }

    private JComponent enlace(String texto, Iconos.Nombre icono, String destino, String activo, Runnable antes) {
        return ComponentesTicket.enlace(texto, icono, destino.equals(activo), () -> {
            antes.run();
            irA(destino);
        });
    }

    /** Portada con la foto de la mascota bajo un velo verde bosque, el saludo y los dos botones principales. */
    private JComponent heroe() {
        Heroe heroe = new Heroe();
        heroe.agregar(Componentes.sobretitulo("Copa Mundial FIFA 2026", VERDE_PASTEL));
        heroe.agregar(Componentes.etiqueta("Hola, " + Componentes.valorO(sesion.getNombre()), TITULAR_MEDIANO
                .deriveFont(40f), BLANCO), XS);
        heroe.agregar(resumen, S);
        Boton comprar = new Boton("Comprar boletos", EstiloBoton.PRIMARIO, Iconos.Nombre.BALON);
        comprar.addActionListener(e -> irA("partidos"));
        Boton compras = new Boton("Mis compras", EstiloBoton.SECUNDARIO, Iconos.Nombre.COMPROBANTE);
        compras.addActionListener(e -> irA("compras"));
        heroe.agregar(Componentes.fila(S, comprar, compras), L);
        return heroe;
    }

    private static final class Heroe extends Componentes.Caja {

        private final Image foto;

        Heroe() {
            super(BOSQUE, null, RADIO_PANEL, 0, 0, XXL);
            URL recurso = MenuVista.class.getResource(RUTA_FOTO);
            foto = recurso == null ? null : new ImageIcon(recurso).getImage();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int ancho = getWidth();
            int alto = getHeight();
            g.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, ancho, alto, 2f * RADIO_PANEL, 2f * RADIO_PANEL));
            g.setColor(BOSQUE);
            g.fillRect(0, 0, ancho, alto);
            if (foto != null && foto.getWidth(this) > 0) {
                double escala = Math.max((double) ancho / foto.getWidth(this), (double) alto / foto.getHeight(this));
                int anchoFoto = (int) Math.ceil(foto.getWidth(this) * escala);
                int altoFoto = (int) Math.ceil(foto.getHeight(this) * escala);
                g.drawImage(foto, (ancho - anchoFoto) / 2, (int) ((alto - altoFoto) * 0.3), anchoFoto, altoFoto, this);
            }
            g.setPaint(new java.awt.GradientPaint(0, 0, new Color(29, 59, 48, 217), ancho, 0, new Color(29, 59, 48, 51)));
            g.fillRect(0, 0, ancho, alto);
            g.dispose();
        }
    }
}
