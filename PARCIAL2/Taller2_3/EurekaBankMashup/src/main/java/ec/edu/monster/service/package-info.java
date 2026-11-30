/**
 * Lógica de negocio (una clase por caso de uso). Reparto:
 * <ul>
 *   <li>Persona A: AutenticacionService, CuentaService, TransaccionService (depósito y retiro).</li>
 *   <li>Persona B: ConversionService, AgenciaService.</li>
 *   <li>Persona C: QRService, PagoService.</li>
 * </ul>
 * Los servicios abren la transacción con {@link ec.edu.monster.config.JpaUtil} y usan los
 * repositorios; los servlets solo llaman a servicios.
 */
package ec.edu.monster.service;
