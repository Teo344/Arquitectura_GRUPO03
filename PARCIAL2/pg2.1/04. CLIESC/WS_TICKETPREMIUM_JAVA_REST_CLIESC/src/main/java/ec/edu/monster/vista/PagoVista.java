package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.PagoControlador;
import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.CotizacionModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.ItemCarritoModelo;
import ec.edu.monster.modelo.MonedaModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.IconoEnCaja;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.swing.JPanel;

/**
 * Paso 4 · Pago: efectivo con 12 % de descuento, crédito directo del banco (3 a 18 cuotas, 16,5 % anual) con su
 * evaluación y tabla de amortización, o pago con QR (se aparta la compra y se paga el código que se genera). El
 * administrador puede vender a otro cliente. Confirma antes de pagar.
 */
public class PagoVista extends PantallaBase {

    private static final String EFECTIVO = "EFECTIVO";
    private static final String CREDITO = "CREDITO";
    private static final String QR = "QR";

    private final PagoControlador controlador;
    private final Map<String, AsistenteModelo> asistentes;
    private String forma = EFECTIVO;
    private final ListaDesplegable<Integer> cuotas = new ListaDesplegable<Integer>("Número de cuotas mensuales", null)
            .conTexto(n -> n + " cuotas");
    private final Caja opcionEfectivo;
    private final Caja opcionCredito;
    private final Caja opcionQR;
    private final ClienteRESTTicketPremium clienteRest;
    private final Pila seccionQR = new Pila();
    private final Componentes.CampoTexto comprador = new Componentes.CampoTexto("Vender a un cliente (su cédula)",
            "Vacío: la compra es tuya", null, false);
    private List<MonedaModelo> monedas = List.of();
    private String moneda;
    private final Pila credito = new Pila();
    private final Pila evaluacion = new Pila();
    private final Pila compra = new Pila();
    private CotizacionModelo cotizacion;

    public PagoVista(MenuVista menu, ClienteRESTTicketPremium clienteRest, Map<String, AsistenteModelo> asistentes) {
        super(menu, "carrito");
        this.asistentes = asistentes;
        this.clienteRest = clienteRest;
        this.controlador = registrar(new PagoControlador(this, clienteRest));
        cuotas.setOpciones(IntStream.rangeClosed(3, 18).boxed().collect(Collectors.toList()));
        cuotas.setSeleccion(6);
        cuotas.alCambiar(n -> cotizar());

        opcionEfectivo = opcion("Efectivo", "12 % de descuento sobre el subtotal.", EFECTIVO);
        opcionCredito = opcion("Crédito directo", "De 3 a 18 cuotas fijas con el banco (16,5 % anual).", CREDITO);
        opcionQR = opcion("Pago con QR", "Te damos un código para pagar desde tu cuenta del banco.", QR);
        JPanel opciones = new JPanel(new GridLayout(1, 3, S, 0));
        opciones.setOpaque(false);
        opciones.add(opcionEfectivo);
        opciones.add(opcionCredito);
        opciones.add(opcionQR);
        Caja formaPago = Componentes.tarjeta();
        if (menu.getSesion().isAdmin()) {
            Boton aplicar = new Boton("Aplicar cliente", EstiloBoton.SECUNDARIO, Iconos.Nombre.USUARIO);
            aplicar.addActionListener(e -> cotizar());
            comprador.alConfirmar(this::cotizar);
            formaPago.agregar(comprador);
            formaPago.agregar(Componentes.fila(S, aplicar), XS);
            formaPago.agregar(Componentes.lineaDivisoria(), M);
        }
        formaPago.agregar(Componentes.etiqueta("Forma de pago", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO), M);
        formaPago.agregar(opciones, M);
        credito.agregar(cuotas);
        formaPago.agregar(credito, M);
        formaPago.agregar(seccionQR, M);
        seccionQR.agregar(Componentes.fila(S, new IconoEnCaja(Iconos.Nombre.QR, VERDE_PASTEL, VERDE_HOVER, 48, 24),
                Componentes.etiqueta("Así se paga con QR", CUERPO_GRANDE_NEGRITA, TEXTO)));
        seccionQR.agregar(new Componentes.Texto("Al confirmar apartamos tus asientos y te mostramos un código QR con tu "
                + "total. Págalo desde tu cuenta del banco, ahí mismo o escaneándolo con otro equipo. Tienes 15 minutos; "
                + "si no se paga, la compra se anula y los asientos quedan libres.", CUERPO, TEXTO_SECUNDARIO), XS);
        Boton volver = new Boton("Volver al carrito", EstiloBoton.TEXTO, Iconos.Nombre.VOLVER);
        volver.addActionListener(e -> irA("carrito"));
        Pila izquierda = new Pila().agregar(formaPago).agregar(evaluacion, M);
        contenido(new Pila()
                .agregar(ComponentesTicket.pasos(4))
                .agregar(Componentes.fila(0, volver), M)
                .agregar(ComponentesTicket.cabecera("Paso 4 · Pago", "Pago", "Elige cómo pagar. Los totales incluyen el IVA."),
                        XS)
                .agregar(mensaje, M)
                .agregar(columnas(izquierda, compra, 0.6), M));
        controlador.cargarMonedas();
        elegir(EFECTIVO);
    }

