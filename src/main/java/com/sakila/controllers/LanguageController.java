package com.sakila.controllers;

import com.sakila.data.dao.LanguageDao;
import com.sakila.models.Language;

/**
 * Controlador MVC de los idiomas (tabla <code>language</code>).
 *
 * <p>Administra los idiomas en que estan disponibles las peliculas.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class LanguageController extends CrudController<Language> {

    /**
     * Crea el controlador de Language.
     */
    public LanguageController() {
        super(new LanguageDao());
    }
}
