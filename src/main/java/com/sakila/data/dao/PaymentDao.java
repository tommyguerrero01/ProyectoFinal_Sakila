package com.sakila.data.dao;

import com.sakila.data.DataContext;
import com.sakila.models.Payment;

/**
 * Repositorio (DAO) de la tabla <code>payment</code>.
 *
 * <p>Hereda todo el CRUD generico y las reglas de la base de datos de
 * {@link com.sakila.data.DataContext}. Es una clase <code>final</code> y solo
 * agrega las consultas propias del negocio. Tambien agrega consultas con JOIN propias de la entidad.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class PaymentDao extends DataContext<Payment> {

    /**
     * Crea el repositorio de la entidad Pago.
     */
    public PaymentDao() {
        super(Payment.class);
    }

    /**
     * Devuelve los pagos de un cliente.
     *
     * @param customerId identificador del cliente
     * @return la lista de pagos del cliente
     */
    public java.util.List<com.sakila.models.Payment> porCliente(int customerId) {
        return buscarPor("customer_id", customerId);
    }

    /**
     * Suma los pagos de un cliente.
     *
     * @param customerId identificador del cliente
     * @return el total pagado por el cliente
     */
    public java.math.BigDecimal totalPorCliente(int customerId) {
        return com.sakila.data.JdbcHelper.consultaDecimal(
                "SELECT IFNULL(SUM(amount), 0) FROM payment WHERE customer_id = ?", customerId);
    }

    /**
     * Suma todos los pagos registrados.
     *
     * @return el total cobrado en la cadena
     */
    public java.math.BigDecimal total() {
        return com.sakila.data.JdbcHelper.consultaDecimal("SELECT IFNULL(SUM(amount), 0) FROM payment");
    }

    /**
     * Devuelve los pagos entre dos fechas.
     *
     * @param inicio fecha y hora inicial
     * @param fin    fecha y hora final
     * @return la lista de pagos del periodo
     */
    public java.util.List<com.sakila.models.Payment> porRango(java.time.LocalDateTime inicio,
                                                              java.time.LocalDateTime fin) {
        return consultar("SELECT * FROM payment WHERE payment_date BETWEEN ? AND ? "
                + "ORDER BY payment_date", inicio, fin);
    }


}
