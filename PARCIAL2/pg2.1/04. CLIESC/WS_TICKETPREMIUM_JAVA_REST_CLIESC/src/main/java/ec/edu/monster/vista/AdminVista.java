package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.AdminControlador;
import ec.edu.monster.modelo.ClienteModelo;
import ec.edu.monster.modelo.EstadioModelo;
import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PaisModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Pila;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.JPanel;

/**
 * Administración: CRUD de partidos, estadios, localidades, países y clientes. Lista a la izquierda y formulario a la
 * derecha, como /admin del web.
 */
public class AdminVista extends PantallaBase {

    /** Lista de la sección y las listas de apoyo de su formulario. */
    public record Datos(List<?> lista, List<EstadioModelo> estadios, List<PaisModelo> paises) {
    }

    /** Géneros que acepta el servidor, con su texto. */
    static final List<String[]> GENEROS = List.of(new String[]{"MASCULINO", "Masculino"},
            new String[]{"FEMENINO", "Femenino"}, new String[]{"OTRO", "Otro"});

    private static final Map<String, String> TITULOS = Map.of("partidos", "Partidos", "estadios", "Estadios",
            "localidades", "Localidades", "paises", "Países", "clientes", "Clientes");

    private final AdminControlador controlador;
    private final String seccion;
    private final Pila cuerpo = new Pila();
    private Datos datos;
    private String filtroEstadio = "";
    private boolean nuevo = true;
    private final Map<String, CampoTexto> textos = new LinkedHashMap<>();
    private final Map<String, ListaDesplegable<String[]>> listas = new LinkedHashMap<>();

    public AdminVista(MenuVista menu, ClienteRESTTicketPremium clienteRest, String seccion) {
        super(menu, "admin");
        this.seccion = seccion;
        this.controlador = registrar(new AdminControlador(this, clienteRest));
        Boton crear = new Boton("Nuevo", EstiloBoton.PRIMARIO, Iconos.Nombre.AGREGAR);
        crear.addActionListener(e -> abrirFormulario(null));
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.add(ComponentesTicket.cabecera("Administración", TITULOS.get(seccion), null), BorderLayout.CENTER);
        cabecera.add(Componentes.enCentro(crear), BorderLayout.EAST);
        contenido(new Pila()
                .agregar(cabecera)
                .agregar(menuAdmin(seccion, s -> irA("admin:" + s)), M)
                .agregar(mensaje, M)
                .agregar(cuerpo, M));
        controlador.cargar(seccion);
    }

    public void mostrarDatos(String seccionCargada, Datos nuevos) {
        datos = nuevos;
        pintar(null);
    }

    // ---- Interfaz ----

    /** Lista y, si hay un registro elegido o se pidió Nuevo, el formulario. */
    private void pintar(Map<String, String> formulario) {
        cuerpo.vaciar();
        Pila izquierda = new Pila();
        if ("localidades".equals(seccion)) {
            ListaDesplegable<String[]> filtro = lista("Estadio", opcionesEstadio(true), filtroEstadio);
            filtro.alCambiar(o -> {
                filtroEstadio = o[0];
                pintar(null);
            });
            izquierda.agregar(filtro);
        }
        List<Object> registros = registros();
        List<Object[]> filas = new ArrayList<>();
        for (Object registro : registros) {
            filas.add(fila(registro));
        }
        izquierda.agregar(ComponentesTicket.tabla(columnas(), filas, derecha(),
                i -> abrirFormulario(valores(registros.get(i)))), izquierda.getComponentCount() == 0 ? 0 : S);
        izquierda.agregar(Componentes.etiqueta("Toca una fila para editarla o eliminarla.", LEYENDA, TEXTO_SECUNDARIO),
                XS);
        cuerpo.agregar(formulario == null ? izquierda : columnas(izquierda, formulario(formulario), 0.64));
        refrescar(this);
    }

    private void abrirFormulario(Map<String, String> valores) {
        if (datos == null) {
            return; // La sección todavía se está cargando
        }
        mensaje.ocultar();
        nuevo = valores == null;
        pintar(valores == null ? Map.of() : valores);
    }

