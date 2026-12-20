package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.CobroQRControlador;
import ec.edu.monster.modelo.CobroQRModelo;
import ec.edu.monster.modelo.CuentaBancoModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.servicio.LectorQR;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.util.List;
import java.util.UUID;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Pago con QR (como /PagoQR del web): lee un código desde una imagen o su contenido y muestra el cobro, que se paga
 * desde una cuenta del banco. Quien hizo la compra ve además el código para pagarlo desde otro equipo y puede cancelar.
 *
 * @author Antonio Revilla
 */
public class CobroQRVista extends PantallaBase {

    private final CobroQRControlador controlador;
    private final Pila cuerpo = new Pila();
    private final CampoTexto contenido = new CampoTexto("Contenido del código QR", "http://.../PagoQR/...",
            "Lee el código desde una imagen (foto o captura) o pega su contenido.", false);

    /** token: el cobro que se abre, o null para leer un código. */
    public CobroQRVista(MenuVista menu, ClienteRESTTicketPremium clienteRest, String token) {
        super(menu, "compras");
        this.controlador = registrar(new CobroQRControlador(this, clienteRest));
        Boton volver = new Boton("Volver a mis pagos QR", EstiloBoton.TEXTO, Iconos.Nombre.VOLVER);
        volver.addActionListener(e -> irA("pagosqr"));
        contenido(new Pila()
                .agregar(Componentes.fila(0, volver))
                .agregar(ComponentesTicket.cabecera("Pago con QR", token == null ? "Leer un código" : "Paga tu código",
                        "El banco debita tu cuenta y acredita la de TicketPremium al instante, con comprobante "
                        + "electrónico."), XS)
                .agregar(mensaje, M)
                .agregar(cuerpo, M));
        if (token == null) {
            cuerpo.agregar(lector());
        } else {
            controlador.cargar(token);
        }
    }

    /** Cuentas del cliente, con la primera que alcanza ya elegida. */
    static ListaDesplegable<CuentaBancoModelo> listaCuentas(List<CuentaBancoModelo> cuentas, BigDecimal importe) {
        ListaDesplegable<CuentaBancoModelo> lista = new ListaDesplegable<CuentaBancoModelo>("Cuenta que se debita", null)
                .conTexto(c -> c.getNumCuenta() + " · saldo " + Formato.importe(c.getSaldo())
                        + (c.alcanza(importe) ? "" : " (no alcanza)"));
        lista.setOpciones(cuentas);
        lista.setSeleccion(cuentas.stream().filter(c -> c.alcanza(importe)).findFirst().orElse(cuentas.get(0)));
        return lista;
    }

    private Caja lector() {
        Caja tarjeta = Componentes.tarjeta();
        Boton imagen = new Boton("Leer desde una imagen", EstiloBoton.SECUNDARIO, Iconos.Nombre.IMAGEN);
        imagen.addActionListener(e -> leerImagen());
        Boton ver = new Boton("Ver el cobro", EstiloBoton.PRIMARIO, Iconos.Nombre.SIGUIENTE);
        ver.addActionListener(e -> leer());
        contenido.alConfirmar(this::leer);
        tarjeta.agregar(contenido);
        tarjeta.agregar(Componentes.fila(S, imagen, ver), M);
        return tarjeta;
    }

    private void leer() {
        mensaje.ocultar();
        controlador.leer(contenido.getTexto());
    }