    public void mostrarMonedas(List<MonedaModelo> nuevas) {
        monedas = nuevas;
        if (cotizacion != null) {
            mostrarCotizacion(cotizacion);
        }
    }

    public void mostrarCotizacion(CotizacionModelo c) {
        cotizacion = c;
        boolean esCredito = CREDITO.equals(forma);
        evaluacion.vaciar();
        if (esCredito) {
            Caja tarjeta = Componentes.tarjeta();
            if (!Boolean.TRUE.equals(c.getSujetoCredito())) {
                tarjeta.agregar(aviso(Iconos.Nombre.ADVERTENCIA, "No es sujeto de crédito",
                        "El banco indica: " + Componentes.valorO(c.getMotivos()) + ". Puedes pagar en efectivo o con QR."));
            } else if (!c.isCreditoAprobable()) {
                tarjeta.agregar(aviso(Iconos.Nombre.ADVERTENCIA, "El total supera tu monto máximo",
                        "Tu monto máximo de crédito es " + Formato.importe(c.getMontoMaximo())
                        + ". Quita asientos o paga en efectivo o con QR."));
            } else {
                JPanel fila = new JPanel(new BorderLayout());
                fila.setOpaque(false);
                fila.add(Componentes.fila(S, new IconoEnCaja(Iconos.Nombre.EXITO, EXITO_FONDO, EXITO_RELLENO, 48, 24),
                        new Pila().agregar(Componentes.etiqueta("Crédito aprobable", CUERPO_GRANDE_NEGRITA.deriveFont(17f),
                                TEXTO)).agregar(Componentes.etiqueta("Monto máximo: " + Formato.importe(c.getMontoMaximo()),
                                CUERPO, TEXTO_SECUNDARIO))), BorderLayout.WEST);
                if (!c.getCuotas().isEmpty()) {
                    fila.add(Componentes.enCentro(Componentes.chip(c.getNumCuotas() + " cuotas de "
                            + Formato.importe(c.getCuotas().get(0).getValorCuota()), VERDE_PASTEL, BOSQUE)),
                            BorderLayout.EAST);
                }
                tarjeta.agregar(fila);
                tarjeta.agregar(Componentes.etiqueta("Tabla de amortización", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO),
                        L);
                tarjeta.agregar(ComponentesTicket.tablaAmortizacion(c.getCuotas()), M);
            }
            evaluacion.agregar(tarjeta);
        }

        compra.vaciar();
        Caja resumen = Componentes.tarjeta();
        resumen.agregar(Componentes.etiqueta("Tu compra", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO));
        resumen.agregar(new Componentes.Texto("A nombre de " + Componentes.valorO(c.getCliente()) + " · "
                + Componentes.valorO(c.getCedulaCliente()), LEYENDA, TEXTO_SECUNDARIO), XXS);
        for (ItemCarritoModelo item : c.getItems()) {
            JPanel linea = new JPanel(new BorderLayout(S, 0));
            linea.setOpaque(false);
            linea.add(new Pila().agregar(Componentes.etiqueta(item.getPartido(), CUERPO_GRANDE_SEMINEGRITA, TEXTO))
                    .agregar(new Componentes.Texto(item.getAsiento().getLocalidad() + " · " + item.getAsiento().getEtiqueta()
                            + " · " + asistente(item), LEYENDA,
                            TEXTO_SECUNDARIO)), BorderLayout.CENTER);
            linea.add(Componentes.etiqueta(Formato.importe(item.getPrecio()), CUERPO_GRANDE_NEGRITA, BOSQUE),
                    BorderLayout.EAST);
            resumen.agregar(linea, S);
        }
        resumen.agregar(Componentes.lineaDivisoria(), S);
        resumen.agregar(Componentes.filaDato("Subtotal", Formato.importe(c.getSubtotal()), false), XS);
        resumen.agregar(Componentes.filaDato("Descuento efectivo (12 %)", "− " + Formato.importe(c.getDescuento()), false));
        resumen.agregar(Componentes.filaDato("IVA (15 %)", Formato.importe(c.getIva()), false));
        resumen.agregar(Componentes.lineaDivisoria(), XS);
        resumen.agregar(Componentes.filaDato("Total", Formato.importe(c.getTotal()), true), XS);
        Boton pagar = new Boton(c.isPagable() ? (QR.equals(forma) ? "Obtener el código QR " : "Pagar ")
                + Formato.importe(c.getTotal())
                : "No se puede pagar con crédito", EstiloBoton.PRIMARIO,
                esCredito ? Iconos.Nombre.TARJETA : QR.equals(forma) ? Iconos.Nombre.QR : Iconos.Nombre.EFECTIVO);
        pagar.setEnabled(c.isPagable());
        pagar.addActionListener(e -> confirmar());
        resumen.agregar(ComponentesNube.campoMoneda(monedas, moneda, c.getConversion(), m -> {
            moneda = m;
            cotizar();
        }), S);
        resumen.agregar(AsientosVista.ancho(pagar), M);
        compra.agregar(resumen);
        refrescar(this);
    }

