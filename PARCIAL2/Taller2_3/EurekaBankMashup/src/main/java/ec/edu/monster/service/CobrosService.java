package ec.edu.monster.service;

import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.model.CodigoQR;
import ec.edu.monster.model.Establecimiento;
import ec.edu.monster.model.Pago;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Cobros recibidos por QR: lo que los clientes pagaron a cada establecimiento.
 *
 * <ul>
 *   <li>Un comercio (cliente dueño de la cuenta receptora) solo ve SUS establecimientos.</li>
 *   <li>El administrador ve todos.</li>
 * </ul>
 * Quién puede ver qué lo decide el servlet al pasar la lista de establecimientos permitidos: el
 * filtro por establecimiento que llega del formulario solo se aplica si está en esa lista.
 */
public class CobrosService {

    /** ¿El cliente es dueño de al menos un establecimiento? (muestra "Mi comercio" en el menú). */
    public boolean esComercio(String codigoCliente) {
        return JpaUtil.consultar(em -> em.createQuery("""
                select count(e) from Establecimiento e
                where e.cuentaReceptora.cliente.codigo = :cliente""", Long.class)
                .setParameter("cliente", codigoCliente)
                .getSingleResult()) > 0;
    }

    /** Establecimientos cuyo dinero entra a cuentas del cliente. */
    public List<Establecimiento> establecimientosDe(String codigoCliente) {
        return JpaUtil.consultar(em -> em.createQuery("""
                select e from Establecimiento e
                join fetch e.cuentaReceptora c join fetch c.moneda
                where c.cliente.codigo = :cliente
                order by e.nombre""", Establecimiento.class)
                .setParameter("cliente", codigoCliente)
                .getResultList());
    }

    /** Todos los establecimientos (administrador). */
    public List<Establecimiento> todos() {
        return JpaUtil.consultar(em -> em.createQuery("""
                select e from Establecimiento e
                join fetch e.cuentaReceptora c join fetch c.moneda
                order by e.nombre""", Establecimiento.class)
                .getResultList());
    }

    /**
     * Cobros de los establecimientos permitidos, opcionalmente de uno solo y entre dos fechas
     * (ambas incluidas). Devuelve los pagos del más reciente al más antiguo y los totales por
     * establecimiento y por código QR (los totales solo suman pagos COMPLETADOS).
     */
    public ResumenCobros cobros(List<Establecimiento> permitidos, Long idElegido, LocalDate desde, LocalDate hasta) {
        List<Establecimiento> alcance = permitidos.stream()
                .filter(e -> idElegido == null || e.getId().equals(idElegido))
                .toList();
        if (alcance.isEmpty()) {
            return new ResumenCobros(List.of(), List.of(), List.of());
        }
        List<Long> ids = alcance.stream().map(Establecimiento::getId).toList();
        LocalDateTime inicio = desde == null ? LocalDateTime.of(1900, 1, 1, 0, 0) : desde.atStartOfDay();
        LocalDateTime fin = hasta == null ? LocalDateTime.of(9999, 1, 1, 0, 0) : hasta.plusDays(1).atStartOfDay();

        List<Pago> pagos = JpaUtil.consultar(em -> em.createQuery("""
                select p from Pago p
                join fetch p.cliente join fetch p.cuentaOrigen join fetch p.establecimiento join fetch p.qr
                where p.establecimiento.id in :ids and p.fechaPago >= :inicio and p.fechaPago < :fin
                order by p.fechaPago desc, p.id desc""", Pago.class)
                .setParameter("ids", ids)
                .setParameter("inicio", inicio)
                .setParameter("fin", fin)
                .getResultList());
        List<CodigoQR> codigos = JpaUtil.consultar(em -> em.createQuery("""
                select q from CodigoQR q join fetch q.establecimiento e
                join fetch e.cuentaReceptora c join fetch c.moneda
                where e.id in :ids
                order by e.nombre, q.id""", CodigoQR.class)
                .setParameter("ids", ids)
                .getResultList());

        Map<Long, Total> porEstablecimiento = new LinkedHashMap<>();
        alcance.forEach(e -> porEstablecimiento.put(e.getId(), new Total(e, null)));
        Map<Long, Total> porQr = new LinkedHashMap<>();
        codigos.forEach(q -> porQr.put(q.getId(), new Total(q.getEstablecimiento(), q)));
        for (Pago pago : pagos) {
            if (Pago.COMPLETADO.equals(pago.getEstado())) {
                porEstablecimiento.get(pago.getEstablecimiento().getId()).sumar(pago);
                porQr.computeIfAbsent(pago.getQr().getId(), id -> new Total(pago.getEstablecimiento(), pago.getQr()))
                        .sumar(pago);
            }
        }
        return new ResumenCobros(pagos, new ArrayList<>(porEstablecimiento.values()), new ArrayList<>(porQr.values()));
    }

