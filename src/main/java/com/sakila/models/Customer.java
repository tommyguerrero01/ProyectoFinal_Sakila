package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>customer</code> de la base de datos sakila: representa
 * los clientes que rentan peliculas.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "customer", etiqueta = "Cliente")
public class Customer implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Cliente. */
    @Column(nombre = "customer_id", etiqueta = "ID Cliente", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer customerId;

    /** ID Tienda. */
    @Column(nombre = "store_id", etiqueta = "ID Tienda", referencia = "store", obligatorio = true, orden = 2)
    private Integer storeId;

    /** Nombre. */
    @Column(nombre = "first_name", etiqueta = "Nombre", patron = "NOMBRE", longitud = 45, obligatorio = true, orden = 3)
    private String firstName;

    /** Apellido. */
    @Column(nombre = "last_name", etiqueta = "Apellido", patron = "NOMBRE", longitud = 45, obligatorio = true, orden = 4)
    private String lastName;

    /** Correo electronico. */
    @Column(nombre = "email", etiqueta = "Correo electronico", patron = "EMAIL", longitud = 50, orden = 5)
    private String email;

    /** ID Direccion. */
    @Column(nombre = "address_id", etiqueta = "ID Direccion", referencia = "address", obligatorio = true, orden = 6)
    private Integer addressId;

    /** Activo. */
    @Column(nombre = "active", etiqueta = "Activo", obligatorio = true, orden = 7)
    private Boolean active;

    /** Fecha de registro. */
    @Column(nombre = "create_date", etiqueta = "Fecha de registro", patron = "FECHA_HORA", obligatorio = true, orden = 8)
    private LocalDateTime createDate;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 9)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public Customer() {
    }

    /**
     * Obtiene ID Cliente.
     *
     * @return ID Cliente
     */
    public Integer getCustomerId() {
        return customerId;
    }

    /**
     * Establece ID Cliente.
     *
     * @param customerId ID Cliente
     */
    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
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
     * Obtiene Nombre.
     *
     * @return Nombre
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Establece Nombre.
     *
     * @param firstName Nombre
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Obtiene Apellido.
     *
     * @return Apellido
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Establece Apellido.
     *
     * @param lastName Apellido
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Obtiene Correo electronico.
     *
     * @return Correo electronico
     */
    public String getEmail() {
        return email;
    }

    /**
     * Establece Correo electronico.
     *
     * @param email Correo electronico
     */
    public void setEmail(String email) {
        this.email = email;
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
     * Obtiene Activo.
     *
     * @return Activo
     */
    public Boolean getActive() {
        return active;
    }

    /**
     * Establece Activo.
     *
     * @param active Activo
     */
    public void setActive(Boolean active) {
        this.active = active;
    }

    /**
     * Obtiene Fecha de registro.
     *
     * @return Fecha de registro
     */
    public LocalDateTime getCreateDate() {
        return createDate;
    }

    /**
     * Establece Fecha de registro.
     *
     * @param createDate Fecha de registro
     */
    public void setCreateDate(LocalDateTime createDate) {
        this.createDate = createDate;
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
     * Compara dos Cliente por su llave primaria.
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
        Customer que = (Customer) otro;
        return Objects.equals(this.customerId, que.customerId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(customerId);
    }
}
