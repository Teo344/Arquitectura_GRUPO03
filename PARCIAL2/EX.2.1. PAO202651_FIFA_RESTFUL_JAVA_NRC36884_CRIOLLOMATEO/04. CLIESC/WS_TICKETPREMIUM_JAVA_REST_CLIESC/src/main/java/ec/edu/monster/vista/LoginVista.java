package ec.edu.monster.vista;

import ec.edu.monster.controlador.AppControlador;
import ec.edu.monster.controlador.Tarea;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Inicio de sesión con cédula o correo.
 *
 * @author Mateo Criollo
 */
public class LoginVista extends JFrame {

    public LoginVista(AppControlador app, String mensaje) {
        super("TicketPremium · Iniciar sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JTextField usuario = new JTextField(22);
        JPasswordField clave = new JPasswordField(22);
        var ingresar = Tema.boton("Ingresar", true);

        JPanel p = new JPanel(new GridLayout(0, 1, 6, 6));
        p.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        p.add(Tema.titulo("Ticket Premium Monster"));
        p.add(Tema.tenue(new JLabel(mensaje != null ? mensaje : "Use su cédula o su correo.")));
        JLabel lu = new JLabel("Cédula o correo");
        lu.setLabelFor(usuario);
        p.add(lu);
        p.add(usuario);
        JLabel lc = new JLabel("Clave");
        lc.setLabelFor(clave);
        p.add(lc);
        p.add(clave);
        p.add(ingresar);
        setContentPane(p);
        getRootPane().setDefaultButton(ingresar);

        ingresar.addActionListener(e -> {
            if (usuario.getText().isBlank() || clave.getPassword().length == 0) {
                JOptionPane.showMessageDialog(this, "Ingrese su cédula o correo y su clave.");
                return;
            }
            String c = new String(clave.getPassword());
            Tarea.ejecutar(p, () -> app.rest().iniciarSesion(usuario.getText().trim(), c), s -> {
                dispose();
                app.sesionIniciada();
            });
        });
        pack();
        setLocationRelativeTo(null);
    }
}
