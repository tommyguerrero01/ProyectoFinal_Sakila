package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>actor</code> de la base de datos sakila: representa
 * los actores que participan en las peliculas.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "actor", etiqueta = "Actor")
public class Actor implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Actor. */
    @Column(nombre = "actor_id", etiqueta = "ID Actor", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer actorId;

    /** Nombre. */
    @Column(nombre = "first_name", etiqueta = "Nombre", patron = "NOMBRE", longitud = 45, obligatorio = true, orden = 2)
    private String firstName;

    /** Apellido. */
    @Column(nombre = "last_name", etiqueta = "Apellido", patron = "NOMBRE", longitud = 45, obligatorio = true, orden = 3)
    private String lastName;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 4)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public Actor() {
    }

    /**
     * Obtiene ID Actor.
     *
     * @return ID Actor
     */
    public Integer getActorId() {
        return actorId;
    }

    /**
     * Establece ID Actor.
     *
     * @param actorId ID Actor
     */
    public void setActorId(Integer actorId) {
        this.actorId = actorId;
    }

    /**
     * Obtiene Nombre.
     *
     * @return Nombre
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Establece Nombre.
     *
     * @param firstName Nombre
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Obtiene Apellido.
     *
     * @return Apellido
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Establece Apellido.
     *
     * @param lastName Apellido
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Obtiene Ultima actualizacion.
     *
     * @return Ultima actualizacion
     */
    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    /**
     * Establece Ultima actualizacion.
     *
     * @param lastUpdate Ultima actualizacion
     */
    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }


    /**
     * Compara dos Actor por su llave primaria.
     *
     * @param otro objeto a comparar
     * @return <code>true</code> si representan el mismo registro
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (otro == null || getClass() != otro.getClass()) {
            return false;
        }
        Actor que = (Actor) otro;
        return Objects.equals(this.actorId, que.actorId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(actorId);
    }
}
