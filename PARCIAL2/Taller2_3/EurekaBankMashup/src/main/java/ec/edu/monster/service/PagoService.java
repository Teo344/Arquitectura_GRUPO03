package ec.edu.monster.service;

import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.model.Cliente;
import ec.edu.monster.model.CodigoQR;
import ec.edu.monster.model.Cuenta;
import ec.edu.monster.model.Movimiento;
import ec.edu.monster.model.Pago;
import ec.edu.monster.model.TipoMovimiento;
import ec.edu.monster.repository.CodigoQRRepository;
import ec.edu.monster.repository.CuentaRepository;
import ec.edu.monster.repository.PagoRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

/**
 * Pago con código QR: el núcleo ACID del módulo. Dueña: Persona C.
 *
 * <ul>
 *   <li><b>Atomicidad:</b> débito, crédito y registro del pago ocurren en UNA llamada a
 *       {@link JpaUtil#enTransaccion}; cualquier excepción deshace todo, incluido el débito (QR14).</li>
 *   <li><b>Consistencia:</b> saldo nunca negativo, misma moneda en las dos cuentas, contador
 *       int_cuencontmov igual al último movimiento (lo lleva el constructor de Movimiento).</li>
 *   <li><b>Aislamiento:</b> las dos cuentas se leen con SELECT ... FOR UPDATE en orden de código,
 *       así dos pagos simultáneos no se cruzan ni se interbloquean.</li>
 *   <li><b>Idempotencia:</b> la misma clave_idempotencia (doble clic, F5) devuelve el mismo pago
 *       y no cobra otra vez (QR13); la columna es UNIQUE para cubrir dos envíos a la vez.</li>
 * </ul>
 */
public class PagoService {

    public static final BigDecimal IMPORTE_MAXIMO = new BigDecimal("10000.00");

    private static final Logger LOG = Logger.getLogger(PagoService.class.getName());
    private static final DateTimeFormatter FECHA_REFERENCIA = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final String LETRAS_REFERENCIA = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final CuentaRepository cuentas = new CuentaRepository();
    private final PagoRepository pagos = new PagoRepository();
    private final CodigoQRRepository codigos = new CodigoQRRepository();
    private final Runnable antesDelCredito;

    public PagoService() {
        this(() -> { });
    }

    /**
     * SOLO PARA PRUEBAS (QR14): {@code antesDelCredito} se ejecuta después del débito y antes del
     * crédito; si lanza una excepción, la transacción completa debe deshacerse.
     */
    public PagoService(Runnable antesDelCredito) {
        this.antesDelCredito = antesDelCredito;
    }

    /** Cuentas propias ACTIVAS del cliente: las que puede elegir como origen del pago. */
    public List<Cuenta> listarCuentasParaPagar(String codigoCliente) {
        return JpaUtil.consultar(em -> cuentas.listarPorCliente(em, codigoCliente)).stream()
                .filter(Cuenta::isActiva)
                .toList();
    }

    /**
     * Registra el pago (o devuelve el ya registrado con la misma clave de idempotencia).
     *
     * @throws PagoRechazadoException si no se cumple una regla de negocio (mensaje para el usuario)
     */
    public Pago procesarPago(String codigoCliente, String cuentaOrigen, String token, BigDecimal importe,
                             String claveIdempotencia) {
        BigDecimal monto = validarImporte(importe);
        if (!QRService.esUuid(claveIdempotencia)) {
            throw new PagoRechazadoException("La solicitud de pago no es válida. Vuelve a escanear el código QR.");
        }
        if (cuentaOrigen == null || !cuentaOrigen.matches("\\d{8}")) {
            throw new PagoRechazadoException("Selecciona una cuenta de origen válida.");
        }
        String limpio = QRService.normalizarToken(token);
        try {
            Pago pago = JpaUtil.enTransaccion(em ->
                    registrar(em, codigoCliente, cuentaOrigen, limpio, monto, claveIdempotencia));
            LOG.info(() -> "Pago QR " + pago.getReferencia() + " procesado");
            return pago;
        } catch (PagoRechazadoException e) {
            throw e;
        } catch (PersistenceException e) {
            // Dos envíos simultáneos con la misma clave: el segundo choca con el UNIQUE de
            // clave_idempotencia y se le devuelve el pago que registró el primero.
            Optional<Pago> existente = JpaUtil.consultar(em -> pagos.buscarPorClave(em, claveIdempotencia));
            if (existente.isPresent()) {
                return delMismoCliente(existente.get(), codigoCliente);
            }
            throw e;
        }
    }

