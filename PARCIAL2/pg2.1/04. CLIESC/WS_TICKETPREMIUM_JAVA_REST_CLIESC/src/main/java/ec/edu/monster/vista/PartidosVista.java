package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.PartidoControlador;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Pila;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Paso 1 · Selección de Partidos: partidos disponibles según la FIFA, agrupados por día. */
public class PartidosVista extends PantallaBase {

    private final ClienteRESTTicketPremium clienteRest;
    private final Componentes.Texto total = new Componentes.Texto("", CUERPO, TEXTO_SECUNDARIO);
    private final Pila dias = new Pila();

    public PartidosVista(MenuVista menu, ClienteRESTTicketPremium clienteRest) {
        super(menu, "partidos");
        this.clienteRest = clienteRest;
        PartidoControlador controlador = registrar(new PartidoControlador(this, clienteRest));
        Pila contenido = new Pila()
                .agregar(ComponentesTicket.pasos(1))
                .agregar(ComponentesTicket.cabecera("Paso 1 · Selección de partidos", "¿A qué partido quieres ir?",
                        null), M)
                .agregar(total, XXS)
                .agregar(mensaje, M)
                .agregar(dias);
        contenido(contenido);
        controlador.cargar();
    }

    public void mostrarPartidos(Map<String, List<PartidoModelo>> porDia, int cantidad) {
        total.setTexto(cantidad + " partidos disponibles, con la información oficial de la Federación.");
        dias.vaciar();
        if (porDia.isEmpty()) {
            dias.agregar(Componentes.estadoVacio(Iconos.Nombre.BALON, "No hay partidos disponibles",
                    "Cuando la Federación publique nuevos partidos aparecerán aquí."), L);
        }
        for (Map.Entry<String, List<PartidoModelo>> dia : porDia.entrySet()) {
            JLabel titulo = Componentes.etiqueta(Formato.diaLargo(dia.getKey()), CUERPO_GRANDE_NEGRITA.deriveFont(15f),
                    TEXTO_SECUNDARIO);
            titulo.setIcon(Iconos.icono(Iconos.Nombre.CALENDARIO, TEXTO_SECUNDARIO, 18));
            titulo.setIconTextGap(S);
            dias.agregar(titulo, XL);
            JPanel grilla = new JPanel(new GridLayout(0, 3, M - 2 * Componentes.MARGEN_SOMBRA,
                    M - 2 * Componentes.MARGEN_SOMBRA));
            grilla.setOpaque(false);
            for (PartidoModelo partido : dia.getValue()) {
                grilla.add(ComponentesTicket.tarjetaPartido(partido,
                        () -> ir(new AsientosVista(menu, clienteRest, partido))));
            }
            for (int i = dia.getValue().size(); i % 3 != 0; i++) {
                JPanel vacio = new JPanel();
                vacio.setOpaque(false);
                grilla.add(vacio);
            }
            dias.agregar(grilla, M);
        }
        refrescar(this);
    }
}
