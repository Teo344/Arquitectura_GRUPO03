package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.AsientoControlador;
import ec.edu.monster.modelo.AsientoModelo;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.PlanoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Paso 2 · Selección de Asientos: plano del estadio y localidades con su precio oficial de la FIFA. Tocar un asiento
 * libre lo agrega al carrito; tocarlo otra vez lo quita.
 */
public class AsientosVista extends PantallaBase {

    private final PartidoModelo partido;
    private final AsientoControlador controlador;
    private final Pila plano = new Pila();
    private final Pila precios = new Pila();
    private final Pila ocupantes = new Pila();
    private final JPanel seleccion = new JPanel(new FlowLayout(FlowLayout.LEFT, XS, XS));
    private final JPanel libres = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));

    public AsientosVista(MenuVista menu, ClienteRESTTicketPremium clienteRest, PartidoModelo partido) {
        super(menu, "partidos");
        this.partido = partido;
        this.controlador = registrar(new AsientoControlador(this, clienteRest));

        Boton cambiar = new Boton("Cambiar de partido", EstiloBoton.TEXTO, Iconos.Nombre.VOLVER);
        cambiar.addActionListener(e -> irA("partidos"));
        libres.setOpaque(false);
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(new Pila()
                .agregar(Componentes.etiqueta(partido.getEquipoLocal() + " vs " + partido.getEquipoVisita(),
                        TITULAR_MEDIANO, TEXTO))
                .agregar(Componentes.fila(6,
                        new JLabel(Iconos.icono(Iconos.Nombre.CALENDARIO, TEXTO_SECUNDARIO, 16)),
                        Componentes.etiqueta(Formato.fecha(partido.getFecha()), CUERPO, TEXTO_SECUNDARIO),
                        new JLabel(Iconos.icono(Iconos.Nombre.ESTADIO, TEXTO_SECUNDARIO, 16)),
                        Componentes.etiqueta(partido.getEstadio() + ", " + partido.getCiudad(), CUERPO,
                                TEXTO_SECUNDARIO)), XXS), BorderLayout.CENTER);
        cabecera.add(Componentes.enCentro(libres), BorderLayout.EAST);

        seleccion.setOpaque(false);
        Caja localidades = Componentes.tarjeta();
        localidades.agregar(Componentes.etiqueta("Localidades y precios", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO));
        localidades.agregar(precios, S);
        Caja tuSeleccion = new Caja(VERDE_SUAVE, BORDE_SUAVE, RADIO_TARJETA, 0, Componentes.MARGEN_SOMBRA, L);
        tuSeleccion.agregar(Componentes.etiqueta("Tu selección en este partido", CUERPO_GRANDE_NEGRITA.deriveFont(17f),
                TEXTO));
        tuSeleccion.agregar(seleccion, S);
        Boton carrito = new Boton("Ir al carrito", EstiloBoton.PRIMARIO, Iconos.Nombre.CARRITO);
        carrito.addActionListener(e -> irA("carrito"));
        Boton otro = new Boton("Agregar otro partido", EstiloBoton.TEXTO, null);
        otro.addActionListener(e -> irA("partidos"));
        tuSeleccion.agregar(ancho(carrito), M);
        tuSeleccion.agregar(ancho(otro), XS);

        Pila izquierda = new Pila()
                .agregar(new Componentes.Texto("Toca un asiento libre para agregarlo a tu carrito; tócalo otra vez "
                        + "para quitarlo.", CUERPO, TEXTO_SECUNDARIO))
                .agregar(plano, S);
        Pila derecha = new Pila().agregar(localidades).agregar(tuSeleccion, M);

        contenido(new Pila()
                .agregar(ComponentesTicket.pasos(2))
                .agregar(Componentes.fila(0, cambiar), M)
                .agregar(cabecera, XS)
                .agregar(mensaje, M)
                .agregar(columnas(izquierda, derecha, 0.7), M)
                .agregar(ocupantes, L));
        controlador.cargar(partido.getCodigo());
    }

    public void mostrarPlano(PlanoModelo datos, Map<String, LocalidadModelo> oficiales) {
        libres.removeAll();
        libres.add(Componentes.chip(datos.getLibres() + " asientos libres", VERDE_SUAVE, VERDE_HOVER,
                Iconos.Nombre.ASIENTO, VERDE_HOVER));
        plano.vaciar();
        plano.agregar(ComponentesTicket.plano(datos, oficiales, false, null, this::tocar));

        precios.vaciar();
        if (oficiales.isEmpty()) {
            precios.agregar(new Componentes.Texto("No quedan boletos para este partido.", CUERPO, TEXTO_SECUNDARIO));
        }
        for (LocalidadModelo localidad : oficiales.values()) {
            JLabel precio = Componentes.etiqueta(Formato.importe(localidad.getPrecio()), CUERPO_GRANDE_NEGRITA, BOSQUE);
            precios.agregar(new ComponentesNube.FilaLista(Iconos.Nombre.ASIENTO, false, localidad.getDescripcion(),
                    localidad.getDisponibilidad() + " disponibles", precio, null), XS);
        }

        seleccion.removeAll();
        if (datos.getMios().isEmpty()) {
            seleccion.add(new Componentes.Texto("Aún no eliges asientos.", CUERPO, TEXTO_SECUNDARIO));
        }
        for (AsientoModelo mio : datos.getMios()) {
            seleccion.add(Componentes.chip(mio.getLocalidad() + " · " + mio.getEtiqueta(), DURAZNO, DURAZNO_TEXTO,
                    Iconos.Nombre.ASIENTO, DURAZNO_TEXTO));
        }
        ocupantes.vaciar();
        if (menu.getSesion().isAdmin()) {
            ocupantes.agregar(ComponentesTicket.tablaOcupantes(datos, a -> {
                if (a.getNumFactura() != null && !a.getNumFactura().isBlank()) {
                    controlador.verFactura(a.getNumFactura());
                }
            }));
        }
        refrescar(this);
    }

    public void abrirFactura(FacturaModelo factura) {
        ir(new FacturaVista(menu, factura, "partidos"));
    }

    private void tocar(AsientoModelo asiento) {
        mensaje.ocultar();
        if (asiento.isReservadoPorMi()) {
            controlador.liberar(partido.getCodigo(), asiento.getCodigo());
        } else {
            controlador.reservar(partido.getCodigo(), asiento.getCodigo());
        }
    }

    static JPanel ancho(java.awt.Component componente) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(componente);
        return panel;
    }

    /** Al tocar un asiento el plano no se mueve: el asiento cambia de color. */
    @Override
    protected boolean subirConAviso() {
        return false;
    }
}
