package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>staff</code> de la base de datos sakila: representa
 * los empleados de las tiendas.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "staff", etiqueta = "Empleado")
public class Staff implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Empleado. */
    @Column(nombre = "staff_id", etiqueta = "ID Empleado", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer staffId;

    /** Nombre. */
    @Column(nombre = "first_name", etiqueta = "Nombre", patron = "NOMBRE", longitud = 45, obligatorio = true, orden = 2)
    private String firstName;

    /** Apellido. */
    @Column(nombre = "last_name", etiqueta = "Apellido", patron = "NOMBRE", longitud = 45, obligatorio = true, orden = 3)
    private String lastName;

    /** ID Direccion. */
    @Column(nombre = "address_id", etiqueta = "ID Direccion", referencia = "address", obligatorio = true, orden = 4)
    private Integer addressId;

    /** Fotografia. */
    @Column(nombre = "picture", etiqueta = "Fotografia", formulario = false, orden = 5)
    private byte[] picture;

    /** Correo electronico. */
    @Column(nombre = "email", etiqueta = "Correo electronico", patron = "EMAIL", longitud = 50, orden = 6)
    private String email;

    /** ID Tienda. */
    @Column(nombre = "store_id", etiqueta = "ID Tienda", referencia = "store", obligatorio = true, orden = 7)
    private Integer storeId;

    /** Activo. */
    @Column(nombre = "active", etiqueta = "Activo", obligatorio = true, orden = 8)
    private Boolean active;

    /** Nombre de usuario. */
    @Column(nombre = "username", etiqueta = "Nombre de usuario", patron = "USERNAME", longitud = 16, obligatorio = true, orden = 9)
    private String username;

    /** Contrasena. */
    @Column(nombre = "password", etiqueta = "Contrasena", longitud = 40, orden = 10)
    private String password;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 11)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public Staff() {
    }

    /**
     * Obtiene ID Empleado.
     *
     * @return ID Empleado
     */
    public Integer getStaffId() {
        return staffId;
    }

    /**
     * Establece ID Empleado.
     *
     * @param staffId ID Empleado
     */
    public void setStaffId(Integer staffId) {
        this.staffId = staffId;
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
     * Obtiene Fotografia.
     *
     * @return Fotografia
     */
    public byte[] getPicture() {
        return picture;
    }

    /**
     * Establece Fotografia.
     *
     * @param picture Fotografia
     */
    public void setPicture(byte[] picture) {
        this.picture = picture;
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
     * Obtiene Nombre de usuario.
     *
     * @return Nombre de usuario
     */
    public String getUsername() {
        return username;
    }

    /**
     * Establece Nombre de usuario.
     *
     * @param username Nombre de usuario
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Obtiene Contrasena.
     *
     * @return Contrasena
     */
    public String getPassword() {
        return password;
    }

    /**
     * Establece Contrasena.
     *
     * @param password Contrasena
     */
    public void setPassword(String password) {
        this.password = password;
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
     * Compara dos Empleado por su llave primaria.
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
        Staff que = (Staff) otro;
        return Objects.equals(this.staffId, que.staffId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(staffId);
    }
}
