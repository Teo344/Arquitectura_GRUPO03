package ec.edu.monster.vista;

import static ec.edu.monster.vista.Tema.*;

import ec.edu.monster.controlador.RegistroControlador;
import ec.edu.monster.modelo.SesionModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.vista.Componentes.Alerta;
import ec.edu.monster.vista.Componentes.Boton;
import ec.edu.monster.vista.Componentes.Caja;
import ec.edu.monster.vista.Componentes.CampoTexto;
import ec.edu.monster.vista.Componentes.EstiloBoton;
import ec.edu.monster.vista.Componentes.Texto;
import ec.edu.monster.vista.ComponentesNube.ListaDesplegable;
import java.awt.BorderLayout;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;

/**
 * Registro de un cliente nuevo, con la misma portada del login: al terminar entra directo al menú.
 *
 * @author Antonio Revilla
 */
public class RegistroVista extends JPanel {

    private final Ventana ventana;
    private final RegistroControlador controlador;
    private final Map<String, CampoTexto> campos = new LinkedHashMap<>();
    private final ListaDesplegable<String[]> genero = new ListaDesplegable<String[]>("Género", null)
            .conTexto(o -> o[1]);
    private final Boton crear = new Boton("Crear mi cuenta", EstiloBoton.PRIMARIO, Iconos.Nombre.EXITO);
    private final Alerta mensaje = new Alerta();

    public RegistroVista(Ventana ventana) {
        super(new BorderLayout());
        this.ventana = ventana;
        this.controlador = new RegistroControlador(this);
        setBackground(SUPERFICIE);
        genero.setOpciones(AdminVista.GENEROS);
        genero.setSeleccion(AdminVista.GENEROS.get(0));
        crear.addActionListener(e -> controlador.registrar(valores()));
        add(Componentes.dosColumnas(new LoginVista.PanelMarca(),
                Componentes.desplazable(Componentes.centrado(formulario(), ANCHO_FORMULARIO, L, true)),
                1.05 / 2.15, 0, true), BorderLayout.CENTER);
    }

    // ---- Métodos que usa el controlador ----

    public void mostrarMensaje(String texto, boolean esError) {
        mensaje.mostrar(texto, esError);
    }

    public void setProcesando(boolean procesando) {
        crear.setCargando(procesando);
    }

    public void abrirMenu(ClienteRESTTicketPremium clienteRest, SesionModelo sesion) {
        controlador.detener();
        ventana.mostrar(new MenuVista(ventana, clienteRest, sesion));
    }

    // ---- Interfaz ----

    private Caja formulario() {
        Caja tarjeta = Componentes.tarjeta();
        tarjeta.agregar(Componentes.sobretitulo("Cliente nuevo"));
        tarjeta.agregar(Componentes.etiqueta("Crear una cuenta", TITULAR_PEQUENO, TEXTO), XXS);
        tarjeta.agregar(new Texto("Para comprar tus boletos necesitas ser mayor de edad.", CUERPO, TEXTO_SECUNDARIO),
                XXS);
        tarjeta.agregar(ComponentesNube.filaIgual(S, campo("cedula", "Cédula", "10 dígitos", false),
                campo("fechaNacimiento", "Fecha de nacimiento", "1990-05-20", false)), M);
        tarjeta.agregar(ComponentesNube.filaIgual(S, campo("nombre", "Nombre", null, false),
                campo("apellido", "Apellido", null, false)), S);
        tarjeta.agregar(ComponentesNube.filaIgual(S, genero, campo("telefono", "Teléfono (opcional)", null, false)), S);
        tarjeta.agregar(campo("email", "Correo", "nombre@correo.com", false), S);
        tarjeta.agregar(ComponentesNube.filaIgual(S, campo("clave", "Contraseña", null, true),
                campo("clave2", "Repite la contraseña", null, true)), S);
        tarjeta.agregar(crear, M);
        Boton volver = new Boton("Ya tengo cuenta", EstiloBoton.TEXTO, Iconos.Nombre.VOLVER);
        volver.addActionListener(e -> {
            controlador.detener();
            ventana.abrirLogin(null, false);
        });
        tarjeta.agregar(volver, XS);
        tarjeta.agregar(mensaje, S);
        return tarjeta;
    }

    private CampoTexto campo(String nombre, String etiqueta, String marcador, boolean esClave) {
        CampoTexto campo = new CampoTexto(etiqueta, marcador, null, esClave);
        campos.put(nombre, campo);
        return campo;
    }

    private Map<String, String> valores() {
        Map<String, String> valores = new LinkedHashMap<>();
        campos.forEach((nombre, campo) -> valores.put(nombre,
                nombre.startsWith("clave") ? campo.getTexto() : campo.getTexto().trim()));
        valores.put("genero", genero.getSeleccion() == null ? "" : genero.getSeleccion()[0]);
        return valores;
    }
}
