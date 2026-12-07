package com.sakila.controllers;

import com.sakila.data.dao.CategoryDao;
import com.sakila.models.Category;

/**
 * Controlador MVC de las categorias de peliculas (tabla <code>category</code>).
 *
 * <p>Administra el catalogo de categorias usado para clasificar las peliculas.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class CategoryController extends CrudController<Category> {

    /**
     * Crea el controlador de Category.
     */
    public CategoryController() {
        super(new CategoryDao());
    }
}
