package ec.edu.monster.vista;

import ec.edu.monster.controlador.AppControlador;
import ec.edu.monster.controlador.Tarea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Inicio de sesión como login.jsp: barra con la marca y una tarjeta centrada
 * para la cédula o el correo y la clave.
 *
 * @author Mateo Criollo
 */
public class LoginVista extends JFrame {

    public LoginVista(AppControlador app, String mensaje) {
        super("TicketPremium · Iniciar sesión");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JTextField usuario = new JTextField(22);
        JPasswordField clave = new JPasswordField(22);
        var ingresar = Tema.boton("Ingresar", Tema.Estilo.ORO);
        ingresar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JPanel tarjeta = Tema.tarjeta(null);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setPreferredSize(new Dimension(420, mensaje == null ? 330 : 360));
        JLabel ayuda = Tema.tenue(new JLabel("<html><div style='width:330px'>Use su cédula o su correo registrado en "
                + "TicketPremium.</div></html>"));
        agregar(tarjeta, Tema.titulo("Iniciar", "sesión"), 12);
        if (mensaje != null) {
            agregar(tarjeta, new CarritoVista.Aviso(mensaje, true), 12);
        }
        agregar(tarjeta, ayuda, 14);
        agregar(tarjeta, etiqueta("Cédula o correo", usuario), 4);
        agregar(tarjeta, usuario, 10);
        agregar(tarjeta, etiqueta("Clave", clave), 4);
        agregar(tarjeta, clave, 16);
        agregar(tarjeta, ingresar, 0);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDE),
                BorderFactory.createEmptyBorder(14, 28, 14, 28)));
        JLabel marca = new JLabel("TICKET PREMIUM MONSTER", new PrincipalVista.IconoBoleto(), JLabel.LEFT);
        marca.setFont(Tema.H2.deriveFont(21f));
        marca.setForeground(Tema.ORO);
        marca.setIconTextGap(10);
        barra.add(marca, BorderLayout.WEST);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.add(tarjeta);
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(barra, BorderLayout.NORTH);
        raiz.add(centro, BorderLayout.CENTER);
        setContentPane(raiz);
        getRootPane().setDefaultButton(ingresar);

        ingresar.addActionListener(e -> {
            if (usuario.getText().isBlank() || clave.getPassword().length == 0) {
                JOptionPane.showMessageDialog(this, "Ingrese su cédula o correo y su clave.");
                return;
            }
            String c = new String(clave.getPassword());
            Tarea.ejecutar(tarjeta, () -> app.rest().iniciarSesion(usuario.getText().trim(), c), s -> {
                dispose();
                app.sesionIniciada();
            });
        });
        setSize(1100, 680);
        setLocationRelativeTo(null);
    }

    private static JLabel etiqueta(String texto, JComponent campo) {
        JLabel l = Tema.tenue(new JLabel(texto));
        l.setFont(Tema.CHICA.deriveFont(13f));
        l.setLabelFor(campo);
        return l;
    }

    private static void agregar(JPanel p, JComponent c, int despues) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        if (c instanceof JTextField) {
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        }
        p.add(c);
        if (despues > 0) {
            p.add(javax.swing.Box.createVerticalStrut(despues));
        }
    }
}
