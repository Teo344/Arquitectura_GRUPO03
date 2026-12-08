package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.ComercioControlador;
import ec.edu.monster.modelo.CodigoQRModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.FilaLista;
import java.awt.BorderLayout;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Comercios y códigos QR (cajero, RF-13): lista de comercios, sus QR con estado y expiración, generar un QR nuevo y
 * activarlo o desactivarlo. La imagen del QR (RF-14) la genera el servidor y aquí se muestra en un JLabel o se guarda
 * como PNG.
 */
public class ComercioVista extends PantallaBase {

    private final ComercioControlador controlador;
    private final Boton generar = new Boton("Generar QR", EstiloBoton.PRIMARIO, Iconos.Nombre.AGREGAR);
    private final Boton actualizar = new Boton("Actualizar", EstiloBoton.SECUNDARIO, Iconos.Nombre.ACTUALIZAR);
    private final Pila izquierda = new Pila();
    private final Pila derecha = new Pila();
    private final List<FilaLista> filas = new ArrayList<>();
    private final List<Boton> acciones = new ArrayList<>();

    private List<EstablecimientoModelo> comercios = List.of();
    private EstablecimientoModelo elegido;
    private CodigoQRModelo qrImagen;
    private byte[] png;

    public ComercioVista(MenuVista menu, ClienteRESTEureka clienteRest) {
        super(menu, "Comercios y códigos QR", "Administración de los comercios afiliados (ventanilla)");
        this.controlador = registrar(new ComercioControlador(this, clienteRest));
        generar.addActionListener(e -> controlador.generarQR(elegido));
        actualizar.addActionListener(e -> controlador.listarEstablecimientos());
        contenido(columnas(izquierda, derecha, 0.42));
        pintar();
        controlador.listarEstablecimientos();
    }

    // ---- Métodos que usa el controlador ----

    @Override
    public void setProcesando(boolean procesando) {
        generar.setCargando(procesando);
        actualizar.setEnabled(!procesando);
        acciones.forEach(b -> b.setEnabled(!procesando));
        filas.forEach(f -> f.setEnabled(!procesando));
    }

    public void mostrarEstablecimientos(List<EstablecimientoModelo> lista) {
        comercios = lista;
        if (elegido != null) {
            long id = elegido.id();
            elegido = lista.stream().filter(c -> c.id() == id).findFirst().orElse(null);
        }
        if (elegido == null && !lista.isEmpty()) {
            elegido = lista.get(0);
        }
        pintar();
    }

    /** Tras generar o cambiar el estado se vuelve a pedir la lista para ver los QR actualizados. */
    public void qrActualizado(CodigoQRModelo qr, String texto) {
        if (qrImagen != null && qrImagen.id() == qr.id()) {
            qrImagen = qr;
        }
        controlador.listarEstablecimientos();
        mostrarMensaje(texto, false);
    }

    public void mostrarImagen(CodigoQRModelo qr, byte[] imagen) {
        qrImagen = qr;
        png = imagen;
        pintar();
    }

    // ---- Interfaz ----

    private void pintar() {
        pintarComercios();
        pintarDetalle();
    }

    private void pintarComercios() {
        izquierda.vaciar();
        filas.clear();
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(ComponentesNube.encabezado("Comercios", comercios.size() + " afiliados", actualizar));
        for (EstablecimientoModelo comercio : comercios) {
            long activos = comercio.codigos().stream().filter(q -> "ACTIVO".equals(q.estado()) && !q.expirado()).count();
            FilaLista fila = new FilaLista(Iconos.Nombre.COMERCIO, false, comercio.nombre(),
                    "RUC " + Componentes.valorO(comercio.ruc()) + " · cuenta " + Componentes.valorO(comercio.cuentaReceptora())
                    + " (" + Componentes.valorO(comercio.moneda()) + ")\n" + comercio.codigos().size() + " QR, "
                    + activos + " activos",
                    Componentes.chipEstado(comercio.estado()), () -> {
                        elegido = comercio;
                        qrImagen = null;
                        png = null;
                        mensaje.ocultar();
                        pintar();
                    });
            fila.setElegida(elegido != null && elegido.id() == comercio.id());
            filas.add(fila);
            tarjeta.agregar(fila, S);
        }
        if (comercios.isEmpty()) {
            tarjeta.agregar(Componentes.etiqueta("Cargando comercios...", CUERPO, TEXTO_SECUNDARIO), M);
        }
        izquierda.agregar(tarjeta);
        refrescar(izquierda);
    }

