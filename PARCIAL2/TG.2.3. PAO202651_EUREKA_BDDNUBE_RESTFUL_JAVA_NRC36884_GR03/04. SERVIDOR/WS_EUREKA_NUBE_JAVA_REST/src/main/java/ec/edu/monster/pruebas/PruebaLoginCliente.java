package ec.edu.monster.pruebas;

import static ec.edu.monster.pruebas.ClienteRestPrueba.CLAVE;
import static ec.edu.monster.pruebas.ClienteRestPrueba.get;
import static ec.edu.monster.pruebas.ClienteRestPrueba.login;
import static ec.edu.monster.pruebas.ClienteRestPrueba.post;

import ec.edu.monster.pruebas.ClienteRestPrueba.Respuesta;

/**
 * Login por tipo (RF-01): cajero con SHA-256 y cliente de la banca en línea con BCrypt, usuario
 * inactivo (AUTH-002) y bloqueo tras 5 fallos (AUTH-004), todo con 401. Usuarios del script 05:
 * juan (00023), pedro (inactivo) y edgar (queda bloqueado 5 minutos).
 *
 * @author carlo
 */
public class PruebaLoginCliente {

    public static void main(String[] args) throws Exception {
        System.out.println("=== PruebaLoginCliente ===");
        ClienteRestPrueba p = new ClienteRestPrueba();

        Respuesta cajero = login("CAJERO", "MONSTER", CLAVE);
        p.esperar("cajero MONSTER entra", "OK-000", cajero);
        p.comprobar("rol CAJERO, sin código de cliente", "CAJERO".equals(cajero.texto("rol"))
                && cajero.texto("codigoCliente") == null);

        Respuesta juan = login("CLIENTE", "juan", CLAVE);
        p.esperar("cliente juan entra", "OK-000", juan);
        p.comprobar("rol CLIENTE, cliente 00023, empleado 9999 (Internet)", "CLIENTE".equals(juan.texto("rol"))
                && "00023".equals(juan.texto("codigoCliente")) && "9999".equals(juan.texto("codigoEmpleado")));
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

        String token = juan.texto("token");
        p.esperar("el cliente cierra su sesión", "OK-000", post(token, "autenticacion/cerrar-sesion", null));
        p.esperar("el token cerrado ya no sirve", "AUTH-003", get(token, "cuentas/mias"));
        p.terminar();
    }
}
