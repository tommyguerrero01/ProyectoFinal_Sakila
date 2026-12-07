package com.sakila.controllers;

import com.sakila.data.dao.PaymentDao;
import com.sakila.exceptions.ValidationException;
import com.sakila.models.Payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador MVC de los pagos (tabla <code>payment</code>). Registra los cobros
 * de las rentas y resume lo recaudado por cliente o por periodo.
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class PaymentController extends CrudController<Payment> {

    /** Repositorio de pagos. */
    private final PaymentDao pagoDao;

    /**
     * Crea el controlador de pagos.
     */
    public PaymentController() {
        super(new PaymentDao());
        this.pagoDao = (PaymentDao) getDao();
    }

    /**
     * Registra un cobro para un cliente.
     *
     * @param customerId identificador del cliente
     * @param rentalId   identificador de la renta (puede ser nulo)
     * @param monto      monto a cobrar
     * @param staffId    empleado que recibe el pago
     * @return el pago registrado
     */
    public Payment cobrar(int customerId, Integer rentalId, BigDecimal monto, int staffId) {
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("El monto del pago debe ser mayor que cero.");
        }
        if (monto.compareTo(new BigDecimal("999.99")) > 0) {
            throw new ValidationException("El monto del pago excede el maximo permitido por la columna amount (999.99).");
        }
        Payment pago = new Payment();
        pago.setCustomerId(customerId);
        pago.setStaffId(staffId);
        pago.setRentalId(rentalId);
        pago.setAmount(monto);
        pago.setPaymentDate(LocalDateTime.now());
        return crear(pago);
    }

    /**
     * Devuelve los pagos de un cliente.
     *
     * @param customerId identificador del cliente
     * @return la lista de pagos
     */
    public List<Payment> porCliente(int customerId) {
        return pagoDao.porCliente(customerId);
    }

    /**
     * Devuelve los pagos de un periodo.
     *
     * @param inicio fecha y hora inicial
     * @param fin    fecha y hora final
     * @return la lista de pagos del periodo
     */
    public List<Payment> porRango(LocalDateTime inicio, LocalDateTime fin) {
        if (inicio == null || fin == null) {
            throw new ValidationException("Debe indicar la fecha inicial y la fecha final.");
        }
        if (fin.isBefore(inicio)) {
            throw new ValidationException("La fecha final no puede ser anterior a la fecha inicial.");
        }
        return pagoDao.porRango(inicio, fin);
    }

    /**
     * Suma todos los pagos registrados.
     *
     * @return el total cobrado
     */
    public BigDecimal total() {
        return pagoDao.total();
    }

    /**
     * Suma los pagos de un cliente.
     *
     * @param customerId identificador del cliente
     * @return el total pagado por el cliente
     */
    public BigDecimal totalPorCliente(int customerId) {
        return pagoDao.totalPorCliente(customerId);
    }

    /**
     * Valida las reglas de negocio de un pago.
     *
     * @param pago pago a validar
     */
    @Override
    protected void validar(Payment pago) {
        super.validar(pago);
        if (pago.getAmount() == null || pago.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("El monto del pago debe ser mayor que cero.");
        }
        if (pago.getPaymentDate() == null) {
            throw new ValidationException("La fecha del pago es obligatoria.");
        }
    }
}