    private Caja formulario(Map<String, String> v) {
        textos.clear();
        listas.clear();
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(Componentes.etiqueta(nuevo ? "Nuevo registro" : "Editar registro",
                CUERPO_GRANDE_NEGRITA.deriveFont(17f), TEXTO));
        switch (seccion) {
            case "partidos" -> {
                texto(tarjeta, "codigo", "Código", "Ej. PAR-001", v);
                texto(tarjeta, "equipoLocal", "Equipo local", null, v);
                texto(tarjeta, "equipoVisita", "Equipo visitante", null, v);
                texto(tarjeta, "fecha", "Fecha y hora", "2027-06-11T13:00", v);
                lista(tarjeta, "codEstadio", "Estadio", opcionesEstadio(false), v);
                if (nuevo) {
                    tarjeta.agregar(new Componentes.Texto("Al crear el partido se generan los asientos de todas las "
                            + "localidades del estadio.", LEYENDA, TEXTO_SECUNDARIO), XS);
                }
            }
            case "estadios" -> {
                texto(tarjeta, "codigo", "Código", null, v);
                texto(tarjeta, "nombre", "Nombre", null, v);
                texto(tarjeta, "ciudad", "Ciudad", null, v);
                texto(tarjeta, "capacidad", "Capacidad", null, v);
                List<String[]> paises = new ArrayList<>();
                datos.paises().forEach(p -> paises.add(new String[]{p.getCodigo(), p.getNombre()}));
                lista(tarjeta, "codPais", "País", paises, v);
                texto(tarjeta, "latitud", "Latitud para el mapa (opcional)", "19.302900", v);
                texto(tarjeta, "longitud", "Longitud para el mapa (opcional)", "-99.150500", v);
            }
            case "localidades" -> {
                texto(tarjeta, "codigo", "Código", "Ej. L-001-3", v);
                tarjeta.agregar(new Componentes.Texto("El último número ubica la localidad en el plano: 1 palco norte, "
                        + "2 palco sur, 3 tribuna, 4 general norte, 5 general sur.", LEYENDA, TEXTO_SECUNDARIO), XXS);
                Map<String, String> conFiltro = new LinkedHashMap<>(v);
                conFiltro.putIfAbsent("codEstadio", filtroEstadio);
                lista(tarjeta, "codEstadio", "Estadio", opcionesEstadio(false), conFiltro);
                texto(tarjeta, "descripcion", "Descripción", null, v);
                texto(tarjeta, "capacidad", "Capacidad", null, v);
                texto(tarjeta, "precio", "Precio base", null, v);
            }
            case "paises" -> {
                texto(tarjeta, "codigo", "Código", "Ej. ECU", v);
                texto(tarjeta, "nombre", "Nombre", null, v);
                texto(tarjeta, "continente", "Continente", null, v);
            }
            default -> {
                texto(tarjeta, "cedula", "Cédula", null, v);
                texto(tarjeta, "nombre", "Nombre", null, v);
                texto(tarjeta, "apellido", "Apellido", null, v);
                texto(tarjeta, "fechaNacimiento", "Fecha de nacimiento", "1990-05-20", v);
                lista(tarjeta, "genero", "Género", GENEROS, v);
                texto(tarjeta, "telefono", "Teléfono", null, v);
                texto(tarjeta, "email", "Correo", null, v);
                lista(tarjeta, "rol", "Rol", List.of(new String[]{"CLIENTE", "Cliente"},
                        new String[]{"ADMIN", "Administrador"}), v);
                lista(tarjeta, "estado", "Estado", List.of(new String[]{"ACTIVO", "Activo"},
                        new String[]{"INACTIVO", "Inactivo"}), v);
                CampoTexto clave = new CampoTexto("Contraseña", null, nuevo ? "Obligatoria para un cliente nuevo."
                        : "Déjala vacía para no cambiarla.", true);
                textos.put("clave", clave);
                tarjeta.agregar(clave, M);
            }
        }
        // La clave del registro no se cambia al editar
        CampoTexto codigo = textos.containsKey("codigo") ? textos.get("codigo") : textos.get("cedula");
        codigo.setHabilitado(nuevo);

        Boton guardar = new Boton(nuevo ? "Crear" : "Guardar cambios", EstiloBoton.PRIMARIO, Iconos.Nombre.EXITO);
        guardar.addActionListener(e -> controlador.guardar(seccion, nuevo, valoresFormulario()));
        tarjeta.agregar(AsientosVista.ancho(guardar), L);
        if (!nuevo) {
            Boton eliminar = new Boton("Eliminar", EstiloBoton.PELIGRO, Iconos.Nombre.BORRAR);
            String clave = codigo.getTexto();
            eliminar.addActionListener(e -> {
                if (Componentes.confirmar(this, "¿Eliminar " + clave + "?",
                        List.<String[]>of(new String[]{"Registro", clave}), "Eliminar")) {
                    controlador.eliminar(seccion, clave);
                }
            });
            tarjeta.agregar(AsientosVista.ancho(eliminar), XS);
        }
        Boton cerrar = new Boton("Cancelar", EstiloBoton.TEXTO, null);
        cerrar.addActionListener(e -> pintar(null));
        tarjeta.agregar(AsientosVista.ancho(cerrar), XS);
        return tarjeta;
    }

    private void texto(Caja tarjeta, String nombre, String etiqueta, String marcador, Map<String, String> v) {
        CampoTexto campo = new CampoTexto(etiqueta, marcador, null, false);
        campo.setTexto(v.getOrDefault(nombre, ""));
        textos.put(nombre, campo);
        tarjeta.agregar(campo, M);
    }

    private void lista(Caja tarjeta, String nombre, String etiqueta, List<String[]> opciones, Map<String, String> v) {
        ListaDesplegable<String[]> lista = lista(etiqueta, opciones, v.get(nombre));
        listas.put(nombre, lista);
        tarjeta.agregar(lista, M);
    }

