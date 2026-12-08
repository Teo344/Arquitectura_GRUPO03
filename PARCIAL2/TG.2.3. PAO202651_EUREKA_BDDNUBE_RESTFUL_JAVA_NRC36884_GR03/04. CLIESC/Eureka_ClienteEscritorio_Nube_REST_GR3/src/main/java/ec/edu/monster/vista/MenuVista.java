package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.MenuControlador;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.modelo.TipoTransaccion;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.Componentes.TarjetaAccion;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * Menú principal según el rol que devolvió el login (el mismo que la consola, la web y el móvil):
 * <ul>
 * <li>CAJERO (ventanilla): cualquier cuenta, depósito, retiro, transferencia, conversión, agencias, comercios y QR, y
 * los cobros de todos los comercios.</li>
 * <li>CLIENTE (banca en línea): sus cuentas, transferencia desde una cuenta propia, conversión y saldos convertidos,
 * agencias, pago con QR, historial y comprobantes, y cobros si es dueño de un comercio.</li>
 * </ul>
 */
public class MenuVista extends JPanel {

    private static final int COLUMNAS = 3;

    private final Ventana ventana;
    private final ClienteRESTEureka clienteRest;
    private final SesionModelo sesion;
    private final MenuControlador controlador;
    private final Boton salir = new Boton("Salir", EstiloBoton.PELIGRO, Iconos.Nombre.SALIR);
    private final List<TarjetaAccion> opciones = new ArrayList<>();

    public MenuVista(Ventana ventana, ClienteRESTEureka clienteRest, SesionModelo sesion) {
        super(new BorderLayout());
        this.ventana = ventana;
        this.clienteRest = clienteRest;
        this.sesion = sesion;
        this.controlador = new MenuControlador(this, clienteRest);
        setBackground(SUPERFICIE);
        ventana.setAlCerrar(controlador::salir);

        salir.addActionListener(e -> controlador.cerrarSesion());
        String nombre = sesion.getNombreEmpleado() == null ? "" : sesion.getNombreEmpleado();
        String subtitulo = sesion.esCajero()
                ? "Ventanilla · Sucursal " + Componentes.valorO(sesion.getCodigoSucursal()) + " · "
                + Componentes.valorO(sesion.getSucursal())
                : "Banca en línea · Cliente " + Componentes.valorO(sesion.getCodigoCliente());
        add(Componentes.barraSuperior("Hola, " + nombre, subtitulo, null, salir), BorderLayout.NORTH);

        Pila contenido = new Pila()
                .agregar(Componentes.sobretitulo(sesion.esCajero() ? "Panel de ventanilla" : "Banca en línea"))
                .agregar(Componentes.etiqueta("¿Qué deseas hacer hoy?", TITULAR_PEQUENO, TEXTO))
                .agregar(Componentes.fila(XS,
                        Componentes.chip(sesion.esCajero() ? "Rol: Cajero" : "Rol: Cliente", AZUL_SUAVE, AZUL_HOVER,
                                sesion.esCajero() ? Iconos.Nombre.BANCO : Iconos.Nombre.CUENTA, AZUL_ACCION),
                        Componentes.chip("Sesión activa hasta las " + Componentes.horaLocal(sesion.getExpiraEn())
                                + " · se renueva con cada operación",
                                CIAN_SUAVE, CIAN_TEXTO_OSCURO, Iconos.Nombre.INFO, CIAN_TEXTO)), M);
        if (sesion.esCajero()) {
            opcionesCajero(contenido);
        } else {
            opcionesCliente(contenido);
        }
        add(Componentes.desplazable(Componentes.centrado(contenido, ANCHO_CONTENIDO, L, false)), BorderLayout.CENTER);
    }

    private void opcionesCajero(Pila contenido) {
        seccion(contenido, "Cuentas", "Información de cualquier cuenta",
                tarjeta("Consultar cuenta", "Titular, moneda, saldo y estado de una cuenta.", Iconos.Nombre.CUENTA,
                        false, () -> new CuentaVista(this, clienteRest, false)),
                tarjeta("Movimientos", "Historial de ingresos y salidas de una cuenta.", Iconos.Nombre.MOVIMIENTOS,
                        false, () -> new CuentaVista(this, clienteRest, true)));
        seccion(contenido, "Transacciones", "Registrar una operación en ventanilla",
                tarjeta("Depósito", "Suma un importe al saldo de una cuenta.", Iconos.Nombre.DEPOSITO, false,
                        () -> transaccion(TipoTransaccion.DEPOSITO)),
                tarjeta("Retiro", "Descuenta un importe con saldo suficiente.", Iconos.Nombre.RETIRO, false,
                        () -> transaccion(TipoTransaccion.RETIRO)),
                tarjeta("Transferencia", "Mueve fondos entre cuentas de la misma moneda.",
                        Iconos.Nombre.TRANSFERENCIA, true, () -> transaccion(TipoTransaccion.TRANSFERENCIA)));
        seccion(contenido, "Servicios", "Conversión y agencias",
                tarjeta("Conversión de monedas", "Equivalente de un importe con la tasa del día (Frankfurter).",
                        Iconos.Nombre.CONVERSION, false, () -> new ConversionVista(this, clienteRest, sesion)),
                tarjeta("Agencias y rutas", "Agencias en el mapa y la ruta más rápida o más corta.",
                        Iconos.Nombre.AGENCIA, true, () -> new AgenciaVista(this, clienteRest)));
        seccion(contenido, "Comercios y pagos QR", "Administración y cobros",
                tarjeta("Comercios y códigos QR", "Genera, activa o desactiva los QR y muestra su imagen.",
                        Iconos.Nombre.QR, false, () -> new ComercioVista(this, clienteRest)),
                tarjeta("Cobros recibidos", "Pagos con QR que recibieron todos los comercios.",
                        Iconos.Nombre.COMERCIO, false, () -> new PagosVista(this, clienteRest, sesion, true)));
    }

