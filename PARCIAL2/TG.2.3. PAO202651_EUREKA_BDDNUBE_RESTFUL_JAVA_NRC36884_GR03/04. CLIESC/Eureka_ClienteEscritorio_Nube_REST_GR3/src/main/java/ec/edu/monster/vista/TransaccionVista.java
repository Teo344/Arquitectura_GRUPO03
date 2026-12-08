package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.TransaccionControlador;
import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.ResultadoTransaccionModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.modelo.TipoTransaccion;
import ec.edu.monster.modelo.TransaccionModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.Componentes.SelectorSegmentado;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.util.List;
import java.util.Locale;
import javax.swing.JLabel;

/**
 * Transacciones: el cajero registra depósitos (RF-05), retiros (RF-06) y transferencias (RF-07) sobre cualquier
 * cuenta; el cliente solo transfiere, y elige el origen entre sus cuentas activas. Captura los datos, muestra la
 * confirmación y el comprobante; las reglas las valida el TransaccionControlador.
 */
public class TransaccionVista extends PantallaBase {

    private final TransaccionControlador controlador;
    private final boolean esCliente;

    private TipoTransaccion tipo;
    private TransaccionModelo registrada;
    private ResultadoTransaccionModelo resultado;

    private final JLabel titulo = Componentes.etiqueta("", TITULO, TEXTO);
    private final SelectorSegmentado<TipoTransaccion> selector;
    private final CampoTexto cuenta = new CampoTexto("Número de cuenta", "00100001",
            "8 dígitos, por ejemplo 00100001", false);
    private final ListaDesplegable<CuentaModelo> cuentaPropia = new ListaDesplegable<CuentaModelo>(
            "Cuenta de origen", "Una de tus cuentas activas")
            .conTexto(c -> c.getCodigo() + "  ·  " + Componentes.valorO(c.getMoneda()) + "  ·  saldo "
            + Componentes.formatoImporte(c.getSaldo()));
    private final CampoTexto cuentaDestino = new CampoTexto("Cuenta de destino", "00200002",
            "Debe ser distinta de la de origen y de la misma moneda", false);
    private final CampoTexto importe = new CampoTexto("Importe", "150.00",
            "Mayor que cero y con máximo dos decimales", false);
    private final Boton continuar = new Boton("Continuar", EstiloBoton.PRIMARIO, null);
    private final Pila comprobante = new Pila();

    public TransaccionVista(MenuVista menu, ClienteRESTEureka clienteRest, SesionModelo sesion, TipoTransaccion tipo) {
        super(menu, "Transacciones", sesion.esCliente() ? "Transferencia desde una cuenta propia"
                : "Depósitos, retiros y transferencias");
        this.controlador = registrar(new TransaccionControlador(this, clienteRest));
        this.esCliente = sesion.esCliente();
        // El depósito y el retiro son solo de ventanilla
        this.tipo = esCliente ? TipoTransaccion.TRANSFERENCIA : tipo;

        selector = new SelectorSegmentado<>(List.of(TipoTransaccion.values()), this.tipo,
                TipoTransaccion::getNombreVisible, TransaccionVista::iconoDe, this::cambiarTipo);
        selector.setVisible(!esCliente);
        cuenta.setVisible(!esCliente);
        cuentaPropia.setVisible(esCliente);
        continuar.addActionListener(e -> preparar());
        cuenta.alConfirmar(() -> (this.tipo == TipoTransaccion.TRANSFERENCIA ? cuentaDestino : importe).enfocar());
        cuentaDestino.alConfirmar(importe::enfocar);
        importe.alConfirmar(this::preparar);

        contenido(columnas(formulario(), comprobante, 0.45));
        actualizarTipo();
        if (esCliente) {
            controlador.cargarCuentasPropias();
        }
    }

    // ---- Métodos que usa el controlador ----

    @Override
    public void setProcesando(boolean procesando) {
        continuar.setCargando(procesando);
        selector.setHabilitado(!procesando);
        cuenta.setHabilitado(!procesando);
        cuentaPropia.setHabilitado(!procesando);
        cuentaDestino.setHabilitado(!procesando);
        importe.setHabilitado(!procesando);
        if (procesando) {
            mensaje.ocultar();
        }
    }

    public void mostrarCuentasPropias(List<CuentaModelo> cuentas) {
        cuentaPropia.setOpciones(cuentas);
        if (cuentas.isEmpty()) {
            mostrarMensaje("No tienes cuentas activas para transferir.", true);
        }
    }

    /** El usuario revisa el resumen; solo si confirma se registra la operación. */
    public void pedirConfirmacion(TransaccionModelo modelo) {
        mensaje.ocultar();
        boolean confirmada = Componentes.confirmar(this,
                "Confirmar " + modelo.getTipo().getNombreVisible().toLowerCase(Locale.ROOT),
                resumen(modelo), "Registrar");
        if (confirmada) {
            controlador.ejecutar(modelo);
        }
    }

