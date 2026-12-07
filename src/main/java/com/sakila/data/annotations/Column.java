package com.sakila.data.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotacion que describe como se mapea un atributo de una clase del modelo a
 * una columna de la tabla de MySQL. Es la base del ORM: con esta informacion
 * {@link com.sakila.data.DataContext} construye las sentencias SQL de forma
 * generica, sin que cada DAO escriba sus <code>INSERT</code>, <code>UPDATE</code>,
 * <code>SELECT</code> o <code>DELETE</code>.
 *
 * <pre>
 * &#64;Column(nombre = "title", etiqueta = "Titulo", longitud = 128, patron = "TITULO")
 * private String title;
 * </pre>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Column {

    /**
     * Nombre fisico de la columna en MySQL.
     *
     * @return el nombre de la columna
     */
    String nombre();

    /**
     * Texto que se muestra al usuario al pedir el dato.
     *
     * @return la etiqueta del campo
     */
    String etiqueta() default "";

    /**
     * Indica si el campo forma parte de la llave primaria.
     *
     * @return <code>true</code> si es parte de la llave primaria
     */
    boolean llave() default false;

    /**
     * Indica si la columna es <code>AUTO_INCREMENT</code>. Las columnas con
     * esta marca no se envian en el <code>INSERT</code> ni en el
     * <code>UPDATE</code>; MySQL asigna el valor.
     *
     * @return <code>true</code> si el valor lo genera la base de datos
     */
    boolean autoincremento() default false;

    /**
     * Tabla referenciada por una llave foranea, si aplica. El ORM la usa para
     * validar que el valor exista antes de insertar y para mostrar ayudas.
     *
     * @return el nombre de la tabla padre o cadena vacia
     */
    String referencia() default "";

    /**
     * Nombre de la regla de validacion de {@link com.sakila.util.Validators}
     * que se aplica a este campo en los formularios (por ejemplo
     * <code>EMAIL</code>, <code>TELEFONO</code>, <code>FECHA</code>). Vacio
     * significa que no se valida con expresion regular.
     *
     * @return el nombre del patron
     */
    String patron() default "";

    /**
     * Longitud maxima del texto (0 si no aplica).
     *
     * @return la longitud maxima
     */
    int longitud() default 0;

    /**
     * Indica si el campo se debe pedir en los formularios de consola.
     *
     * @return <code>true</code> si aparece en el formulario
     */
    boolean formulario() default true;

    /**
     * Indica si el campo se envia en el <code>INSERT</code>.
     *
     * @return <code>true</code> si es insertable
     */
    boolean insertable() default true;

    /**
     * Indica si el campo se envia en el <code>UPDATE</code>.
     *
     * @return <code>true</code> si es actualizable
     */
    boolean actualizable() default true;

    /**
     * Indica si la columna es <code>NOT NULL</code> en MySQL y por lo tanto el
     * valor es obligatorio al insertar.
     *
     * @return <code>true</code> si el valor es obligatorio
     */
    boolean obligatorio() default false;

    /**
     * Orden del campo en los formularios y listados.
     *
     * @return el orden del campo
     */
    int orden() default 0;
}
