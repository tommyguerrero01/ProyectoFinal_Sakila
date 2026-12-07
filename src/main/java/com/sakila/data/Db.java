package com.sakila.data;

import com.sakila.config.AppConfig;
import com.sakila.exceptions.DataAccessException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Administrador de conexiones JDBC. Mantiene una sola configuracion para toda
 * la aplicacion, carga el driver de MySQL y permite agrupar varias operaciones
 * en una misma transaccion (necesario, por ejemplo, al registrar una renta y su
 * pago correspondiente).
 *
 * <p>Las conexiones se abren y se cierran por operacion (patron "connection per
 * operation") para no dejar recursos abiertos. Si hay una transaccion activa en
 * el hilo actual, se reutiliza la misma conexion.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class Db {

    /** Unica instancia del administrador. */
    private static final Db INSTANCIA = new Db();

    /** Configuracion de la aplicacion. */
    private final AppConfig config = AppConfig.get();

    /** Conexion asociada a la transaccion del hilo actual (si existe). */
    private final ThreadLocal<Connection> transaccion = new ThreadLocal<Connection>();

    /**
     * Constructor privado: se carga el driver una sola vez al iniciar.
     */
    private Db() {
        try {
            Class.forName(config.driver());
        } catch (ClassNotFoundException ex) {
            throw new DataAccessException(
                    "No se encontro el driver JDBC " + config.driver()
                            + ". Verifique que mysql-connector-j este en el classpath.", ex);
        }
    }

    /**
     * Obtiene el administrador de conexiones.
     *
     * @return la instancia unica
     */
    public static Db get() {
        return INSTANCIA;
    }

    /**
     * Abre una conexion nueva a MySQL con la configuracion actual.
     *
     * @return la conexion JDBC
     * @throws SQLException si no se puede conectar
     */
    private Connection abrir() throws SQLException {
        return DriverManager.getConnection(config.url(), config.usuario(), config.clave());
    }

    /**
     * Devuelve la conexion que debe usar el hilo actual: la de la transaccion
     * activa o una conexion nueva.
     *
     * @return la conexion JDBC
     * @throws SQLException si no se puede conectar
     */
    public Connection conexion() throws SQLException {
        Connection activa = transaccion.get();
        if (activa != null && !activa.isClosed()) {
            return activa;
        }
        return abrir();
    }

    /**
     * Cierra una conexion solo si no forma parte de una transaccion activa.
     *
     * @param conexion conexion a liberar (puede ser nula)
     */
    public void cerrar(Connection conexion) {
        if (conexion == null) {
            return;
        }
        Connection activa = transaccion.get();
        if (conexion == activa) {
            return;
        }
        try {
            if (!conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException ex) {
            // Se ignora: cerrar una conexion no debe romper la operacion.
        }
    }

    /**
     * Indica si el hilo actual esta dentro de una transaccion.
     *
     * @return <code>true</code> si hay una transaccion activa
     */
    public boolean enTransaccion() {
        return transaccion.get() != null;
    }

    /**
     * Ejecuta un bloque de trabajo dentro de una transaccion: si el bloque
     * termina bien se hace <code>commit</code>; si lanza una excepcion se hace
     * <code>rollback</code>.
     *
     * @param trabajo bloque de codigo a ejecutar
     * @param <R>     tipo del resultado del bloque
     * @return el resultado devuelto por el bloque
     */
    public <R> R enTransaccion(Work<R> trabajo) {
        if (enTransaccion()) {
            // Ya hay una transaccion en curso: se reutiliza.
            try {
                return trabajo.ejecutar();
            } catch (SQLException ex) {
                throw traducir(ex, "Error dentro de la transaccion");
            }
        }
        Connection conexion = null;
        try {
            conexion = abrir();
            conexion.setAutoCommit(false);
            transaccion.set(conexion);
            R resultado = trabajo.ejecutar();
            conexion.commit();
            return resultado;
        } catch (SQLException ex) {
            revertir(conexion);
            throw traducir(ex, "No se pudo completar la transaccion");
        } catch (RuntimeException ex) {
            revertir(conexion);
            throw ex;
        } finally {
            transaccion.remove();
            if (conexion != null) {
                try {
                    conexion.setAutoCommit(true);
                    conexion.close();
                } catch (SQLException ex) {
                    // Se ignora.
                }
            }
        }
    }

    /**
     * Deshace los cambios de una transaccion sin propagar errores.
     *
     * @param conexion conexion de la transaccion
     */
    private void revertir(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.rollback();
        } catch (SQLException ex) {
            // Se ignora: el rollback es el ultimo intento.
        }
    }

    /**
     * Comprueba la conexion a la base de datos.
     *
     * @return la version del servidor MySQL/MariaDB
     */
    public String probarConexion() {
        Connection conexion = null;
        Statement sentencia = null;
        try {
            conexion = abrir();
            sentencia = conexion.createStatement();
            java.sql.ResultSet rs = sentencia.executeQuery("SELECT VERSION()");
            return rs.next() ? rs.getString(1) : "desconocida";
        } catch (SQLException ex) {
            throw traducir(ex, "No se pudo conectar a MySQL");
        } finally {
            if (sentencia != null) {
                try {
                    sentencia.close();
                } catch (SQLException ex) {
                    // Se ignora.
                }
            }
            if (conexion != null) {
                try {
                    conexion.close();
                } catch (SQLException ex) {
                    // Se ignora.
                }
            }
        }
    }

    /**
     * Traduce una {@link SQLException} a una excepcion de la aplicacion con un
     * mensaje claro para el usuario.
     *
     * @param ex      error original de JDBC
     * @param contexto mensaje de contexto de la operacion
     * @return la excepcion de la aplicacion
     */
    public static DataAccessException traducir(SQLException ex, String contexto) {
        String mensaje = contexto + ": " + ex.getMessage();
        if (ex.getSQLState() != null && ex.getSQLState().startsWith("23")) {
            mensaje = contexto + ": operacion rechazada por una regla de integridad de la base de datos "
                    + "(llave foranea o llave primaria duplicada).";
        } else if (ex.getSQLState() != null && ex.getSQLState().startsWith("08")) {
            mensaje = contexto + ": se perdio la conexion con MySQL.";
        } else if (ex.getErrorCode() == 1045) {
            mensaje = contexto + ": usuario o contrasena incorrectos.";
        }
        return new DataAccessException(mensaje, ex);
    }

    /**
     * Bloque de trabajo que se ejecuta dentro de una transaccion.
     *
     * @param <R> tipo del resultado
     */
    public interface Work<R> {

        /**
         * Ejecuta el trabajo transaccional.
         *
         * @return el resultado del trabajo
         * @throws SQLException si ocurre un error de base de datos
         */
        R ejecutar() throws SQLException;
    }
}
