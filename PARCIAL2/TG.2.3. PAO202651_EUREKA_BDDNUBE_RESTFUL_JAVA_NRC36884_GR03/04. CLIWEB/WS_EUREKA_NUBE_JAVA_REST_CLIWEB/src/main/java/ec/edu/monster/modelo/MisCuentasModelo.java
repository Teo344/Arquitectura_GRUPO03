package ec.edu.monster.modelo;

import java.util.List;

/** Cuentas del cliente y total por moneda de las activas (RF-08). */
public class MisCuentasModelo {

    private final List<CuentaModelo> cuentas;
    private final List<TotalMonedaModelo> totales;

    public MisCuentasModelo(List<CuentaModelo> cuentas, List<TotalMonedaModelo> totales) {
        this.cuentas = cuentas;
        this.totales = totales;
    }

    public List<CuentaModelo> getCuentas() {
        return cuentas;
    }

    public List<TotalMonedaModelo> getTotales() {
        return totales;
    }
}
