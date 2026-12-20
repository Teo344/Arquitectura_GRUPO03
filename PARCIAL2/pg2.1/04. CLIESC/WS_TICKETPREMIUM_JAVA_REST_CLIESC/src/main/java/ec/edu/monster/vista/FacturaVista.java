package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.FacturaControlador;
import ec.edu.monster.modelo.DetalleFacturaModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.MonedaModelo;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.JPanel;

/**
 * Factura con IVA: boletos (partido, localidad, asiento, quién se sienta), totales en dólares y en la moneda que se
 * elija, y cómo se pagó: la tabla de amortización del crédito, el comprobante del QR o el acceso para pagarlo.
 *
 * @author Antonio Revilla
 */
public class FacturaVista extends PantallaBase {

    private final FacturaControlador controlador;
    private final Pila cuerpo = new Pila();
    private FacturaModelo fa;
    private List<MonedaModelo> monedas = List.of();
    private String moneda;

    public FacturaVista(MenuVista menu, FacturaModelo factura, String volverA) {
        super(menu, "compras");
        this.controlador = registrar(new FacturaControlador(this, menu.getClienteRest()));
        Boton volver = new Boton("Volver", EstiloBoton.TEXTO, Iconos.Nombre.VOLVER);
        volver.addActionListener(e -> irA(volverA));
        contenido(new Pila().agregar(Componentes.fila(0, volver)).agregar(mensaje, M).agregar(cuerpo, M));
        mostrarFactura(factura);
        controlador.cargarMonedas();
    }

    public void mostrarMonedas(List<MonedaModelo> nuevas) {
        monedas = nuevas;
        mostrarFactura(fa);
    }

    public void mostrarFactura(FacturaModelo nueva) {
        fa = nueva;
        Caja factura = Componentes.tarjeta();
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(new Pila()
                .agregar(Componentes.sobretitulo("TicketPremium · Factura"))
                .agregar(Componentes.etiqueta("N.º " + fa.getNumero(), TITULAR_MEDIANO, TEXTO), XXS)
                .agregar(Componentes.etiqueta(Formato.fecha(fa.getFecha()), CUERPO, TEXTO_SECUNDARIO), XXS),
                BorderLayout.CENTER);
        cabecera.add(Componentes.enCentro(sello(fa)), BorderLayout.EAST);
        factura.agregar(cabecera);

        factura.agregar(Componentes.filaDato("Cliente", Componentes.valorO(fa.getCliente()), false), S);
        factura.agregar(Componentes.filaDato("Cédula", Componentes.valorO(fa.getCedula()), false));
        if (fa.isConCredito()) {
            factura.agregar(Componentes.filaDato("Crédito", (fa.getCredito() == null ? ""
                    : "N.º " + fa.getCredito().getCodigo() + " · ") + fa.getNumCuotas() + " cuotas", false));
        }
        if (fa.getCedulaVendedor() != null && !fa.getCedulaVendedor().isBlank()) {
            factura.agregar(Componentes.filaDato("Vendido por", "Administrador · " + fa.getCedulaVendedor(), false));
        }
        if (fa.getAviso() != null && !fa.getAviso().isBlank()) {
            factura.agregar(ComponentesNube.advertencia(fa.getAviso()), S);
        }
        if (fa.isPendiente()) {
            factura.agregar(ComponentesNube.advertencia("Falta pagar el código QR; si el tiempo termina, la "
                    + "compra se anula."), S);
            factura.agregar(ComponentesTicket.filaVence("Tiempo para pagar", fa.getVenceQR(),
                    () -> controlador.ver(fa.getNumero(), moneda)));
            Boton pagar = new Boton("Pagar ahora", EstiloBoton.PRIMARIO, Iconos.Nombre.QR);
            pagar.addActionListener(e -> ir(new CobroQRVista(menu, menu.getClienteRest(), fa.getTokenQR())));
            factura.agregar(Componentes.fila(S, pagar), S);
        }

        List<Object[]> filas = new ArrayList<>();
        for (DetalleFacturaModelo d : fa.getDetalles()) {
            filas.add(new Object[]{d.getPartido() + " · " + Formato.fecha(d.getFechaPartido()), d.getLocalidad(),
                "Fila " + d.getFila() + " · " + d.getNumero(), Componentes.valorO(d.getAsistente()),
                Componentes.valorO(d.getCedulaAsistente()), Formato.importe(d.getPrecioUnitario())});
        }
        factura.agregar(ComponentesTicket.tabla(new String[]{"Partido", "Localidad", "Asiento", "Se sienta", "Cédula",
            "Precio"}, filas, Set.of(5), null), M);

        Pila totales = new Pila()
                .agregar(Componentes.filaDato("Subtotal", Formato.importe(fa.getSubtotal()), false))
                .agregar(Componentes.filaDato("Descuento efectivo (12 %)", "− " + Formato.importe(fa.getDescuento()),
                        false))
                .agregar(Componentes.filaDato("IVA (15 %)", Formato.importe(fa.getIva()), false))
                .agregar(Componentes.lineaDivisoria(), XS)
                .agregar(Componentes.filaDato("Total", Formato.importe(fa.getTotal()), true), XS);
        factura.agregar(columnas(ComponentesNube.campoMoneda(monedas, moneda, fa.getConversion(), m -> {
            moneda = m;
            mensaje.ocultar();
            controlador.ver(fa.getNumero(), m);
        }), totales, 0.5), M);

        if (fa.isQr() && fa.getPagoQR() != null) {
            factura.agregar(Componentes.etiqueta("Comprobante electrónico del pago con QR",
                    CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO), L);
            factura.agregar(PagosQRVista.comprobante(fa.getPagoQR()), M);
        }
        if (fa.isConCredito() && !fa.getCuotas().isEmpty()) {
            factura.agregar(Componentes.etiqueta("Tabla de amortización", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO),
                    L);
            factura.agregar(ComponentesTicket.tablaCuotas(fa.getCuotas()), M);
            if (menu.getSesion().getCedula().equals(fa.getCedula())) {
                Boton cuotas = new Boton("Pagar cuotas", EstiloBoton.SECUNDARIO, Iconos.Nombre.TARJETA);
                cuotas.addActionListener(e -> ir(new CreditosVista(menu, menu.getClienteRest(),
                        fa.getCredito().getCodigo())));
                factura.agregar(Componentes.fila(S, cuotas), M);
            }
        }
        cuerpo.vaciar();
        cuerpo.agregar(factura);
        refrescar(this);
    }

    /** Pagada (verde), Pendiente de pago (ámbar) o Anulada (rojo), con la forma de pago. */
    private static Caja sello(FacturaModelo fa) {
        String texto = fa.getEstadoTexto() + " · " + fa.getFormaPagoTexto();
        if (fa.isPagada()) {
            return Componentes.chip(texto, EXITO_FONDO, EXITO_TEXTO, Iconos.Nombre.EXITO, EXITO_TEXTO);
        }
        return fa.isPendiente()
                ? Componentes.chip(texto, ADVERTENCIA_FONDO, ADVERTENCIA_TEXTO, Iconos.Nombre.ADVERTENCIA,
                        ADVERTENCIA_RELLENO)
                : Componentes.chip(texto, ERROR_FONDO, ERROR_TEXTO, Iconos.Nombre.ERROR, ERROR_TEXTO);
    }
}
