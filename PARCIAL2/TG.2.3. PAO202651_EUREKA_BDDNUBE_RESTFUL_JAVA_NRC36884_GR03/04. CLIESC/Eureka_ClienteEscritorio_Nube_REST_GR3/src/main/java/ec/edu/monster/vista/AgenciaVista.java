package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.AgenciaControlador;
import ec.edu.monster.controlador.AgenciaControlador.PuntoOrigen;
import ec.edu.monster.modelo.AgenciaModelo;
import ec.edu.monster.modelo.RutaModelo;
import ec.edu.monster.servicio.ClienteRESTEureka;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.FilaLista;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Agencias (RF-11) en una lista y en el mapa, y la ruta hasta una de ellas (RF-12): alternativas, la más rápida, la
 * más corta y sus pasos. El origen es un punto conocido de Quito o una latitud y longitud escritas a mano.
 */
public class AgenciaVista extends PantallaBase {

    private final AgenciaControlador controlador;
    private final MapaAgencias mapa = new MapaAgencias();

    private final ListaDesplegable<PuntoOrigen> origen = new ListaDesplegable<>("Punto de origen",
            "Un lugar conocido de Quito o tus coordenadas");
    private final CampoTexto latitud = new CampoTexto("Latitud", "-0.1807", null, false);
    private final CampoTexto longitud = new CampoTexto("Longitud", "-78.4844", null, false);
    private final JPanel coordenadas = ComponentesNube.filaIgual(S, latitud, longitud);
    private final Boton calcular = new Boton("Calcular ruta", EstiloBoton.PRIMARIO, Iconos.Nombre.RUTA);
    private final Pila listaAgencias = new Pila();
    private final Pila panelRuta = new Pila();
    private final Map<String, FilaLista> filas = new LinkedHashMap<>();
    private final List<FilaLista> filasAlternativas = new ArrayList<>();

    private AgenciaModelo elegida;
    private RutaModelo ruta;
    private int alternativa;

    public AgenciaVista(MenuVista menu, ClienteRESTEureka clienteRest) {
        super(menu, "Agencias y rutas", "Mapa de OpenStreetMap · rutas calculadas por el servidor (OSRM)");
        this.controlador = registrar(new AgenciaControlador(this, clienteRest));

        origen.setOpciones(AgenciaControlador.PUNTOS_QUITO);
        origen.alCambiar(p -> actualizarOrigen());
        calcular.addActionListener(e -> controlador.calcularRuta(elegida, origen.getSeleccion(), latitud.getTexto(),
                longitud.getTexto()));
        mapa.alElegirAgencia(this::elegir);

        Pila izquierda = new Pila()
                .agregar(tarjetaAgencias())
                .agregar(tarjetaOrigen(), M)
                .agregar(panelRuta, M);
        JPanel cuerpo = Componentes.dosColumnas(
                Componentes.desplazable(Componentes.centrado(izquierda, Integer.MAX_VALUE, 0, false)), tarjetaMapa(), 0.4,
                L - 2 * Componentes.MARGEN_SOMBRA, true);
        cuerpo.setBorder(new EmptyBorder(M, L, L, L));
        add(cuerpo, BorderLayout.CENTER);
        actualizarOrigen();
        controlador.listarAgencias();
    }

    // ---- Métodos que usa el controlador ----

    @Override
    public void setProcesando(boolean procesando) {
        calcular.setCargando(procesando);
        origen.setHabilitado(!procesando);
        latitud.setHabilitado(!procesando);
        longitud.setHabilitado(!procesando);
        if (procesando) {
            mensaje.ocultar();
        }
    }

    public void mostrarAgencias(List<AgenciaModelo> agencias) {
        listaAgencias.vaciar();
        filas.clear();
        if (agencias.isEmpty()) {
            listaAgencias.agregar(Componentes.etiqueta("No hay agencias activas.", CUERPO, TEXTO_SECUNDARIO));
        }
        for (AgenciaModelo agencia : agencias) {
            FilaLista fila = new FilaLista(Iconos.Nombre.AGENCIA, false, agencia.nombre(),
                    Componentes.valorO(agencia.direccion()) + "\n" + Componentes.valorO(agencia.horario()),
                    Componentes.chip(agencia.codigo(), AZUL_SUAVE, AZUL_HOVER), () -> elegir(agencia));
            filas.put(agencia.codigo(), fila);
            listaAgencias.agregar(fila, filas.size() == 1 ? 0 : XS);
        }
        mapa.setAgencias(agencias);
        if (!agencias.isEmpty()) {
            elegir(agencias.get(0));
        }
        refrescar(listaAgencias);
    }

    public void mostrarRuta(RutaModelo resultado) {
        ruta = resultado;
        alternativa = resultado.indiceMasRapida();
        mapa.setRuta(ruta, alternativa);
        pintarRuta();
    }

    // ---- Interfaz ----

