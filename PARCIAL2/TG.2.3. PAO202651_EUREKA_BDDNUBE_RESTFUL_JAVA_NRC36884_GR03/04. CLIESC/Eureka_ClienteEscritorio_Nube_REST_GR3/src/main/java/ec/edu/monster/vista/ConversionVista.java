package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.ConversionControlador;
import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.SaldosConvertidosModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.IconoEnCaja;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.Componentes.SelectorSegmentado;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JPanel;

/**
 * Conversión de monedas (RF-09) y, para el cliente, el equivalente de todos sus saldos en otra moneda (RF-10). La
 * tasa la obtiene el servidor de Frankfurter; si la API no responde, el servidor usa la última tasa conocida y la
 * pantalla muestra su advertencia.
 */
public class ConversionVista extends PantallaBase {

    private enum Modo {
        IMPORTE("Un importe", Iconos.Nombre.CONVERSION),
        SALDOS("Mis saldos", Iconos.Nombre.CUENTA);

        private final String etiqueta;
        private final Iconos.Nombre icono;

        Modo(String etiqueta, Iconos.Nombre icono) {
            this.etiqueta = etiqueta;
            this.icono = icono;
        }
    }

    private final ConversionControlador controlador;
    private Modo modo = Modo.IMPORTE;

    private final SelectorSegmentado<Modo> selector;
    private final CampoTexto importe = new CampoTexto("Importe", "100.00", "Mayor que cero, máximo dos decimales", false);
    private final ListaDesplegable<String> origen = new ListaDesplegable<>("Moneda de origen", null);
    private final ListaDesplegable<String> destino = new ListaDesplegable<>("Moneda de destino",
            "Monedas publicadas por el Banco Central Europeo (Frankfurter)");
    private final Boton convertir = new Boton("Convertir", EstiloBoton.PRIMARIO, Iconos.Nombre.CONVERSION);
    private final Pila resultado = new Pila();

    public ConversionVista(MenuVista menu, ClienteRESTEureka clienteRest, SesionModelo sesion) {
        super(menu, "Conversión de monedas", "Tasas del día obtenidas por el servidor (Frankfurter)");
        this.controlador = registrar(new ConversionControlador(this, clienteRest));

        origen.setOpciones(ConversionControlador.MONEDAS);
        destino.setOpciones(ConversionControlador.MONEDAS);
        origen.setSeleccion("USD");
        destino.setSeleccion("EUR");
        selector = new SelectorSegmentado<>(List.of(Modo.values()), modo, m -> m.etiqueta, m -> m.icono, m -> {
            modo = m;
            mensaje.ocultar();
            actualizarModo();
        });
        // Convertir saldos es solo del cliente: el cajero no tiene cuentas propias
        selector.setVisible(sesion.esCliente());
        convertir.addActionListener(e -> ejecutar());
        importe.alConfirmar(this::ejecutar);

        contenido(columnas(formulario(), resultado, 0.42));
        actualizarModo();
    }

    // ---- Métodos que usa el controlador ----

    @Override
    public void setProcesando(boolean procesando) {
        convertir.setCargando(procesando);
        selector.setHabilitado(!procesando);
        importe.setHabilitado(!procesando);
        origen.setHabilitado(!procesando);
        destino.setHabilitado(!procesando);
        if (procesando) {
            mensaje.ocultar();
        }
    }

