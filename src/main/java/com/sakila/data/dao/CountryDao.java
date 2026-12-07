package com.sakila.data.dao;

import com.sakila.data.DataContext;
import com.sakila.models.Country;

/**
 * Repositorio (DAO) de la tabla <code>country</code>.
 *
 * <p>Hereda todo el CRUD generico y las reglas de la base de datos de
 * {@link com.sakila.data.DataContext}. Es una clase <code>final</code> y solo
 * agrega las consultas propias del negocio.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class CountryDao extends DataContext<Country> {

    /**
     * Crea el repositorio de la entidad Pais.
     */
    public CountryDao() {
        super(Country.class);
    }

}
