package ec.edu.monster.service;

import ec.edu.monster.model.TipoMovimiento;

/** Operaciones que el cliente puede registrar desde la web. */
public enum TipoTransaccion {

    DEPOSITO("Depósito", TipoMovimiento.DEPOSITO, "/deposito"),
    RETIRO("Retiro", TipoMovimiento.RETIRO, "/retiro");

    private final String nombreVisible;
    private final String tipoMovimiento;
    private final String ruta;

    TipoTransaccion(String nombreVisible, String tipoMovimiento, String ruta) {
        this.nombreVisible = nombreVisible;
        this.tipoMovimiento = tipoMovimiento;
        this.ruta = ruta;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    /** Código de tipomovimiento: 003 o 004. */
    public String getTipoMovimiento() {
        return tipoMovimiento;
    }

    public String getRuta() {
        return ruta;
    }

    /** Para EL (${tipo.nombre}): el nombre de la constante. */
    public String getNombre() {
        return name();
    }

    public static TipoTransaccion desdeRuta(String ruta) {
        for (TipoTransaccion tipo : values()) {
            if (tipo.ruta.equals(ruta)) {
                return tipo;
            }
        }
        return DEPOSITO;
    }
}
