package com.sakila.controllers;

import com.sakila.data.dao.CustomerDao;
import com.sakila.exceptions.ValidationException;
import com.sakila.models.Customer;

import java.util.List;

/**
 * Controlador MVC de los clientes (tabla <code>customer</code>). Administra el
 * padrón de clientes y las busquedas que usa el modulo de rentas.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class CustomerController extends CrudController<Customer> {

    /** Repositorio de clientes. */
    private final CustomerDao clienteDao;

    /**
     * Crea el controlador de clientes.
     */
    public CustomerController() {
        super(new CustomerDao());
        this.clienteDao = (CustomerDao) getDao();
    }

    /**
     * Devuelve los clientes activos.
     *
     * @return la lista de clientes activos
     */
    public List<Customer> activos() {
        return clienteDao.buscarPor("active", Boolean.TRUE);
    }

    /**
     * Devuelve los clientes de una tienda.
     *
     * @param storeId identificador de la tienda
     * @return la lista de clientes de la tienda
     */
    public List<Customer> porTienda(int storeId) {
        return clienteDao.buscarPor("store_id", storeId);
    }

    /**
     * Busca clientes por apellido (coincidencia parcial).
     *
     * @param apellido apellido o parte del apellido
     * @return la lista de coincidencias
     */
    public List<Customer> buscarPorApellido(String apellido) {
        return clienteDao.buscarSimilar("last_name", apellido);
    }

    /**
     * Valida las reglas de negocio de un cliente.
     *
     * @param cliente cliente a validar
     */
    @Override
    protected void validar(Customer cliente) {
        super.validar(cliente);
        if (cliente.getFirstName() == null || cliente.getFirstName().trim().isEmpty()) {
            throw new ValidationException("El nombre del cliente es obligatorio.");
        }
        if (cliente.getLastName() == null || cliente.getLastName().trim().isEmpty()) {
            throw new ValidationException("El apellido del cliente es obligatorio.");
        }
        if (cliente.getStoreId() == null || cliente.getStoreId() <= 0) {
            throw new ValidationException("Debe indicar la tienda del cliente.");
        }
        if (cliente.getAddressId() == null || cliente.getAddressId() <= 0) {
            throw new ValidationException("Debe indicar la direccion del cliente.");
        }
        if (cliente.getCreateDate() == null) {
            throw new ValidationException("La fecha de registro del cliente es obligatoria.");
        }
        if (cliente.getActive() == null) {
            cliente.setActive(Boolean.TRUE);
        }
    }
}
