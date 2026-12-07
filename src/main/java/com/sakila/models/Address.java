package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>address</code> de la base de datos sakila: representa
 * las direcciones de clientes, empleados y tiendas.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "address", etiqueta = "Direccion")
public class Address implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Direccion. */
    @Column(nombre = "address_id", etiqueta = "ID Direccion", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer addressId;

    /** Direccion. */
    @Column(nombre = "address", etiqueta = "Direccion", longitud = 50, obligatorio = true, orden = 2)
    private String address;

    /** Direccion linea 2. */
    @Column(nombre = "address2", etiqueta = "Direccion linea 2", longitud = 50, orden = 3)
    private String address2;

    /** Distrito. */
    @Column(nombre = "district", etiqueta = "Distrito", longitud = 20, obligatorio = true, orden = 4)
    private String district;

    /** ID Ciudad. */
    @Column(nombre = "city_id", etiqueta = "ID Ciudad", referencia = "city", obligatorio = true, orden = 5)
    private Integer cityId;

    /** Codigo Postal. */
    @Column(nombre = "postal_code", etiqueta = "Codigo Postal", patron = "CODIGO_POSTAL", longitud = 10, orden = 6)
    private String postalCode;

    /** Telefono. */
    @Column(nombre = "phone", etiqueta = "Telefono", patron = "TELEFONO", longitud = 20, obligatorio = true, orden = 7)
    private String phone;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 8)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public Address() {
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
     * Obtiene Direccion.
     *
     * @return Direccion
     */
    public String getAddress() {
        return address;
    }

    /**
     * Establece Direccion.
     *
     * @param address Direccion
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Obtiene Direccion linea 2.
     *
     * @return Direccion linea 2
     */
    public String getAddress2() {
        return address2;
    }

    /**
     * Establece Direccion linea 2.
     *
     * @param address2 Direccion linea 2
     */
    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    /**
     * Obtiene Distrito.
     *
     * @return Distrito
     */
    public String getDistrict() {
        return district;
    }

    /**
     * Establece Distrito.
     *
     * @param district Distrito
     */
    public void setDistrict(String district) {
        this.district = district;
    }

    /**
     * Obtiene ID Ciudad.
     *
     * @return ID Ciudad
     */
    public Integer getCityId() {
        return cityId;
    }

    /**
     * Establece ID Ciudad.
     *
     * @param cityId ID Ciudad
     */
    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    /**
     * Obtiene Codigo Postal.
     *
     * @return Codigo Postal
     */
    public String getPostalCode() {
        return postalCode;
    }

    /**
     * Establece Codigo Postal.
     *
     * @param postalCode Codigo Postal
     */
    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    /**
     * Obtiene Telefono.
     *
     * @return Telefono
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Establece Telefono.
     *
     * @param phone Telefono
     */
    public void setPhone(String phone) {
        this.phone = phone;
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
     * Compara dos Direccion por su llave primaria.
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
        Address que = (Address) otro;
        return Objects.equals(this.addressId, que.addressId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(addressId);
    }
}
