package com.sakila.controllers;

import com.sakila.data.dao.AddressDao;
import com.sakila.models.Address;

/**
 * Controlador MVC de las direcciones (tabla <code>address</code>).
 *
 * <p>Administra las direcciones que usan clientes, empleados y tiendas.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class AddressController extends CrudController<Address> {

    /**
     * Crea el controlador de Address.
     */
    public AddressController() {
        super(new AddressDao());
    }
}
