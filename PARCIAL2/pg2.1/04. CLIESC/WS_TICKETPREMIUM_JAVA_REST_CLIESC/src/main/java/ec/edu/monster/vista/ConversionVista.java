package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.ConversionControlador;
import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.MonedaModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.math.BigDecimal;
import java.util.List;

/**
 * Mashup de conversión de moneda: el precio de los boletos (en USD) en otra moneda con las tasas del día de
 * Frankfurter, que consulta el servidor.
 *
 * @author Antonio Revilla
 */
public class ConversionVista extends PantallaBase {

    private static final List<String> RAPIDAS = List.of("MXN", "CAD", "EUR", "COP", "PEN");

    private final ConversionControlador controlador;
    private final CampoTexto importe = new CampoTexto("Importe", "150.00", null, false);
    private final ListaDesplegable<MonedaModelo> origen = new ListaDesplegable<MonedaModelo>("De", null)
            .conTexto(m -> m.getCodigo() + " · " + m.getNombre());
    private final ListaDesplegable<MonedaModelo> destino = new ListaDesplegable<MonedaModelo>("A", null)
            .conTexto(m -> m.getCodigo() + " · " + m.getNombre());
    private final Pila resultado = new Pila();
    private List<MonedaModelo> monedas = List.of();

    /** importeInicial: el total de la compra cuando se llega desde el pago; null para el conversor libre. */
    public ConversionVista(MenuVista menu, ClienteRESTTicketPremium clienteRest, BigDecimal importeInicial) {
        super(menu, "conversion");
        this.controlador = registrar(new ConversionControlador(this, clienteRest));
        importe.setTexto(importeInicial == null ? "150.00" : importeInicial.toPlainString());
        Boton convertir = new Boton("Convertir", EstiloBoton.PRIMARIO, Iconos.Nombre.CONVERSION);
        convertir.addActionListener(e -> convertir());
        Boton invertir = new Boton("Invertir monedas", EstiloBoton.SECUNDARIO, Iconos.Nombre.TRANSFERENCIA);
        invertir.addActionListener(e -> {
            MonedaModelo a = origen.getSeleccion();
            origen.setSeleccion(destino.getSeleccion());
            destino.setSeleccion(a);
            convertir();
        });
        importe.alConfirmar(this::convertir);

        Caja formulario = Componentes.tarjeta();
        formulario.agregar(importe);
        formulario.agregar(ComponentesNube.filaIgual(S, origen, destino), M);
        formulario.agregar(Componentes.fila(S, convertir, invertir), M);
        formulario.agregar(Componentes.fila(XS, RAPIDAS.stream().map(this::rapida).toArray(Boton[]::new)), M);
        formulario.agregar(Componentes.etiqueta("Tasas de referencia del Banco Central Europeo vía Frankfurter.",
                LEYENDA, TEXTO_SECUNDARIO), S);
        contenido(new Pila()
                .agregar(ComponentesTicket.cabecera("Conversor de moneda", "¿Cuánto es en tu moneda?",
                        "Los boletos se cobran en dólares (USD). Consulta su equivalente con la tasa del día."))
                .agregar(mensaje, M)
                .agregar(columnas(formulario, resultado, 0.55), M));
        controlador.cargarMonedas();
    }

    public void mostrarMonedas(List<MonedaModelo> nuevas) {
        monedas = nuevas;
        origen.setOpciones(monedas);
        destino.setOpciones(monedas);
        monedas.stream().filter(m -> "USD".equals(m.getCodigo())).findFirst().ifPresent(origen::setSeleccion);
        monedas.stream().filter(m -> "MXN".equals(m.getCodigo())).findFirst().ifPresent(destino::setSeleccion);
        convertir();
    }

    public void mostrarConversion(ConversionModelo c) {
        resultado.vaciar();
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(Componentes.sobretitulo("Resultado"));
        tarjeta.agregar(Componentes.etiqueta(Formato.cantidad(c.getImporte()) + " " + c.getMonedaOrigen() + " =",
                CUERPO_GRANDE, TEXTO_SECUNDARIO), XS);
        tarjeta.agregar(Componentes.etiqueta(Formato.cantidad(c.getImporteConvertido()) + " " + c.getMonedaDestino(),
                TITULAR_MEDIANO, BOSQUE), XXS);
        tarjeta.agregar(Componentes.lineaDivisoria(), M);
        tarjeta.agregar(Componentes.filaDato("Tasa", "1 " + c.getMonedaOrigen() + " = " + c.getTasa().toPlainString()
                + " " + c.getMonedaDestino(), false), S);
        tarjeta.agregar(Componentes.filaDato("Fecha de la tasa", Componentes.valorO(c.getFechaTasa()), false));
        tarjeta.agregar(Componentes.filaDato("Fuente", Componentes.valorO(c.getProveedor()), false));
        if (c.getAdvertencia() != null && !c.getAdvertencia().isBlank()) {
            tarjeta.agregar(ComponentesNube.advertencia(c.getAdvertencia()), M);
        }
        resultado.agregar(tarjeta);
        refrescar(this);
    }

    /** Acceso directo a una moneda habitual de los visitantes. */
    private Boton rapida(String codigo) {
        Boton boton = new Boton(codigo, EstiloBoton.SECUNDARIO, null);
        boton.addActionListener(e -> monedas.stream().filter(m -> codigo.equals(m.getCodigo())).findFirst()
                .ifPresent(m -> {
                    destino.setSeleccion(m);
                    convertir();
                }));
        return boton;
    }

    private void convertir() {
        mensaje.ocultar();
        if (origen.getSeleccion() == null || destino.getSeleccion() == null) {
            return;
        }
        controlador.convertir(importe.getTexto(), origen.getSeleccion().getCodigo(), destino.getSeleccion().getCodigo());
    }
}
