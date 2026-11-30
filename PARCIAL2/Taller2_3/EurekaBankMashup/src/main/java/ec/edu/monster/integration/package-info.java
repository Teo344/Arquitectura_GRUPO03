/**
 * Clientes de servicios externos (todo lo que sale por HTTP o genera archivos).
 * <ul>
 *   <li>Persona B: ExchangeRateProvider (interfaz) y FrankfurterClient (api.frankfurter.dev).</li>
 *   <li>Persona C: QRGenerator (ZXing, PNG).</li>
 * </ul>
 * Mapas (Leaflet + OpenStreetMap) y rutas (OSRM) se llaman desde el navegador (js/mapa.js).
 */
package ec.edu.monster.integration;