    private void leerImagen() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Elige la imagen del código QR");
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes (PNG, JPG, GIF, BMP)", "png", "jpg", "jpeg",
                "gif", "bmp"));
        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            contenido.setTexto(LectorQR.leer(selector.getSelectedFile()));
            leer();
        } catch (IllegalArgumentException ex) {
            mostrarMensaje(ex.getMessage(), true);
        }
    }

    private void guardarImagen(byte[] imagen, String factura) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar el código QR");
        selector.setSelectedFile(new File("qr-" + factura + ".png"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            Files.write(selector.getSelectedFile().toPath(), imagen);
            mostrarMensaje("Código guardado en " + selector.getSelectedFile().getName() + ".", false);
        } catch (IOException ex) {
            mostrarMensaje("No se pudo guardar la imagen del código.", true);
        }
    }

    public void mostrarCobro(CobroQRControlador.Cobro c) {
        CobroQRModelo cobro = c.cobro();
        Caja datos = Componentes.tarjeta();
        datos.agregar(ComponentesNube.encabezado("Cobro de " + Componentes.valorO(cobro.getBeneficiario()),
                Formato.importe(cobro.getImporte()), estado(cobro)));
        datos.agregar(Componentes.filaDato("Factura", Componentes.valorO(cobro.getFactura()), false), S);
        datos.agregar(Componentes.filaDato("Cliente", Componentes.valorO(cobro.getCliente()), false));
        datos.agregar(Componentes.filaDato("Concepto", Componentes.valorO(cobro.getConcepto()), false));
        if (cobro.isPendiente()) {
            datos.agregar(ComponentesTicket.filaVence("Tiempo para pagar", cobro.getFechaVencimiento(),
                    () -> controlador.cargar(cobro.getToken())));
            pagar(datos, cobro, c.cuentas());
        } else if (!cobro.isPagado()) {
            datos.agregar(ComponentesNube.advertencia("Este código ya no se puede pagar: la compra se anuló y los "
                    + "asientos quedaron libres."), S);
        }
        if (c.propia()) {
            Boton factura = new Boton("Ver la factura", EstiloBoton.SECUNDARIO, Iconos.Nombre.COMPROBANTE);
            factura.addActionListener(e -> controlador.verFactura(cobro.getFactura()));
            datos.agregar(AsientosVista.ancho(factura), S);
        }
        if (c.propia() && cobro.isPendiente()) {
            Boton cancelar = new Boton("Cancelar la compra", EstiloBoton.PELIGRO, Iconos.Nombre.BORRAR);
            cancelar.addActionListener(e -> {
                if (Componentes.confirmar(this, "¿Cancelar la compra?", List.of(
                        new String[]{"Factura que se anula", cobro.getFactura()},
                        new String[]{"Importe", Formato.importe(cobro.getImporte())}), "Cancelar la compra")) {
                    controlador.cancelar(cobro.getToken());
                }
            });
            datos.agregar(AsientosVista.ancho(cancelar), XS);
        }

        Pila derecha = new Pila();
        if (c.imagen() != null) {
            Caja codigo = Componentes.tarjeta();
            codigo.agregar(Componentes.etiqueta("Tu código QR", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO));
            codigo.agregar(Componentes.enCentro(PagosQRVista.imagenQR(c.imagen(), 230)), S);
            codigo.agregar(new Componentes.Texto("También puedes pagarlo desde otro equipo: escanéalo con el celular o "
                    + "con el cliente web. Esta pantalla se actualiza sola cuando se pague.", CUERPO, TEXTO_SECUNDARIO), S);
            Boton actualizar = new Boton("Actualizar estado", EstiloBoton.SECUNDARIO, Iconos.Nombre.ACTUALIZAR);
            actualizar.addActionListener(e -> controlador.cargar(cobro.getToken()));
            codigo.agregar(AsientosVista.ancho(actualizar), S);
            Boton guardar = new Boton("Guardar el código", EstiloBoton.TEXTO, Iconos.Nombre.IMAGEN);
            guardar.addActionListener(e -> guardarImagen(c.imagen(), cobro.getFactura()));
            codigo.agregar(AsientosVista.ancho(guardar), XS);
            derecha.agregar(codigo);
        } else if (c.comprobante() != null) {
            derecha.agregar(PagosQRVista.comprobante(c.comprobante()));
        }
        cuerpo.vaciar();
        cuerpo.agregar(columnas(datos, derecha, 0.58));
        refrescar(this);
    }

    public void abrirFactura(FacturaModelo factura) {
        ir(new FacturaVista(menu, factura, "pagosqr"));
    }

    private void pagar(Caja datos, CobroQRModelo cobro, List<CuentaBancoModelo> cuentas) {
        if (cuentas.isEmpty()) {
            datos.agregar(ComponentesNube.advertencia("No tienes cuentas en el banco. Muestra el código para que lo "
                    + "pague otra persona desde su cuenta."), M);
            return;
        }
        // Un intento de pago = una clave: si se repite, el banco no debita dos veces
        String clave = UUID.randomUUID().toString();
        ListaDesplegable<CuentaBancoModelo> cuenta = listaCuentas(cuentas, cobro.getImporte());
        datos.agregar(cuenta, M);
        Boton pagar = new Boton("Pagar " + Formato.importe(cobro.getImporte()), EstiloBoton.PRIMARIO, Iconos.Nombre.QR);
        pagar.addActionListener(e -> {
            CuentaBancoModelo elegida = cuenta.getSeleccion();
            if (Componentes.confirmar(this, "¿Confirmas el pago?", List.of(
                    new String[]{"Paga a", Componentes.valorO(cobro.getBeneficiario())},
                    new String[]{"Desde la cuenta", elegida == null ? "-" : elegida.getNumCuenta()},
                    new String[]{"Importe", Formato.importe(cobro.getImporte())}), "Pagar")) {
                controlador.pagar(cobro.getToken(), elegida, clave);
            }
        });
        datos.agregar(AsientosVista.ancho(pagar), S);
    }

    private static Caja estado(CobroQRModelo cobro) {
        if (cobro.isPagado()) {
            return Componentes.chip("Pagado", EXITO_FONDO, EXITO_TEXTO, Iconos.Nombre.EXITO, EXITO_TEXTO);
        }
        return cobro.isPendiente()
                ? Componentes.chip("Pendiente", ADVERTENCIA_FONDO, ADVERTENCIA_TEXTO, Iconos.Nombre.ADVERTENCIA,
                        ADVERTENCIA_RELLENO)
                : Componentes.chip("VENCIDO".equals(cobro.getEstado()) ? "Vencido" : "Anulado", ERROR_FONDO, ERROR_TEXTO, Iconos.Nombre.ERROR, ERROR_TEXTO);
    }
}
