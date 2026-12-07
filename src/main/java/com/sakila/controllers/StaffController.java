package com.sakila.controllers;

import com.sakila.data.dao.StaffDao;
import com.sakila.models.Staff;

/**
 * Controlador MVC de los empleados (tabla <code>staff</code>).
 *
 * <p>Administra los empleados de las tiendas.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class StaffController extends CrudController<Staff> {

    /**
     * Crea el controlador de Staff.
     */
    public StaffController() {
        super(new StaffDao());
    }
}
