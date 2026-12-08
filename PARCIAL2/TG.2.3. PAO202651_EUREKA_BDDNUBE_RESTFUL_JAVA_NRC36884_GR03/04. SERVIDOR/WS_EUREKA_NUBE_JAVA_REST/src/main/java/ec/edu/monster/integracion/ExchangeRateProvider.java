package ec.edu.monster.integracion;

import ec.edu.monster.modelo.TasaCambio;
import ec.edu.monster.servicios.ExcepcionServicio;

/**
 * Proveedor de tasas de cambio (polimorfismo: Frankfurter hoy, otro mañana, o uno falso en las
 * pruebas para simular que la API cayó).
 *
 * @author carlo
 */
public interface ExchangeRateProvider {

    /**
     * Tasa para convertir 1 unidad de origen a destino (códigos ISO de 3 letras en mayúsculas).
     *
     * @throws ExcepcionServicio CNV-001 si la moneda no existe; EXT-001 si el servicio no responde
     */
    TasaCambio obtenerTasa(String origen, String destino) throws ExcepcionServicio;
}