    private Pago registrar(EntityManager em, String codigoCliente, String codigoOrigen, String token,
                           BigDecimal importe, String claveIdempotencia) {
        // 1. Idempotencia: este formulario ya se procesó
        Optional<Pago> previo = pagos.buscarPorClave(em, claveIdempotencia);
        if (previo.isPresent()) {
            return delMismoCliente(previo.get(), codigoCliente);
        }

        // 2. Cuentas involucradas (solo sus códigos: todavía no se leen los saldos)
        String codigoDestino = codigos.buscarCuentaReceptora(em, token)
                .orElseThrow(() -> new PagoRechazadoException("El código QR no está registrado en EurekaBank."));
        if (!cuentas.perteneceA(em, codigoOrigen, codigoCliente)) {
            throw new PagoRechazadoException("La cuenta de origen no pertenece al cliente de la sesión.");
        }
        if (codigoOrigen.equals(codigoDestino)) {
            throw new PagoRechazadoException("La cuenta de origen no puede ser la misma cuenta del comercio.");
        }

        // 3. Bloqueo en orden de código (evita interbloqueos entre pagos simultáneos)
        boolean origenPrimero = codigoOrigen.compareTo(codigoDestino) < 0;
        Cuenta primera = bloquear(em, origenPrimero ? codigoOrigen : codigoDestino);
        Cuenta segunda = bloquear(em, origenPrimero ? codigoDestino : codigoOrigen);
        Cuenta origen = origenPrimero ? primera : segunda;
        Cuenta destino = origenPrimero ? segunda : primera;

        // 4. QR y comercio vigentes (QR03, QR04, QR11)
        CodigoQR qr = codigos.buscarPorToken(em, token)
                .orElseThrow(() -> new PagoRechazadoException("El código QR no está registrado en EurekaBank."));
        QRService.verificarVigente(qr);

        // 5. Reglas con las cuentas ya bloqueadas
        if (!origen.isActiva()) {
            throw new PagoRechazadoException("La cuenta de origen no está activa.");
        }
        if (!destino.isActiva()) {
            throw new PagoRechazadoException("La cuenta del comercio no está activa.");
        }
        if (!origen.getMoneda().getCodigo().equals(destino.getMoneda().getCodigo())) {
            throw new PagoRechazadoException("La cuenta de origen está en " + origen.getMoneda().getCodigoIso()
                    + " y el comercio cobra en " + destino.getMoneda().getCodigoIso()
                    + ". Elige una cuenta en " + destino.getMoneda().getCodigoIso() + ".");
        }
        if (origen.getSaldo().compareTo(importe) < 0) {
            throw new PagoRechazadoException("Saldo insuficiente en la cuenta " + origen.getCodigo() + ".");
        }

        // 6. Débito (011) en la cuenta origen
        Movimiento debito = new Movimiento(origen, tipo(em, TipoMovimiento.PAGO_QR), importe,
                Movimiento.EMPLEADO_INTERNET, destino.getCodigo());
        origen.setSaldo(origen.getSaldo().subtract(importe));
        em.persist(debito);

        antesDelCredito.run();

        // 7. Crédito (012) en la cuenta del comercio
        Movimiento credito = new Movimiento(destino, tipo(em, TipoMovimiento.COBRO_QR), importe,
                Movimiento.EMPLEADO_INTERNET, origen.getCodigo());
        destino.setSaldo(destino.getSaldo().add(importe));
        em.persist(credito);

        // 8. Comprobante
        Cliente cliente = em.find(Cliente.class, codigoCliente);
        Pago pago = new Pago(nuevaReferencia(em), cliente, origen, qr, importe, claveIdempotencia,
                debito.getNumero(), credito.getNumero());
        em.persist(pago);
        em.flush();
        return pago;
    }

    /** Comprobante del pago, solo si es del cliente de la sesión (QR16). */
    public Optional<Pago> buscarComprobante(String referencia, String codigoCliente) {
        if (referencia == null || !referencia.matches("PQR-\\d{8}-[A-Z0-9]{6}")) {
            return Optional.empty();
        }
        return JpaUtil.consultar(em -> pagos.buscarPorReferencia(em, referencia))
                .filter(pago -> pago.getCliente().getCodigo().equals(codigoCliente));
    }

    /** Pagos del cliente, el más reciente primero (QR15). */
    public List<Pago> listarHistorial(String codigoCliente) {
        return JpaUtil.consultar(em -> pagos.listarPorCliente(em, codigoCliente));
    }

    private static BigDecimal validarImporte(BigDecimal importe) {
        if (importe == null) {
            throw new PagoRechazadoException("Ingresa el importe a pagar.");
        }
        if (importe.signum() <= 0) {
            throw new PagoRechazadoException("El importe debe ser mayor que cero.");
        }
        if (importe.stripTrailingZeros().scale() > 2) {
            throw new PagoRechazadoException("El importe admite como máximo dos decimales.");
        }
        if (importe.compareTo(IMPORTE_MAXIMO) > 0) {
            throw new PagoRechazadoException("El importe supera el máximo permitido por pago (10,000.00).");
        }
        return importe.setScale(2);
    }

    private Cuenta bloquear(EntityManager em, String codigoCuenta) {
        return cuentas.buscarParaActualizar(em, codigoCuenta)
                .orElseThrow(() -> new PagoRechazadoException("La cuenta " + codigoCuenta + " no existe."));
    }

    private static TipoMovimiento tipo(EntityManager em, String codigo) {
        TipoMovimiento tipo = em.find(TipoMovimiento.class, codigo);
        if (tipo == null) {
            throw new IllegalStateException("Falta el tipo de movimiento " + codigo + " (script 11_pagos_qr.sql).");
        }
        return tipo;
    }

    private static Pago delMismoCliente(Pago pago, String codigoCliente) {
        if (!pago.getCliente().getCodigo().equals(codigoCliente)) {
            throw new PagoRechazadoException("La solicitud de pago no es válida. Vuelve a escanear el código QR.");
        }
        return pago;
    }

    /** PQR-yyyyMMdd-XXXXXX con 6 caracteres aleatorios (sin 0/O ni 1/I para leerla sin confusión). */
    private String nuevaReferencia(EntityManager em) {
        String referencia;
        do {
            StringBuilder texto = new StringBuilder("PQR-").append(LocalDate.now().format(FECHA_REFERENCIA)).append('-');
            for (int i = 0; i < 6; i++) {
                texto.append(LETRAS_REFERENCIA.charAt(ALEATORIO.nextInt(LETRAS_REFERENCIA.length())));
            }
            referencia = texto.toString();
        } while (pagos.existeReferencia(em, referencia));
        return referencia;
    }
}