    private void elegir(AgenciaModelo agencia) {
        elegida = agencia;
        filas.forEach((codigo, fila) -> fila.setElegida(codigo.equals(agencia.codigo())));
        if (ruta != null && !ruta.agencia().codigo().equals(agencia.codigo())) {
            ruta = null;
            mapa.limpiarRuta();
            pintarRuta();
        }
        mapa.setElegida(agencia);
        calcular.setText("Calcular ruta a " + agencia.nombre());
    }

    private void actualizarOrigen() {
        PuntoOrigen punto = origen.getSeleccion();
        boolean manual = punto != null && punto.esManual();
        coordenadas.setVisible(manual);
        refrescar(this);
    }

    private Caja tarjetaAgencias() {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(ComponentesNube.encabezado("Agencias", "Elige una agencia", null));
        tarjeta.agregar(new Componentes.Texto("También puedes pulsar su marcador en el mapa.", LEYENDA,
                TEXTO_SECUNDARIO), XXS);
        listaAgencias.agregar(Componentes.etiqueta("Cargando agencias...", CUERPO, TEXTO_SECUNDARIO));
        tarjeta.agregar(listaAgencias, M);
        return tarjeta;
    }

    private Caja tarjetaOrigen() {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(ComponentesNube.encabezado("Ruta", "¿Desde dónde sales?", null));
        tarjeta.agregar(origen, M);
        tarjeta.agregar(coordenadas, M);
        tarjeta.agregar(calcular, L);
        tarjeta.agregar(mensaje, M);
        return tarjeta;
    }

    private JComponent tarjetaMapa() {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.setRelleno(XS, XS, XS, XS);
        JPanel contenedor = new JPanel(new BorderLayout(0, XS));
        contenedor.setOpaque(false);
        contenedor.add(mapa, BorderLayout.CENTER);
        contenedor.add(Componentes.etiqueta(MapaAgencias.atribucion() + " · arrastra para mover, rueda para acercar",
                LEYENDA, TEXTO_SECUNDARIO), BorderLayout.SOUTH);
        // La tarjeta debe llenar la columna: el mapa ocupa todo el alto disponible
        JPanel marco = new JPanel(new BorderLayout());
        marco.setOpaque(false);
        tarjeta.setLayout(new BorderLayout());
        tarjeta.add(contenedor, BorderLayout.CENTER);
        marco.add(tarjeta, BorderLayout.CENTER);
        return marco;
    }

    private void pintarRuta() {
        panelRuta.vaciar();
        filasAlternativas.clear();
        if (ruta == null) {
            refrescar(panelRuta);
            return;
        }
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(ComponentesNube.encabezado("Ruta a " + ruta.agencia().nombre(),
                ruta.alternativas().size() + (ruta.alternativas().size() == 1 ? " alternativa" : " alternativas"),
                Componentes.chip(Componentes.valorO(ruta.proveedor()), AZUL_SUAVE, AZUL_HOVER)));
        for (int i = 0; i < ruta.alternativas().size(); i++) {
            RutaModelo.Alternativa a = ruta.alternativas().get(i);
            int indice = i;
            JPanel chips = Componentes.fila(XXS);
            if (i == ruta.indiceMasRapida()) {
                chips.add(ComponentesNube.chipMarca("Más rápida", Iconos.Nombre.EXITO));
            }
            if (i == ruta.indiceMasCorta()) {
                if (chips.getComponentCount() > 0) {
                    chips.add(javax.swing.Box.createHorizontalStrut(XXS));
                }
                chips.add(ComponentesNube.chipMarca("Más corta", Iconos.Nombre.RUTA));
            }
            FilaLista fila = new FilaLista(Iconos.Nombre.RUTA, i == ruta.indiceMasRapida(),
                    "Alternativa " + (i + 1) + ": " + ComponentesNube.formatoDuracion(a.duracionSegundos()),
                    ComponentesNube.formatoDistancia(a.distanciaMetros()) + " · " + a.pasos().size() + " pasos",
                    chips, () -> elegirAlternativa(indice));
            fila.setElegida(i == alternativa);
            filasAlternativas.add(fila);
            tarjeta.agregar(fila, i == 0 ? M : XS);
        }
        RutaModelo.Alternativa actual = ruta.alternativas().get(alternativa);
        tarjeta.agregar(Componentes.sobretitulo("Pasos de la alternativa " + (alternativa + 1)), L);
        for (int i = 0; i < actual.pasos().size(); i++) {
            RutaModelo.Paso paso = actual.pasos().get(i);
            tarjeta.agregar(Componentes.lineaDivisoria(), i == 0 ? XS : 0);
            tarjeta.agregar(Componentes.filaDato((i + 1) + ". " + Componentes.valorO(paso.instruccion()),
                    ComponentesNube.formatoDistancia(paso.distanciaMetros()), false));
        }
        panelRuta.agregar(tarjeta);
        refrescar(panelRuta);
    }

    private void elegirAlternativa(int indice) {
        alternativa = indice;
        mapa.setRuta(ruta, alternativa);
        pintarRuta();
    }
}