    public void mostrarResultado(TransaccionModelo modelo, ResultadoTransaccionModelo registro) {
        registrada = modelo;
        resultado = registro;
        importe.setTexto("");
        actualizarComprobante();
        if (esCliente) {
            controlador.cargarCuentasPropias();   // el saldo de la cuenta de origen cambió
        }
    }

    private void preparar() {
        String origen = esCliente
                ? (cuentaPropia.getSeleccion() == null ? "" : cuentaPropia.getSeleccion().getCodigo())
                : cuenta.getTexto();
        controlador.preparar(tipo, origen, cuentaDestino.getTexto(), importe.getTexto());
    }

    private void cambiarTipo(TipoTransaccion nuevo) {
        tipo = nuevo;
        mensaje.ocultar();
        resultado = null;
        registrada = null;
        actualizarTipo();
    }

    // ---- Interfaz ----

    private static Iconos.Nombre iconoDe(TipoTransaccion tipo) {
        return switch (tipo) {
            case DEPOSITO -> Iconos.Nombre.DEPOSITO;
            case RETIRO -> Iconos.Nombre.RETIRO;
            case TRANSFERENCIA -> Iconos.Nombre.TRANSFERENCIA;
        };
    }

    private Caja formulario() {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(Componentes.sobretitulo(esCliente ? "Banca en línea" : "Nueva operación"));
        tarjeta.agregar(titulo, XXS);
        tarjeta.agregar(selector, M);
        tarjeta.agregar(cuenta, M);
        tarjeta.agregar(cuentaPropia, M);
        tarjeta.agregar(cuentaDestino, M);
        tarjeta.agregar(importe, M);
        tarjeta.agregar(continuar, L);
        tarjeta.agregar(mensaje, M);
        return tarjeta;
    }

    private void actualizarTipo() {
        boolean esTransferencia = tipo == TipoTransaccion.TRANSFERENCIA;
        titulo.setText("Registrar " + tipo.getNombreVisible().toLowerCase(Locale.ROOT));
        cuenta.setEtiqueta(esTransferencia ? "Cuenta de origen" : "Número de cuenta");
        cuentaDestino.setVisible(esTransferencia);
        continuar.setIcono(iconoDe(tipo));
        refrescar(this);
        actualizarComprobante();
    }

    private void actualizarComprobante() {
        comprobante.vaciar();
        if (registrada == null || resultado == null) {
            comprobante.agregar(Componentes.estadoVacio(Iconos.Nombre.MOVIMIENTOS, "Sin operaciones registradas",
                    "Completa el formulario y confirma para ver aquí el comprobante con el nuevo saldo."));
        } else {
            String mensajeExito = resultado.getMensaje() == null ? "Operación registrada" : resultado.getMensaje();
            comprobante.agregar(Componentes.tarjetaResultado(mensajeExito, filasComprobante()));
        }
        refrescar(comprobante);
    }

    private List<String[]> filasComprobante() {
        String origen = Componentes.valorO(registrada.getCuenta()).trim();
        if (registrada.getTipo() == TipoTransaccion.TRANSFERENCIA) {
            return List.of(
                    new String[]{"Nuevo saldo de origen", Componentes.formatoImporte(resultado.getNuevoSaldo())},
                    new String[]{"Cuenta de origen", origen},
                    new String[]{"Cuenta de destino", Componentes.valorO(registrada.getCuentaDestino()).trim()},
                    new String[]{"Importe", Componentes.formatoImporte(registrada.getImporte())},
                    new String[]{"Movimiento en origen", "N.º " + numero(resultado.getNumeroMovimiento())},
                    new String[]{"Movimiento en destino", "N.º " + numero(resultado.getNumeroMovimientoDestino())});
        }
        return List.of(
                new String[]{"Nuevo saldo", Componentes.formatoImporte(resultado.getNuevoSaldo())},
                new String[]{"Cuenta", origen},
                new String[]{"Importe", Componentes.formatoImporte(registrada.getImporte())},
                new String[]{"Movimiento", "N.º " + numero(resultado.getNumeroMovimiento())});
    }

    private static List<String[]> resumen(TransaccionModelo modelo) {
        if (modelo.getTipo() == TipoTransaccion.TRANSFERENCIA) {
            return List.of(
                    new String[]{"Cuenta de origen", Componentes.valorO(modelo.getCuenta()).trim()},
                    new String[]{"Cuenta de destino", Componentes.valorO(modelo.getCuentaDestino()).trim()},
                    new String[]{"Importe", Componentes.formatoImporte(modelo.getImporte())});
        }
        return List.of(
                new String[]{"Operación", modelo.getTipo().getNombreVisible()},
                new String[]{"Cuenta", Componentes.valorO(modelo.getCuenta()).trim()},
                new String[]{"Importe", Componentes.formatoImporte(modelo.getImporte())});
    }

    private static String numero(Integer valor) {
        return valor == null ? "-" : valor.toString();
    }
}
