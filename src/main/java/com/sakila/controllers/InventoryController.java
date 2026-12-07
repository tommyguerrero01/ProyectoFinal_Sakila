package com.sakila.controllers;

import com.sakila.data.dao.InventoryDao;
import com.sakila.data.dao.RentalDao;
import com.sakila.exceptions.ValidationException;
import com.sakila.models.Inventory;

import java.util.List;

/**
 * Controlador MVC del inventario (tabla <code>inventory</code>). Representa las
 * copias fisicas de cada pelicula en cada tienda y resuelve la disponibilidad
 * de una copia, que es la base del proceso de renta.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class InventoryController extends CrudController<Inventory> {

    /** Repositorio de inventario. */
    private final InventoryDao inventarioDao;

    /** Repositorio de rentas, usado para saber que copias estan prestadas. */
    private final RentalDao rentaDao = new RentalDao();

    /**
     * Crea el controlador de inventario.
     */
    public InventoryController() {
        super(new InventoryDao());
        this.inventarioDao = (InventoryDao) getDao();
    }

    /**
     * Devuelve las copias de una tienda.
     *
     * @param storeId identificador de la tienda
     * @return la lista de copias
     */
    public List<Inventory> porTienda(int storeId) {
        return inventarioDao.buscarPor("store_id", storeId);
    }

    /**
     * Devuelve las copias de una pelicula.
     *
     * @param filmId identificador de la pelicula
     * @return la lista de copias
     */
    public List<Inventory> porPelicula(int filmId) {
        return inventarioDao.buscarPor("film_id", filmId);
    }

    /**
     * Indica si una copia esta disponible (no tiene una renta sin devolver).
     *
     * @param inventoryId identificador de la copia
     * @return <code>true</code> si la copia esta disponible
     */
    public boolean estaDisponible(int inventoryId) {
        return rentaDao.contar("inventory_id = ? AND return_date IS NULL", inventoryId) == 0;
    }

    /**
     * Busca una copia libre de una pelicula en una tienda.
     *
     * @param filmId  identificador de la pelicula
     * @param storeId identificador de la tienda
     * @return la copia disponible o <code>null</code> si no hay existencias
     */
    public Inventory copiaDisponible(int filmId, int storeId) {
        List<Inventory> copias = inventarioDao.get("film_id = ? AND store_id = ?", filmId, storeId);
        for (Inventory copia : copias) {
            if (estaDisponible(copia.getInventoryId())) {
                return copia;
            }
        }
        return null;
    }

    /**
     * Cuenta las copias disponibles de una pelicula en toda la cadena.
     *
     * @param filmId identificador de la pelicula
     * @return la cantidad de copias disponibles
     */
    public long disponibles(int filmId) {
        return inventarioDao.disponibles(filmId);
    }

    /**
     * Cuenta todas las copias registradas de una pelicula.
     *
     * @param filmId identificador de la pelicula
     * @return el total de copias
     */
    public long totalCopias(int filmId) {
        return inventarioDao.contar("film_id = ?", filmId);
    }

    /**
     * Devuelve las copias disponibles de una tienda.
     *
     * @param storeId identificador de la tienda
     * @return la lista de copias disponibles
     */
    public List<Inventory> disponiblesPorTienda(int storeId) {
        return inventarioDao.disponiblesPorTienda(storeId);
    }

    /**
     * Valida las reglas de negocio de una copia de inventario.
     *
     * @param copia copia a validar
     */
    @Override
    protected void validar(Inventory copia) {
        super.validar(copia);
        if (copia.getFilmId() == null || copia.getFilmId() <= 0) {
            throw new ValidationException("Debe indicar una pelicula valida para la copia.");
        }
        if (copia.getStoreId() == null || copia.getStoreId() <= 0) {
            throw new ValidationException("Debe indicar una tienda valida para la copia.");
        }
    }
}