    public void mostrarConversion(ConversionModelo c) {
        resultado.vaciar();
        Caja tarjeta = Componentes.tarjeta();
        JPanel encabezado = new JPanel(new BorderLayout(S, 0));
        encabezado.setOpaque(false);
        encabezado.add(Componentes.enCentro(new IconoEnCaja(Iconos.Nombre.CONVERSION, AZUL_SUAVE, AZUL_ACCION, 44)),
                BorderLayout.WEST);
        encabezado.add(new Pila()
                .agregar(Componentes.sobretitulo("Resultado"))
                .agregar(Componentes.etiqueta(ComponentesNube.importeConMoneda(c.importe(), c.monedaOrigen()) + " equivalen a",
                        CUERPO_GRANDE, TEXTO_SECUNDARIO), XXS), BorderLayout.CENTER);
        tarjeta.agregar(encabezado);
        tarjeta.agregar(Componentes.etiqueta(Componentes.formatoImporte(c.importeConvertido()), TITULAR_MEDIANO,
                AZUL_OSCURO), M);
        tarjeta.agregar(Componentes.etiqueta(c.monedaDestino(), BOTON, CIAN_TEXTO));
        if (c.advertencia() != null && !c.advertencia().isBlank()) {
            tarjeta.agregar(ComponentesNube.advertencia(c.advertencia()), M);
        }
        tarjeta.agregar(Componentes.lineaDivisoria(), M);
        tarjeta.agregar(Componentes.filaDato("Tasa", c.tasa() == null ? "-"
                : "1 " + c.monedaOrigen() + " = " + c.tasa().toPlainString() + " " + c.monedaDestino(), false));
        tarjeta.agregar(Componentes.filaDato("Fecha de la tasa", Componentes.valorO(c.fechaTasa()), false));
        tarjeta.agregar(Componentes.filaDato("Proveedor", Componentes.valorO(c.proveedor()), false));
        tarjeta.agregar(Componentes.filaDato("Origen de la tasa", c.desdeCache() ? "Caché del servidor (30 min)"
                : "Consulta en línea", false));
        resultado.agregar(tarjeta);
        refrescar(resultado);
    }

    public void mostrarSaldos(SaldosConvertidosModelo s) {
        resultado.vaciar();
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(ComponentesNube.encabezado("Mis saldos", "Equivalente en " + s.monedaDestino(),
                Componentes.chip(s.saldos().size() + " cuentas", AZUL_SUAVE, AZUL_HOVER)));
        if (s.advertencia() != null && !s.advertencia().isBlank()) {
            tarjeta.agregar(ComponentesNube.advertencia(s.advertencia()), M);
        }
        for (int i = 0; i < s.saldos().size(); i++) {
            SaldosConvertidosModelo.SaldoConvertido saldo = s.saldos().get(i);
            tarjeta.agregar(Componentes.lineaDivisoria(), i == 0 ? M : 0);
            String convertido = saldo.saldoConvertido() == null ? "Sin tasa"
                    : ComponentesNube.importeConMoneda(saldo.saldoConvertido(), s.monedaDestino());
            tarjeta.agregar(Componentes.filaDato(saldo.cuenta() + "  ·  "
                    + ComponentesNube.importeConMoneda(saldo.saldo(), saldo.moneda()), convertido, false));
        }
        tarjeta.agregar(Componentes.lineaDivisoria());
        tarjeta.agregar(Componentes.filaDato("Total", s.total() == null ? "-"
                : ComponentesNube.importeConMoneda(s.total(), s.monedaDestino()), true));
        resultado.agregar(tarjeta);
        refrescar(resultado);
    }

    private void ejecutar() {
        if (modo == Modo.IMPORTE) {
            controlador.convertir(importe.getTexto(), origen.getSeleccion(), destino.getSeleccion());
        } else {
            controlador.convertirSaldos(destino.getSeleccion());
        }
    }

    // ---- Interfaz ----

    private Caja formulario() {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(Componentes.sobretitulo("Conversión"));
        tarjeta.agregar(Componentes.etiqueta("¿Cuánto es en otra moneda?", TITULO, TEXTO), XXS);
        tarjeta.agregar(selector, M);
        tarjeta.agregar(importe, M);
        tarjeta.agregar(origen, M);
        tarjeta.agregar(destino, M);
        tarjeta.agregar(convertir, L);
        tarjeta.agregar(mensaje, M);
        return tarjeta;
    }

    private void actualizarModo() {
        boolean saldos = modo == Modo.SALDOS;
        importe.setVisible(!saldos);
        origen.setVisible(!saldos);
        convertir.setText(saldos ? "Convertir mis saldos" : "Convertir");
        resultado.vaciar();
        resultado.agregar(Componentes.estadoVacio(Iconos.Nombre.CONVERSION, "Sin conversión",
                saldos ? "Elige la moneda de destino para ver tus saldos convertidos."
                        : "Escribe un importe y elige las monedas para ver su equivalente."));
        refrescar(this);
    }
}
