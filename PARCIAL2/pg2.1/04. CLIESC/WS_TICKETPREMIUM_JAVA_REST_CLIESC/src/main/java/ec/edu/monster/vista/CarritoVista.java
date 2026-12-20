package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.CarritoControlador;
import ec.edu.monster.modelo.AsientoModelo;
import ec.edu.monster.modelo.AsistenteModelo;
import ec.edu.monster.modelo.ItemCarritoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.IconoEnCaja;
import ec.edu.monster.vista.Componentes.Pila;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JPanel;

/**
 * Paso 3 · Carrito: asientos reservados de uno o varios partidos, quién se sentará en cada uno y el subtotal.
 */
public class CarritoVista extends PantallaBase {

    private final ClienteRESTTicketPremium clienteRest;
    private final CarritoControlador controlador;
    private final Pila cuerpo = new Pila();
    private final Map<String, CampoTexto[]> campos = new LinkedHashMap<>();
    private List<ItemCarritoModelo> items = List.of();

    public CarritoVista(MenuVista menu, ClienteRESTTicketPremium clienteRest) {
        super(menu, "carrito");
        this.clienteRest = clienteRest;
        this.controlador = registrar(new CarritoControlador(this, clienteRest));
        contenido(new Pila()
                .agregar(ComponentesTicket.pasos(3))
                .agregar(ComponentesTicket.cabecera("Paso 3 · Carrito", "Tu carrito",
                        "Cada asiento queda reservado 10 minutos y es para una persona distinta: escribe su nombre y cédula."), M)
                .agregar(mensaje, M)
                .agregar(cuerpo, M));
        controlador.cargar();
    }

    public void mostrarItems(List<ItemCarritoModelo> nuevos) {
        guardarAsistentes();
        items = nuevos;
        sugerirComprador();
        campos.clear();
        cuerpo.vaciar();
        if (items.isEmpty()) {
            Caja vacio = Componentes.estadoVacio(Iconos.Nombre.CARRITO, "Tu carrito está vacío",
                    "Elige un partido y toca los asientos que quieras en el plano del estadio.");
            Boton ver = new Boton("Ver partidos", EstiloBoton.PRIMARIO, null);
            ver.addActionListener(e -> irA("partidos"));
            vacio.agregarCentrado(ver, L);
            cuerpo.agregar(vacio);
            refrescar(this);
            return;
        }
        Map<String, List<ItemCarritoModelo>> porPartido = new LinkedHashMap<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (ItemCarritoModelo item : items) {
            porPartido.computeIfAbsent(item.getAsiento().getCodPartido(), p -> new ArrayList<>()).add(item);
            subtotal = subtotal.add(item.getPrecio());
        }

        Caja lista = Componentes.tarjeta();
        boolean primero = true;
        for (Map.Entry<String, List<ItemCarritoModelo>> grupo : porPartido.entrySet()) {
            ItemCarritoModelo uno = grupo.getValue().get(0);
            lista.agregar(Componentes.fila(S, new IconoEnCaja(Iconos.Nombre.BALON, VERDE_PASTEL, VERDE_HOVER, 40, 20),
                    new Pila().agregar(Componentes.etiqueta(uno.getPartido(), CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO))
                            .agregar(Componentes.etiqueta(Formato.fecha(uno.getFecha()) + " · " + uno.getEstadio(),
                                    LEYENDA, TEXTO_SECUNDARIO))), primero ? 0 : L);
            primero = false;
            for (ItemCarritoModelo item : grupo.getValue()) {
                lista.agregar(boleto(item), S);
            }
        }

        Caja resumen = Componentes.tarjeta();
        resumen.agregar(Componentes.etiqueta("Resumen", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO));
        resumen.agregar(Componentes.filaDato("Asientos", String.valueOf(items.size()), false), S);
        items.stream().map(ItemCarritoModelo::getVenceEn).filter(v -> v != null).min(String::compareTo)
                .ifPresent(v -> resumen.agregar(ComponentesTicket.filaVence("Reservado", v, controlador::cargar)));
        resumen.agregar(Componentes.lineaDivisoria(), XS);
        resumen.agregar(Componentes.filaDato("Subtotal", Formato.importe(subtotal), true), XS);
        resumen.agregar(new Componentes.Texto("El IVA y el descuento por pago en efectivo se calculan en el siguiente "
                + "paso.", LEYENDA, TEXTO_SECUNDARIO), XS);
        Boton continuar = new Boton("Continuar al pago", EstiloBoton.PRIMARIO, Iconos.Nombre.SIGUIENTE);
        continuar.addActionListener(e -> {
            mensaje.ocultar();
            controlador.continuar(items, asistentes());
        });
        Boton seguir = new Boton("Seguir eligiendo", EstiloBoton.TEXTO, null);
        seguir.addActionListener(e -> irA("partidos"));
        resumen.agregar(AsientosVista.ancho(continuar), M);
        resumen.agregar(AsientosVista.ancho(seguir), XS);
        Boton vaciar = new Boton("Vaciar carrito", EstiloBoton.PELIGRO, Iconos.Nombre.BORRAR);
        vaciar.addActionListener(e -> {
            if (Componentes.confirmar(this, "¿Vaciar el carrito?",
                    List.<String[]>of(new String[]{"Asientos que quedan libres", String.valueOf(items.size())}), "Vaciar")) {
                menu.getAsistentes().clear();
                campos.clear();
                controlador.vaciar();
            }
        });
        resumen.agregar(AsientosVista.ancho(vaciar), XS);

        cuerpo.agregar(columnas(lista, resumen, 0.66));
        refrescar(this);
    }