    public void compraRealizada(FacturaModelo factura) {
        menu.getAsistentes().clear();
        ir(new FacturaVista(menu, factura, factura.getCedula().equals(menu.getSesion().getCedula()) ? "compras"
                : "ventas"));
    }

    /** Con QR la compra queda apartada: se pasa al código para pagarla. */
    public void abrirCobroQR(String token) {
        menu.getAsistentes().clear();
        ir(new CobroQRVista(menu, clienteRest, token));
    }

    private String asistente(ItemCarritoModelo item) {
        AsistenteModelo asistente = asistentes.get(item.getAsiento().getCodigo());
        return Componentes.valorO(asistente == null ? null : asistente.getNombre());
    }

    private void confirmar() {
        boolean esCredito = CREDITO.equals(forma);
        boolean esQR = QR.equals(forma);
        List<String[]> filas = new ArrayList<>();
        filas.add(new String[]{"Cliente", Componentes.valorO(cotizacion.getCliente())});
        filas.add(new String[]{"Boletos", String.valueOf(cotizacion.getItems().size())});
        filas.add(new String[]{"Forma de pago", esCredito ? "Crédito directo" : esQR ? "Pago con QR" : "Efectivo"});
        if (esCredito && !cotizacion.getCuotas().isEmpty()) {
            filas.add(new String[]{"Cuotas", cotizacion.getNumCuotas() + " de "
                + Formato.importe(cotizacion.getCuotas().get(0).getValorCuota())});
        }
        filas.add(new String[]{"Total", Formato.importe(cotizacion.getTotal())});
        if (Componentes.confirmar(this, "¿Confirmas la compra?", filas,
                esQR ? "Confirmar y ver el código" : "Confirmar y pagar")) {
            controlador.comprar(forma, cuotas.getSeleccion(), asistentes, comprador.getTexto().trim());
        }
    }

    private void elegir(String nueva) {
        forma = nueva;
        opcionEfectivo.setColores(EFECTIVO.equals(forma) ? VERDE_SUAVE : BLANCO,
                EFECTIVO.equals(forma) ? VERDE_ACCION : DIVISOR);
        opcionCredito.setColores(CREDITO.equals(forma) ? VERDE_SUAVE : BLANCO,
                CREDITO.equals(forma) ? VERDE_ACCION : DIVISOR);
        opcionQR.setColores(QR.equals(forma) ? VERDE_SUAVE : BLANCO, QR.equals(forma) ? VERDE_ACCION : DIVISOR);
        credito.setVisible(CREDITO.equals(forma));
        seccionQR.setVisible(QR.equals(forma));
        cotizar();
    }

    private void cotizar() {
        mensaje.ocultar();
        controlador.cotizar(forma, cuotas.getSeleccion() == null ? 6 : cuotas.getSeleccion(), comprador.getTexto().trim(),
                moneda);
    }

    private Caja opcion(String titulo, String detalle, String valor) {
        Caja caja = new Caja(BLANCO, DIVISOR, 20, 0, 0, M);
        caja.setGrosor(2f);
        caja.agregar(Componentes.etiqueta(titulo, CUERPO_GRANDE_NEGRITA, TEXTO));
        caja.agregar(new Componentes.Texto(detalle, CUERPO, TEXTO_SECUNDARIO), XXS);
        caja.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        caja.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                elegir(valor);
            }
        });
        return caja;
    }

    private static JPanel aviso(Iconos.Nombre icono, String titulo, String texto) {
        JPanel fila = new JPanel(new BorderLayout(S, 0));
        fila.setOpaque(false);
        fila.add(Componentes.enCentro(new IconoEnCaja(icono, DURAZNO, DURAZNO_TEXTO, 48, 24)), BorderLayout.WEST);
        fila.add(new Pila().agregar(Componentes.etiqueta(titulo, CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO))
                .agregar(new Componentes.Texto(texto, CUERPO, TEXTO_SECUNDARIO), XXS), BorderLayout.CENTER);
        return fila;
    }
}
