package com.sakila.models;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Objects;

/**
 * Modelo de la tabla <code>payment</code> de la base de datos sakila: representa
 * los pagos (cobros) realizados por los clientes.
 *
 * <p>Es una clase POJO (Plain Old Java Object): solo guarda el estado de una
 * fila de la tabla y lo expone por medio de metodos getter y setter. Los
 * metodos <code>equals</code> y <code>hashCode</code> se basan en la llave
 * primaria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
@Table(nombre = "payment", etiqueta = "Pago")
public class Payment implements Serializable {

    /** Identificador de serializacion de la clase. */
    private static final long serialVersionUID = 1L;

    /** ID Pago. */
    @Column(nombre = "payment_id", etiqueta = "ID Pago", llave = true, autoincremento = true, formulario = false, obligatorio = true, orden = 1)
    private Integer paymentId;

    /** ID Cliente. */
    @Column(nombre = "customer_id", etiqueta = "ID Cliente", referencia = "customer", obligatorio = true, orden = 2)
    private Integer customerId;

    /** ID Empleado. */
    @Column(nombre = "staff_id", etiqueta = "ID Empleado", referencia = "staff", obligatorio = true, orden = 3)
    private Integer staffId;

    /** ID Renta. */
    @Column(nombre = "rental_id", etiqueta = "ID Renta", referencia = "rental", orden = 4)
    private Integer rentalId;

    /** Monto. */
    @Column(nombre = "amount", etiqueta = "Monto", patron = "MONEDA", obligatorio = true, orden = 5)
    private BigDecimal amount;

    /** Fecha de pago. */
    @Column(nombre = "payment_date", etiqueta = "Fecha de pago", patron = "FECHA_HORA", obligatorio = true, orden = 6)
    private LocalDateTime paymentDate;

    /** Ultima actualizacion. */
    @Column(nombre = "last_update", etiqueta = "Ultima actualizacion", formulario = false, insertable = false, actualizable = false, orden = 7)
    private LocalDateTime lastUpdate;


    /**
     * Constructor vacio requerido por el ORM para crear las instancias por
     * reflexion.
     */
    public Payment() {
    }

    /**
     * Obtiene ID Pago.
     *
     * @return ID Pago
     */
    public Integer getPaymentId() {
        return paymentId;
    }

    /**
     * Establece ID Pago.
     *
     * @param paymentId ID Pago
     */
    public void setPaymentId(Integer paymentId) {
        this.paymentId = paymentId;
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
     * Obtiene Monto.
     *
     * @return Monto
     */
    public BigDecimal getAmount() {
        return amount;
    }

    /**
     * Establece Monto.
     *
     * @param amount Monto
     */
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    /**
     * Obtiene Fecha de pago.
     *
     * @return Fecha de pago
     */
    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    /**
     * Establece Fecha de pago.
     *
     * @param paymentDate Fecha de pago
     */
    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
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
     * Compara dos Pago por su llave primaria.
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
        Payment que = (Payment) otro;
        return Objects.equals(this.paymentId, que.paymentId);
    }

    /**
     * Calcula el codigo hash a partir de la llave primaria.
     *
     * @return el codigo hash del registro
     */
    @Override
    public int hashCode() {
        return Objects.hash(paymentId);
    }
}