    /** Resultado para la vista. Getters de JavaBean (el EL de Payara no lee records). */
    public static final class ResumenCobros {

        private final List<Pago> pagos;
        private final List<Total> establecimientos;
        private final List<Total> codigos;

        ResumenCobros(List<Pago> pagos, List<Total> establecimientos, List<Total> codigos) {
            this.pagos = pagos;
            this.establecimientos = establecimientos;
            this.codigos = codigos;
        }

        public List<Pago> getPagos() {
            return pagos;
        }

        public List<Total> getEstablecimientos() {
            return establecimientos;
        }

        public List<Total> getCodigos() {
            return codigos;
        }

        /** Pagos COMPLETADOS. */
        public int getCantidad() {
            return establecimientos.stream().mapToInt(Total::getCantidad).sum();
        }

        /** Total cobrado por moneda ISO: {USD=32.75}. */
        public Map<String, BigDecimal> getTotales() {
            Map<String, BigDecimal> totales = new TreeMap<>();
            establecimientos.forEach(t -> t.getTotales().forEach((moneda, valor) -> totales.merge(moneda, valor, BigDecimal::add)));
            return totales;
        }

        /** Ticket promedio (solo si todos los cobros son de una misma moneda), o null. */
        public BigDecimal getPromedio() {
            Map<String, BigDecimal> totales = getTotales();
            int cantidad = getCantidad();
            return totales.size() == 1 && cantidad > 0
                    ? totales.values().iterator().next().divide(BigDecimal.valueOf(cantidad), 2, RoundingMode.HALF_UP)
                    : null;
        }

        public String getMonedaUnica() {
            Map<String, BigDecimal> totales = getTotales();
            return totales.size() == 1 ? totales.keySet().iterator().next() : null;
        }

        public LocalDateTime getUltimo() {
            return establecimientos.stream().map(Total::getUltimo).filter(java.util.Objects::nonNull)
                    .max(LocalDateTime::compareTo).orElse(null);
        }
    }

    /** Cobros COMPLETADOS acumulados de un establecimiento o de uno de sus QR. */
    public static final class Total {

        private final Establecimiento establecimiento;
        private final CodigoQR qr;
        private final Map<String, BigDecimal> totales = new TreeMap<>();
        private int cantidad;
        private LocalDateTime ultimo;

        Total(Establecimiento establecimiento, CodigoQR qr) {
            this.establecimiento = establecimiento;
            this.qr = qr;
        }

        void sumar(Pago pago) {
            cantidad++;
            totales.merge(pago.getMoneda(), pago.getImporte(), BigDecimal::add);
            if (pago.getFechaPago() != null && (ultimo == null || pago.getFechaPago().isAfter(ultimo))) {
                ultimo = pago.getFechaPago();
            }
        }

        public Establecimiento getEstablecimiento() {
            return establecimiento;
        }

        public CodigoQR getQr() {
            return qr;
        }

        public int getCantidad() {
            return cantidad;
        }

        public Map<String, BigDecimal> getTotales() {
            return totales;
        }

        /** Total en la moneda de la cuenta receptora (0.00 si no hay cobros). */
        public BigDecimal getTotal() {
            String moneda = establecimiento.getCuentaReceptora() == null ? null
                    : establecimiento.getCuentaReceptora().getMoneda().getCodigoIso();
            return totales.getOrDefault(moneda, totales.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add));
        }

        public LocalDateTime getUltimo() {
            return ultimo;
        }
    }
}
