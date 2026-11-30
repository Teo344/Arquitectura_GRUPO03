package ec.edu.monster.pruebas;

import ec.edu.monster.config.Configuracion;
import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.model.CodigoQR;
import ec.edu.monster.model.Cuenta;
import ec.edu.monster.model.Movimiento;
import ec.edu.monster.model.MovimientoId;
import ec.edu.monster.model.Pago;
import ec.edu.monster.model.TipoMovimiento;
import ec.edu.monster.service.PagoRechazadoException;
import ec.edu.monster.service.PagoService;
import ec.edu.monster.service.QRService;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Pruebas QR01-QR16 y cuadre del módulo de pagos QR, contra la base de db.properties y usando
 * los servicios directamente (sin Payara). Dueña: Persona C.
 *
 * <pre>
 *   mvn -q compile exec:java -Dexec.mainClass=ec.edu.monster.pruebas.PruebaPagosQR
 *   (o "Run File" en NetBeans/IntelliJ)
 * </pre>
 *
 * Deja datos (pagos y movimientos) porque no hay DELETE: en local no importa; en RDS correrla
 * una sola vez para las evidencias. Datos: cliente 00005 con 00100001 (PEN) y 00100002 (USD);
 * comercio Supermercado Los Andes con la cuenta 00200004 (USD); QR de prueba del script 11.
 */
public final class PruebaPagosQR {

    private static final String CLIENTE = "00005";
    private static final String OTRO_CLIENTE = "00001";
    private static final String CUENTA_USD = "00100002";
    private static final String CUENTA_PEN = "00100001";
    private static final String CUENTA_AJENA = "00200003";
    private static final String CUENTA_COMERCIO = "00200004";
    private static final String QR_VALIDO = "11111111-1111-4111-8111-111111111111";
    private static final String QR_INACTIVO = "22222222-2222-4222-8222-222222222222";
    private static final String QR_EXPIRADO = "33333333-3333-4333-8333-333333333333";
    private static final String QR_COMERCIO_INACTIVO = "44444444-4444-4444-8444-444444444444";

    private static final QRService QR = new QRService();
    private static final PagoService PAGOS = new PagoService();
    private static int fallas;

    private PruebaPagosQR() {
    }

    public static void main(String[] args) {
        System.out.println("Base de datos: " + Configuracion.urlSinCredenciales());
        try {
            ejecutar();
        } catch (RuntimeException e) {
            fallas++;
            System.out.println("[FALLA] Error inesperado: " + e);
        } finally {
            JpaUtil.cerrar();
        }
        System.out.println(fallas == 0 ? "PRUEBA APROBADA" : "PRUEBA REPROBADA (" + fallas + " fallas)");
    }

