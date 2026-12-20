package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.CreditoControlador;
import ec.edu.monster.modelo.CreditoModelo;
import ec.edu.monster.modelo.CuentaBancoModelo;
import ec.edu.monster.modelo.CuotaModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Mis créditos: los créditos del cliente en el banco, su tabla de amortización y el pago de la siguiente cuota.
 *
 * @author Antonio Revilla
 */
public class CreditosVista extends PantallaBase {

    private final CreditoControlador controlador;
    private final Pila lista = new Pila();
    private final Pila detalle = new Pila();

    /** codigo: crédito que se abre al entrar, o null. */
    public CreditosVista(MenuVista menu, ClienteRESTTicketPremium clienteRest, Integer codigo) {
        super(menu, "compras");
        this.controlador = registrar(new CreditoControlador(this, clienteRest));
        contenido(new Pila()
                .agregar(ComponentesTicket.cabecera("Mis compras", "Mis créditos", "Tus compras con crédito directo del "
                        + "banco. Abre uno para ver sus cuotas y pagar la siguiente."))
                .agregar(menuCompras("creditos"), M)
                .agregar(mensaje, M)
                .agregar(lista, M)
                .agregar(detalle, L));
        controlador.cargar();
        if (codigo != null) {
            controlador.ver(codigo);
        }
    }

    public void mostrarCreditos(List<CreditoModelo> creditos) {
        lista.vaciar();
        if (creditos.isEmpty()) {
            lista.agregar(Componentes.estadoVacio(Iconos.Nombre.TARJETA, "No tienes créditos",
                    "Al comprar con crédito directo, tus cuotas aparecerán aquí."));
        } else {
            List<Object[]> filas = new ArrayList<>();
            for (CreditoModelo c : creditos) {
                filas.add(new Object[]{"N.º " + c.getCodigo(), Formato.fecha(c.getFechaAprobacion()),
                    c.getPlazoMeses() + " de " + Formato.importe(c.getCuota()), Formato.importe(c.getMonto()),
                    c.isActivo() ? "Activo" : "Cancelado"});
            }
            lista.agregar(ComponentesTicket.tabla(new String[]{"Crédito", "Fecha", "Cuotas", "Monto", "Estado"}, filas,
                    Set.of(3), fila -> {
                        mensaje.ocultar();
                        controlador.ver(creditos.get(fila).getCodigo());
                    }));
            lista.agregar(Componentes.etiqueta("Toca un crédito para ver sus cuotas.", LEYENDA, TEXTO_SECUNDARIO), XS);
        }
        refrescar(this);
    }

    public void mostrarCredito(CreditoControlador.Detalle d) {
        CreditoModelo c = d.credito();
        detalle.vaciar();
        Caja resumen = Componentes.tarjeta();
        resumen.agregar(ComponentesNube.encabezado("Crédito N.º " + c.getCodigo(), "Factura " + Componentes.valorO(c.getReferencia()),
                c.isActivo() ? Componentes.chip("Activo", EXITO_FONDO, EXITO_TEXTO, Iconos.Nombre.EXITO, EXITO_TEXTO)
                        : Componentes.chip("Cancelado", FONDO_SECCION, TEXTO_SECUNDARIO)));
        resumen.agregar(Componentes.filaDato("Monto", Formato.importe(c.getMonto()), false), S);
        resumen.agregar(Componentes.filaDato("Tasa anual", c.getTasaAnual() + " %", false));
        resumen.agregar(Componentes.filaDato("Intereses", Formato.importe(c.getTotalIntereses()), false));
        resumen.agregar(Componentes.filaDato("Total a pagar", Formato.importe(c.getTotalPagar()), false));
        resumen.agregar(Componentes.filaDato("Cuotas pagadas", c.getCuotasPagadas() + " de " + c.getPlazoMeses(), false));
        resumen.agregar(Componentes.lineaDivisoria(), XS);
        resumen.agregar(Componentes.filaDato("Saldo pendiente", Formato.importe(c.getSaldoPendiente()), true), XS);
        CuotaModelo proxima = c.getProximaCuota();
        if (c.isActivo() && proxima != null) {
            pagarCuota(resumen, c, proxima, d.cuentas());
        }
        Caja tabla = Componentes.tarjeta();
        tabla.agregar(Componentes.etiqueta("Tabla de amortización", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO));
        tabla.agregar(ComponentesTicket.tablaCuotas(c.getCuotas()), M);
        detalle.agregar(columnas(tabla, resumen, 0.64));
        refrescar(this);
    }

    private void pagarCuota(Caja resumen, CreditoModelo c, CuotaModelo cuota, List<CuentaBancoModelo> cuentas) {
        if (cuentas.isEmpty()) {
            resumen.agregar(ComponentesNube.advertencia("No tienes cuentas en el banco para pagar la cuota."), M);
            return;
        }
        ListaDesplegable<CuentaBancoModelo> cuenta = CobroQRVista.listaCuentas(cuentas, cuota.getValorCuota());
        resumen.agregar(cuenta, M);
        Boton pagar = new Boton("Pagar cuota " + cuota.getNumero() + " · " + Formato.importe(cuota.getValorCuota()),
                EstiloBoton.PRIMARIO, Iconos.Nombre.TARJETA);
        pagar.addActionListener(e -> {
            CuentaBancoModelo elegida = cuenta.getSeleccion();
            if (Componentes.confirmar(this, "¿Pagar la cuota " + cuota.getNumero() + "?", List.of(
                    new String[]{"Crédito", "N.º " + c.getCodigo()},
                    new String[]{"Desde la cuenta", elegida == null ? "-" : elegida.getNumCuenta()},
                    new String[]{"Importe", Formato.importe(cuota.getValorCuota())}), "Pagar cuota")) {
                controlador.pagarCuota(c.getCodigo(), cuota.getNumero(), elegida);
            }
        });
        resumen.agregar(AsientosVista.ancho(pagar), S);
    }
}
