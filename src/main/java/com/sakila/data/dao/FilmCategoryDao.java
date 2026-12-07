package com.sakila.data.dao;

import com.sakila.data.DataContext;
import com.sakila.models.FilmCategory;

/**
 * Repositorio (DAO) de la tabla <code>film_category</code>.
 *
 * <p>Hereda todo el CRUD generico y las reglas de la base de datos de
 * {@link com.sakila.data.DataContext}. Es una clase <code>final</code> y solo
 * agrega las consultas propias del negocio. Tambien agrega consultas con JOIN propias de la entidad.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class FilmCategoryDao extends DataContext<FilmCategory> {

    /**
     * Crea el repositorio de la entidad Pelicula-Categoria.
     */
    public FilmCategoryDao() {
        super(FilmCategory.class);
    }

    /**
     * Devuelve las categorias de una pelicula.
     *
     * @param filmId identificador de la pelicula
     * @return la lista de relaciones pelicula-categoria
     */
    public java.util.List<com.sakila.models.FilmCategory> porPelicula(int filmId) {
        return buscarPor("film_id", filmId);
    }

    /**
     * Devuelve las peliculas de una categoria.
     *
     * @param categoryId identificador de la categoria
     * @return la lista de relaciones pelicula-categoria
     */
    public java.util.List<com.sakila.models.FilmCategory> porCategoria(int categoryId) {
        return buscarPor("category_id", categoryId);
    }


}
