package com.sakila.reports;

import com.sakila.data.JdbcHelper;
import com.sakila.data.dao.RentalDao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servicio de estadisticas del videoclub. Construye los indicadores que pide el
 * requerimiento: totales, promedios, aging de cuentas por cobrar y rentas o
 * cobros agrupados por tienda, ciudad, pais y cliente.
 *
 * <p>Los resultados se devuelven como listas de mapas
 * (<code>List&lt;Map&lt;String, Object&gt;&gt;</code>) que las vistas pueden
 * imprimir y los exportadores guardar en CSV o JSON.</p>
 *
 * <p>Para agrupar se usan {@link HashMap} y {@link ArrayList}, y los totales se
 * calculan con SQL para no traer toda la tabla a memoria.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class StatisticsService {

    /** Rangos de antiguedad (aging) de la cuenta por cobrar. */
    private static final String[] RANGOS = {"0 - 7 dias", "8 - 30 dias", "31 - 60 dias", "61 - 90 dias", "mas de 90 dias"};

    /** Limites inferiores y superiores de cada rango de aging. */
    private static final int[][] LIMITES = {{0, 7}, {8, 30}, {31, 60}, {61, 90}, {91, 100000}};

    /** Repositorio de rentas para los calculos de cartera. */
    private final RentalDao rentaDao = new RentalDao();

    /**
     * Calcula el resumen general del negocio.
     *
     * @return una fila con los totales principales
     */
    public List<Map<String, Object>> resumenGeneral() {
        List<Map<String, Object>> filas = new ArrayList<Map<String, Object>>();
        Map<String, Object> fila = new LinkedHashMap<String, Object>();
        long peliculas = JdbcHelper.consultaLong("SELECT COUNT(*) FROM film");
        long copias = JdbcHelper.consultaLong("SELECT COUNT(*) FROM inventory");
        long actores = JdbcHelper.consultaLong("SELECT COUNT(*) FROM actor");
        long clientes = JdbcHelper.consultaLong("SELECT COUNT(*) FROM customer");
        long rentas = JdbcHelper.consultaLong("SELECT COUNT(*) FROM rental");
        long pagos = JdbcHelper.consultaLong("SELECT COUNT(*) FROM payment");
        BigDecimal cobrado = JdbcHelper.consultaDecimal("SELECT IFNULL(SUM(amount), 0) FROM payment");
        BigDecimal pendiente = rentaDao.totalPendiente();
        BigDecimal promedioPago = pagos == 0 ? BigDecimal.ZERO
                : cobrado.divide(BigDecimal.valueOf(pagos), 2, RoundingMode.HALF_UP);
        BigDecimal promedioRentas = clientes == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(rentas).divide(BigDecimal.valueOf(clientes), 2, RoundingMode.HALF_UP);
        fila.put("Peliculas", peliculas);
        fila.put("Copias en inventario", copias);
        fila.put("Actores", actores);
        fila.put("Clientes", clientes);
        fila.put("Rentas", rentas);
        fila.put("Pagos", pagos);
        fila.put("Total cobrado", cobrado);
        fila.put("Cuenta por cobrar", pendiente);
        fila.put("Promedio por pago", promedioPago);
        fila.put("Rentas por cliente", promedioRentas);
        filas.add(fila);
        return filas;
    }

    /**
     * Calcula las estadisticas de las peliculas en inventario (total y
     * promedios).
     *
     * @return una fila con los indicadores del catalogo
     */
    public List<Map<String, Object>> estadisticasPeliculas() {
        List<Map<String, Object>> filas = new ArrayList<Map<String, Object>>();
        Map<String, Object> fila = new LinkedHashMap<String, Object>();
        long total = JdbcHelper.consultaLong("SELECT COUNT(*) FROM film");
        long conCopias = JdbcHelper.consultaLong(
                "SELECT COUNT(DISTINCT film_id) FROM inventory");
        long copias = JdbcHelper.consultaLong("SELECT COUNT(*) FROM inventory");
        long sinCopias = total - conCopias;
        BigDecimal promedioCopias = total == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(copias).divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
        BigDecimal tarifaPromedio = JdbcHelper.consultaDecimal("SELECT IFNULL(AVG(rental_rate), 0) FROM film")
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal duracionPromedio = JdbcHelper.consultaDecimal("SELECT IFNULL(AVG(length), 0) FROM film")
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal reposicionPromedio = JdbcHelper.consultaDecimal("SELECT IFNULL(AVG(replacement_cost), 0) FROM film")
                .setScale(2, RoundingMode.HALF_UP);
        fila.put("Peliculas registradas", total);
        fila.put("Peliculas con copias", conCopias);
        fila.put("Peliculas sin copias", sinCopias);
        fila.put("Copias totales", copias);
        fila.put("Promedio de copias por pelicula", promedioCopias);
        fila.put("Tarifa promedio de renta", tarifaPromedio);
        fila.put("Duracion promedio (min)", duracionPromedio);
        fila.put("Costo promedio de reposicion", reposicionPromedio);
        filas.add(fila);
        return filas;
    }

    /**
     * Calcula el aging (antiguedad) de la cuenta por cobrar. Se consideran las
     * rentas que no se han devuelto y se agrupan por rango de dias.
     *
     * @return una fila por rango con cantidad, monto y porcentaje
     */
    public List<Map<String, Object>> agingCuentasPorCobrar() {
        Map<String, Integer> cantidades = new HashMap<String, Integer>();
        Map<String, BigDecimal> montos = new HashMap<String, BigDecimal>();
        List<String> orden = new ArrayList<String>();
        BigDecimal totalMonto = BigDecimal.ZERO;
        int totalCantidad = 0;
        for (int i = 0; i < RANGOS.length; i++) {
            orden.add(RANGOS[i]);
            cantidades.put(RANGOS[i], Integer.valueOf(0));
            montos.put(RANGOS[i], BigDecimal.ZERO);
            List<Map<String, Object>> fila = JdbcHelper.consultar(
                    "SELECT COUNT(*) AS cantidad, IFNULL(SUM(f.rental_rate), 0) AS monto "
                            + "FROM rental r "
                            + "JOIN inventory i ON i.inventory_id = r.inventory_id "
                            + "JOIN film f ON f.film_id = i.film_id "
                            + "WHERE r.return_date IS NULL AND DATEDIFF(NOW(), r.rental_date) BETWEEN ? AND ?",
                    LIMITES[i][0], LIMITES[i][1]);
            if (!fila.isEmpty()) {
                Object cantidad = fila.get(0).get("cantidad");
                Object monto = fila.get(0).get("monto");
                int numero = cantidad instanceof Number ? ((Number) cantidad).intValue() : 0;
                BigDecimal valor = monto instanceof BigDecimal ? (BigDecimal) monto
                        : new BigDecimal(String.valueOf(monto));
                cantidades.put(RANGOS[i], Integer.valueOf(numero));
                montos.put(RANGOS[i], valor);
                totalCantidad += numero;
                totalMonto = totalMonto.add(valor);
            }
        }
        List<Map<String, Object>> resultado = new ArrayList<Map<String, Object>>();
        for (String rango : orden) {
            Map<String, Object> fila = new LinkedHashMap<String, Object>();
            BigDecimal monto = montos.get(rango);
            BigDecimal porcentaje = totalMonto.signum() == 0 ? BigDecimal.ZERO
                    : monto.multiply(BigDecimal.valueOf(100)).divide(totalMonto, 2, RoundingMode.HALF_UP);
            fila.put("Rango de antiguedad", rango);
            fila.put("Cantidad de rentas", cantidades.get(rango));
            fila.put("Monto pendiente", monto);
            fila.put("Porcentaje", porcentaje);
            resultado.add(fila);
        }
        Map<String, Object> total = new LinkedHashMap<String, Object>();
        total.put("Rango de antiguedad", "TOTAL");
        total.put("Cantidad de rentas", totalCantidad);
        total.put("Monto pendiente", totalMonto);
        total.put("Porcentaje", new BigDecimal("100.00"));
        resultado.add(total);
        return resultado;
    }

    /**
     * Calcula la cuenta por cobrar agrupada por cliente.
     *
     * @param limite cantidad maxima de clientes a mostrar
     * @return una fila por cliente con rentas pendientes y monto
     */
    public List<Map<String, Object>> agingPorCliente(int limite) {
        return JdbcHelper.consultar(
                "SELECT CONCAT(c.first_name, ' ', c.last_name) AS Cliente, "
                        + "COUNT(*) AS RentasPendientes, IFNULL(SUM(f.rental_rate), 0) AS Monto, "
                        + "MAX(DATEDIFF(NOW(), r.rental_date)) AS DiasMasAntiguo "
                        + "FROM rental r "
                        + "JOIN customer c ON c.customer_id = r.customer_id "
                        + "JOIN inventory i ON i.inventory_id = r.inventory_id "
                        + "JOIN film f ON f.film_id = i.film_id "
                        + "WHERE r.return_date IS NULL "
                        + "GROUP BY c.customer_id ORDER BY Monto DESC LIMIT ?", limite);
    }

    /**
     * Agrupa las rentas por tienda.
     *
     * @return una fila por tienda con cantidad de rentas y monto
     */
    public List<Map<String, Object>> rentasPorTienda() {
        return JdbcHelper.consultar(
                "SELECT CONCAT('Tienda ', i.store_id) AS Tienda, COUNT(*) AS Rentas, "
                        + "IFNULL(SUM(f.rental_rate), 0) AS Monto "
                        + "FROM rental r JOIN inventory i ON i.inventory_id = r.inventory_id "
                        + "JOIN film f ON f.film_id = i.film_id "
                        + "GROUP BY i.store_id ORDER BY i.store_id");
    }

    /**
     * Agrupa las rentas por ciudad de la tienda.
     *
     * @return una fila por ciudad con cantidad de rentas y monto
     */
    public List<Map<String, Object>> rentasPorCiudad() {
        return JdbcHelper.consultar(
                "SELECT ci.city AS Ciudad, COUNT(*) AS Rentas, IFNULL(SUM(f.rental_rate), 0) AS Monto "
                        + "FROM rental r "
                        + "JOIN inventory i ON i.inventory_id = r.inventory_id "
                        + "JOIN film f ON f.film_id = i.film_id "
                        + "JOIN store s ON s.store_id = i.store_id "
                        + "JOIN address a ON a.address_id = s.address_id "
                        + "JOIN city ci ON ci.city_id = a.city_id "
                        + "GROUP BY ci.city_id ORDER BY Rentas DESC");
    }

    /**
     * Agrupa las rentas por pais de la tienda.
     *
     * @return una fila por pais con cantidad de rentas y monto
     */
    public List<Map<String, Object>> rentasPorPais() {
        return JdbcHelper.consultar(
                "SELECT co.country AS Pais, COUNT(*) AS Rentas, IFNULL(SUM(f.rental_rate), 0) AS Monto "
                        + "FROM rental r "
                        + "JOIN inventory i ON i.inventory_id = r.inventory_id "
                        + "JOIN film f ON f.film_id = i.film_id "
                        + "JOIN store s ON s.store_id = i.store_id "
                        + "JOIN address a ON a.address_id = s.address_id "
                        + "JOIN city ci ON ci.city_id = a.city_id "
                        + "JOIN country co ON co.country_id = ci.country_id "
                        + "GROUP BY co.country_id ORDER BY Rentas DESC");
    }

    /**
     * Agrupa las rentas por cliente.
     *
     * @param limite cantidad maxima de clientes
     * @return una fila por cliente con cantidad de rentas y monto
     */
    public List<Map<String, Object>> rentasPorCliente(int limite) {
        return JdbcHelper.consultar(
                "SELECT CONCAT(c.first_name, ' ', c.last_name) AS Cliente, COUNT(*) AS Rentas, "
                        + "IFNULL(SUM(f.rental_rate), 0) AS Monto "
                        + "FROM rental r "
                        + "JOIN customer c ON c.customer_id = r.customer_id "
                        + "JOIN inventory i ON i.inventory_id = r.inventory_id "
                        + "JOIN film f ON f.film_id = i.film_id "
                        + "GROUP BY c.customer_id ORDER BY Rentas DESC LIMIT ?", limite);
    }

    /**
     * Agrupa los cobros por tienda.
     *
     * @return una fila por tienda con cantidad de pagos y total cobrado
     */
    public List<Map<String, Object>> pagosPorTienda() {
        return JdbcHelper.consultar(
                "SELECT CONCAT('Tienda ', s.store_id) AS Tienda, COUNT(*) AS Pagos, "
                        + "IFNULL(SUM(p.amount), 0) AS Cobrado "
                        + "FROM payment p "
                        + "JOIN staff st ON st.staff_id = p.staff_id "
                        + "JOIN store s ON s.store_id = st.store_id "
                        + "GROUP BY s.store_id ORDER BY s.store_id");
    }

    /**
     * Agrupa los cobros por ciudad.
     *
     * @return una fila por ciudad con cantidad de pagos y total cobrado
     */
    public List<Map<String, Object>> pagosPorCiudad() {
        return JdbcHelper.consultar(
                "SELECT ci.city AS Ciudad, COUNT(*) AS Pagos, IFNULL(SUM(p.amount), 0) AS Cobrado "
                        + "FROM payment p "
                        + "JOIN staff st ON st.staff_id = p.staff_id "
                        + "JOIN store s ON s.store_id = st.store_id "
                        + "JOIN address a ON a.address_id = s.address_id "
                        + "JOIN city ci ON ci.city_id = a.city_id "
                        + "GROUP BY ci.city_id ORDER BY Cobrado DESC");
    }

    /**
     * Agrupa los cobros por pais.
     *
     * @return una fila por pais con cantidad de pagos y total cobrado
     */
    public List<Map<String, Object>> pagosPorPais() {
        return JdbcHelper.consultar(
                "SELECT co.country AS Pais, COUNT(*) AS Pagos, IFNULL(SUM(p.amount), 0) AS Cobrado "
                        + "FROM payment p "
                        + "JOIN staff st ON st.staff_id = p.staff_id "
                        + "JOIN store s ON s.store_id = st.store_id "
                        + "JOIN address a ON a.address_id = s.address_id "
                        + "JOIN city ci ON ci.city_id = a.city_id "
                        + "JOIN country co ON co.country_id = ci.country_id "
                        + "GROUP BY co.country_id ORDER BY Cobrado DESC");
    }

    /**
     * Agrupa los cobros por cliente.
     *
     * @param limite cantidad maxima de clientes
     * @return una fila por cliente con cantidad de pagos y total cobrado
     */
    public List<Map<String, Object>> pagosPorCliente(int limite) {
        return JdbcHelper.consultar(
                "SELECT CONCAT(c.first_name, ' ', c.last_name) AS Cliente, COUNT(*) AS Pagos, "
                        + "IFNULL(SUM(p.amount), 0) AS Cobrado "
                        + "FROM payment p JOIN customer c ON c.customer_id = p.customer_id "
                        + "GROUP BY c.customer_id ORDER BY Cobrado DESC LIMIT ?", limite);
    }

    /**
     * Devuelve las peliculas mas rentadas.
     *
     * @param limite cantidad maxima de peliculas
     * @return una fila por pelicula con cantidad de rentas e ingresos
     */
    public List<Map<String, Object>> peliculasMasRentadas(int limite) {
        return JdbcHelper.consultar(
                "SELECT f.title AS Pelicula, COUNT(*) AS Rentas, "
                        + "IFNULL(SUM(f.rental_rate), 0) AS Ingresos "
                        + "FROM rental r "
                        + "JOIN inventory i ON i.inventory_id = r.inventory_id "
                        + "JOIN film f ON f.film_id = i.film_id "
                        + "GROUP BY f.film_id ORDER BY Rentas DESC, Pelicula LIMIT ?", limite);
    }

    /**
     * Devuelve los actores con mas peliculas.
     *
     * @param limite cantidad maxima de actores
     * @return una fila por actor con su cantidad de peliculas
     */
    public List<Map<String, Object>> actoresConMasPeliculas(int limite) {
        return JdbcHelper.consultar(
                "SELECT CONCAT(a.first_name, ' ', a.last_name) AS Actor, COUNT(*) AS Peliculas "
                        + "FROM actor a JOIN film_actor fa ON fa.actor_id = a.actor_id "
                        + "GROUP BY a.actor_id ORDER BY Peliculas DESC, Actor LIMIT ?", limite);
    }

    /**
     * Resume la participacion de actores: total, promedio de peliculas por
     * actor y actor con mas participaciones.
     *
     * @return una fila con los indicadores de actores
     */
    public List<Map<String, Object>> resumenActores() {
        List<Map<String, Object>> filas = new ArrayList<Map<String, Object>>();
        Map<String, Object> fila = new LinkedHashMap<String, Object>();
        long actores = JdbcHelper.consultaLong("SELECT COUNT(*) FROM actor");
        long participaciones = JdbcHelper.consultaLong("SELECT COUNT(*) FROM film_actor");
        BigDecimal promedio = actores == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(participaciones).divide(BigDecimal.valueOf(actores), 2, RoundingMode.HALF_UP);
        List<Map<String, Object>> top = actoresConMasPeliculas(1);
        String maximo = top.isEmpty() ? "-" : String.valueOf(top.get(0).get("Actor"));
        long maximoPeliculas = top.isEmpty() ? 0 : ((Number) top.get(0).get("Peliculas")).longValue();
        fila.put("Actores registrados", actores);
        fila.put("Participaciones (actor-pelicula)", participaciones);
        fila.put("Promedio de peliculas por actor", promedio);
        fila.put("Actor con mas peliculas", maximo);
        fila.put("Peliculas del actor top", maximoPeliculas);
        filas.add(fila);
        return filas;
    }

    /**
     * Agrupa las rentas por categoria de pelicula.
     *
     * @return una fila por categoria con cantidad de rentas e ingresos
     */
    public List<Map<String, Object>> rentasPorCategoria() {
        return JdbcHelper.consultar(
                "SELECT c.name AS Categoria, COUNT(*) AS Rentas, IFNULL(SUM(f.rental_rate), 0) AS Ingresos "
                        + "FROM rental r "
                        + "JOIN inventory i ON i.inventory_id = r.inventory_id "
                        + "JOIN film f ON f.film_id = i.film_id "
                        + "JOIN film_category fc ON fc.film_id = f.film_id "
                        + "JOIN category c ON c.category_id = fc.category_id "
                        + "GROUP BY c.category_id ORDER BY Rentas DESC");
    }

    /**
     * Devuelve las rentas activas y vencidas agrupadas por dias de atraso.
     *
     * @return una fila por estado de las rentas abiertas
     */
    public List<Map<String, Object>> estadoRentasAbiertas() {
        List<Map<String, Object>> filas = new ArrayList<Map<String, Object>>();
        Map<String, Object> fila = new LinkedHashMap<String, Object>();
        long abiertas = JdbcHelper.consultaLong("SELECT COUNT(*) FROM rental WHERE return_date IS NULL");
        long vencidas = JdbcHelper.consultaLong(
                "SELECT COUNT(*) FROM rental r JOIN inventory i ON i.inventory_id = r.inventory_id "
                        + "JOIN film f ON f.film_id = i.film_id "
                        + "WHERE r.return_date IS NULL "
                        + "AND DATE_ADD(r.rental_date, INTERVAL f.rental_duration DAY) < NOW()");
        fila.put("Rentas sin devolver", abiertas);
        fila.put("Rentas vencidas", vencidas);
        fila.put("Rentas en plazo", abiertas - vencidas);
        filas.add(fila);
        return filas;
    }
}
