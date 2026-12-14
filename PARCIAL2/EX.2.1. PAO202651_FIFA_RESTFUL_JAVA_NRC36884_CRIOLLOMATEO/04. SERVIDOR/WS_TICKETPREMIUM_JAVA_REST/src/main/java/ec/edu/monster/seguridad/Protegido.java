package ec.edu.monster.seguridad;

import jakarta.ws.rs.NameBinding;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marca los recursos que requieren token (@NameBinding de JAX-RS). Con
 * admin = true, además, solo los puede usar un ADMIN.
 *
 * @author Mateo Criollo
 */
@NameBinding
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface Protegido {

    boolean admin() default false;
}
