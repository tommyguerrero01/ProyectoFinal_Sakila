package com.sakila.controllers;

import com.sakila.data.dao.CityDao;
import com.sakila.models.City;

/**
 * Controlador MVC de las ciudades (tabla <code>city</code>).
 *
 * <p>Administra las ciudades y su pais.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class CityController extends CrudController<City> {

    /**
     * Crea el controlador de City.
     */
    public CityController() {
        super(new CityDao());
    }
}
