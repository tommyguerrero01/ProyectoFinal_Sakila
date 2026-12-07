package com.sakila.controllers;

import com.sakila.data.dao.FilmDao;
import com.sakila.exceptions.ValidationException;
import com.sakila.models.Film;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Controlador MVC de las peliculas (tabla <code>film</code>). Administra el
 * catalogo, aplica las reglas de negocio de una pelicula y resuelve las
 * consultas por actor, categoria y tienda.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class FilmController extends CrudController<Film> {

    /** Clasificaciones permitidas por la columna ENUM de MySQL. */
    private static final List<String> CLASIFICACIONES =
            Arrays.asList("G", "PG", "PG-13", "R", "NC-17");

    /** Repositorio especializado de peliculas. */
    private final FilmDao peliculaDao;

    /**
     * Crea el controlador de peliculas.
     */
    public FilmController() {
        super(new FilmDao());
        this.peliculaDao = (FilmDao) getDao();
    }

    /**
     * Devuelve las peliculas en las que participa un actor.
     *
     * @param actorId identificador del actor
     * @return la lista de peliculas
     */
    public List<Film> porActor(int actorId) {
        return peliculaDao.porActor(actorId);
    }

    /**
     * Devuelve las peliculas de una categoria.
     *
     * @param categoryId identificador de la categoria
     * @return la lista de peliculas
     */
    public List<Film> porCategoria(int categoryId) {
        return peliculaDao.porCategoria(categoryId);
    }

    /**
     * Devuelve las peliculas con existencias en una tienda.
     *
     * @param storeId identificador de la tienda
     * @return la lista de peliculas
     */
    public List<Film> porTienda(int storeId) {
        return peliculaDao.porTienda(storeId);
    }

    /**
     * Busca peliculas por una parte del titulo.
     *
     * @param texto texto a buscar
     * @return la lista de coincidencias
     */
    public List<Film> buscarPorTitulo(String texto) {
        return peliculaDao.buscarSimilar("title", texto);
    }

    /**
     * Devuelve las peliculas mas caras de rentar.
     *
     * @param cantidad cantidad maxima de peliculas
     * @return la lista ordenada por tarifa descendente
     */
    public List<Film> masCaras(int cantidad) {
        List<Film> ordenadas = peliculaDao.getOrdenado("1 = 1", "rental_rate DESC, title");
        return ordenadas.size() <= cantidad ? ordenadas : new ArrayList<Film>(ordenadas.subList(0, cantidad));
    }

    /**
     * Valida las reglas de negocio de una pelicula antes de guardarla.
     *
     * @param pelicula pelicula a validar
     */
    @Override
    protected void validar(Film pelicula) {
        super.validar(pelicula);
        if (pelicula.getTitle() == null || pelicula.getTitle().trim().isEmpty()) {
            throw new ValidationException("El titulo de la pelicula es obligatorio.");
        }
        if (pelicula.getRentalRate() == null || pelicula.getRentalRate().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("La tarifa de renta debe ser mayor que cero.");
        }
        if (pelicula.getRentalDuration() == null || pelicula.getRentalDuration() <= 0) {
            throw new ValidationException("La duracion de renta debe ser mayor que cero dias.");
        }
        if (pelicula.getReplacementCost() == null
                || pelicula.getReplacementCost().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("El costo de reposicion debe ser mayor que cero.");
        }
        if (pelicula.getReleaseYear() != null
                && (pelicula.getReleaseYear() < 1900 || pelicula.getReleaseYear() > LocalDate.now().getYear() + 1)) {
            throw new ValidationException("El anio de estreno no es valido (debe estar entre 1900 y "
                    + (LocalDate.now().getYear() + 1) + ").");
        }
        if (pelicula.getRating() != null && !pelicula.getRating().trim().isEmpty()
                && !CLASIFICACIONES.contains(pelicula.getRating().trim())) {
            throw new ValidationException("Clasificacion invalida. Valores permitidos: G, PG, PG-13, R, NC-17.");
        }
    }
}
