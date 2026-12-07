package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>film</code> de la base de datos sakila: representa
 * el catalogo de peliculas disponibles para renta.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "film", etiqueta = "Pelicula")
public class Film implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Pelicula. */
    @Column(nombre = "film_id", etiqueta = "ID Pelicula", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer filmId;

    /** Titulo. */
    @Column(nombre = "title", etiqueta = "Titulo", patron = "TITULO", longitud = 128, obligatorio = true, orden = 2)
    private String title;

    /** Descripcion. */
    @Column(nombre = "description", etiqueta = "Descripcion", longitud = 1000, orden = 3)
    private String description;

    /** Anio de estreno. */
    @Column(nombre = "release_year", etiqueta = "Anio de estreno", orden = 4)
    private Integer releaseYear;

    /** ID Idioma. */
    @Column(nombre = "language_id", etiqueta = "ID Idioma", referencia = "language", obligatorio = true, orden = 5)
    private Integer languageId;

    /** ID Idioma original. */
    @Column(nombre = "original_language_id", etiqueta = "ID Idioma original", referencia = "language", orden = 6)
    private Integer originalLanguageId;

    /** Duracion de renta (dias). */
    @Column(nombre = "rental_duration", etiqueta = "Duracion de renta (dias)", obligatorio = true, orden = 7)
    private Integer rentalDuration;

    /** Tarifa de renta. */
    @Column(nombre = "rental_rate", etiqueta = "Tarifa de renta", patron = "MONEDA", obligatorio = true, orden = 8)
    private BigDecimal rentalRate;

    /** Duracion (minutos). */
    @Column(nombre = "length", etiqueta = "Duracion (minutos)", orden = 9)
    private Integer length;

    /** Costo de reposicion. */
    @Column(nombre = "replacement_cost", etiqueta = "Costo de reposicion", patron = "MONEDA", obligatorio = true, orden = 10)
    private BigDecimal replacementCost;

    /** Clasificacion (G/PG/PG-13/R/NC-17). */
    @Column(nombre = "rating", etiqueta = "Clasificacion (G/PG/PG-13/R/NC-17)", orden = 11)
    private String rating;

    /** Caracteristicas especiales. */
    @Column(nombre = "special_features", etiqueta = "Caracteristicas especiales", orden = 12)
    private String specialFeatures;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 13)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public Film() {
    }

    /**
     * Obtiene ID Pelicula.
     *
     * @return ID Pelicula
     */
    public Integer getFilmId() {
        return filmId;
    }

    /**
     * Establece ID Pelicula.
     *
     * @param filmId ID Pelicula
     */
    public void setFilmId(Integer filmId) {
        this.filmId = filmId;
    }

    /**
     * Obtiene Titulo.
     *
     * @return Titulo
     */
    public String getTitle() {
        return title;
    }

    /**
     * Establece Titulo.
     *
     * @param title Titulo
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Obtiene Descripcion.
     *
     * @return Descripcion
     */
    public String getDescription() {
        return description;
    }

    /**
     * Establece Descripcion.
     *
     * @param description Descripcion
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Obtiene Anio de estreno.
     *
     * @return Anio de estreno
     */
    public Integer getReleaseYear() {
        return releaseYear;
    }

    /**
     * Establece Anio de estreno.
     *
     * @param releaseYear Anio de estreno
     */
    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    /**
     * Obtiene ID Idioma.
     *
     * @return ID Idioma
     */
    public Integer getLanguageId() {
        return languageId;
    }

    /**
     * Establece ID Idioma.
     *
     * @param languageId ID Idioma
     */
    public void setLanguageId(Integer languageId) {
        this.languageId = languageId;
    }

    /**
     * Obtiene ID Idioma original.
     *
     * @return ID Idioma original
     */
    public Integer getOriginalLanguageId() {
        return originalLanguageId;
    }

    /**
     * Establece ID Idioma original.
     *
     * @param originalLanguageId ID Idioma original
     */
    public void setOriginalLanguageId(Integer originalLanguageId) {
        this.originalLanguageId = originalLanguageId;
    }

    /**
     * Obtiene Duracion de renta (dias).
     *
     * @return Duracion de renta (dias)
     */
    public Integer getRentalDuration() {
        return rentalDuration;
    }

    /**
     * Establece Duracion de renta (dias).
     *
     * @param rentalDuration Duracion de renta (dias)
     */
    public void setRentalDuration(Integer rentalDuration) {
        this.rentalDuration = rentalDuration;
    }

    /**
     * Obtiene Tarifa de renta.
     *
     * @return Tarifa de renta
     */
    public BigDecimal getRentalRate() {
        return rentalRate;
    }

    /**
     * Establece Tarifa de renta.
     *
     * @param rentalRate Tarifa de renta
     */
    public void setRentalRate(BigDecimal rentalRate) {
        this.rentalRate = rentalRate;
    }

    /**
     * Obtiene Duracion (minutos).
     *
     * @return Duracion (minutos)
     */
    public Integer getLength() {
        return length;
    }

    /**
     * Establece Duracion (minutos).
     *
     * @param length Duracion (minutos)
     */
    public void setLength(Integer length) {
        this.length = length;
    }

    /**
     * Obtiene Costo de reposicion.
     *
     * @return Costo de reposicion
     */
    public BigDecimal getReplacementCost() {
        return replacementCost;
    }

    /**
     * Establece Costo de reposicion.
     *
     * @param replacementCost Costo de reposicion
     */
    public void setReplacementCost(BigDecimal replacementCost) {
        this.replacementCost = replacementCost;
    }

    /**
     * Obtiene Clasificacion (G/PG/PG-13/R/NC-17).
     *
     * @return Clasificacion (G/PG/PG-13/R/NC-17)
     */
    public String getRating() {
        return rating;
    }

    /**
     * Establece Clasificacion (G/PG/PG-13/R/NC-17).
     *
     * @param rating Clasificacion (G/PG/PG-13/R/NC-17)
     */
    public void setRating(String rating) {
        this.rating = rating;
    }

    /**
     * Obtiene Caracteristicas especiales.
     *
     * @return Caracteristicas especiales
     */
    public String getSpecialFeatures() {
        return specialFeatures;
    }

    /**
     * Establece Caracteristicas especiales.
     *
     * @param specialFeatures Caracteristicas especiales
     */
    public void setSpecialFeatures(String specialFeatures) {
        this.specialFeatures = specialFeatures;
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
     * Compara dos Pelicula por su llave primaria.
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
        Film que = (Film) otro;
        return Objects.equals(this.filmId, que.filmId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(filmId);
    }
}
