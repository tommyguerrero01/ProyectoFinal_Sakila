package com.sakila.controllers;

import com.sakila.data.dao.FilmCategoryDao;
import com.sakila.exceptions.ValidationException;
import com.sakila.models.FilmCategory;

import java.util.List;

/**
 * Controlador MVC de la tabla de composicion <code>film_category</code>.
 * Asocia peliculas con categorias respetando la llave primaria compuesta
 * (film_id, category_id).
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class FilmCategoryController extends CrudController<FilmCategory> {

    /** Repositorio de la composicion pelicula-categoria. */
    private final FilmCategoryDao filmCategoryDao;

    /**
     * Crea el controlador de peliculas-categorias.
     */
    public FilmCategoryController() {
        super(new FilmCategoryDao());
        this.filmCategoryDao = (FilmCategoryDao) getDao();
    }

    /**
     * Asocia una categoria a una pelicula.
     *
     * @param filmId     identificador de la pelicula
     * @param categoryId identificador de la categoria
     * @return la relacion creada
     */
    public FilmCategory asignar(int filmId, int categoryId) {
        FilmCategory relacion = new FilmCategory();
        relacion.setFilmId(filmId);
        relacion.setCategoryId(categoryId);
        return crear(relacion);
    }

    /**
     * Quita la asociacion entre una pelicula y una categoria.
     *
     * @param filmId     identificador de la pelicula
     * @param categoryId identificador de la categoria
     * @return <code>true</code> si se elimino la relacion
     */
    public boolean quitar(int filmId, int categoryId) {
        return eliminar(filmId, categoryId);
    }

    /**
     * Devuelve las categorias de una pelicula.
     *
     * @param filmId identificador de la pelicula
     * @return la lista de relaciones
     */
    public List<FilmCategory> porPelicula(int filmId) {
        return filmCategoryDao.porPelicula(filmId);
    }

    /**
     * Devuelve las peliculas de una categoria.
     *
     * @param categoryId identificador de la categoria
     * @return la lista de relaciones
     */
    public List<FilmCategory> porCategoria(int categoryId) {
        return filmCategoryDao.porCategoria(categoryId);
    }

    /**
     * Valida que la relacion tenga sus dos llaves.
     *
     * @param relacion relacion a validar
     */
    @Override
    protected void validar(FilmCategory relacion) {
        super.validar(relacion);
        if (relacion.getFilmId() == null || relacion.getFilmId() <= 0) {
            throw new ValidationException("Debe indicar la pelicula.");
        }
        if (relacion.getCategoryId() == null || relacion.getCategoryId() <= 0) {
            throw new ValidationException("Debe indicar la categoria.");
        }
    }
}
