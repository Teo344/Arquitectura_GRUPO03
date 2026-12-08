package ec.edu.monster.vista;

import ec.edu.monster.controlador.ConversionControlador;
import ec.edu.monster.modelo.ConversionModelo;
import ec.edu.monster.modelo.SaldosConvertidosModelo;
import ec.edu.monster.util.EntradaUtil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Conversión de monedas (RF-09) y saldos del cliente en otra moneda (RF-10). */
public class ConversionVista {

    private final MensajesVista mensajes = new MensajesVista();
    private final ConversionControlador controlador;

    public ConversionVista(ConversionControlador controlador) {
        this.controlador = controlador;
    }

    public void convertir() {
        mensajes.mostrarTitulo("CONVERTIR MONEDA");
        mensajes.mostrarMensaje("Codigos ISO de 3 letras: USD (dolar), PEN (sol), EUR (euro), COP, MXN...");
        BigDecimal importe = EntradaUtil.leerImporte("Importe          : ");
        String origen = EntradaUtil.leerTextoNoVacio("Moneda de origen : ");
        String destino = EntradaUtil.leerTextoNoVacio("Moneda de destino: ");
        ConversionModelo c = controlador.convertir(importe, origen, destino);
        List<String> lineas = new ArrayList<>(List.of(
                MensajesVista.formatoImporte(c.importe()) + " " + c.monedaOrigen() + "  =  "
                + MensajesVista.formatoImporte(c.importeConvertido()) + " " + c.monedaDestino(),
                "Tasa       : 1 " + c.monedaOrigen() + " = " + c.tasa().stripTrailingZeros().toPlainString() + " "
                + c.monedaDestino(),
                "Fecha tasa : " + c.fechaTasa(),
                "Fuente     : " + c.proveedor() + (c.desdeCache() ? " (tasa en cache)" : "")));
        mensajes.mostrarRecuadro(lineas);
        if (c.advertencia() != null) {
            mensajes.mostrarError(c.advertencia());
        }
    }

    public void convertirSaldos() {
        mensajes.mostrarTitulo("MIS SALDOS EN OTRA MONEDA");
        String destino = EntradaUtil.leerTextoNoVacio("Moneda de destino (USD, PEN, EUR...): ");
        SaldosConvertidosModelo s = controlador.convertirSaldos(destino);
        String formato = "%-10s  %16s  %16s";
        String encabezado = String.format(formato, "Cuenta", "Saldo", "En " + s.monedaDestino());
        mensajes.mostrarMensaje(encabezado);
        mensajes.mostrarMensaje("-".repeat(encabezado.length()));
        for (SaldosConvertidosModelo.SaldoConvertido saldo : s.saldos()) {
            mensajes.mostrarMensaje(String.format(formato, saldo.cuenta(),
                    saldo.moneda() + " " + MensajesVista.formatoImporte(saldo.saldo()),
                    saldo.saldoConvertido() == null ? "sin tasa" : MensajesVista.formatoImporte(saldo.saldoConvertido())));
        }
        mensajes.mostrarMensaje("-".repeat(encabezado.length()));
        mensajes.mostrarExito("Total equivalente: " + s.monedaDestino() + " " + MensajesVista.formatoImporte(s.total()));
        if (s.advertencia() != null) {
            mensajes.mostrarError(s.advertencia());
        }
    }
}
