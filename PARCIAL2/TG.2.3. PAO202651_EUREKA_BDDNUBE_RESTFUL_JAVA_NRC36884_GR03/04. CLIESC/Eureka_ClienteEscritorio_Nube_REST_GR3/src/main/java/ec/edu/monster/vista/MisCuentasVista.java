package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.CuentaControlador;
import ec.edu.monster.modelo.CuentaModelo;
import ec.edu.monster.modelo.MisCuentasModelo;
import ec.edu.monster.modelo.MovimientoModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.FilaLista;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;

/**
 * Mis cuentas (cliente, RF-08): cada cuenta con su saldo y estado, el total por moneda de las activas y, al elegir
 * una, su ficha y sus movimientos (RF-04).
 */
public class MisCuentasVista extends PantallaBase {

    private final CuentaControlador controlador;
    private final Boton actualizar = new Boton("Actualizar", EstiloBoton.SECUNDARIO, Iconos.Nombre.ACTUALIZAR);
    private final Pila izquierda = new Pila();
    private final Pila derecha = new Pila();
    private final List<FilaLista> filas = new ArrayList<>();
    private MisCuentasModelo datos;
    private CuentaModelo elegida;

    public MisCuentasVista(MenuVista menu, ClienteRESTEureka clienteRest) {
        super(menu, "Mis cuentas", "Saldos y movimientos de tus cuentas");
        this.controlador = registrar(new CuentaControlador(clienteRest));
        actualizar.addActionListener(e -> controlador.listarMisCuentas(this));
        contenido(columnas(izquierda, derecha, 0.45));
        pintarIzquierda();
        derecha.agregar(Componentes.estadoVacio(Iconos.Nombre.MOVIMIENTOS, "Elige una cuenta",
                "Pulsa una de tus cuentas para ver su ficha y sus movimientos."));
        controlador.listarMisCuentas(this);
    }

    // ---- Métodos que usa el controlador ----

    @Override
    public void setProcesando(boolean procesando) {
        actualizar.setCargando(procesando);
        filas.forEach(f -> f.setEnabled(!procesando));
        if (procesando) {
            mensaje.ocultar();
        }
    }

    public void mostrarCuentas(MisCuentasModelo resultado) {
        datos = resultado;
        pintarIzquierda();
    }

    public void mostrarMovimientos(String codigo, List<MovimientoModelo> movimientos) {
        derecha.vaciar();
        derecha.agregar(CuentaVista.fichaCuenta(elegida));
        derecha.agregar(CuentaVista.listaMovimientos(codigo, movimientos), M);
        refrescar(derecha);
    }

    // ---- Interfaz ----

    private void pintarIzquierda() {
        izquierda.vaciar();
        filas.clear();
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(ComponentesNube.encabezado("Banca en línea", "Tus cuentas", actualizar));
        if (datos == null) {
            tarjeta.agregar(Componentes.etiqueta("Cargando tus cuentas...", CUERPO, TEXTO_SECUNDARIO), M);
        } else if (datos.cuentas().isEmpty()) {
            tarjeta.agregar(Componentes.etiqueta("No tienes cuentas registradas.", CUERPO, TEXTO_SECUNDARIO), M);
        } else {
            for (CuentaModelo cuenta : datos.cuentas()) {
                FilaLista fila = new FilaLista(Iconos.Nombre.CUENTA, false, cuenta.getCodigo(),
                        Componentes.valorO(cuenta.getMoneda()) + " · " + Componentes.valorO(cuenta.getSucursal()),
                        new Pila()
                                .agregar(Componentes.etiqueta(Componentes.formatoImporte(cuenta.getSaldo()),
                                        CUERPO_GRANDE_NEGRITA, AZUL_OSCURO))
                                .agregar(Componentes.chipEstado(cuenta.getEstado()), XXS),
                        () -> elegir(cuenta));
                fila.setElegida(elegida != null && cuenta.getCodigo().equals(elegida.getCodigo()));
                filas.add(fila);
                tarjeta.agregar(fila, S);
            }
        }
        tarjeta.agregar(mensaje, M);
        izquierda.agregar(tarjeta);
        if (datos != null && !datos.totales().isEmpty()) {
            izquierda.agregar(totales(datos.totales()), M);
        }
        refrescar(izquierda);
    }

    private Caja totales(Map<String, BigDecimal> totales) {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(ComponentesNube.encabezado("Resumen", "Total por moneda", null));
        tarjeta.agregar(new Componentes.Texto("Solo suma las cuentas activas.", LEYENDA, TEXTO_SECUNDARIO), XXS);
        List<JComponent> cajas = new ArrayList<>();
        totales.forEach((moneda, total) -> cajas.add(ComponentesNube.datoDestacado("Total en " + moneda,
                Componentes.formatoImporte(total), moneda)));
        tarjeta.agregar(ComponentesNube.filaIgual(S, cajas.toArray(JComponent[]::new)), M);
        return tarjeta;
    }

    private void elegir(CuentaModelo cuenta) {
        elegida = cuenta;
        filas.forEach(f -> f.setElegida(false));
        pintarIzquierda();
        controlador.consultarMovimientos(this, cuenta.getCodigo());
    }
}
