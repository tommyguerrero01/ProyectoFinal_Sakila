package com.sakila.data.dao;

import com.sakila.data.DataContext;
import com.sakila.models.Inventory;

/**
 * Repositorio (DAO) de la tabla <code>inventory</code>.
 *
 * <p>Hereda todo el CRUD generico y las reglas de la base de datos de
 * {@link com.sakila.data.DataContext}. Es una clase <code>final</code> y solo
 * agrega las consultas propias del negocio. Tambien agrega consultas con JOIN propias de la entidad.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class InventoryDao extends DataContext<Inventory> {

    /**
     * Crea el repositorio de la entidad Inventario.
     */
    public InventoryDao() {
        super(Inventory.class);
    }

    /**
     * Cuenta las copias disponibles de una pelicula (que no estan rentadas).
     *
     * @param filmId identificador de la pelicula
     * @return la cantidad de copias disponibles
     */
    public long disponibles(int filmId) {
        return contar("film_id = ? AND inventory_id NOT IN "
                + "(SELECT inventory_id FROM rental WHERE return_date IS NULL)", filmId);
    }

    /**
     * Devuelve las copias disponibles de una tienda.
     *
     * @param storeId identificador de la tienda
     * @return la lista de copias disponibles
     */
    public java.util.List<com.sakila.models.Inventory> disponiblesPorTienda(int storeId) {
        return consultar("SELECT * FROM inventory WHERE store_id = ? AND inventory_id NOT IN "
                + "(SELECT inventory_id FROM rental WHERE return_date IS NULL) ORDER BY film_id", storeId);
    }


}
