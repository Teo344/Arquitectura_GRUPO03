package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.CuentaControlador;
import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.MovimientoModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.IconoEnCaja;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.Componentes.SelectorSegmentado;
import java.awt.BorderLayout;
import java.util.List;
import javax.swing.JPanel;

/**
 * Consulta de cuenta (RF-03) y de movimientos (RF-04). El cajero consulta cualquier cuenta; el cliente solo las
 * suyas (una ajena responde CTA-001, igual que una inexistente).
 */
public class CuentaVista extends PantallaBase {

    private enum Modo {
        CUENTA("Datos de la cuenta", Iconos.Nombre.CUENTA),
        MOVIMIENTOS("Movimientos", Iconos.Nombre.MOVIMIENTOS);

        private final String etiqueta;
        private final Iconos.Nombre icono;

        Modo(String etiqueta, Iconos.Nombre icono) {
            this.etiqueta = etiqueta;
            this.icono = icono;
        }
    }

    private final CuentaControlador controlador;

    private Modo modo;
    private CuentaModelo datosCuenta;
    private List<MovimientoModelo> movimientos;
    private String cuentaMovimientos = "";

    private final SelectorSegmentado<Modo> selector;
    private final CampoTexto cuenta = new CampoTexto("Número de cuenta", "00100001",
            "8 dígitos, por ejemplo 00100001", false);
    private final Boton consultar = new Boton("", EstiloBoton.PRIMARIO, null);
    private final Pila resultado = new Pila();

    public CuentaVista(MenuVista menu, ClienteRESTEureka clienteRest, boolean verMovimientos) {
        super(menu, "Consultas", "Cuentas y movimientos");
        this.controlador = registrar(new CuentaControlador(clienteRest));
        this.modo = verMovimientos ? Modo.MOVIMIENTOS : Modo.CUENTA;

        selector = new SelectorSegmentado<>(List.of(Modo.values()), modo, m -> m.etiqueta, m -> m.icono, m -> {
            modo = m;
            mensaje.ocultar();
            actualizarModo();
        });
        consultar.addActionListener(e -> consultar());
        cuenta.alConfirmar(this::consultar);

        contenido(columnas(busqueda(), resultado, 0.42));
        actualizarModo();
    }

    // ---- Métodos que usa el controlador ----

    @Override
    public void setProcesando(boolean procesando) {
        consultar.setCargando(procesando);
        cuenta.setHabilitado(!procesando);
        selector.setHabilitado(!procesando);
        if (procesando) {
            mensaje.ocultar();
        }
    }

    public void mostrarCuenta(CuentaModelo resultado) {
        datosCuenta = resultado;
        actualizarResultado();
    }

    public void mostrarMovimientos(String codigo, List<MovimientoModelo> lista) {
        cuentaMovimientos = codigo;
        movimientos = lista;
        actualizarResultado();
    }

    private void consultar() {
        if (modo == Modo.CUENTA) {
            controlador.consultarCuenta(this, cuenta.getTexto());
        } else {
            controlador.consultarMovimientos(this, cuenta.getTexto());
        }
    }

    // ---- Interfaz ----

    private Caja busqueda() {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(Componentes.sobretitulo("Consulta"));
        tarjeta.agregar(Componentes.etiqueta("Buscar una cuenta", TITULO, TEXTO), XXS);
        tarjeta.agregar(selector, M);
        tarjeta.agregar(cuenta, M);
        tarjeta.agregar(consultar, L);
        tarjeta.agregar(mensaje, M);
        return tarjeta;
    }

    private void actualizarModo() {
        consultar.setText(modo == Modo.CUENTA ? "Consultar cuenta" : "Ver movimientos");
        consultar.setIcono(modo.icono);
        actualizarResultado();
    }

    private void actualizarResultado() {
        resultado.vaciar();
        if (modo == Modo.CUENTA) {
            resultado.agregar(datosCuenta == null
                    ? Componentes.estadoVacio(Iconos.Nombre.CUENTA, "Sin consulta",
                            "Escribe un número de cuenta para ver su titular, saldo y estado.")
                    : fichaCuenta(datosCuenta));
        } else if (movimientos == null) {
            resultado.agregar(Componentes.estadoVacio(Iconos.Nombre.MOVIMIENTOS, "Sin consulta",
                    "Escribe un número de cuenta para ver su historial de movimientos."));
        } else {
            resultado.agregar(listaMovimientos(cuentaMovimientos, movimientos));
        }
        refrescar(resultado);
    }

    /** Ficha de una cuenta; también la usa Mis cuentas. */
    static Caja fichaCuenta(CuentaModelo datos) {
        Caja tarjeta = Componentes.tarjeta();
        JPanel encabezado = new JPanel(new BorderLayout(S, 0));
        encabezado.setOpaque(false);
        encabezado.add(Componentes.enCentro(new IconoEnCaja(Iconos.Nombre.CUENTA, AZUL_SUAVE, AZUL_ACCION, 44)),
                BorderLayout.WEST);
        encabezado.add(new Pila()
                .agregar(Componentes.sobretitulo("Cuenta"))
                .agregar(Componentes.etiqueta(Componentes.valorO(datos.getCodigo()), TITULO, TEXTO)),
                BorderLayout.CENTER);
        encabezado.add(Componentes.enCentro(Componentes.chipEstado(datos.getEstado())), BorderLayout.EAST);
        tarjeta.agregar(encabezado);

        tarjeta.agregar(Componentes.etiqueta("Saldo disponible", CUERPO, TEXTO_SECUNDARIO), L);
        tarjeta.agregar(Componentes.etiqueta(Componentes.formatoImporte(datos.getSaldo()), TITULAR_MEDIANO, AZUL_OSCURO));
        tarjeta.agregar(Componentes.etiqueta(datos.getMoneda() == null ? "" : datos.getMoneda(), BOTON, CIAN_TEXTO));
        tarjeta.agregar(Componentes.lineaDivisoria(), M);
        tarjeta.agregar(Componentes.filaDato("Titular", Componentes.valorO(datos.getTitular()), false));
        tarjeta.agregar(Componentes.filaDato("Sucursal", Componentes.valorO(datos.getSucursal()), false));
        tarjeta.agregar(Componentes.filaDato("Fecha de creación", Componentes.valorO(datos.getFechaCreacion()), false));
        return tarjeta;
    }

    /** Historial de movimientos de una cuenta; también lo usa Mis cuentas. */
    static Caja listaMovimientos(String codigo, List<MovimientoModelo> lista) {
        if (lista.isEmpty()) {
            return Componentes.estadoVacio(Iconos.Nombre.INFO, "Cuenta " + codigo, "La cuenta no registra movimientos.");
        }
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(ComponentesNube.encabezado("Cuenta " + codigo, "Historial de movimientos",
                Componentes.chip(lista.size() + " movimientos", AZUL_SUAVE, AZUL_HOVER)));
        for (int i = 0; i < lista.size(); i++) {
            if (i > 0) {
                tarjeta.agregar(Componentes.lineaDivisoria());
            }
            tarjeta.agregar(Componentes.itemMovimiento(lista.get(i)), i == 0 ? S : 0);
        }
        return tarjeta;
    }
}
