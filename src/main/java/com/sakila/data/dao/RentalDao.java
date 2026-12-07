package com.sakila.data.dao;

import com.sakila.data.DataContext;
import com.sakila.models.Rental;

/**
 * Repositorio (DAO) de la tabla <code>rental</code>.
 *
 * <p>Hereda todo el CRUD generico y las reglas de la base de datos de
 * {@link com.sakila.data.DataContext}. Es una clase <code>final</code> y solo
 * agrega las consultas propias del negocio. Tambien agrega consultas con JOIN propias de la entidad.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class RentalDao extends DataContext<Rental> {

    /**
     * Crea el repositorio de la entidad Renta.
     */
    public RentalDao() {
        super(Rental.class);
    }

    /**
     * Devuelve las rentas que todavia no se han devuelto.
     *
     * @return la lista de rentas activas
     */
    public java.util.List<com.sakila.models.Rental> activas() {
        return consultar("SELECT * FROM rental WHERE return_date IS NULL ORDER BY rental_date");
    }

    /**
     * Devuelve las rentas de una tienda.
     *
     * @param storeId identificador de la tienda
     * @return la lista de rentas de la tienda
     */
    public java.util.List<com.sakila.models.Rental> porTienda(int storeId) {
        return consultar("SELECT r.* FROM rental r JOIN inventory i ON i.inventory_id = r.inventory_id "
                + "WHERE i.store_id = ? ORDER BY r.rental_date DESC", storeId);
    }

    /**
     * Devuelve las rentas vencidas: siguen sin devolverse y ya paso el plazo
     * (fecha de renta + duracion de renta de la pelicula).
     *
     * @return la lista de rentas vencidas
     */
    public java.util.List<com.sakila.models.Rental> vencidas() {
        return consultar("SELECT r.* FROM rental r "
                + "JOIN inventory i ON i.inventory_id = r.inventory_id "
                + "JOIN film f ON f.film_id = i.film_id "
                + "WHERE r.return_date IS NULL "
                + "AND DATE_ADD(r.rental_date, INTERVAL f.rental_duration DAY) < NOW() "
                + "ORDER BY r.rental_date");
    }

    /**
     * Calcula la cuenta por cobrar total: suma de la tarifa de las peliculas
     * que estan rentadas y todavia no se han devuelto.
     *
     * @return el monto pendiente de cobro
     */
    public java.math.BigDecimal totalPendiente() {
        return com.sakila.data.JdbcHelper.consultaDecimal(
                "SELECT IFNULL(SUM(f.rental_rate), 0) FROM rental r "
                        + "JOIN inventory i ON i.inventory_id = r.inventory_id "
                        + "JOIN film f ON f.film_id = i.film_id WHERE r.return_date IS NULL");
    }

    /**
     * Calcula la cuenta por cobrar de un cliente.
     *
     * @param customerId identificador del cliente
     * @return el monto pendiente del cliente
     */
    public java.math.BigDecimal pendientePorCliente(int customerId) {
        return com.sakila.data.JdbcHelper.consultaDecimal(
                "SELECT IFNULL(SUM(f.rental_rate), 0) FROM rental r "
                        + "JOIN inventory i ON i.inventory_id = r.inventory_id "
                        + "JOIN film f ON f.film_id = i.film_id "
                        + "WHERE r.return_date IS NULL AND r.customer_id = ?", customerId);
    }


}