    private void pintarDetalle() {
        derecha.vaciar();
        acciones.clear();
        if (elegido == null) {
            derecha.agregar(Componentes.estadoVacio(Iconos.Nombre.COMERCIO, "Elige un comercio",
                    "Pulsa un comercio para ver y administrar sus códigos QR."));
            refrescar(derecha);
            return;
        }
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(ComponentesNube.encabezado("Códigos QR", elegido.nombre(), null));
        tarjeta.agregar(new Componentes.Texto("Contenido de cada QR: EUREKABANK|PAY|<token>. Un QR inactivo o expirado "
                + "no admite pagos (QR-002).", LEYENDA, TEXTO_SECUNDARIO), XXS);
        tarjeta.agregar(generar, M);
        tarjeta.agregar(mensaje, M);
        if (elegido.codigos().isEmpty()) {
            tarjeta.agregar(Componentes.etiqueta("Este comercio todavía no tiene códigos QR.", CUERPO,
                    TEXTO_SECUNDARIO), M);
        }
        for (CodigoQRModelo qr : elegido.codigos()) {
            boolean activo = "ACTIVO".equals(qr.estado());
            Boton ver = new Boton("Ver imagen", EstiloBoton.SECUNDARIO, Iconos.Nombre.IMAGEN);
            Boton estado = new Boton(activo ? "Desactivar" : "Activar", EstiloBoton.TEXTO, null);
            ver.addActionListener(e -> controlador.verImagen(qr));
            estado.addActionListener(e -> controlador.cambiarEstado(qr));
            acciones.add(ver);
            acciones.add(estado);
            JPanel botones = Componentes.fila(XS, ComponentesNube.chipEstadoQR(qr.estado(), qr.expirado()), ver, estado);
            FilaLista fila = new FilaLista(Iconos.Nombre.QR, activo && !qr.expirado(), "QR N.º " + qr.id(),
                    abreviar(qr.token()) + "\nExpira: " + ComponentesNube.formatoFecha(qr.fechaExpiracion()), botones,
                    null);
            fila.setElegida(qrImagen != null && qrImagen.id() == qr.id());
            tarjeta.agregar(fila, S);
        }
        derecha.agregar(tarjeta);
        if (qrImagen != null && png != null && qrImagen.idEstablecimiento() == elegido.id()) {
            derecha.agregar(tarjetaImagen(), M);
        }
        refrescar(derecha);
    }

    private Caja tarjetaImagen() {
        Caja tarjeta = Componentes.tarjeta();
        Boton guardar = new Boton("Guardar PNG", EstiloBoton.SECUNDARIO, Iconos.Nombre.DEPOSITO);
        guardar.addActionListener(e -> guardar());
        acciones.add(guardar);
        tarjeta.agregar(ComponentesNube.encabezado("Imagen del QR N.º " + qrImagen.id(), elegido.nombre(), guardar));
        JLabel imagen = new JLabel(new ImageIcon(png));
        imagen.setHorizontalAlignment(SwingConstants.CENTER);
        imagen.getAccessibleContext().setAccessibleName("Código QR de " + elegido.nombre());
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(imagen, BorderLayout.CENTER);
        tarjeta.agregar(centro, M);
        tarjeta.agregar(new Componentes.Texto(Componentes.valorO(qrImagen.contenido()), LEYENDA, TEXTO_SECUNDARIO,
                SwingConstants.CENTER), XS);
        return tarjeta;
    }

    private void guardar() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar la imagen del QR");
        selector.setFileFilter(new FileNameExtensionFilter("Imagen PNG", "png"));
        selector.setSelectedFile(new File("qr_" + qrImagen.id() + ".png"));
        if (selector.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = selector.getSelectedFile();
            if (!archivo.getName().toLowerCase().endsWith(".png")) {
                archivo = new File(archivo.getParentFile(), archivo.getName() + ".png");
            }
            controlador.guardarImagen(png, archivo.toPath());
        }
    }

    private static String abreviar(String token) {
        if (token == null) {
            return "-";
        }
        return token.length() > 13 ? "Token " + token.substring(0, 8) + "…" + token.substring(token.length() - 4)
                : "Token " + token;
    }
}
