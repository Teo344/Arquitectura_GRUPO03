package ec.edu.monster.integration;

import ec.edu.monster.model.TasaCambio;

/**
 * Proveedor de tasas de cambio (abstracción + polimorfismo del taller).
 *
 * <p>{@code ConversionService} solo conoce esta interfaz: hoy la implementa
 * {@link FrankfurterProvider}; mañana podría ser otro servicio, sin tocar el servicio ni los
 * controladores. Las pruebas usan una implementación falsa para simular la caída de la API.
 */
public interface ExchangeRateProvider {

    /**
     * Tasa para convertir 1 unidad de {@code origen} a {@code destino}.
     *
     * @throws MonedaNoAdmitidaException si el proveedor no conoce alguna de las monedas
     * @throws ServicioExternoException  si el proveedor no responde
     */
    TasaCambio obtenerTasa(String origen, String destino);
}
