package com.sakila.data;

import com.sakila.data.annotations.Column;
import com.sakila.data.annotations.Table;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Metadatos completos de una entidad del modelo (una tabla de sakila). Se
 * construyen una sola vez por clase, por reflexion, y se guardan en cache para
 * que el ORM sea rapido.
 *
 * <p>A partir de estos metadatos {@link DataContext} arma las sentencias SQL,
 * convierte los resultados y valida las reglas de la base de datos sin codigo
 * repetido en cada DAO.</p>
 *
 * @param <T> tipo de la entidad
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class EntityMeta<T> {

    /** Cache de metadatos por clase de entidad. */
    private static final Map<Class<?>, EntityMeta<?>> CACHE = new ConcurrentHashMap<Class<?>, EntityMeta<?>>();

    /** Clase de la entidad. */
    private final Class<T> tipo;

    /** Nombre de la tabla en MySQL. */
    private final String tabla;

    /** Etiqueta visible de la entidad. */
    private final String etiqueta;

    /** Todos los campos, ordenados. */
    private final List<FieldMeta> campos;

    /** Campos que forman la llave primaria. */
    private final List<FieldMeta> llaves;

    /** Campos que se envian en el INSERT. */
    private final List<FieldMeta> insertables;

    /** Campos que se envian en el UPDATE. */
    private final List<FieldMeta> actualizables;

    /** Campos que se piden en los formularios. */
    private final List<FieldMeta> formulario;

    /**
     * Construye los metadatos leyendo las anotaciones de la clase.
     *
     * @param clase clase de la entidad
     */
    private EntityMeta(Class<T> clase) {
        this.tipo = clase;
        Table tablaAnotacion = clase.getAnnotation(Table.class);
        if (tablaAnotacion == null) {
            throw new IllegalStateException("La clase " + clase.getName() + " no tiene la anotacion @Table.");
        }
        this.tabla = tablaAnotacion.nombre();
        this.etiqueta = tablaAnotacion.etiqueta().isEmpty() ? clase.getSimpleName() : tablaAnotacion.etiqueta();

        List<FieldMeta> todos = new ArrayList<FieldMeta>();
        for (Field campo : clase.getDeclaredFields()) {
            Column anotacion = campo.getAnnotation(Column.class);
            if (anotacion != null) {
                todos.add(new FieldMeta(campo, anotacion));
            }
        }
        Collections.sort(todos, new Comparator<FieldMeta>() {
            @Override
            public int compare(FieldMeta a, FieldMeta b) {
                return Integer.compare(a.getOrden(), b.getOrden());
            }
        });
        this.campos = Collections.unmodifiableList(todos);

        List<FieldMeta> llavesTemp = new ArrayList<FieldMeta>();
        List<FieldMeta> insertablesTemp = new ArrayList<FieldMeta>();
        List<FieldMeta> actualizablesTemp = new ArrayList<FieldMeta>();
        List<FieldMeta> formularioTemp = new ArrayList<FieldMeta>();
        for (FieldMeta campo : campos) {
            if (campo.esLlave()) {
                llavesTemp.add(campo);
            }
            if (campo.esInsertable() && !campo.esAutoincremento()) {
                insertablesTemp.add(campo);
            }
            if (campo.esActualizable() && !campo.esLlave() && !campo.esAutoincremento()) {
                actualizablesTemp.add(campo);
            }
            if (campo.esFormulario()) {
                formularioTemp.add(campo);
            }
        }
        this.llaves = Collections.unmodifiableList(llavesTemp);
        this.insertables = Collections.unmodifiableList(insertablesTemp);
        this.actualizables = Collections.unmodifiableList(actualizablesTemp);
        this.formulario = Collections.unmodifiableList(formularioTemp);
        if (llaves.isEmpty()) {
            throw new IllegalStateException("La entidad " + clase.getSimpleName() + " no define llave primaria.");
        }
    }

    /**
     * Obtiene (o construye y guarda en cache) los metadatos de una clase.
     *
     * @param clase clase de la entidad
     * @param <T>   tipo de la entidad
     * @return los metadatos de la entidad
     */
    @SuppressWarnings("unchecked")
    public static <T> EntityMeta<T> de(Class<T> clase) {
        EntityMeta<?> meta = CACHE.get(clase);
        if (meta == null) {
            meta = new EntityMeta<T>(clase);
            CACHE.put(clase, meta);
        }
        return (EntityMeta<T>) meta;
    }

    /**
     * Crea una instancia nueva de la entidad usando el constructor sin
     * argumentos.
     *
     * @return la instancia creada
     */
    public T nuevaInstancia() {
        try {
            return tipo.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("La entidad " + tipo.getSimpleName()
                    + " necesita un constructor publico sin argumentos.", ex);
        }
    }

    /**
     * Nombre de la tabla en MySQL.
     *
     * @return el nombre de la tabla
     */
    public String getTabla() {
        return tabla;
    }

    /**
     * Clase Java de la entidad.
     *
     * @return la clase de la entidad
     */
    public Class<T> getTipo() {
        return tipo;
    }

    /**
     * Etiqueta visible de la entidad.
     *
     * @return la etiqueta de la entidad
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Todos los campos de la entidad.
     *
     * @return la lista de campos
     */
    public List<FieldMeta> getCampos() {
        return campos;
    }

    /**
     * Campos que forman la llave primaria.
     *
     * @return la lista de llaves
     */
    public List<FieldMeta> getLlaves() {
        return llaves;
    }

    /**
     * Campos que se envian en el INSERT.
     *
     * @return la lista de campos insertables
     */
    public List<FieldMeta> getInsertables() {
        return insertables;
    }

    /**
     * Campos que se envian en el UPDATE.
     *
     * @return la lista de campos actualizables
     */
    public List<FieldMeta> getActualizables() {
        return actualizables;
    }

    /**
     * Campos que se piden en los formularios de consola.
     *
     * @return la lista de campos del formulario
     */
    public List<FieldMeta> getFormulario() {
        return formulario;
    }

    /**
     * Indica si la llave primaria esta formada por dos o mas columnas (tablas
     * de composicion como film_actor).
     *
     * @return <code>true</code> si la llave es compuesta
     */
    public boolean esLlaveCompuesta() {
        return llaves.size() > 1;
    }

    /**
     * Indica si la tabla tiene una llave primaria autoincremental.
     *
     * @return <code>true</code> si hay AUTO_INCREMENT
     */
    public boolean tieneAutoincremento() {
        for (FieldMeta campo : llaves) {
            if (campo.esAutoincremento()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Construye la sentencia <code>INSERT</code> generica de la entidad.
     *
     * @return la sentencia SQL con marcadores
     */
    public String sqlInsertar() {
        StringBuilder columnas = new StringBuilder();
        StringBuilder valores = new StringBuilder();
        for (FieldMeta campo : insertables) {
            if (columnas.length() > 0) {
                columnas.append(", ");
                valores.append(", ");
            }
            columnas.append(campo.getColumna());
            valores.append('?');
        }
        return "INSERT INTO " + tabla + " (" + columnas + ") VALUES (" + valores + ")";
    }

    /**
     * Construye la sentencia <code>UPDATE</code> generica de la entidad.
     *
     * @return la sentencia SQL con marcadores
     */
    public String sqlActualizar() {
        StringBuilder asignaciones = new StringBuilder();
        for (FieldMeta campo : actualizables) {
            if (asignaciones.length() > 0) {
                asignaciones.append(", ");
            }
            asignaciones.append(campo.getColumna()).append(" = ?");
        }
        return "UPDATE " + tabla + " SET " + asignaciones + " WHERE " + condicionLlave();
    }

    /**
     * Construye la condicion <code>WHERE</code> que identifica un registro por
     * su llave primaria.
     *
     * @return la condicion con marcadores (por ejemplo <code>film_id = ?</code>)
     */
    public String condicionLlave() {
        StringBuilder condicion = new StringBuilder();
        for (FieldMeta campo : llaves) {
            if (condicion.length() > 0) {
                condicion.append(" AND ");
            }
            condicion.append(campo.getColumna()).append(" = ?");
        }
        return condicion.toString();
    }

    /**
     * Sentencia que selecciona un registro por su llave primaria.
     *
     * @return la sentencia SQL
     */
    public String sqlBuscarPorLlave() {
        return "SELECT * FROM " + tabla + " WHERE " + condicionLlave();
    }

    /**
     * Sentencia que elimina un registro por su llave primaria.
     *
     * @return la sentencia SQL
     */
    public String sqlEliminar() {
        return "DELETE FROM " + tabla + " WHERE " + condicionLlave();
    }

    /**
     * Comprueba que la cantidad de valores recibidos coincida con la cantidad
     * de columnas de la llave primaria.
     *
     * @param llaves valores de la llave
     */
    public void validarCantidadLlaves(Object... llaves) {
        if (llaves == null || llaves.length != this.llaves.size()) {
            throw new IllegalArgumentException("La entidad " + tipo.getSimpleName() + " espera "
                    + this.llaves.size() + " valor(es) de llave primaria.");
        }
    }

    /**
     * Asigna el valor generado por MySQL a la llave autoincremental.
     *
     * @param entidad objeto del modelo
     * @param valor   valor generado
     */
    public void asignarLlaveGenerada(T entidad, long valor) {
        for (FieldMeta campo : llaves) {
            if (campo.esAutoincremento()) {
                if (campo.getTipo() == Long.class) {
                    campo.escribir(entidad, valor);
                } else {
                    campo.escribir(entidad, (int) valor);
                }
                return;
            }
        }
    }

    /**
     * Convierte la entidad en un mapa etiqueta &rarr; valor formateado. Se usa
     * para imprimir listados y para exportar reportes.
     *
     * @param entidad objeto del modelo
     * @return el mapa ordenado de columnas visibles
     */
    public Map<String, String> comoMapa(T entidad) {
        Map<String, String> fila = new LinkedHashMap<String, String>();
        for (FieldMeta campo : campos) {
            if (campo.esFormulario()) {
                fila.put(campo.getEtiqueta(), campo.formatear(entidad));
            }
        }
        return fila;
    }

    /**
     * Devuelve los primeros campos utiles para una tabla de consola.
     *
     * @param maximo cantidad maxima de campos
     * @return la lista de campos para el listado
     */
    public List<FieldMeta> camposParaListado(int maximo) {
        List<FieldMeta> seleccion = new ArrayList<FieldMeta>();
        for (FieldMeta llave : llaves) {
            if (seleccion.size() < maximo) {
                seleccion.add(llave);
            }
        }
        for (FieldMeta campo : campos) {
            if (campo.esFormulario() && !campo.esLlave() && seleccion.size() < maximo) {
                seleccion.add(campo);
            }
        }
        return seleccion;
    }

    /**
     * Nombre simple de la entidad (nombre de la clase).
     *
     * @return el nombre de la clase
     */
    public String getNombreClase() {
        return tipo.getSimpleName();
    }
}
