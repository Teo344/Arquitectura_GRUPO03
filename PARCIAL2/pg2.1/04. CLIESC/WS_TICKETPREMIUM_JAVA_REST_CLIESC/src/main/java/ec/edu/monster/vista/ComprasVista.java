package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.CompraControlador;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Mis Compras: facturas del cliente; al tocar una se abre su detalle. */
public class ComprasVista extends PantallaBase {

    private final CompraControlador controlador;
    private final Pila lista = new Pila();

    public ComprasVista(MenuVista menu, ClienteRESTTicketPremium clienteRest) {
        super(menu, "compras");
        this.controlador = registrar(new CompraControlador(this, clienteRest));
        Boton comprar = new Boton("Comprar más", EstiloBoton.PRIMARIO, Iconos.Nombre.BALON);
        comprar.addActionListener(e -> irA("partidos"));
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(ComponentesTicket.cabecera("Mis compras", "Tus facturas", "Abre una factura para ver tus boletos, "
                + "su total y cómo se pagó."), BorderLayout.CENTER);
        cabecera.add(Componentes.enCentro(comprar), BorderLayout.EAST);
        contenido(new Pila().agregar(cabecera).agregar(menuCompras("compras"), M).agregar(mensaje, M).agregar(lista, M));
        controlador.cargar();
    }

    public void mostrarFacturas(List<FacturaModelo> facturas) {
        lista.vaciar();
        if (facturas.isEmpty()) {
            lista.agregar(Componentes.estadoVacio(Iconos.Nombre.COMPROBANTE, "Aún no tienes compras",
                    "Cuando pagues tus boletos, la factura aparecerá aquí."));
        } else {
            lista.agregar(tablaFacturas(facturas, n -> controlador.ver(n)));
        }
        refrescar(this);
    }

    public void mostrarFactura(FacturaModelo factura) {
        ir(new FacturaVista(menu, factura, "compras"));
    }

    /** Lista de facturas: número, fecha, cliente, forma de pago y total; tocar una fila abre su detalle. */
    static JComponent tablaFacturas(List<FacturaModelo> facturas, java.util.function.Consumer<String> abrir) {
        List<Object[]> filas = new ArrayList<>();
        for (FacturaModelo fa : facturas) {
            filas.add(new Object[]{fa.getNumero(), Formato.fecha(fa.getFecha()), fa.getCliente(),
                fa.isConCredito() ? "Crédito · " + fa.getNumCuotas() + " cuotas" : fa.isQr() ? "Pago QR" : "Efectivo",
                fa.getEstadoTexto(), Formato.importe(fa.getTotal())});
        }
        return new Pila()
                .agregar(ComponentesTicket.tabla(new String[]{"Factura", "Fecha", "Cliente", "Forma de pago", "Estado",
                    "Total"},
                        filas, Set.of(5), fila -> abrir.accept(facturas.get(fila).getNumero())))
                .agregar(Componentes.etiqueta("Toca una factura para ver su detalle.", LEYENDA, TEXTO_SECUNDARIO), XS);
    }
}
