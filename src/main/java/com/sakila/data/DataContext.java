package com.sakila.data;

import com.sakila.exceptions.DataAccessException;
import com.sakila.exceptions.EntityNotFoundException;
import com.sakila.exceptions.ValidationException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Padre abstracto e hibrido de todos los repositorios (DAO) del sistema.
 *
 * <p>Es <b>abstracto</b> porque no se puede instanciar y porque declara metodos
 * que los hijos deben completar. Es <b>hibrido</b> porque combina metodos
 * abstractos con metodos concretos que ya resuelven todo el trabajo:</p>
 *
 * <ul>
 *   <li><b>post</b>: inserta y recupera la llave autoincremental generada.</li>
 *   <li><b>put</b>: actualiza por llave primaria.</li>
 *   <li><b>get</b>: busca por llave, lista todo, limita filas o filtra con
 *       condiciones SQL seguras (metodos sobrecargados).</li>
 *   <li><b>delete</b>: elimina por llave primaria.</li>
 * </ul>
 *
 * <p>Los metodos de CRUD son <code>final</code>: los hijos <b>no pueden
 * reemplazarlos</b> (overrider) porque aqui se garantizan las reglas de la base
 * de datos: llave autoincremental, llave compuesta, validacion de llaves
 * foraneas, validacion de campos obligatorios, transacciones y traduccion de
 * errores de MySQL. Los hijos solo aportan su clase de entidad y consultas
 * propias de negocio.</p>
 *
 * @param <T> tipo de entidad administrada por este repositorio
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public abstract class DataContext<T> implements iDatapost<T> {

    /** Metadatos de la entidad (tabla, columnas, llaves). */
    private final EntityMeta<T> meta;

    /** Administrador de conexiones y transacciones. */
    private final Db db = Db.get();

    /**
     * Crea el repositorio generico para una entidad.
     *
     * @param tipo clase de la entidad (por ejemplo <code>Film.class</code>)
     */
    protected DataContext(Class<T> tipo) {
        this.meta = EntityMeta.de(tipo);
    }

    /**
     * Metadatos de la entidad administrada.
     *
     * @return los metadatos
     */
    protected final EntityMeta<T> getMeta() {
        return meta;
    }

    /**
     * Nombre de la tabla que administra este repositorio.
     *
     * @return el nombre de la tabla
     */
    public final String getTabla() {
        return meta.getTabla();
    }

    /**
     * Etiqueta visible de la entidad.
     *
     * @return la etiqueta de la entidad
     */
    public final String getEtiqueta() {
        return meta.getEtiqueta();
    }

    /**
     * Clase Java de la entidad administrada.
     *
     * @return la clase de la entidad
     */
    public final Class<T> getTipo() {
        return meta.getTipo();
    }

    /**
     * Inserta una entidad nueva. Si la llave es autoincremental, MySQL la
     * genera y el objeto se actualiza con ese valor.
     *
     * @param entidad objeto a insertar
     * @return la entidad con su llave primaria
     */
    @Override
    public final T post(T entidad) {
        if (entidad == null) {
            throw new ValidationException("La entidad no puede ser nula.");
        }
        validarObligatorios(entidad);
        validarReferencias(entidad);
        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet generadas = null;
        try {
            conexion = db.conexion();
            sentencia = conexion.prepareStatement(meta.sqlInsertar(), Statement.RETURN_GENERATED_KEYS);
            int indice = 1;
            for (FieldMeta campo : meta.getInsertables()) {
                campo.enlazar(sentencia, indice++, campo.leer(entidad));
            }
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new DataAccessException("No se pudo insertar el registro en " + meta.getTabla() + ".");
            }
            if (meta.tieneAutoincremento()) {
                generadas = sentencia.getGeneratedKeys();
                if (generadas.next()) {
                    meta.asignarLlaveGenerada(entidad, generadas.getLong(1));
                }
            }
            return recargar(entidad);
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al insertar en " + meta.getTabla());
        } finally {
            cerrar(generadas);
            cerrar(sentencia);
            db.cerrar(conexion);
        }
    }

    /**
     * Actualiza una entidad existente usando su llave primaria.
     *
     * @param entidad objeto con los valores nuevos
     * @return la entidad actualizada
     */
    @Override
    public final T put(T entidad) {
        if (entidad == null) {
            throw new ValidationException("La entidad no puede ser nula.");
        }
        if (meta.getActualizables().isEmpty()) {
            throw new ValidationException("La tabla " + meta.getTabla()
                    + " solo tiene columnas de llave (tabla de composicion); no hay campos que actualizar.");
        }
        validarObligatorios(entidad);
        validarReferencias(entidad);
        Connection conexion = null;
        PreparedStatement sentencia = null;
        try {
            conexion = db.conexion();
            sentencia = conexion.prepareStatement(meta.sqlActualizar());
            int indice = 1;
            for (FieldMeta campo : meta.getActualizables()) {
                campo.enlazar(sentencia, indice++, campo.leer(entidad));
            }
            for (FieldMeta campo : meta.getLlaves()) {
                campo.enlazar(sentencia, indice++, campo.leer(entidad));
            }
            int filas = sentencia.executeUpdate();
            if (filas == 0) {
                throw new EntityNotFoundException("No existe el registro " + describirLlave(entidad)
                        + " en la tabla " + meta.getTabla() + ".");
            }
            return recargar(entidad);
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al actualizar " + meta.getTabla());
        } finally {
            cerrar(sentencia);
            db.cerrar(conexion);
        }
    }

    /**
     * Busca una entidad por su llave primaria. Alias legible de
     * {@link #get(Object...)}.
     *
     * @param llaves valores de la llave primaria
     * @return la entidad encontrada
     */
    public final T getById(Object... llaves) {
        return get(llaves);
    }

    /**
     * Busca una entidad por su llave primaria (soporta llave compuesta).
     *
     * @param llaves valores de la llave primaria, en el orden de la tabla
     * @return la entidad encontrada
     */
    @Override
    public final T get(Object... llaves) {
        meta.validarCantidadLlaves(llaves);
        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet resultado = null;
        try {
            conexion = db.conexion();
            sentencia = conexion.prepareStatement(meta.sqlBuscarPorLlave());
            int indice = 1;
            for (Object llave : llaves) {
                enlazarParametro(sentencia, indice++, llave);
            }
            resultado = sentencia.executeQuery();
            if (!resultado.next()) {
                throw new EntityNotFoundException("No existe el registro " + describirLlave(llaves)
                        + " en la tabla " + meta.getTabla() + ".");
            }
            return mapear(resultado);
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al buscar en " + meta.getTabla());
        } finally {
            cerrar(resultado);
            cerrar(sentencia);
            db.cerrar(conexion);
        }
    }

    /**
     * Devuelve todos los registros de la tabla.
     *
     * @return la lista completa de entidades
     */
    @Override
    public final List<T> get() {
        return consultar("SELECT * FROM " + meta.getTabla(), new Object[0]);
    }

    /**
     * Devuelve las primeras filas de la tabla.
     *
     * @param limite cantidad maxima de filas
     * @return la lista de entidades
     */
    @Override
    public final List<T> getPrimeros(int limite) {
        if (limite <= 0) {
            return new ArrayList<T>();
        }
        return consultar("SELECT * FROM " + meta.getTabla() + " LIMIT " + limite, new Object[0]);
    }

    /**
     * Devuelve los registros que cumplen una condicion SQL segura.
     *
     * @param condicion  condicion con marcadores <code>?</code>
     * @param parametros valores de los marcadores
     * @return la lista de entidades
     */
    @Override
    public final List<T> get(String condicion, Object... parametros) {
        return consultar("SELECT * FROM " + meta.getTabla() + " WHERE " + condicion, parametros);
    }

    /**
     * Devuelve los registros que cumplen una condicion, ordenados.
     *
     * @param condicion condicion con marcadores <code>?</code>
     * @param orden     clausula de ordenamiento sin la palabra ORDER BY
     * @param parametros valores de los marcadores
     * @return la lista de entidades
     */
    public final List<T> getOrdenado(String condicion, String orden, Object... parametros) {
        return consultar("SELECT * FROM " + meta.getTabla() + " WHERE " + condicion + " ORDER BY " + orden,
                parametros);
    }

    /**
     * Elimina una entidad por su llave primaria.
     *
     * @param llaves valores de la llave primaria
     * @return <code>true</code> si se elimino el registro
     */
    @Override
    public final boolean delete(Object... llaves) {
        meta.validarCantidadLlaves(llaves);
        Connection conexion = null;
        PreparedStatement sentencia = null;
        try {
            conexion = db.conexion();
            sentencia = conexion.prepareStatement(meta.sqlEliminar());
            int indice = 1;
            for (Object llave : llaves) {
                enlazarParametro(sentencia, indice++, llave);
            }
            return sentencia.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al eliminar de " + meta.getTabla()
                    + " (verifique si existen registros relacionados)");
        } finally {
            cerrar(sentencia);
            db.cerrar(conexion);
        }
    }

    /**
     * Cuenta la cantidad de registros de la tabla.
     *
     * @return el total de filas
     */
    public final long contar() {
        return contar("1 = 1", new Object[0]);
    }

    /**
     * Cuenta los registros que cumplen una condicion.
     *
     * @param condicion  condicion SQL con marcadores
     * @param parametros valores de los marcadores
     * @return la cantidad de filas
     */
    public final long contar(String condicion, Object... parametros) {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet resultado = null;
        try {
            conexion = db.conexion();
            sentencia = conexion.prepareStatement("SELECT COUNT(*) FROM " + meta.getTabla() + " WHERE " + condicion);
            int indice = 1;
            for (Object parametro : parametros) {
                enlazarParametro(sentencia, indice++, parametro);
            }
            resultado = sentencia.executeQuery();
            return resultado.next() ? resultado.getLong(1) : 0L;
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al contar en " + meta.getTabla());
        } finally {
            cerrar(resultado);
            cerrar(sentencia);
            db.cerrar(conexion);
        }
    }

    /**
     * Indica si existe un registro con la llave primaria indicada.
     *
     * @param llaves valores de la llave primaria
     * @return <code>true</code> si el registro existe
     */
    public final boolean existe(Object... llaves) {
        try {
            return get(llaves) != null;
        } catch (EntityNotFoundException ex) {
            return false;
        }
    }

    /**
     * Busca los registros cuyo campo es igual a un valor. El nombre de la
     * columna se valida contra los metadatos para evitar inyeccion SQL.
     *
     * @param columna nombre de la columna (por ejemplo <code>store_id</code>)
     * @param valor   valor buscado
     * @return la lista de entidades encontradas
     */
    public final List<T> buscarPor(String columna, Object valor) {
        return consultar("SELECT * FROM " + meta.getTabla() + " WHERE " + validarColumna(columna) + " = ?",
                new Object[]{valor});
    }

    /**
     * Busca los registros cuyo campo de texto contiene una palabra
     * (<code>LIKE %texto%</code>). El nombre de la columna se valida contra los
     * metadatos para evitar inyeccion SQL.
     *
     * @param columna nombre de la columna
     * @param texto   texto buscado
     * @return la lista de entidades encontradas
     */
    public final List<T> buscarSimilar(String columna, String texto) {
        if (texto == null) {
            return new ArrayList<T>();
        }
        return consultar("SELECT * FROM " + meta.getTabla() + " WHERE " + validarColumna(columna) + " LIKE ?",
                new Object[]{"%" + texto.trim() + "%"});
    }

    /**
     * Devuelve la primera entidad que cumple una condicion.
     *
     * @param condicion  condicion SQL con marcadores
     * @param parametros valores de los marcadores
     * @return la entidad encontrada o <code>null</code> si no hay filas
     */
    public final T buscarPrimero(String condicion, Object... parametros) {
        List<T> lista = consultar("SELECT * FROM " + meta.getTabla() + " WHERE " + condicion + " LIMIT 1",
                parametros);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /**
     * Verifica que una columna exista en los metadatos de la entidad.
     *
     * @param columna nombre de la columna
     * @return el mismo nombre de columna si es valido
     */
    private String validarColumna(String columna) {
        for (FieldMeta campo : meta.getCampos()) {
            if (campo.getColumna().equals(columna)) {
                return columna;
            }
        }
        throw new IllegalArgumentException("La columna " + columna + " no pertenece a la tabla " + meta.getTabla() + ".");
    }

    /**
     * Ejecuta una consulta <code>SELECT</code> y convierte cada fila en una
     * entidad.
     *
     * @param sql        sentencia SQL completa
     * @param parametros valores de los marcadores
     * @return la lista de entidades
     */
    protected final List<T> consultar(String sql, Object... parametros) {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet resultado = null;
        List<T> lista = new ArrayList<T>();
        try {
            conexion = db.conexion();
            sentencia = conexion.prepareStatement(sql);
            int indice = 1;
            for (Object parametro : parametros) {
                enlazarParametro(sentencia, indice++, parametro);
            }
            resultado = sentencia.executeQuery();
            while (resultado.next()) {
                lista.add(mapear(resultado));
            }
            return lista;
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al consultar " + meta.getTabla());
        } finally {
            cerrar(resultado);
            cerrar(sentencia);
            db.cerrar(conexion);
        }
    }

    /**
     * Convierte la fila actual de un resultado JDBC en una entidad, usando los
     * metadatos y los nombres de columna.
     *
     * @param resultado resultado posicionado en la fila
     * @return la entidad construida
     * @throws SQLException si ocurre un error leyendo columnas
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    protected final T mapear(ResultSet resultado) throws SQLException {
        T entidad = meta.nuevaInstancia();
        ResultSetMetaData info = resultado.getMetaData();
        for (FieldMeta campo : meta.getCampos()) {
            int posicion = buscarColumna(info, campo.getColumna());
            if (posicion > 0) {
                Object bruto;
                Class<?> tipo = campo.getTipo();
                boolean esFecha = tipo == LocalDateTime.class || tipo == LocalDate.class;
                try {
                    bruto = esFecha ? resultado.getObject(posicion, (Class) tipo)
                            : resultado.getObject(posicion);
                } catch (SQLException ex) {
                    bruto = resultado.getObject(posicion);
                } catch (RuntimeException ex) {
                    bruto = resultado.getObject(posicion);
                }
                campo.escribir(entidad, campo.convertir(bruto));
            }
        }
        return entidad;
    }

    /**
     * Busca la posicion de una columna dentro del resultado, sin importar
     * mayusculas ni minusculas.
     *
     * @param info    metadatos del resultado
     * @param columna nombre de la columna
     * @return la posicion (1..n) o -1 si no existe
     * @throws SQLException si ocurre un error leyendo metadatos
     */
    private int buscarColumna(ResultSetMetaData info, String columna) throws SQLException {
        for (int i = 1; i <= info.getColumnCount(); i++) {
            if (info.getColumnLabel(i).equalsIgnoreCase(columna)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Valida que los campos obligatorios tengan valor antes de insertar o
     * actualizar.
     *
     * @param entidad entidad a validar
     */
    private void validarObligatorios(T entidad) {
        for (FieldMeta campo : meta.getCampos()) {
            if (campo.esObligatorio() && campo.esInsertable() && !campo.esAutoincremento()
                    && campo.leer(entidad) == null) {
                throw new ValidationException("El campo '" + campo.getEtiqueta() + "' es obligatorio.");
            }
        }
    }

    /**
     * Valida las llaves foraneas de la entidad: comprueba que cada valor
     * referenciado exista en su tabla padre. Esto respeta la composicion del
     * modelo antes de llegar a MySQL.
     *
     * @param entidad entidad a validar
     */
    private void validarReferencias(T entidad) {
        for (FieldMeta campo : meta.getCampos()) {
            if (campo.getReferencia().isEmpty()) {
                continue;
            }
            Object valor = campo.leer(entidad);
            if (valor == null) {
                continue;
            }
            String tablaPadre = campo.getReferencia();
            String columnaPadre = tablaPadre + "_id";
            if (!existeEn(tablaPadre, columnaPadre, valor)) {
                throw new ValidationException("El valor " + valor + " del campo '" + campo.getEtiqueta()
                        + "' no existe en la tabla " + tablaPadre + ".");
            }
        }
    }

    /**
     * Comprueba si un valor existe en una tabla y columna determinadas.
     *
     * @param tabla   tabla a consultar
     * @param columna columna llave
     * @param valor   valor buscado
     * @return <code>true</code> si existe
     */
    private boolean existeEn(String tabla, String columna, Object valor) {
        Connection conexion = null;
        PreparedStatement sentencia = null;
        ResultSet resultado = null;
        try {
            conexion = db.conexion();
            sentencia = conexion.prepareStatement("SELECT 1 FROM " + tabla + " WHERE " + columna + " = ? LIMIT 1");
            enlazarParametro(sentencia, 1, valor);
            resultado = sentencia.executeQuery();
            return resultado.next();
        } catch (SQLException ex) {
            throw Db.traducir(ex, "Error al validar la referencia a " + tabla);
        } finally {
            cerrar(resultado);
            cerrar(sentencia);
            db.cerrar(conexion);
        }
    }

    /**
     * Enlaza un parametro generico en una sentencia preparada.
     *
     * @param sentencia sentencia preparada
     * @param indice    posicion del marcador
     * @param valor     valor a enlazar
     * @throws SQLException si ocurre un error de JDBC
     */
    protected static void enlazarParametro(PreparedStatement sentencia, int indice, Object valor) throws SQLException {
        if (valor == null) {
            sentencia.setObject(indice, null);
        } else if (valor instanceof LocalDateTime) {
            sentencia.setTimestamp(indice, Timestamp.valueOf((LocalDateTime) valor));
        } else if (valor instanceof LocalDate) {
            sentencia.setDate(indice, java.sql.Date.valueOf((LocalDate) valor));
        } else if (valor instanceof Boolean) {
            sentencia.setBoolean(indice, (Boolean) valor);
        } else if (valor instanceof BigDecimal) {
            sentencia.setBigDecimal(indice, (BigDecimal) valor);
        } else {
            sentencia.setObject(indice, valor);
        }
    }

    /**
     * Vuelve a leer la entidad por su llave primaria despues de insertar o
     * actualizar, para reflejar los valores que genera la base de datos
     * (<code>AUTO_INCREMENT</code>, valores por defecto, <code>last_update</code>
     * y los triggers de sakila que ajustan fechas).
     *
     * @param entidad entidad recien guardada
     * @return la entidad con los valores reales de la base de datos
     */
    private T recargar(T entidad) {
        List<FieldMeta> llaves = meta.getLlaves();
        Object[] valores = new Object[llaves.size()];
        for (int i = 0; i < valores.length; i++) {
            valores[i] = llaves.get(i).leer(entidad);
            if (valores[i] == null) {
                return entidad;
            }
        }
        try {
            return get(valores);
        } catch (EntityNotFoundException ex) {
            return entidad;
        }
    }

    /**
     * Arma un texto legible con los valores de la llave primaria.
     *
     * @param llaves valores de la llave
     * @return descripcion de la llave
     */
    private String describirLlave(Object... llaves) {
        StringBuilder texto = new StringBuilder("(");
        for (int i = 0; i < llaves.length; i++) {
            if (i > 0) {
                texto.append(", ");
            }
            texto.append(meta.getLlaves().get(i).getColumna()).append('=').append(llaves[i]);
        }
        return texto.append(')').toString();
    }

    /**
     * Arma un texto legible con la llave primaria de una entidad.
     *
     * @param entidad entidad de la que se toma la llave
     * @return descripcion de la llave
     */
    private String describirLlave(T entidad) {
        Object[] valores = new Object[meta.getLlaves().size()];
        for (int i = 0; i < valores.length; i++) {
            valores[i] = meta.getLlaves().get(i).leer(entidad);
        }
        return describirLlave(valores);
    }

    /**
     * Convierte la entidad en un mapa de etiqueta &rarr; valor para mostrarla.
     *
     * @param entidad entidad a describir
     * @return el mapa de columnas visibles
     */
    public final Map<String, String> comoMapa(T entidad) {
        return meta.comoMapa(entidad);
    }

    /**
     * Cierra un recurso JDBC sin propagar errores.
     *
     * @param recurso recurso a cerrar (puede ser nulo)
     */
    protected static void cerrar(AutoCloseable recurso) {
        if (recurso == null) {
            return;
        }
        try {
            recurso.close();
        } catch (Exception ex) {
            // Se ignora: cerrar recursos no debe romper la operacion.
        }
    }
}
