package com.sakila.data.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotacion que indica el nombre de la tabla de MySQL a la que se mapea una
 * clase del paquete <code>com.sakila.models</code>.
 *
 * <pre>
 * &#64;Table(nombre = "film")
 * public class Film { ... }
 * </pre>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Table {

    /**
     * Nombre fisico de la tabla en la base de datos sakila.
     *
     * @return el nombre de la tabla
     */
    String nombre();

    /**
     * Nombre visible de la entidad para la interfaz de consola.
     *
     * @return la etiqueta de la entidad
     */
    String etiqueta() default "";
}
