package ec.edu.monster.pruebas;

import ec.edu.monster.controller.SesionUsuario;
import ec.edu.monster.model.Cuenta;
import ec.edu.monster.model.Movimiento;
import ec.edu.monster.service.AutenticacionService;
import ec.edu.monster.service.CodigoError;
import ec.edu.monster.service.CuentaService;
import ec.edu.monster.service.ResultadoTransaccion;
import ec.edu.monster.service.TransaccionService;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.util.List;

/**
 * Casos CP01 a CP08 del taller y reglas del núcleo bancario, contra la base de db.properties
 * (sin Payara). Usa la cuenta 00100002 (USD) del cliente 00005; como el saldo inicial no es el
 * 2 500 del PDF, cada caso compara contra el saldo leído al empezar.
 *
 * <p>Deja movimientos registrados (no hay DELETE): en RDS correrla solo para las evidencias.
 * Ejecutar con "Run File" en el IDE o:
 * {@code java -cp "target/classes;<dependencias>" ec.edu.monster.pruebas.PruebaNucleoBancario}
 */
public final class PruebaNucleoBancario {

    private static final String CLIENTE = "00005";
    private static final String CUENTA = "00100002";

    private PruebaNucleoBancario() {
    }

    public static void main(String[] args) {
        Comprobador c = new Comprobador();
        CuentaService cuentas = new CuentaService();
        TransaccionService transacciones = new TransaccionService();

        System.out.println("== Operaciones bancarias (CP01 a CP08) ==");
        Cuenta inicial = cuentas.cuentaDelCliente(CLIENTE, CUENTA);
        BigDecimal saldo = inicial.getSaldo();
        int contador = inicial.getContadorMovimientos();
        c.comprobar("CP01 consultar saldo de " + CUENTA + ": USD " + saldo, saldo != null && saldo.signum() >= 0);

        ResultadoTransaccion deposito = transacciones.depositar(CLIENTE, CUENTA, new BigDecimal("500"));
        c.comprobar("CP02 depositar 500 -> " + deposito.saldoNuevo(),
                deposito.saldoNuevo().compareTo(saldo.add(new BigDecimal("500"))) == 0);

        ResultadoTransaccion retiro = transacciones.retirar(CLIENTE, CUENTA, new BigDecimal("300"));
        BigDecimal esperado = saldo.add(new BigDecimal("200"));
        c.comprobar("CP03 retirar 300 -> " + retiro.saldoNuevo(), retiro.saldoNuevo().compareTo(esperado) == 0);

        c.esperarRechazo("CP04 retirar más que el saldo", CodigoError.MOV_002,
                () -> transacciones.retirar(CLIENTE, CUENTA, esperado.add(new BigDecimal("5000"))));
        c.esperarRechazo("CP05 depositar -100", CodigoError.MOV_001,
                () -> transacciones.depositar(CLIENTE, CUENTA, new BigDecimal("-100")));
        c.esperarRechazo("CP06 retirar 0", CodigoError.MOV_001,
                () -> transacciones.retirar(CLIENTE, CUENTA, BigDecimal.ZERO));
        c.esperarRechazo("CP07 operar la cuenta inexistente 99999999", CodigoError.CTA_001,
                () -> transacciones.depositar(CLIENTE, "99999999", BigDecimal.TEN));
        c.esperarRechazo("CP08 operar la cuenta cancelada 00300001 (cliente 00010)", CodigoError.CTA_002,
                () -> transacciones.depositar("00010", "00300001", BigDecimal.TEN));

        System.out.println();
        System.out.println("== Reglas adicionales ==");
        c.esperarRechazo("Importe con 3 decimales", CodigoError.MOV_001,
                () -> transacciones.depositar(CLIENTE, CUENTA, new BigDecimal("1.005")));
        c.esperarRechazo("Depositar en una cuenta ajena (00200003)", CodigoError.CTA_001,
                () -> transacciones.depositar(CLIENTE, "00200003", BigDecimal.TEN));
        c.esperarRechazo("Ver movimientos de una cuenta ajena", CodigoError.CTA_001,
                () -> cuentas.movimientos(CLIENTE, "00200003"));
        c.esperarRechazo("Cuenta con formato inválido", CodigoError.DATA_001,
                () -> cuentas.movimientos(CLIENTE, "12ab"));

        Cuenta despues = cuentas.cuentaDelCliente(CLIENTE, CUENTA);
        c.comprobar("Saldo tras los rechazos sigue en " + esperado, despues.getSaldo().compareTo(esperado) == 0);
        c.comprobar("Contador de movimientos +2 (" + contador + " -> " + despues.getContadorMovimientos() + ")",
                despues.getContadorMovimientos() == contador + 2);
        List<Movimiento> movimientos = cuentas.movimientos(CLIENTE, CUENTA);
        c.comprobar("El último movimiento es el retiro N.º " + retiro.numeroMovimiento() + " del empleado 9999",
                movimientos.get(0).getNumero() == retiro.numeroMovimiento()
                        && "9999".equals(movimientos.get(0).getEmpleado())
                        && !movimientos.get(0).getTipo().isIngreso());

        TransaccionService conFalla = new TransaccionService(() -> {
            throw new IllegalStateException("falla simulada antes del commit");
        });
        try {
            conFalla.depositar(CLIENTE, CUENTA, new BigDecimal("77"));
            c.comprobar("Rollback: la falla simulada debía lanzar una excepción", false);
        } catch (IllegalStateException e) {
            Cuenta trasFalla = cuentas.cuentaDelCliente(CLIENTE, CUENTA);
            c.comprobar("Rollback: saldo y contador sin cambios tras la falla",
                    trasFalla.getSaldo().compareTo(esperado) == 0
                            && trasFalla.getContadorMovimientos() == despues.getContadorMovimientos());
        }

        System.out.println();
        System.out.println("== Autenticación (RF01) ==");
        AutenticacionService autenticacion = new AutenticacionService();
        AutenticacionService.reiniciarIntentos("alan");
        AutenticacionService.reiniciarIntentos("eric");
        AutenticacionService.reiniciarIntentos("pedro");
        SesionUsuario alan = autenticacion.autenticar("alan", "MONSTER9");
        c.comprobar("alan / MONSTER9 entra como cliente 00005 con rol CLIENTE",
                "00005".equals(alan.getCodigoCliente()) && !alan.isAdmin());
        c.comprobar("El usuario no distingue mayúsculas (ALAN)",
                "00005".equals(autenticacion.autenticar("ALAN", "MONSTER9").getCodigoCliente()));
        c.comprobar("admin entra con rol ADMIN", autenticacion.autenticar("admin", "MONSTER9").isAdmin());
        c.esperarRechazo("Clave incorrecta", CodigoError.AUTH_001, () -> autenticacion.autenticar("alan", "otra"));
        c.esperarRechazo("Usuario inexistente (mismo mensaje)", CodigoError.AUTH_001,
                () -> autenticacion.autenticar("nadie", "MONSTER9"));
        c.esperarRechazo("Usuario vacío", CodigoError.DATA_001, () -> autenticacion.autenticar(" ", "x"));
        c.esperarRechazo("Usuario inactivo pedro con la clave correcta", CodigoError.AUTH_002,
                () -> autenticacion.autenticar("pedro", "MONSTER9"));
        for (int i = 1; i <= AutenticacionService.MAX_FALLOS; i++) {
            try {
                autenticacion.autenticar("eric", "mala" + i);
            } catch (RuntimeException ignorada) {
                // los primeros fallos son AUTH-001
            }
        }
        c.esperarRechazo("6.º intento de eric bloqueado aunque la clave sea correcta", CodigoError.AUTH_004,
                () -> autenticacion.autenticar("eric", "MONSTER9"));
        AutenticacionService seisMinutosDespues = new AutenticacionService(
                Clock.offset(Clock.systemUTC(), AutenticacionService.BLOQUEO.plus(Duration.ofMinutes(1))));
        c.comprobar("Pasado el bloqueo, eric vuelve a entrar",
                "00001".equals(seisMinutosDespues.autenticar("eric", "MONSTER9").getCodigoCliente()));

        System.out.println();
        System.out.println("== Consistencia (consulta 5 de 04_consultas.sql) ==");
        List<String> descuadradas = Comprobador.cuentasDescuadradas();
        c.comprobar("Todas las cuentas cuadran (saldo y contador)" + (descuadradas.isEmpty() ? "" : ": " + descuadradas),
                descuadradas.isEmpty());

        c.terminar();
    }
}
