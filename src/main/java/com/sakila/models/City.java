package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>city</code> de la base de datos sakila: representa
 * las ciudades donde viven clientes y empleados.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "city", etiqueta = "Ciudad")
public class City implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Ciudad. */
    @Column(nombre = "city_id", etiqueta = "ID Ciudad", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer cityId;

    /** Ciudad. */
    @Column(nombre = "city", etiqueta = "Ciudad", longitud = 50, obligatorio = true, orden = 2)
    private String city;

    /** ID Pais. */
    @Column(nombre = "country_id", etiqueta = "ID Pais", referencia = "country", obligatorio = true, orden = 3)
    private Integer countryId;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 4)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public City() {
    }

    /**
     * Obtiene ID Ciudad.
     *
     * @return ID Ciudad
     */
    public Integer getCityId() {
        return cityId;
    }

    /**
     * Establece ID Ciudad.
     *
     * @param cityId ID Ciudad
     */
    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    /**
     * Obtiene Ciudad.
     *
     * @return Ciudad
     */
    public String getCity() {
        return city;
    }

    /**
     * Establece Ciudad.
     *
     * @param city Ciudad
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * Obtiene ID Pais.
     *
     * @return ID Pais
     */
    public Integer getCountryId() {
        return countryId;
    }

    /**
     * Establece ID Pais.
     *
     * @param countryId ID Pais
     */
    public void setCountryId(Integer countryId) {
        this.countryId = countryId;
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
     * Compara dos Ciudad por su llave primaria.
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
        City que = (City) otro;
        return Objects.equals(this.cityId, que.cityId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(cityId);
    }
}
