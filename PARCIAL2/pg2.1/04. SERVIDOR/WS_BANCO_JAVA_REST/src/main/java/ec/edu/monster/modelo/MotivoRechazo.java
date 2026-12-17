package ec.edu.monster.modelo;

/**
 * Motivos por los que una persona no es sujeto de crédito; el nombre de la constante es el código.
 *
 * @author carlo
 */
public enum MotivoRechazo {

    NO_CLIENTE("No es cliente del banco"),
    CLIENTE_INACTIVO("El cliente no está activo"),
    SIN_DEPOSITO_ULTIMO_MES("No tiene depósitos en el último mes"),
    HOMBRE_MENOR_25("Es hombre menor de 25 años"),
    CREDITO_ACTIVO("Ya tiene un crédito activo en el banco");

    private final String descripcion;

    MotivoRechazo(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
