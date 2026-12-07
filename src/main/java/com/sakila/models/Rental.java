package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>rental</code> de la base de datos sakila: representa
 * las rentas de peliculas y sus devoluciones.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "rental", etiqueta = "Renta")
public class Rental implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Renta. */
    @Column(nombre = "rental_id", etiqueta = "ID Renta", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer rentalId;

    /** Fecha de renta. */
    @Column(nombre = "rental_date", etiqueta = "Fecha de renta", patron = "FECHA_HORA", obligatorio = true, orden = 2)
    private LocalDateTime rentalDate;

    /** ID Inventario. */
    @Column(nombre = "inventory_id", etiqueta = "ID Inventario", referencia = "inventory", obligatorio = true, orden = 3)
    private Integer inventoryId;

    /** ID Cliente. */
    @Column(nombre = "customer_id", etiqueta = "ID Cliente", referencia = "customer", obligatorio = true, orden = 4)
    private Integer customerId;

    /** Fecha de devolucion. */
    @Column(nombre = "return_date", etiqueta = "Fecha de devolucion", patron = "FECHA_HORA", formulario = false, orden = 5)
    private LocalDateTime returnDate;

    /** ID Empleado. */
    @Column(nombre = "staff_id", etiqueta = "ID Empleado", referencia = "staff", obligatorio = true, orden = 6)
    private Integer staffId;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 7)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public Rental() {
    }

    /**
     * Obtiene ID Renta.
     *
     * @return ID Renta
     */
    public Integer getRentalId() {
        return rentalId;
    }

    /**
     * Establece ID Renta.
     *
     * @param rentalId ID Renta
     */
    public void setRentalId(Integer rentalId) {
        this.rentalId = rentalId;
    }

    /**
     * Obtiene Fecha de renta.
     *
     * @return Fecha de renta
     */
    public LocalDateTime getRentalDate() {
        return rentalDate;
    }

    /**
     * Establece Fecha de renta.
     *
     * @param rentalDate Fecha de renta
     */
    public void setRentalDate(LocalDateTime rentalDate) {
        this.rentalDate = rentalDate;
    }

    /**
     * Obtiene ID Inventario.
     *
     * @return ID Inventario
     */
    public Integer getInventoryId() {
        return inventoryId;
    }

    /**
     * Establece ID Inventario.
     *
     * @param inventoryId ID Inventario
     */
    public void setInventoryId(Integer inventoryId) {
        this.inventoryId = inventoryId;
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
     * Obtiene Fecha de devolucion.
     *
     * @return Fecha de devolucion
     */
    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    /**
     * Establece Fecha de devolucion.
     *
     * @param returnDate Fecha de devolucion
     */
    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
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
     * Compara dos Renta por su llave primaria.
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
        Rental que = (Rental) otro;
        return Objects.equals(this.rentalId, que.rentalId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(rentalId);
    }
}
