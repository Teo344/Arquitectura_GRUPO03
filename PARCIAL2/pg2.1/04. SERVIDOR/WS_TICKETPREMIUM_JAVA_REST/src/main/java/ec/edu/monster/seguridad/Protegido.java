package ec.edu.monster.seguridad;

import jakarta.enterprise.util.Nonbinding;
import jakarta.ws.rs.NameBinding;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca los recursos que requieren token (@NameBinding de JAX-RS) y, si se indican, los roles
 * permitidos: ManejadorAutenticacion solo se ejecuta en lo que lleva esta anotación. La del método
 * tiene prioridad sobre la de la clase.
 *
 * @author carlo
 */
@NameBinding
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Protegido {

    @Nonbinding
    String[] value() default {};
}
