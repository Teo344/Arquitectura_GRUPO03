package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.PlanoControlador;
import ec.edu.monster.modelo.AsientoModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.PlanoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.IconoEnCaja;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.JPanel;

/**
 * Plantilla del estadio (mashup): qué asientos están vendidos, reservados o libres en un partido. Al tocar un vendido
 * se ve su factura, el cliente que compró y quién se sienta.
 */
public class PlanoAdminVista extends PantallaBase {

    private final PlanoControlador controlador;
    private final ListaDesplegable<PartidoModelo> partido = new ListaDesplegable<PartidoModelo>("Partido", null)
            .conTexto(p -> p.getCodigo() + " · " + p.getNombre() + " · " + Formato.fecha(p.getFecha()));
    private final Pila cuerpo = new Pila();
    private final String inicial;
    private PlanoModelo plano;

    /** codigoPartido: el partido que se abre primero (desde Ventas), o null para el primero de la lista. */
    public PlanoAdminVista(MenuVista menu, ClienteRESTTicketPremium clienteRest, String codigoPartido) {
        super(menu, "admin");
        this.inicial = codigoPartido;
        this.controlador = registrar(new PlanoControlador(this, clienteRest));
        partido.alCambiar(p -> controlador.plano(p.getCodigo()));
        contenido(new Pila()
                .agregar(ComponentesTicket.cabecera("Administración", "Plano del estadio", null))
                .agregar(menuAdmin("plano", null), M)
                .agregar(mensaje, M)
                .agregar(partido, M)
                .agregar(cuerpo, M));
        controlador.cargarPartidos();
    }

    public void mostrarPartidos(List<PartidoModelo> partidos) {
        partido.setOpciones(partidos);
        if (!partidos.isEmpty()) {
            // Al seleccionarlo se carga su plano
            partido.setSeleccion(partidos.stream().filter(p -> p.getCodigo().equals(inicial)).findFirst()
                    .orElse(partidos.get(0)));
        }
    }

    public void mostrarPlano(PlanoModelo nuevo) {
        plano = nuevo;
        pintar(null);
    }

    public void abrirFactura(FacturaModelo factura) {
        ir(new FacturaVista(menu, factura, "plano"));
    }

    private void pintar(AsientoModelo elegido) {
        cuerpo.vaciar();
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, XS, 0));
        chips.setOpaque(false);
        chips.add(Componentes.chip(plano.getVendidos() + " vendidos", ERROR_FONDO, ERROR_TEXTO));
        chips.add(Componentes.chip(plano.getLibres() + " libres", VERDE_PASTEL, BOSQUE));
        chips.add(Componentes.chip(Componentes.valorO(plano.getPartido().getEstadio()), FONDO_SECCION, TEXTO_SECUNDARIO,
                Iconos.Nombre.ESTADIO, TEXTO_SECUNDARIO));
        Pila izquierda = new Pila().agregar(chips)
                .agregar(ComponentesTicket.plano(plano, null, true, elegido == null ? null : elegido.getCodigo(),
                        this::pintar), S);
        cuerpo.agregar(columnas(izquierda, detalle(elegido), 0.7));
        cuerpo.agregar(ComponentesTicket.tablaOcupantes(plano, a -> {
            if (a.getNumFactura() != null && !a.getNumFactura().isBlank()) {
                controlador.verFactura(a.getNumFactura());
            }
        }), L);
        refrescar(this);
    }

    private Caja detalle(AsientoModelo a) {
        Caja tarjeta = Componentes.tarjeta();
        if (a == null) {
            tarjeta.agregar(new IconoEnCaja(Iconos.Nombre.ASIENTO, VERDE_PASTEL, VERDE_HOVER, 48, 24));
            tarjeta.agregar(Componentes.etiqueta("Detalle del asiento", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO), S);
            tarjeta.agregar(new Componentes.Texto("Toca un asiento vendido (en coral) para ver su factura, el cliente "
                    + "y quién se sienta.", CUERPO, TEXTO_SECUNDARIO), XXS);
            return tarjeta;
        }
        tarjeta.agregar(Componentes.fila(S, ComponentesTicket.boletoAsiento(a.getEtiqueta(), a.getFila()),
                new Pila().agregar(Componentes.etiqueta(a.getLocalidad(), CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO))
                        .agregar(Componentes.chip("Vendido", ERROR_FONDO, ERROR_TEXTO), XXS)));
        tarjeta.agregar(Componentes.filaDato("Factura", Componentes.valorO(a.getNumFactura()), false), S);
        tarjeta.agregar(Componentes.filaDato("Cliente", Componentes.valorO(a.getCliente()), false));
        tarjeta.agregar(Componentes.filaDato("Cédula", Componentes.valorO(a.getCedulaCliente()), false));
        tarjeta.agregar(Componentes.filaDato("Se sienta", Componentes.valorO(a.getAsistente()) + " · "
                + Componentes.valorO(a.getCedulaAsistente()), false));
        Boton ver = new Boton("Ver factura", EstiloBoton.PRIMARIO, Iconos.Nombre.COMPROBANTE);
        ver.addActionListener(e -> controlador.verFactura(a.getNumFactura()));
        tarjeta.agregar(AsientosVista.ancho(ver), M);
        return tarjeta;
    }
}
