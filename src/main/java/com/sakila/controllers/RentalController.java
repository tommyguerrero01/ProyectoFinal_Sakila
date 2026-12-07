package com.sakila.controllers;

import com.sakila.data.Db;
import com.sakila.data.dao.CustomerDao;
import com.sakila.data.dao.FilmDao;
import com.sakila.data.dao.InventoryDao;
import com.sakila.data.dao.PaymentDao;
import com.sakila.data.dao.RentalDao;
import com.sakila.exceptions.ValidationException;
import com.sakila.models.Customer;
import com.sakila.models.Film;
import com.sakila.models.Inventory;
import com.sakila.models.Payment;
import com.sakila.models.Rental;
import com.sakila.util.Formats;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador MVC de las rentas (tabla <code>rental</code>). Implementa la
 * operacion central del negocio: rentar una pelicula (descuenta una copia del
 * inventario, registra la renta y genera el cobro) y devolverla.
 *
 * <p>La renta se ejecuta dentro de una transaccion: si falla el registro del
 * pago, se deshace tambien la renta, manteniendo la base de datos consistente.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class RentalController extends CrudController<Rental> {

    /** Repositorio de rentas. */
    private final RentalDao rentaDao;

    /** Repositorio de clientes. */
    private final CustomerDao clienteDao = new CustomerDao();

    /** Repositorio de peliculas. */
    private final FilmDao peliculaDao = new FilmDao();

    /** Repositorio de inventario. */
    private final InventoryDao inventarioDao = new InventoryDao();

    /** Repositorio de pagos. */
    private final PaymentDao pagoDao = new PaymentDao();

    /**
     * Crea el controlador de rentas.
     */
    public RentalController() {
        super(new RentalDao());
        this.rentaDao = (RentalDao) getDao();
    }

    /**
     * Registra la renta de una pelicula a un cliente.
     *
     * <p>Pasos: valida el cliente activo, valida la pelicula, busca una copia
     * libre en la tienda, inserta la renta, inserta el pago por la tarifa de la
     * pelicula y confirma la transaccion.</p>
     *
     * @param customerId identificador del cliente
     * @param filmId     identificador de la pelicula
     * @param storeId    tienda donde se hace la renta
     * @param staffId    empleado que atiende
     * @return la renta registrada, con su numero y fecha
     */
    public Rental rentar(final int customerId, final int filmId, final int storeId, final int staffId) {
        final RentalController controlador = this;
        return Db.get().enTransaccion(new Db.Work<Rental>() {
            @Override
            public Rental ejecutar() {
                Customer cliente = clienteDao.getById(customerId);
                if (!Boolean.TRUE.equals(cliente.getActive())) {
                    throw new ValidationException("El cliente " + customerId + " esta inactivo y no puede rentar.");
                }
                Film pelicula = peliculaDao.getById(filmId);
                Inventory copia = buscarCopiaDisponible(filmId, storeId);
                if (copia == null) {
                    throw new ValidationException("No hay copias disponibles de la pelicula '"
                            + pelicula.getTitle() + "' en la tienda " + storeId + ".");
                }
                Rental renta = new Rental();
                renta.setRentalDate(LocalDateTime.now());
                renta.setInventoryId(copia.getInventoryId());
                renta.setCustomerId(customerId);
                renta.setStaffId(staffId);
                Rental creada = rentaDao.post(renta);

                Payment pago = new Payment();
                pago.setCustomerId(customerId);
                pago.setStaffId(staffId);
                pago.setRentalId(creada.getRentalId());
                pago.setAmount(pelicula.getRentalRate());
                pago.setPaymentDate(creada.getRentalDate());
                pagoDao.post(pago);

                controlador.recargar();
                return creada;
            }
        });
    }

    /**
     * Busca una copia libre de una pelicula en una tienda.
     *
     * @param filmId  identificador de la pelicula
     * @param storeId identificador de la tienda
     * @return la copia libre o <code>null</code>
     */
    private Inventory buscarCopiaDisponible(int filmId, int storeId) {
        List<Inventory> copias = inventarioDao.get("film_id = ? AND store_id = ?", filmId, storeId);
        for (Inventory copia : copias) {
            if (rentaDao.contar("inventory_id = ? AND return_date IS NULL", copia.getInventoryId()) == 0) {
                return copia;
            }
        }
        return null;
    }

    /**
     * Registra la devolucion de una renta.
     *
     * @param rentalId identificador de la renta
     * @return la renta con la fecha de devolucion
     */
    public Rental devolver(int rentalId) {
        Rental renta = rentaDao.getById(rentalId);
        if (renta.getReturnDate() != null) {
            throw new ValidationException("La renta " + rentalId + " ya fue devuelta el "
                    + Formats.fechaHora(renta.getReturnDate()) + ".");
        }
        renta.setReturnDate(LocalDateTime.now());
        Rental devuelta = rentaDao.put(renta);
        recargar();
        return devuelta;
    }

    /**
     * Devuelve las rentas que siguen sin devolverse.
     *
     * @return la lista de rentas activas
     */
    public List<Rental> activas() {
        return rentaDao.activas();
    }

    /**
     * Devuelve las rentas vencidas (sin devolver y fuera de plazo).
     *
     * @return la lista de rentas vencidas
     */
    public List<Rental> vencidas() {
        return rentaDao.vencidas();
    }

    /**
     * Devuelve las rentas de un cliente.
     *
     * @param customerId identificador del cliente
     * @return la lista de rentas
     */
    public List<Rental> porCliente(int customerId) {
        return rentaDao.buscarPor("customer_id", customerId);
    }

    /**
     * Devuelve las rentas de una tienda.
     *
     * @param storeId identificador de la tienda
     * @return la lista de rentas
     */
    public List<Rental> porTienda(int storeId) {
        return rentaDao.porTienda(storeId);
    }

    /**
     * Calcula la cuenta por cobrar total (rentas sin devolver).
     *
     * @return el monto pendiente
     */
    public BigDecimal totalPendiente() {
        return rentaDao.totalPendiente();
    }

    /**
     * Valida las reglas de negocio de una renta creada manualmente.
     *
     * @param renta renta a validar
     */
    @Override
    protected void validar(Rental renta) {
        super.validar(renta);
        if (renta.getRentalDate() == null) {
            throw new ValidationException("La fecha de renta es obligatoria.");
        }
        if (renta.getReturnDate() != null && renta.getReturnDate().isBefore(renta.getRentalDate())) {
            throw new ValidationException("La fecha de devolucion no puede ser anterior a la fecha de renta.");
        }
    }
}
