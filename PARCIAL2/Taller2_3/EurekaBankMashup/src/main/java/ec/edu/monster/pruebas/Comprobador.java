package ec.edu.monster.pruebas;

import ec.edu.monster.config.JpaUtil;
import ec.edu.monster.service.CodigoError;
import ec.edu.monster.service.OperacionRechazadaException;
import java.util.List;

/**
 * Utilidades comunes de las pruebas con main(): imprimen [OK] / [FALLA] y al final
 * "PRUEBA APROBADA" o "PRUEBA FALLIDA". También tiene la consulta de cuadre de 04_consultas.sql
 * (saldo = suma de movimientos y contador = último movimiento), que pueden usar todos los módulos.
 */
public final class Comprobador {

    private int fallas;
    private int total;

    public void comprobar(String descripcion, boolean condicion) {
        total++;
        if (!condicion) {
            fallas++;
        }
        System.out.println((condicion ? "[OK]    " : "[FALLA] ") + descripcion);
    }

    /** Ejecuta la acción y comprueba que se rechace con ese código de error. */
    public void esperarRechazo(String descripcion, CodigoError esperado, Runnable accion) {
        try {
            accion.run();
            comprobar(descripcion + " (no se rechazó)", false);
        } catch (OperacionRechazadaException e) {
            comprobar(descripcion + " -> " + e.getCodigo(), e.getError() == esperado);
        } catch (RuntimeException e) {
            comprobar(descripcion + " -> error inesperado " + e, false);
        }
    }

    /** Imprime el resumen y termina el proceso con 0 (aprobada) o 1 (fallida). */
    public void terminar() {
        JpaUtil.cerrar();
        System.out.println();
        System.out.println(fallas == 0 ? "PRUEBA APROBADA (" + total + " comprobaciones)"
                : "PRUEBA FALLIDA: " + fallas + " de " + total + " comprobaciones fallaron");
        System.exit(fallas == 0 ? 0 : 1);
    }

    /** Cuentas cuyo saldo no es la suma de sus movimientos o cuyo contador no es el último movimiento. */
    @SuppressWarnings("unchecked")
    public static List<String> cuentasDescuadradas() {
        return JpaUtil.consultar(em -> (List<String>) em.createNativeQuery("""
                select x.cuenta from (
                    select c.chr_cuencodigo as cuenta,
                           c.dec_cuensaldo = coalesce(sum(case t.vch_tipoaccion when 'INGRESO' then mv.dec_moviimporte
                                                       else -mv.dec_moviimporte end), 0) as ok_saldo,
                           c.int_cuencontmov = coalesce(max(mv.int_movinumero), 0) as ok_contador
                    from cuenta c
                    left join movimiento mv on mv.chr_cuencodigo = c.chr_cuencodigo
                    left join tipomovimiento t on t.chr_tipocodigo = mv.chr_tipocodigo
                    group by c.chr_cuencodigo, c.dec_cuensaldo, c.int_cuencontmov) x
                where not (x.ok_saldo and x.ok_contador)""").getResultList()
                .stream().map(String::valueOf).toList());
    }
}
