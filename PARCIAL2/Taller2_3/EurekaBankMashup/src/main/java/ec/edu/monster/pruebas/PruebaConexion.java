package ec.edu.monster.pruebas;

import ec.edu.monster.config.Configuracion;
import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.model.Cuenta;
import ec.edu.monster.repository.CuentaRepository;
import java.util.List;

/**
 * Prueba de humo SIN Payara: conecta con la base de db.properties, deja que Hibernate valide
 * todas las entidades y lista las cuentas del cliente 00005.
 *
 * <pre>
 *   mvn -q compile exec:java -Dexec.mainClass=ec.edu.monster.pruebas.PruebaConexion
 *   (o "Run File" en NetBeans/IntelliJ)
 * </pre>
 */
public final class PruebaConexion {

    private PruebaConexion() {
    }

    public static void main(String[] args) {
        System.out.println("Base de datos: " + Configuracion.urlSinCredenciales());
        try {
            List<Cuenta> cuentas = JpaUtil.consultar(em -> new CuentaRepository().listarPorCliente(em, "00005"));
            System.out.println("[OK] Hibernate validó el esquema: "
                    + JpaUtil.fabrica().getMetamodel().getEntities().size() + " entidades");
            for (Cuenta cuenta : cuentas) {
                System.out.printf("     %s  %s %s  %s%n", cuenta.getCodigo(), cuenta.getMoneda().getCodigoIso(),
                        cuenta.getSaldo(), cuenta.getEstado());
            }
            System.out.println(cuentas.isEmpty() ? "[FALLA] El cliente 00005 no tiene cuentas" : "PRUEBA APROBADA");
        } finally {
            JpaUtil.cerrar();
        }
    }
}
