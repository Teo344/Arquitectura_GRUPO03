package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.PagoQRControlador;
import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.EstablecimientoModelo;
import ec.edu.monster.modelo.PagoModelo;
import ec.edu.monster.modelo.QRValidadoModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Pago con QR (cliente): 1) leer el QR del comercio desde una imagen (ZXing, en la PC) o pegar su contenido;
 * 2) validarlo con el servidor (RF-15) y ver a quién se paga; 3) elegir la cuenta y el importe, confirmar y pagar
 * (RF-16). Al terminar muestra el comprobante (RF-17).
 */
public class PagoQRVista extends PantallaBase {

    private final PagoQRControlador controlador;

    private final Boton elegirImagen = new Boton("Elegir imagen del QR", EstiloBoton.SECUNDARIO, Iconos.Nombre.IMAGEN);
    private final CampoTexto contenido = new CampoTexto("Contenido o token del QR", "EUREKABANK|PAY|...",
            "Se llena solo al elegir la imagen; también puedes pegarlo", false);
    private final Boton validar = new Boton("Validar QR", EstiloBoton.PRIMARIO, Iconos.Nombre.QR);
    private final ListaDesplegable<CuentaModelo> cuenta = new ListaDesplegable<CuentaModelo>("Cuenta de origen",
            "Debe ser de la misma moneda que la cuenta del comercio")
            .conTexto(c -> c.getCodigo() + "  ·  " + Componentes.valorO(c.getMoneda()) + "  ·  saldo "
            + Componentes.formatoImporte(c.getSaldo()));
    private final CampoTexto importe = new CampoTexto("Importe a pagar", "25.00",
            "Mayor que cero y con máximo dos decimales", false);
    private final Boton pagar = new Boton("Pagar", EstiloBoton.PRIMARIO, Iconos.Nombre.COMPROBANTE);
    private final Pila pasoPago = new Pila();
    private final Pila derecha = new Pila();

    private QRValidadoModelo validado;
    private List<CuentaModelo> cuentas = List.of();

    public PagoQRVista(MenuVista menu, ClienteRESTEureka clienteRest) {
        super(menu, "Pagar con QR", "Paga en un comercio afiliado desde una de tus cuentas");
        this.controlador = registrar(new PagoQRControlador(this, clienteRest));

        elegirImagen.addActionListener(e -> elegirImagen());
        validar.addActionListener(e -> controlador.validar(contenido.getTexto()));
        contenido.alConfirmar(() -> controlador.validar(contenido.getTexto()));
        pagar.addActionListener(e -> controlador.preparar(validado, cuenta.getSeleccion(), importe.getTexto()));
        importe.alConfirmar(() -> controlador.preparar(validado, cuenta.getSeleccion(), importe.getTexto()));

        Pila izquierda = new Pila().agregar(tarjetaLectura()).agregar(pasoPago, M);
        contenido(columnas(izquierda, derecha, 0.48));
        pintarPago();
        derecha.agregar(Componentes.estadoVacio(Iconos.Nombre.QR, "Lee el código QR",
                "Elige la imagen del QR del comercio o pega su contenido. Después confirmas el importe y pagas."));
        controlador.cargarCuentas();
    }

    // ---- Métodos que usa el controlador ----

    @Override
    public void setProcesando(boolean procesando) {
        validar.setCargando(procesando);
        pagar.setCargando(procesando);
        elegirImagen.setEnabled(!procesando);
        contenido.setHabilitado(!procesando);
        cuenta.setHabilitado(!procesando);
        importe.setHabilitado(!procesando);
        if (procesando) {
            mensaje.ocultar();
        }
    }

    public void mostrarCuentas(List<CuentaModelo> lista) {
        cuentas = lista;
        cuenta.setOpciones(lista);
        elegirCuentaDeLaMoneda();
    }

    public void mostrarContenidoLeido(String texto) {
        contenido.setTexto(texto);
    }

    public void mostrarComercio(QRValidadoModelo qr) {
        validado = qr;
        elegirCuentaDeLaMoneda();
        pintarPago();
        derecha.vaciar();
        derecha.agregar(fichaComercio(qr.comercio()));
        refrescar(derecha);
        importe.enfocar();
    }

    public void pedirConfirmacion(QRValidadoModelo qr, CuentaModelo origen, BigDecimal monto) {
        mensaje.ocultar();
        boolean confirmado = Componentes.confirmar(this, "Confirmar pago con QR", List.of(
                new String[]{"Comercio", qr.comercio().nombre()},
                new String[]{"Cuenta del comercio", Componentes.valorO(qr.comercio().cuentaReceptora())},
                new String[]{"Cuenta de origen", origen.getCodigo()},
                new String[]{"Importe", ComponentesNube.importeConMoneda(monto, qr.comercio().moneda())}), "Pagar");
        if (confirmado) {
            controlador.pagar(qr, origen, monto);
        }
    }