    /** Lista de opciones {valor, texto} con la del valor dado elegida. */
    private static ListaDesplegable<String[]> lista(String etiqueta, List<String[]> opciones, String valor) {
        ListaDesplegable<String[]> lista = new ListaDesplegable<String[]>(etiqueta, null).conTexto(o -> o[1]);
        lista.setOpciones(opciones);
        for (String[] opcion : opciones) {
            if (opcion[0].equals(valor)) {
                lista.setSeleccion(opcion);
            }
        }
        return lista;
    }

    private List<String[]> opcionesEstadio(boolean conTodos) {
        List<String[]> opciones = new ArrayList<>();
        if (conTodos) {
            opciones.add(new String[]{"", "Todos los estadios"});
        }
        datos.estadios().forEach(e -> opciones.add(new String[]{e.getCodigo(), e.getNombre()}));
        return opciones;
    }

    private Map<String, String> valoresFormulario() {
        Map<String, String> valores = new LinkedHashMap<>();
        textos.forEach((nombre, campo) -> valores.put(nombre, campo.getTexto().trim()));
        listas.forEach((nombre, lista) -> valores.put(nombre, lista.getSeleccion() == null ? ""
                : lista.getSeleccion()[0]));
        return valores;
    }

    // ---- Columnas y valores de cada sección ----

    private List<Object> registros() {
        List<Object> registros = new ArrayList<>(datos.lista());
        if ("localidades".equals(seccion) && !filtroEstadio.isEmpty()) {
            registros.removeIf(r -> !filtroEstadio.equals(((LocalidadModelo) r).getCodEstadio()));
        }
        return registros;
    }

    private String[] columnas() {
        return switch (seccion) {
            case "partidos" -> new String[]{"Código", "Partido", "Fecha", "Estadio"};
            case "estadios" -> new String[]{"Código", "Nombre", "Ciudad", "País", "Capacidad"};
            case "localidades" -> new String[]{"Código", "Descripción", "Estadio", "Capacidad",
                "Precio base"};
            case "paises" -> new String[]{"Código", "Nombre", "Continente"};
            default -> new String[]{"Cédula", "Nombre", "Correo", "Rol", "Estado"};
        };
    }

    private Set<Integer> derecha() {
        return switch (seccion) {
            case "estadios" -> Set.of(4);
            case "localidades" -> Set.of(3, 4);
            default -> Set.of();
        };
    }

    private static Object[] fila(Object r) {
        if (r instanceof PartidoModelo p) {
            return new Object[]{p.getCodigo(), p.getNombre(), Formato.fecha(p.getFecha()), p.getEstadio()};
        } else if (r instanceof EstadioModelo e) {
            return new Object[]{e.getCodigo(), e.getNombre(), e.getCiudad(), e.getPais(), e.getCapacidad()};
        } else if (r instanceof LocalidadModelo l) {
            return new Object[]{l.getCodigo(), l.getDescripcion(), l.getCodEstadio(),
                l.getCapacidad(), Formato.importe(l.getPrecio())};
        } else if (r instanceof PaisModelo p) {
            return new Object[]{p.getCodigo(), p.getNombre(), p.getContinente()};
        }
        ClienteModelo c = (ClienteModelo) r;
        return new Object[]{c.getCedula(), c.getNombreCompleto(), c.getEmail(), c.getRol(), c.getEstado()};
    }

    private static Map<String, String> valores(Object r) {
        Map<String, String> v = new LinkedHashMap<>();
        if (r instanceof PartidoModelo p) {
            v.put("codigo", p.getCodigo());
            v.put("equipoLocal", p.getEquipoLocal());
            v.put("equipoVisita", p.getEquipoVisita());
            v.put("fecha", p.getFecha());
            v.put("codEstadio", p.getCodEstadio());
        } else if (r instanceof EstadioModelo e) {
            v.put("codigo", e.getCodigo());
            v.put("nombre", e.getNombre());
            v.put("ciudad", e.getCiudad());
            v.put("capacidad", String.valueOf(e.getCapacidad()));
            v.put("codPais", e.getCodPais());
            v.put("latitud", e.getLatitud() == null ? "" : e.getLatitud().toPlainString());
            v.put("longitud", e.getLongitud() == null ? "" : e.getLongitud().toPlainString());
        } else if (r instanceof LocalidadModelo l) {
            v.put("codigo", l.getCodigo());
            v.put("codEstadio", l.getCodEstadio());
            v.put("descripcion", l.getDescripcion());
            v.put("capacidad", String.valueOf(l.getCapacidad()));
            BigDecimal precio = l.getPrecio();
            v.put("precio", precio == null ? "" : precio.toPlainString());
        } else if (r instanceof PaisModelo p) {
            v.put("codigo", p.getCodigo());
            v.put("nombre", p.getNombre());
            v.put("continente", Componentes.valorO(p.getContinente()));
        } else if (r instanceof ClienteModelo c) {
            v.put("cedula", c.getCedula());
            v.put("nombre", c.getNombre());
            v.put("apellido", c.getApellido());
            v.put("fechaNacimiento", c.getFechaNacimiento());
            v.put("genero", c.getGenero());
            v.put("telefono", c.getTelefono() == null ? "" : c.getTelefono());
            v.put("email", c.getEmail());
            v.put("rol", c.getRol());
            v.put("estado", c.getEstado());
        }
        return v;
    }
}