    private void opcionesCliente(Pila contenido) {
        seccion(contenido, "Mis cuentas", "Saldos, movimientos y transferencias",
                tarjeta("Mis cuentas y saldos", "Tus cuentas, su estado y el total por moneda.", Iconos.Nombre.CUENTA,
                        false, () -> new MisCuentasVista(this, clienteRest)),
                tarjeta("Movimientos", "Historial de una de tus cuentas.", Iconos.Nombre.MOVIMIENTOS, false,
                        () -> new CuentaVista(this, clienteRest, true)),
                tarjeta("Transferencia", "Desde una cuenta propia a otra de la misma moneda.",
                        Iconos.Nombre.TRANSFERENCIA, true, () -> transaccion(TipoTransaccion.TRANSFERENCIA)));
        seccion(contenido, "Servicios", "Conversión y agencias",
                tarjeta("Conversión de monedas", "Un importe o todos tus saldos en otra moneda.",
                        Iconos.Nombre.CONVERSION, false, () -> new ConversionVista(this, clienteRest, sesion)),
                tarjeta("Agencias y rutas", "Agencias en el mapa y la ruta más rápida o más corta.",
                        Iconos.Nombre.AGENCIA, true, () -> new AgenciaVista(this, clienteRest)));
        seccion(contenido, "Pagos con QR", "Paga en comercios afiliados",
                tarjeta("Pagar con QR", "Lee el QR del comercio desde una imagen o pega su contenido.",
                        Iconos.Nombre.QR, true, () -> new PagoQRVista(this, clienteRest)),
                tarjeta("Historial y comprobantes", "Tus pagos con QR y el comprobante de cada uno.",
                        Iconos.Nombre.COMPROBANTE, false, () -> new PagosVista(this, clienteRest, sesion, false)),
                tarjeta("Cobros recibidos", "Si tienes un comercio: lo que te pagaron con QR.",
                        Iconos.Nombre.COMERCIO, false, () -> new PagosVista(this, clienteRest, sesion, true)));
    }

    private JComponent transaccion(TipoTransaccion tipo) {
        return new TransaccionVista(this, clienteRest, sesion, tipo);
    }

    // ---- Métodos que usan el controlador y las pantallas ----

    public void setProcesando(boolean procesando) {
        salir.setCargando(procesando);
        opciones.forEach(opcion -> opcion.setEnabled(!procesando));
    }

    public void volverAlLogin(String mensaje, boolean esError) {
        controlador.detener();
        ventana.abrirLogin(mensaje, esError);
    }

    public void cerrarAplicacion() {
        ventana.cerrar();
    }

    /** Las pantallas de operación regresan aquí al pulsar Volver. */
    void regresar() {
        ventana.mostrar(this);
    }

    // ---- Interfaz ----

    private TarjetaAccion tarjeta(String titulo, String descripcion, Iconos.Nombre icono, boolean acento,
            Supplier<JComponent> pantalla) {
        return new TarjetaAccion(titulo, descripcion, icono, acento, () -> ventana.mostrar(pantalla.get()));
    }

    private void seccion(Pila contenido, String sobretitulo, String titulo, TarjetaAccion... tarjetas) {
        contenido.agregar(Componentes.tituloSeccion(sobretitulo, titulo), XL + XS);
        contenido.agregar(cuadricula(tarjetas), M);
    }

    /** Distribuye las tarjetas en filas de tres columnas del mismo ancho. */
    private JPanel cuadricula(TarjetaAccion... tarjetas) {
        JPanel grilla = new JPanel(new GridLayout(0, COLUMNAS, M - 2 * Componentes.MARGEN_SOMBRA,
                M - 2 * Componentes.MARGEN_SOMBRA));
        grilla.setOpaque(false);
        for (TarjetaAccion tarjeta : tarjetas) {
            opciones.add(tarjeta);
            grilla.add(tarjeta);
        }
        for (int i = tarjetas.length; i % COLUMNAS != 0; i++) {
            JPanel vacio = new JPanel();
            vacio.setOpaque(false);
            grilla.add(vacio);
        }
        return grilla;
    }
}