    public void abrirPago(Map<String, AsistenteModelo> asistentes) {
        guardarAsistentes();
        ir(new PagoVista(menu, clienteRest, asistentes));
    }

    /** Un asiento: cuadro durazno con el asiento, localidad y precio, Quitar y quién se sienta. */
    private JPanel boleto(ItemCarritoModelo item) {
        AsientoModelo a = item.getAsiento();
        Caja boleto = new Caja(SUPERFICIE, DIVISOR, 18, 0, 0, M);
        JPanel fila = new JPanel(new BorderLayout(M, 0));
        fila.setOpaque(false);
        fila.add(ComponentesTicket.boletoAsiento(a.getEtiqueta(), a.getFila()), BorderLayout.WEST);
        fila.add(new Pila()
                .agregar(Componentes.etiqueta(a.getLocalidad(), CUERPO_GRANDE_SEMINEGRITA, TEXTO))
                .agregar(Componentes.etiqueta(Formato.importe(item.getPrecio()), CUERPO_GRANDE_NEGRITA, BOSQUE), XXS),
                BorderLayout.CENTER);
        Boton quitar = new Boton("Quitar", EstiloBoton.PELIGRO, Iconos.Nombre.BORRAR);
        quitar.addActionListener(e -> {
            guardarAsistentes();
            controlador.quitar(a.getCodigo());
        });
        fila.add(Componentes.enCentro(quitar), BorderLayout.EAST);
        boleto.agregar(fila);
        CampoTexto quien = new CampoTexto("¿Quién se sienta aquí?", "Nombre y apellido", null, false);
        CampoTexto cedula = new CampoTexto("Su cédula", "10 dígitos", null, false);
        AsistenteModelo guardado = menu.getAsistentes().get(a.getCodigo());
        if (guardado != null) {
            quien.setTexto(guardado.getNombre());
            cedula.setTexto(guardado.getCedula());
        }
        campos.put(a.getCodigo(), new CampoTexto[]{quien, cedula});
        boleto.agregar(ComponentesNube.filaIgual(S, quien, cedula), S);
        return boleto;
    }

    /** En el primer asiento de cada partido se propone a quien compra. */
    private void sugerirComprador() {
        Map<String, AsistenteModelo> escritos = menu.getAsistentes();
        String cedula = menu.getSesion().getCedula();
        Set<String> conComprador = new HashSet<>();
        for (ItemCarritoModelo item : items) {
            AsistenteModelo escrito = escritos.get(item.getAsiento().getCodigo());
            if (escrito != null && cedula.equals(escrito.getCedula())) {
                conComprador.add(item.getFecha());
            }
        }
        for (ItemCarritoModelo item : items) {
            String codigo = item.getAsiento().getCodigo();
            if (!escritos.containsKey(codigo) && conComprador.add(item.getFecha())) {
                escritos.put(codigo, new AsistenteModelo(menu.getSesion().getNombre(), cedula));
            }
        }
    }

    private Map<String, AsistenteModelo> asistentes() {
        Map<String, AsistenteModelo> asistentes = new LinkedHashMap<>();
        campos.forEach((codigo, campo) -> asistentes.put(codigo,
                new AsistenteModelo(campo[0].getTexto().trim(), campo[1].getTexto().trim())));
        return asistentes;
    }

    private void guardarAsistentes() {
        menu.getAsistentes().putAll(asistentes());
    }
}
