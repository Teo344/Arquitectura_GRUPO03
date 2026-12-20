package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.MapaControlador;
import ec.edu.monster.modelo.AlternativaRutaModelo;
import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.PasoRutaModelo;
import ec.edu.monster.modelo.RutaModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JPanel;

/**
 * Mashup del mapa: los 16 estadios en OpenStreetMap y la mejor ruta en auto (OSRM) desde el aeropuerto de la ciudad
 * o desde un punto que se toca en el mapa, con sus alternativas y los pasos de la navegación.
 *
 * @author Antonio Revilla
 */
public class MapaVista extends PantallaBase {

    private final MapaControlador controlador;
    private final MapaEstadios mapa = new MapaEstadios();
    private final ListaDesplegable<EstadioModelo> estadios = new ListaDesplegable<EstadioModelo>("Estadio", null)
            .conTexto(e -> e.getNombre() + " · " + e.getCiudad());
    private final Componentes.Texto partida = new Componentes.Texto("Toca el mapa para fijar el punto de partida o "
            + "usa el aeropuerto de la ciudad.", CUERPO, TEXTO_SECUNDARIO);
    private final Pila detalle = new Pila();
    private Double latitud;
    private Double longitud;
    private RutaModelo ruta;

    public MapaVista(MenuVista menu, ClienteRESTTicketPremium clienteRest) {
        super(menu, "mapa");
        this.controlador = registrar(new MapaControlador(this, clienteRest));
        mapa.setPreferredSize(new Dimension(640, 520));
        mapa.alElegirEstadio(estadios::setSeleccion);
        mapa.alMarcarOrigen((lat, lon) -> {
            latitud = lat;
            longitud = lon;
            partida.setTexto(String.format("Punto de partida: %.5f, %.5f (elegido en el mapa)", lat, lon));
        });
        estadios.alCambiar(e -> {
            ruta = null;
            mapa.limpiarRuta();
            mapa.setElegido(e);
            detalle.vaciar();
            refrescar(this);
        });
        Boton aeropuerto = new Boton("Usar el aeropuerto", EstiloBoton.SECUNDARIO, Iconos.Nombre.AGENCIA);
        aeropuerto.addActionListener(e -> usarAeropuerto());
        Boton calcular = new Boton("Cómo llegar", EstiloBoton.PRIMARIO, Iconos.Nombre.RUTA);
        calcular.addActionListener(e -> calcular());

        Caja panel = Componentes.tarjeta();
        panel.agregar(estadios);
        panel.agregar(partida, S);
        panel.agregar(Componentes.fila(S, aeropuerto, calcular), M);
        panel.agregar(detalle, M);
        Caja marco = Componentes.tarjeta();
        marco.agregar(mapa);
        marco.agregar(Componentes.etiqueta(MapaEstadios.atribucion() + " · Rutas: OSRM", LEYENDA, TEXTO_SECUNDARIO),
                XS);
        contenido(new Pila()
                .agregar(ComponentesTicket.cabecera("Estadios", "Cómo llegar al estadio",
                        "Elige un estadio y calcula la mejor ruta en auto. Arrastra el mapa y usa la rueda para el zoom."))
                .agregar(mensaje, M)
                .agregar(columnas(marco, panel, 0.6), M));
        controlador.cargar();
    }

    public void mostrarEstadios(List<EstadioModelo> lista) {
        estadios.setOpciones(lista);
        mapa.setEstadios(lista);
        if (!lista.isEmpty()) {
            estadios.setSeleccion(lista.get(0));
        }
    }

    public void mostrarRuta(RutaModelo r) {
        ruta = r;
        dibujar(r.getIndiceMasRapida());
    }

    private void dibujar(int indice) {
        mapa.setRuta(ruta, indice);
        detalle.vaciar();
        List<AlternativaRutaModelo> alternativas = ruta.getAlternativas();
        detalle.agregar(Componentes.etiqueta("Alternativas", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO));
        for (int i = 0; i < alternativas.size(); i++) {
            AlternativaRutaModelo a = alternativas.get(i);
            int n = i;
            List<java.awt.Component> chips = new java.util.ArrayList<>();
            if (i == ruta.getIndiceMasRapida()) {
                chips.add(ComponentesNube.chipMarca("Más rápida", Iconos.Nombre.RUTA));
            }
            if (i == ruta.getIndiceMasCorta()) {
                chips.add(ComponentesNube.chipMarca("Más corta", Iconos.Nombre.RUTA));
            }
            JPanel etiquetas = Componentes.fila(XXS, chips.toArray(java.awt.Component[]::new));
            ComponentesNube.FilaLista fila = new ComponentesNube.FilaLista(Iconos.Nombre.RUTA, i == indice,
                    "Ruta " + (i + 1) + " · " + ComponentesNube.formatoDistancia(a.getDistanciaMetros()),
                    ComponentesNube.formatoDuracion(a.getDuracionSegundos()) + " en auto", etiquetas, () -> dibujar(n));
            fila.setElegida(i == indice);
            detalle.agregar(fila, XS);
        }
        if (indice >= 0 && indice < alternativas.size()) {
            detalle.agregar(Componentes.etiqueta("Pasos", CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO), M);
            int numero = 1;
            for (PasoRutaModelo p : alternativas.get(indice).getPasos()) {
                detalle.agregar(new Componentes.Texto(numero++ + ". " + p.getInstruccion()
                        + (p.getDistanciaMetros() > 0 ? " · " + ComponentesNube.formatoDistancia(p.getDistanciaMetros())
                        : ""), CUERPO, TEXTO), XS);
            }
        }
        refrescar(this);
    }

    private void usarAeropuerto() {
        EstadioModelo e = estadios.getSeleccion();
        if (e == null || e.getLatitudPartida() == null) {
            mostrarMensaje("Este estadio no tiene un aeropuerto registrado; toca el mapa para fijar la partida.", true);
            return;
        }
        latitud = e.getLatitudPartida().doubleValue();
        longitud = e.getLongitudPartida().doubleValue();
        mapa.setOrigen(latitud, longitud);
        partida.setTexto("Punto de partida: " + e.getPuntoPartida());
        calcular();
    }

    private void calcular() {
        mensaje.ocultar();
        EstadioModelo e = estadios.getSeleccion();
        if (e == null) {
            mostrarMensaje("Elige un estadio.", true);
        } else if (latitud == null) {
            mostrarMensaje("Fija el punto de partida: toca el mapa o usa el aeropuerto.", true);
        } else {
            controlador.calcularRuta(e.getCodigo(), latitud, longitud);
        }
    }
}