    private static void ejecutar() {
        // QR01-QR04, QR11: validación del token
        CodigoQR qr = QR.validarToken(QR_VALIDO);
        verificar("QR01 token válido -> " + qr.getEstablecimiento().getNombre(),
                "Supermercado Los Andes".equals(qr.getEstablecimiento().getNombre()));
        rechazado("QR02 token inexistente", () -> QR.validarToken(UUID.randomUUID().toString()));
        rechazado("QR02 token con formato inválido", () -> QR.validarToken("no-es-un-token"));
        rechazado("QR03 QR inactivo", () -> QR.validarToken(QR_INACTIVO));
        rechazado("QR04 QR expirado", () -> QR.validarToken(QR_EXPIRADO));
        rechazado("QR11 comercio inactivo", () -> QR.validarToken(QR_COMERCIO_INACTIVO));
        rechazado("QR11 pago a comercio inactivo",
                () -> pagar(CUENTA_USD, QR_COMERCIO_INACTIVO, "1.00", nuevaClave()));

        // QR05-QR08: importe y cuenta
        Pago pequeno = pagar(CUENTA_USD, QR_VALIDO, "4.50", nuevaClave());
        verificar("QR05/QR07 importe 4.50 desde la cuenta propia 00100002 -> " + pequeno.getReferencia(),
                pequeno.getImporte().compareTo(new BigDecimal("4.50")) == 0);
        rechazado("QR06 importe -1", () -> pagar(CUENTA_USD, QR_VALIDO, "-1", nuevaClave()));
        rechazado("QR06 importe 0", () -> pagar(CUENTA_USD, QR_VALIDO, "0", nuevaClave()));
        rechazado("QR06 importe con tres decimales", () -> pagar(CUENTA_USD, QR_VALIDO, "1.005", nuevaClave()));
        rechazado("QR08 cuenta de otro cliente (00200003)", () -> pagar(CUENTA_AJENA, QR_VALIDO, "1.00", nuevaClave()));

        // QR09: pago completo (tabla 28 del taller)
        BigDecimal origenAntes = saldo(CUENTA_USD);
        BigDecimal comercioAntes = saldo(CUENTA_COMERCIO);
        long pagosAntes = contarPagos();
        Pago pago = pagar(CUENTA_USD, QR_VALIDO, "45.50", nuevaClave());
        System.out.printf("     Origen %s: %s -> %s | Comercio %s: %s -> %s%n", CUENTA_USD, origenAntes,
                saldo(CUENTA_USD), CUENTA_COMERCIO, comercioAntes, saldo(CUENTA_COMERCIO));
        verificar("QR09 saldo origen -45.50", saldo(CUENTA_USD).compareTo(origenAntes.subtract(new BigDecimal("45.50"))) == 0);
        verificar("QR09 saldo comercio +45.50", saldo(CUENTA_COMERCIO).compareTo(comercioAntes.add(new BigDecimal("45.50"))) == 0);
        verificar("QR09 un pago nuevo COMPLETADO", contarPagos() == pagosAntes + 1 && Pago.COMPLETADO.equals(pago.getEstado()));
        verificar("QR09 movimiento 011 en la cuenta origen", tipoMovimiento(CUENTA_USD, pago.getMovDebito()).equals(TipoMovimiento.PAGO_QR));
        verificar("QR09 movimiento 012 en la cuenta del comercio", tipoMovimiento(CUENTA_COMERCIO, pago.getMovCredito()).equals(TipoMovimiento.COBRO_QR));

        // QR10: saldo insuficiente
        BigDecimal saldoUsd = saldo(CUENTA_USD);
        String excedido = saldoUsd.add(BigDecimal.ONE).min(PagoService.IMPORTE_MAXIMO).toPlainString();
        if (saldoUsd.compareTo(PagoService.IMPORTE_MAXIMO) < 0) {
            rechazado("QR10 importe mayor que el saldo (" + excedido + ")", () -> pagar(CUENTA_USD, QR_VALIDO, excedido, nuevaClave()));
            verificar("QR10 el saldo no cambió", saldo(CUENTA_USD).compareTo(saldoUsd) == 0);
        } else {
            System.out.println("[OK] QR10 omitido: el saldo supera el máximo por pago");
        }

        // QR12: monedas distintas
        rechazado("QR12 cuenta en PEN (00100001) a comercio en USD", () -> pagar(CUENTA_PEN, QR_VALIDO, "1.00", nuevaClave()));

        // QR13: idempotencia
        String clave = nuevaClave();
        BigDecimal antesDoble = saldo(CUENTA_USD);
        long pagosAntesDoble = contarPagos();
        Pago primero = pagar(CUENTA_USD, QR_VALIDO, "2.00", clave);
        Pago segundo = pagar(CUENTA_USD, QR_VALIDO, "2.00", clave);
        verificar("QR13 la misma clave devuelve el mismo pago", primero.getId().equals(segundo.getId()));
        verificar("QR13 un solo pago y un solo débito", contarPagos() == pagosAntesDoble + 1
                && saldo(CUENTA_USD).compareTo(antesDoble.subtract(new BigDecimal("2.00"))) == 0);

        // QR14: falla entre el débito y el crédito -> rollback total
        BigDecimal origenAntesFalla = saldo(CUENTA_USD);
        BigDecimal comercioAntesFalla = saldo(CUENTA_COMERCIO);
        int contadorAntesFalla = contador(CUENTA_USD);
        long pagosAntesFalla = contarPagos();
        PagoService conFalla = new PagoService(() -> {
            throw new IllegalStateException("Falla simulada antes del crédito");
        });
        boolean fallo = false;
        try {
            conFalla.procesarPago(CLIENTE, CUENTA_USD, QR_VALIDO, new BigDecimal("3.00"), nuevaClave());
        } catch (IllegalStateException e) {
            fallo = true;
        }
        verificar("QR14 la falla interrumpe el pago", fallo);
        verificar("QR14 rollback: saldo y contador de la cuenta origen sin cambios",
                saldo(CUENTA_USD).compareTo(origenAntesFalla) == 0 && contador(CUENTA_USD) == contadorAntesFalla);
        verificar("QR14 rollback: saldo del comercio sin cambios y ningún pago nuevo",
                saldo(CUENTA_COMERCIO).compareTo(comercioAntesFalla) == 0 && contarPagos() == pagosAntesFalla);

        // QR15: historial
        List<String> historial = PAGOS.listarHistorial(CLIENTE).stream().map(Pago::getReferencia).toList();
        verificar("QR15 el historial contiene los pagos (" + historial.size() + ")",
                historial.contains(pago.getReferencia()) && historial.contains(primero.getReferencia()));

        // QR16: comprobante ajeno
        verificar("QR16 el dueño ve su comprobante", PAGOS.buscarComprobante(pago.getReferencia(), CLIENTE).isPresent());
        verificar("QR16 otro cliente (00001) no lo ve", PAGOS.buscarComprobante(pago.getReferencia(), OTRO_CLIENTE).isEmpty());

        // Cuadre (consulta 5 de 04_consultas.sql)
        verificar("Cuadre: ok_saldo = 1 y ok_contador = 1 en todas las cuentas", cuentasDescuadradas() == 0);
    }

