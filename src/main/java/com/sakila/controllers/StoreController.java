package com.sakila.controllers;

import com.sakila.data.dao.StaffDao;
import com.sakila.data.dao.StoreDao;
import com.sakila.exceptions.EntityNotFoundException;
import com.sakila.exceptions.ValidationException;
import com.sakila.models.Staff;
import com.sakila.models.Store;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador MVC de las tiendas (tabla <code>store</code>). Relaciona cada
 * tienda con su gerente (empleado) y su direccion.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class StoreController extends CrudController<Store> {

    /** Repositorio de tiendas. */
    private final StoreDao tiendaDao;

    /** Repositorio de empleados. */
    private final StaffDao empleadoDao = new StaffDao();

    /**
     * Crea el controlador de tiendas.
     */
    public StoreController() {
        super(new StoreDao());
        this.tiendaDao = (StoreDao) getDao();
    }

    /**
     * Devuelve el gerente de una tienda.
     *
     * @param storeId identificador de la tienda
     * @return el empleado gerente
     */
    public Staff gerente(int storeId) {
        return empleadoDao.getById(tiendaDao.getById(storeId).getManagerStaffId());
    }

    /**
     * Devuelve los gerentes de todas las tiendas.
     *
     * @return la lista de gerentes
     */
    public List<Staff> gerentes() {
        List<Staff> gerentes = new ArrayList<Staff>();
        for (Store tienda : tiendaDao.get()) {
            try {
                gerentes.add(empleadoDao.getById(tienda.getManagerStaffId()));
            } catch (EntityNotFoundException ex) {
                // Si el gerente no existe se omite; la tienda sigue siendo valida.
            }
        }
        return gerentes;
    }

    /**
     * Valida las reglas de negocio de una tienda.
     *
     * @param tienda tienda a validar
     */
    @Override
    protected void validar(Store tienda) {
        super.validar(tienda);
        if (tienda.getManagerStaffId() == null || tienda.getManagerStaffId() <= 0) {
            throw new ValidationException("Debe indicar el gerente de la tienda.");
        }
        if (tienda.getAddressId() == null || tienda.getAddressId() <= 0) {
            throw new ValidationException("Debe indicar la direccion de la tienda.");
        }
    }
}
