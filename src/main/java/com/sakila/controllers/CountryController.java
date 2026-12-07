package com.sakila.controllers;

import com.sakila.data.dao.CountryDao;
import com.sakila.models.Country;

/**
 * Controlador MVC de los paises (tabla <code>country</code>).
 *
 * <p>Administra el catalogo de paises.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class CountryController extends CrudController<Country> {

    /**
     * Crea el controlador de Country.
     */
    public CountryController() {
        super(new CountryDao());
    }
}
