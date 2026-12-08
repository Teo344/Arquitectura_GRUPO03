package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteSoapPrueba.CLAVE;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.enviar;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.login;
import static ec.edu.monster.pruebas.ClienteSoapPrueba.valor;

/**
 * RF-01 / RF-02 con los dos tipos de usuario contra el servidor desplegado: cajero (SHA-256) y
 * cliente de la banca en línea (BCrypt, bloqueo tras 5 fallos, usuario inactivo).
 * Usa los usuarios de los scripts 02 y 05 (clave MONSTER9). Bloquea a "edgar" 5 minutos.
 *
 * @author carlo
 */
public class PruebaLoginCliente {

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaLoginCliente ===");
        ClienteSoapPrueba p = new ClienteSoapPrueba();

        String cajero = login("CAJERO", "MONSTER", CLAVE);
        p.esperar("cajero MONSTER entra", "OK-000", cajero);
        p.comprobar("rol CAJERO, sin código de cliente", "CAJERO".equals(valor(cajero, "rol"))
                && valor(cajero, "codigoCliente") == null);

        String juan = login("CLIENTE", "juan", CLAVE);
        p.esperar("cliente juan entra", "OK-000", juan);
        p.comprobar("rol CLIENTE, cliente 00023, empleado 9999 (Internet)", "CLIENTE".equals(valor(juan, "rol"))
                && "00023".equals(valor(juan, "codigoCliente")) && "9999".equals(valor(juan, "codigoEmpleado")));
        p.esperar("usuario de cliente en mayúsculas (JUAN) también entra", "OK-000", login("CLIENTE", "JUAN", CLAVE));

        p.esperar("tipo inválido", "DATA-001", login("GERENTE", "juan", CLAVE));
        p.esperar("cliente con clave incorrecta", "AUTH-001", login("CLIENTE", "juan", "otra"));
        p.esperar("cliente inexistente (mismo mensaje)", "AUTH-001", login("CLIENTE", "nadie", CLAVE));
        p.esperar("credenciales de cliente con tipo CAJERO", "AUTH-001", login("CAJERO", "juan", CLAVE));
        p.esperar("usuario de cliente inactivo (pedro)", "AUTH-002", login("CLIENTE", "pedro", CLAVE));

        for (int i = 1; i <= 5; i++) {
            login("CLIENTE", "edgar", "mala" + i);
        }
        p.esperar("6.º intento de edgar, aunque la clave sea correcta", "AUTH-004", login("CLIENTE", "edgar", CLAVE));

        String token = valor(juan, "token");
        p.esperar("el cliente cierra su sesión", "OK-000",
                enviar("AutenticacionWS", token, "<ws:cerrarSesion/>"));
        p.esperar("el token cerrado ya no sirve", "AUTH-003",
                enviar("CuentaWS", token, "<ws:listarMisCuentas/>"));
        p.terminar();
    }
}
