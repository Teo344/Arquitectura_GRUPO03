package ec.edu.monster.pruebas;

import ec.edu.monster.modelo.ErrorServicioModelo;
import ec.edu.monster.modelo.LocalidadModelo;
import ec.edu.monster.modelo.PartidoModelo;
import ec.edu.monster.modelo.PlanoModelo;
import ec.edu.monster.servicio.ClienteRESTTicketPremium;
import ec.edu.monster.util.EntradaUtil.FinEntrada;
import ec.edu.monster.vista.VistaConsola;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

/** Comprobación mínima: entradas y consultas del catálogo REST. No modifica datos. */
public final class PruebaConsolaREST {
    private PruebaConsolaREST() { }

    public static void main(String[] args) {
        StringWriter salida = new StringWriter();
        VistaConsola entrada = new VistaConsola(new StringReader("abc\n99\n2\n\n"), new PrintWriter(salida));
        exigir(entrada.menu("Prueba de entrada", "Uno", "Dos") == 2, "No recuperó una entrada inválida.");
        exigir(!entrada.confirmar("Confirmar"), "Una confirmación vacía debe cancelar.");
        try {
            entrada.texto("Fin");
            throw new IllegalStateException("No detectó el final de entrada.");
        } catch (FinEntrada esperado) {
            System.out.println("OK: entradas inválidas, confirmación negativa y fin de entrada.");
        }

        ClienteRESTTicketPremium servicio = new ClienteRESTTicketPremium();
        // El catálogo exige sesión: cédula y contraseña de un cliente de prueba como argumentos
        exigir(args.length == 2, "Indique cédula y contraseña de un cliente.");
        servicio.iniciarSesion(args[0], args[1]);
        List<PartidoModelo> partidos = servicio.listarPartidos();
        System.out.println("OK REST: " + partidos.size() + " partidos disponibles.");
        if (!partidos.isEmpty()) {
            String codigo = partidos.get(0).getCodigo();
            List<LocalidadModelo> localidades = servicio.listarLocalidades(codigo);
            PlanoModelo plano = servicio.consultarPlano(codigo);
            exigir(plano.getPartido() != null && codigo.equals(plano.getPartido().getCodigo()),
                    "El plano corresponde a otro partido.");
            exigir(localidades.stream().allMatch(l -> l.getDisponibilidad() != null && l.getDisponibilidad() > 0),
                    "Se recibieron localidades sin disponibilidad.");
            System.out.println("OK REST: " + codigo + ", " + localidades.size() + " localidades, "
                    + plano.getAsientos().size() + " asientos.");
            VistaConsola vista = new VistaConsola(new StringReader(""), new PrintWriter(System.out, true));
            vista.localidades(localidades);
            vista.plano(plano);
        }
        try {
            servicio.listarLocalidades("NO_EXISTE");
            throw new IllegalStateException("El servidor aceptó un partido inexistente.");
        } catch (ErrorServicioModelo esperado) {
            exigir("PAR-001".equals(esperado.getCodigo()), "No se interpretó el código del error REST: "
                    + esperado.getCodigo());
            System.out.println("OK REST: error de partido inexistente interpretado como PAR-001.");
        }
        servicio.cerrarSesion();
        System.out.println("PRUEBA MÍNIMA COMPLETADA: sin reservas, compras, créditos ni CRUD.");
    }

    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) throw new IllegalStateException(mensaje);
    }
}
