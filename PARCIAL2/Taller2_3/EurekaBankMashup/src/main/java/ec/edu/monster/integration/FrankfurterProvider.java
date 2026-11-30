package ec.edu.monster.integration;

import ec.edu.monster.model.TasaCambio;

/** {@link ExchangeRateProvider} con la API Frankfurter (adaptador sobre {@link FrankfurterClient}). */
public class FrankfurterProvider implements ExchangeRateProvider {

    public static final String NOMBRE = "Frankfurter";

    private final FrankfurterClient cliente;

    public FrankfurterProvider() {
        this(new FrankfurterClient());
    }

    public FrankfurterProvider(FrankfurterClient cliente) {
        this.cliente = cliente;
    }

    @Override
    public TasaCambio obtenerTasa(String origen, String destino) {
        FrankfurterClient.Tasa tasa = cliente.consultarTasa(origen, destino);
        return new TasaCambio(origen, destino, tasa.rate(), tasa.date(), NOMBRE);
    }
}
