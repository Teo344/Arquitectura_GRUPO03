package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.VentasControlador;
import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.ReporteModelo;
import ec.edu.monster.modelo.ResumenVentaModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Administración: Resumen de Ventas de un Partido y todas las facturas emitidas. */
public class VentasVista extends PantallaBase {

    /** Partidos para elegir y facturas emitidas. */
    public record Datos(List<PartidoModelo> partidos, List<FacturaModelo> facturas) {
    }

    private final VentasControlador controlador;
    private final ListaDesplegable<PartidoModelo> partido = new ListaDesplegable<PartidoModelo>("Partido", null)
            .conTexto(p -> p == null ? "Elige un partido" : p.getCodigo() + " · " + p.getNombre() + " · "
            + Formato.fecha(p.getFecha()));
    private final Pila reporte = new Pila();
    private final Pila facturas = new Pila();

    public VentasVista(MenuVista menu, ClienteRESTTicketPremium clienteRest) {
        super(menu, "admin");
        this.controlador = registrar(new VentasControlador(this, clienteRest));
        partido.alCambiar(p -> {
            if (p != null) {
                controlador.reporte(p.getCodigo());
            }
        });
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(partido);
        tarjeta.agregar(reporte);
        contenido(new Pila()
                .agregar(ComponentesTicket.cabecera("Administración", "Resumen de ventas de un partido", null))
                .agregar(menuAdmin("ventas", null), M)
                .agregar(mensaje, M)
                .agregar(tarjeta, M)
                .agregar(Componentes.etiqueta("Facturas emitidas", TITULO, TEXTO), XL)
                .agregar(facturas, M));
        controlador.cargar();
    }

    public void mostrarDatos(Datos datos) {
        List<PartidoModelo> opciones = new ArrayList<>();
        opciones.add(null);
        opciones.addAll(datos.partidos());
        partido.setOpciones(opciones);
        facturas.vaciar();
        if (datos.facturas().isEmpty()) {
            facturas.agregar(Componentes.estadoVacio(Iconos.Nombre.COMPROBANTE, "Sin facturas",
                    "Todavía no se ha vendido ningún boleto."));
        } else {
            facturas.agregar(ComprasVista.tablaFacturas(datos.facturas(), controlador::verFactura));
        }
        refrescar(this);
    }

    public void mostrarReporte(ReporteModelo r) {
        reporte.vaciar();
        reporte.agregar(ComponentesNube.filaIgual(S,
                ComponentesNube.datoDestacado("Boletos vendidos", String.valueOf(r.getTotalBoletos()), null),
                ComponentesNube.datoDestacado("Total recaudado", Formato.importe(r.getTotalRecaudado()), null),
                ComponentesNube.datoDestacado("Estadio", Componentes.valorO(r.getPartido().getEstadio()), null)), M);
        List<Object[]> filas = new ArrayList<>();
        for (ResumenVentaModelo fila : r.getFilas()) {
            filas.add(new Object[]{fila.getLocalidad(), fila.getAsientos(), fila.getVendidos(),
                fila.getReservados(), Formato.importe(fila.getTotalRecaudado())});
        }
        filas.add(new Object[]{"Total", "", r.getTotalBoletos(), "", Formato.importe(r.getTotalRecaudado())});
        reporte.agregar(ComponentesTicket.tabla(new String[]{"Localidad", "Asientos", "Boletos vendidos",
            "Reservados", "Total recaudado"}, filas,
                Set.of(1, 2, 3, 4), null), M);
        Boton plano = new Boton("Ver plano del estadio", EstiloBoton.SECUNDARIO, Iconos.Nombre.ESTADIO);
        plano.addActionListener(e -> ir(new PlanoAdminVista(menu, menu.getClienteRest(), r.getPartido().getCodigo())));
        reporte.agregar(Componentes.fila(S, plano), M);
        refrescar(this);
    }

    public void abrirFactura(FacturaModelo factura) {
        ir(new FacturaVista(menu, factura, "ventas"));
    }
}
