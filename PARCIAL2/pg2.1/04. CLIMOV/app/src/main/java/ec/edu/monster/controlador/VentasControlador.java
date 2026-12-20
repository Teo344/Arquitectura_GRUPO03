package ec.edu.monster.controlador;

import ec.edu.monster.modelo.FacturaModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.AdministracionRestService;
import ec.edu.monster.vista.VentasActivity;
import java.util.List;

/**
 * Resumen de Ventas de un Partido y todas las facturas emitidas (solo ADMIN).
 *
 * @author Antonio Revilla
 */
public class VentasControlador extends ControladorBase {

    private final VentasActivity vista;
    private final AdministracionRestService administracion;
    private final SesionModelo sesion;

    public VentasControlador(VentasActivity vista, AdministracionRestService administracion, SesionModelo sesion) {
        this.vista = vista;
        this.administracion = administracion;
        this.sesion = sesion;
    }

    /** Partidos del catálogo y facturas emitidas. */
    private static final class Datos {
        final List<PartidoModelo> partidos;
        final List<FacturaModelo> facturas;

        Datos(List<PartidoModelo> partidos, List<FacturaModelo> facturas) {
            this.partidos = partidos;
            this.facturas = facturas;
        }
    }

    public void cargar() {
        llamar(vista, () -> new Datos(administracion.listarPartidosCatalogo(sesion.getToken()),
                administracion.listarFacturas(sesion.getToken())), d -> vista.mostrarDatos(d.partidos, d.facturas));
    }

    public void reporte(String codigoPartido) {
        llamar(vista, () -> administracion.resumenVentas(sesion.getToken(), codigoPartido), vista::mostrarReporte);
    }
}
