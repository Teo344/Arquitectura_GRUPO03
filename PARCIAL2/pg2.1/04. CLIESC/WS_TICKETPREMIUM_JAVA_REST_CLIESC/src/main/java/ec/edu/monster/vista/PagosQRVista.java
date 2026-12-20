package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.PagoQRControlador;
import ec.edu.monster.modelo.PagoQRModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import java.awt.BorderLayout;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Mis pagos QR: historial de los pagos con código QR del cliente y el comprobante electrónico del que se elige.
 *
 * @author Antonio Revilla
 */
public class PagosQRVista extends PantallaBase {

    private final PagoQRControlador controlador;
    private final Pila lista = new Pila();
    private final Pila comprobante = new Pila();

    public PagosQRVista(MenuVista menu, ClienteRESTTicketPremium clienteRest) {
        super(menu, "compras");
        this.controlador = registrar(new PagoQRControlador(this, clienteRest));
        Boton leer = new Boton("Leer un código QR", EstiloBoton.PRIMARIO, Iconos.Nombre.QR);
        leer.addActionListener(e -> irA("cobroqr"));
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(ComponentesTicket.cabecera("Mis compras", "Mis pagos QR", "Tus compras con código QR. Abre una para "
                + "ver su comprobante o pagarla si sigue pendiente."), BorderLayout.CENTER);
        cabecera.add(Componentes.enCentro(leer), BorderLayout.EAST);
        contenido(new Pila().agregar(cabecera).agregar(menuCompras("pagosqr"), M).agregar(mensaje, M)
                .agregar(columnas(lista, comprobante, 0.6), M));
        controlador.cargar();
    }

    public void mostrarPagos(List<PagoQRModelo> pagos) {
        lista.vaciar();
        if (pagos.isEmpty()) {
            lista.agregar(Componentes.estadoVacio(Iconos.Nombre.QR, "Aún no tienes pagos con QR",
                    "Al pagar tus boletos con un código QR, el pago aparecerá aquí."));
        } else {
            lista.agregar(tablaPagos(pagos, false, p -> {
                if (p.isCompletado()) {
                    controlador.ver(p.getReferencia());
                } else {
                    ir(new CobroQRVista(menu, menu.getClienteRest(), p.getReferencia()));
                }
            }));
        }
        refrescar(this);
    }

    public void mostrarComprobante(PagoQRModelo pago) {
        comprobante.vaciar();
        comprobante.agregar(comprobante(pago));
        refrescar(this);
    }

    /** Tabla de pagos QR; con cliente=true agrega la columna del cliente (dashboard del administrador). */
    static JComponent tablaPagos(List<PagoQRModelo> pagos, boolean cliente,
            java.util.function.Consumer<PagoQRModelo> abrir) {
        List<Object[]> filas = new ArrayList<>();
        for (PagoQRModelo p : pagos) {
            filas.add(cliente
                    ? new Object[]{p.getFactura(), Formato.fecha(p.getFecha()), Componentes.valorO(p.getCliente()) + " · "
                        + Componentes.valorO(p.getCedula()), p.getEstadoTexto(), Formato.importe(p.getImporte())}
                    : new Object[]{p.getFactura(), Formato.fecha(p.getFecha()), p.getEstadoTexto(),
                        Formato.importe(p.getImporte())});
        }
        String[] columnas = cliente ? new String[]{"Factura", "Fecha", "Cliente", "Estado", "Importe"}
                : new String[]{"Factura", "Fecha", "Estado", "Importe"};
        return new Pila()
                .agregar(ComponentesTicket.tabla(columnas, filas, Set.of(columnas.length - 1),
                        fila -> abrir.accept(pagos.get(fila))))
                .agregar(Componentes.etiqueta("Toca un pago para abrirlo.", LEYENDA,
                        TEXTO_SECUNDARIO), XS);
    }

    /** Comprobante electrónico del pago con QR (también se muestra en la factura). */
    static Caja comprobante(PagoQRModelo p) {
        Caja caja = Componentes.tarjeta();
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(new Pila().agregar(Componentes.sobretitulo("Comprobante electrónico"))
                .agregar(Componentes.etiqueta(Componentes.valorO(p.getFactura()), TITULO, TEXTO), XXS), BorderLayout.CENTER);
        cabecera.add(Componentes.enCentro(p.isCompletado()
                ? Componentes.chip("Completado", EXITO_FONDO, EXITO_TEXTO, Iconos.Nombre.EXITO, EXITO_TEXTO)
                : Componentes.chip(p.getEstadoTexto(), ADVERTENCIA_FONDO, ADVERTENCIA_TEXTO,
                        Iconos.Nombre.ADVERTENCIA, ADVERTENCIA_RELLENO)), BorderLayout.EAST);
        caja.agregar(cabecera);
        caja.agregar(Componentes.filaDato("Fecha", Formato.fecha(p.getFecha()), false), S);
        caja.agregar(new Componentes.Texto("Referencia " + Componentes.valorO(p.getReferencia()), LEYENDA,
                TEXTO_SECUNDARIO));
        if (p.getCliente() != null) {
            caja.agregar(Componentes.filaDato("Cliente", Componentes.valorO(p.getCliente()) + " · "
                + Componentes.valorO(p.getCedula()), false));
        }
        caja.agregar(Componentes.filaDato("Cuenta debitada", Componentes.valorO(p.getCuentaOrigen()), false));
        if (p.getSaldoCuenta() != null) {
            caja.agregar(Componentes.filaDato("Saldo de la cuenta", Formato.importe(p.getSaldoCuenta()), false));
        }
        caja.agregar(Componentes.lineaDivisoria(), XS);
        caja.agregar(Componentes.filaDato("Importe", Formato.importe(p.getImporte()), true), XS);
        return caja;
    }

    /** Imagen PNG del código QR que entrega el servidor. */
    static JLabel imagenQR(byte[] png, int lado) {
        JLabel etiqueta = new JLabel();
        try {
            BufferedImage imagen = ImageIO.read(new ByteArrayInputStream(png));
            if (imagen != null) {
                etiqueta.setIcon(new ImageIcon(imagen.getScaledInstance(lado, lado, java.awt.Image.SCALE_SMOOTH)));
            }
        } catch (IOException ex) {
            etiqueta.setText("No se pudo mostrar el código QR.");
        }
        etiqueta.getAccessibleContext().setAccessibleName("Código QR de pago");
        return etiqueta;
    }
}