    private static Pago pagar(String cuenta, String token, String importe, String clave) {
        return PAGOS.procesarPago(CLIENTE, cuenta, token, new BigDecimal(importe), clave);
    }

    private static String nuevaClave() {
        return UUID.randomUUID().toString();
    }

    private static void verificar(String caso, boolean correcto) {
        if (!correcto) {
            fallas++;
        }
        System.out.println((correcto ? "[OK] " : "[FALLA] ") + caso);
    }

    private static void rechazado(String caso, Runnable accion) {
        try {
            accion.run();
            verificar(caso + ": se esperaba un rechazo", false);
        } catch (PagoRechazadoException e) {
            verificar(caso + " -> " + e.getMessage(), true);
        }
    }

    private static BigDecimal saldo(String cuenta) {
        return JpaUtil.consultar(em -> em.find(Cuenta.class, cuenta).getSaldo());
    }

    private static int contador(String cuenta) {
        return JpaUtil.consultar(em -> em.find(Cuenta.class, cuenta).getContadorMovimientos());
    }

    private static long contarPagos() {
        return JpaUtil.consultar(em -> em.createQuery("select count(p) from Pago p", Long.class).getSingleResult());
    }

    private static String tipoMovimiento(String cuenta, Integer numero) {
        return JpaUtil.consultar(em -> {
            Movimiento movimiento = em.find(Movimiento.class, new MovimientoId(cuenta, numero));
            return movimiento == null ? "" : movimiento.getTipo().getCodigo();
        });
    }

    private static long cuentasDescuadradas() {
        return JpaUtil.consultar(em -> ((Number) em.createNativeQuery("""
                select count(*) from (
                    select c.chr_cuencodigo,
                           c.dec_cuensaldo = coalesce(sum(case t.vch_tipoaccion when 'INGRESO' then mv.dec_moviimporte
                                                          else -mv.dec_moviimporte end), 0) as ok_saldo,
                           c.int_cuencontmov = coalesce(max(mv.int_movinumero), 0) as ok_contador
                    from cuenta c
                    left join movimiento mv on mv.chr_cuencodigo = c.chr_cuencodigo
                    left join tipomovimiento t on t.chr_tipocodigo = mv.chr_tipocodigo
                    group by c.chr_cuencodigo, c.dec_cuensaldo, c.int_cuencontmov
                ) cuadre
                where ok_saldo <> 1 or ok_contador <> 1""").getSingleResult()).longValue());
    }
}
