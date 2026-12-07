package com.sakila.data.dao;

import com.sakila.data.DataContext;
import com.sakila.models.City;

/**
 * Repositorio (DAO) de la tabla <code>city</code>.
 *
 * <p>Hereda todo el CRUD generico y las reglas de la base de datos de
 * {@link com.sakila.data.DataContext}. Es una clase <code>final</code> y solo
 * agrega las consultas propias del negocio.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class CityDao extends DataContext<City> {

    /**
     * Crea el repositorio de la entidad Ciudad.
     */
    public CityDao() {
        super(City.class);
    }

}