    public void mostrarComprobante(PagoModelo pago) {
        validado = null;
        contenido.setTexto("");
        importe.setTexto("");
        pintarPago();
        derecha.vaciar();
        derecha.agregar(Componentes.tarjetaResultado("Pago registrado", filasComprobante(pago)));
        refrescar(derecha);
        controlador.cargarCuentas();   // el saldo de la cuenta de origen cambió
    }

    // ---- Interfaz ----

    private void elegirImagen() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Elegir la imagen del código QR");
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes (PNG, JPG, GIF, BMP)", "png", "jpg", "jpeg",
                "gif", "bmp"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            controlador.leerImagen(selector.getSelectedFile());
        }
    }

    /** Preselecciona una cuenta de la misma moneda que el comercio (si no, el servidor respondería MOV-004). */
    private void elegirCuentaDeLaMoneda() {
        if (validado == null) {
            return;
        }
        for (CuentaModelo c : cuentas) {
            if (PagoQRControlador.mismaMoneda(c.getMoneda(), validado.comercio().moneda())) {
                cuenta.setSeleccion(c);
                return;
            }
        }
    }

    private Caja tarjetaLectura() {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(ComponentesNube.encabezado("Paso 1", "Leer el código QR", null));
        tarjeta.agregar(new Componentes.Texto("La imagen se decodifica en tu PC con ZXing; el servidor solo recibe el "
                + "contenido para validarlo.", LEYENDA, TEXTO_SECUNDARIO), XXS);
        tarjeta.agregar(elegirImagen, M);
        tarjeta.agregar(contenido, M);
        tarjeta.agregar(validar, L);
        tarjeta.agregar(mensaje, M);
        return tarjeta;
    }

    private void pintarPago() {
        pasoPago.vaciar();
        if (validado != null) {
            Caja tarjeta = Componentes.tarjeta();
            tarjeta.agregar(ComponentesNube.encabezado("Paso 2", "Pagar a " + validado.comercio().nombre(), null));
            tarjeta.agregar(cuenta, M);
            tarjeta.agregar(importe, M);
            tarjeta.agregar(pagar, L);
            tarjeta.agregar(new Componentes.Texto("Si el envío falla y lo reintentas, no se cobra dos veces: el pago "
                    + "lleva una clave única.", LEYENDA, TEXTO_SECUNDARIO), S);
            pasoPago.agregar(tarjeta);
        }
        refrescar(pasoPago);
    }

    private static Caja fichaComercio(EstablecimientoModelo comercio) {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(ComponentesNube.encabezado("QR válido", comercio.nombre(), Componentes.chipEstado(comercio.estado())));
        tarjeta.agregar(Componentes.lineaDivisoria(), M);
        tarjeta.agregar(Componentes.filaDato("RUC", Componentes.valorO(comercio.ruc()), false));
        tarjeta.agregar(Componentes.filaDato("Dirección", Componentes.valorO(comercio.direccion()), false));
        tarjeta.agregar(Componentes.filaDato("Cuenta que recibe", Componentes.valorO(comercio.cuentaReceptora()), false));
        tarjeta.agregar(Componentes.filaDato("Moneda", Componentes.valorO(comercio.moneda()), false));
        return tarjeta;
    }

    static List<String[]> filasComprobante(PagoModelo pago) {
        return List.of(
                new String[]{"Importe", ComponentesNube.importeConMoneda(pago.importe(), pago.moneda())},
                new String[]{"Referencia", Componentes.valorO(pago.referencia())},
                new String[]{"Fecha", ComponentesNube.formatoFecha(pago.fechaPago())},
                new String[]{"Comercio", Componentes.valorO(pago.establecimiento())},
                new String[]{"Cuenta de origen", Componentes.valorO(pago.cuentaOrigen())},
                new String[]{"Cuenta del comercio", Componentes.valorO(pago.cuentaDestino())},
                new String[]{"Cliente", Componentes.valorO(pago.cliente())},
                new String[]{"Estado", Componentes.valorO(pago.estado())},
                new String[]{"Movimientos", "Débito N.º " + valor(pago.movDebito()) + " · crédito N.º "
                    + valor(pago.movCredito())});
    }

    private static String valor(Integer numero) {
        return numero == null ? "-" : numero.toString();
    }
}
