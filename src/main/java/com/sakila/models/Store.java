package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>store</code> de la base de datos sakila: representa
 * las tiendas de la cadena de videoclub.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "store", etiqueta = "Tienda")
public class Store implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Tienda. */
    @Column(nombre = "store_id", etiqueta = "ID Tienda", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer storeId;

    /** ID Gerente. */
    @Column(nombre = "manager_staff_id", etiqueta = "ID Gerente", referencia = "staff", obligatorio = true, orden = 2)
    private Integer managerStaffId;

    /** ID Direccion. */
    @Column(nombre = "address_id", etiqueta = "ID Direccion", referencia = "address", obligatorio = true, orden = 3)
    private Integer addressId;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 4)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public Store() {
    }

    /**
     * Obtiene ID Tienda.
     *
     * @return ID Tienda
     */
    public Integer getStoreId() {
        return storeId;
    }

    /**
     * Establece ID Tienda.
     *
     * @param storeId ID Tienda
     */
    public void setStoreId(Integer storeId) {
        this.storeId = storeId;
    }

    /**
     * Obtiene ID Gerente.
     *
     * @return ID Gerente
     */
    public Integer getManagerStaffId() {
        return managerStaffId;
    }

    /**
     * Establece ID Gerente.
     *
     * @param managerStaffId ID Gerente
     */
    public void setManagerStaffId(Integer managerStaffId) {
        this.managerStaffId = managerStaffId;
    }

    /**
     * Obtiene ID Direccion.
     *
     * @return ID Direccion
     */
    public Integer getAddressId() {
        return addressId;
    }

    /**
     * Establece ID Direccion.
     *
     * @param addressId ID Direccion
     */
    public void setAddressId(Integer addressId) {
        this.addressId = addressId;
    }

    /**
     * Obtiene Ultima actualizacion.
     *
     * @return Ultima actualizacion
     */
    public LocalDateTime getLastUpdate() {
        return lastUpdate;
    }

    /**
     * Establece Ultima actualizacion.
     *
     * @param lastUpdate Ultima actualizacion
     */
    public void setLastUpdate(LocalDateTime lastUpdate) {
        this.lastUpdate = lastUpdate;
    }


    /**
     * Compara dos Tienda por su llave primaria.
     *
     * @param otro objeto a comparar
     * @return <code>true</code> si representan el mismo registro
     */
    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (otro == null || getClass() != otro.getClass()) {
            return false;
        }
        Store que = (Store) otro;
        return Objects.equals(this.storeId, que.storeId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(storeId);
    }
}
