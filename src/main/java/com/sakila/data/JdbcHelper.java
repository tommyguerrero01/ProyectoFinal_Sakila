package com.sakila.data;

import com.sakila.exceptions.DataAccessException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Utilidad de consultas SQL "crudas" para reportes y estadisticas. Devuelve las
 * filas como listas de mapas (columna &rarr; valor) para poder imprimirlas o
 * exportarlas a CSV/JSON sin crear una clase por consulta.
 *
 * <p>Todas las consultas reciben sus valores por separado con marcadores
 * <code>?</code> para evitar la inyeccion SQL.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class JdbcHelper {

    /** Constructor privado: clase de utilidades, no se instancia. */
    private JdbcHelper() {
        // Clase utilitaria.
    }

    /**
     * Ejecuta una consulta y devuelve todas sus filas como mapas ordenados.
     *
     * @param sql        sentencia SELECT con marcadores <code>?</code>
     * @param parametros valores de los marcadores
     * @return la lista de filas (cada fila es un mapa columna &rarr; valor)
     */
    public static List<Map<String, Object>> consultar(String sql, Object... parametros) {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet resultado = null;
        List<Map<String, Object>> filas = new ArrayList<Map<String, Object>>();
        try {
            conexion = Db.get().conexion();
            sentencia = conexion.prepareStatement(sql);
            int indice = 1;
            for (Object parametro : parametros) {
                DataContext.enlazarParametro(sentencia, indice++, parametro);
            }
            resultado = sentencia.executeQuery();
            ResultSetMetaData info = resultado.getMetaData();
            int columnas = info.getColumnCount();
            while (resultado.next()) {
                Map<String, Object> fila = new LinkedHashMap<String, Object>();
                for (int i = 1; i <= columnas; i++) {
                    fila.put(info.getColumnLabel(i), resultado.getObject(i));
                }
                filas.add(fila);
            }
            return filas;
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al ejecutar la consulta de reporte");
        } finally {
            DataContext.cerrar(resultado);
            DataContext.cerrar(sentencia);
            Db.get().cerrar(conexion);
        }
    }

    /**
     * Ejecuta una consulta que devuelve un unico numero decimal.
     *
     * @param sql        sentencia SELECT con marcadores
     * @param parametros valores de los marcadores
     * @return el valor decimal (cero si la consulta no devuelve filas)
     */
    public static BigDecimal consultaDecimal(String sql, Object... parametros) {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet resultado = null;
        try {
            conexion = Db.get().conexion();
            sentencia = conexion.prepareStatement(sql);
            int indice = 1;
            for (Object parametro : parametros) {
                DataContext.enlazarParametro(sentencia, indice++, parametro);
            }
            resultado = sentencia.executeQuery();
            if (resultado.next()) {
                BigDecimal valor = resultado.getBigDecimal(1);
                return valor == null ? BigDecimal.ZERO : valor;
            }
            return BigDecimal.ZERO;
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al calcular un total");
        } finally {
            DataContext.cerrar(resultado);
            DataContext.cerrar(sentencia);
            Db.get().cerrar(conexion);
        }
    }

    /**
     * Ejecuta una consulta que devuelve un unico numero entero.
     *
     * @param sql        sentencia SELECT con marcadores
     * @param parametros valores de los marcadores
     * @return el valor entero (cero si la consulta no devuelve filas)
     */
    public static long consultaLong(String sql, Object... parametros) {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet resultado = null;
        try {
            conexion = Db.get().conexion();
            sentencia = conexion.prepareStatement(sql);
            int indice = 1;
            for (Object parametro : parametros) {
                DataContext.enlazarParametro(sentencia, indice++, parametro);
            }
            resultado = sentencia.executeQuery();
            return resultado.next() ? resultado.getLong(1) : 0L;
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al calcular un conteo");
        } finally {
            DataContext.cerrar(resultado);
            DataContext.cerrar(sentencia);
            Db.get().cerrar(conexion);
        }
    }

    /**
     * Ejecuta una sentencia de accion (INSERT, UPDATE, DELETE).
     *
     * @param sql        sentencia con marcadores
     * @param parametros valores de los marcadores
     * @return la cantidad de filas afectadas
     */
    public static int ejecutar(String sql, Object... parametros) {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        try {
            conexion = Db.get().conexion();
            sentencia = conexion.prepareStatement(sql);
            int indice = 1;
            for (Object parametro : parametros) {
                DataContext.enlazarParametro(sentencia, indice++, parametro);
            }
            return sentencia.executeUpdate();
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al ejecutar la operacion");
        } finally {
            DataContext.cerrar(sentencia);
            Db.get().cerrar(conexion);
        }
    }

    /**
     * Devuelve los nombres de las columnas que devolveria una consulta, sin
     * importar si la tabla tiene filas.
     *
     * @param sql sentencia SELECT
     * @return la lista de nombres de columnas
     */
    public static List<String> columnas(String sql) {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        try {
            conexion = Db.get().conexion();
            sentencia = conexion.prepareStatement(sql);
            List<String> nombres = new ArrayList<String>();
            ResultSetMetaData info = sentencia.getMetaData();
            if (info != null) {
                for (int i = 1; i <= info.getColumnCount(); i++) {
                    nombres.add(info.getColumnLabel(i));
                }
            }
            return nombres;
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al leer las columnas de la consulta");
        } finally {
            DataContext.cerrar(sentencia);
            Db.get().cerrar(conexion);
        }
    }

    /**
     * Comprueba si una tabla o vista existe en la base de datos.
     *
     * @param nombre nombre de la tabla o vista
     * @return <code>true</code> si existe
     */
    public static boolean existeTabla(String nombre) {
        try {
            List<Map<String, Object>> filas = consultar(
                    "SELECT COUNT(*) AS total FROM information_schema.tables "
                            + "WHERE table_schema = DATABASE() AND table_name = ?", nombre);
            if (filas.isEmpty()) {
                return false;
            }
            Object valor = filas.get(0).get("total");
            return valor instanceof Number && ((Number) valor).longValue() > 0;
        } catch (DataAccessException ex) {
            return false;
        }
    }
}
