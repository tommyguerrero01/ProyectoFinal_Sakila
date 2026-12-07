package com.sakila.data;

import com.sakila.data.annotations.Column;
import com.sakila.util.Formats;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
/**
 * Metadatos de un campo del modelo: guarda la relacion entre el atributo Java
 * (obtenido por reflexion) y la columna de MySQL, ademas de las reglas de
 * validacion y de presentacion.
 *
 * <p>Concentra las conversiones entre los tipos de Java y los tipos JDBC, de
 * modo que las clases DAO no repitan ese codigo.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class FieldMeta {

    /** Formato aceptado al convertir textos a fecha y hora. */
    private static final DateTimeFormatter FMT_TEXTO_HORA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Atributo Java mapeado. */
    private final Field campo;

    /** Nombre de la columna en MySQL. */
    private final String columna;

    /** Etiqueta visible para el usuario. */
    private final String etiqueta;

    /** Tabla padre cuando la columna es llave foranea. */
    private final String referencia;

    /** Nombre del patron de validacion (EMAIL, FECHA, ...). */
    private final String patron;

    /** Indica si el campo es parte de la llave primaria. */
    private final boolean llave;

    /** Indica si la columna es autoincremental. */
    private final boolean autoincremento;

    /** Indica si el campo se pide en los formularios. */
    private final boolean formulario;

    /** Indica si el campo se envia en el INSERT. */
    private final boolean insertable;

    /** Indica si el campo se envia en el UPDATE. */
    private final boolean actualizable;

    /** Indica si el valor del campo es obligatorio (NOT NULL). */
    private final boolean obligatorio;

    /** Longitud maxima del texto (0 si no aplica). */
    private final int longitud;

    /** Orden del campo en listados y formularios. */
    private final int orden;

    /** Tipo de datos Java del atributo. */
    private final Class<?> tipo;

    /**
     * Construye los metadatos de un campo a partir de su anotacion
     * {@link Column}.
     *
     * @param campo      atributo de la clase del modelo
     * @param anotacion  anotacion de la columna
     */
    FieldMeta(Field campo, Column anotacion) {
        campo.setAccessible(true);
        this.campo = campo;
        this.columna = anotacion.nombre();
        this.etiqueta = anotacion.etiqueta().isEmpty() ? anotacion.nombre() : anotacion.etiqueta();
        this.referencia = anotacion.referencia();
        this.patron = anotacion.patron();
        this.llave = anotacion.llave();
        this.autoincremento = anotacion.autoincremento();
        this.formulario = anotacion.formulario();
        this.insertable = anotacion.insertable();
        this.actualizable = anotacion.actualizable();
        this.obligatorio = anotacion.obligatorio();
        this.longitud = anotacion.longitud();
        this.orden = anotacion.orden();
        this.tipo = campo.getType();
    }

    /**
     * Lee el valor del atributo en una entidad.
     *
     * @param entidad objeto del modelo
     * @return el valor del campo
     */
    public Object leer(Object entidad) {
        try {
            return campo.get(entidad);
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException("No se pudo leer el campo " + campo.getName(), ex);
        }
    }

    /**
     * Escribe el valor de un atributo en una entidad.
     *
     * @param entidad objeto del modelo
     * @param valor   valor a asignar
     */
    public void escribir(Object entidad, Object valor) {
        try {
            campo.set(entidad, valor);
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException("No se pudo escribir el campo " + campo.getName(), ex);
        }
    }

    /**
     * Convierte un valor leido del {@link java.sql.ResultSet} al tipo Java del
     * atributo.
     *
     * @param bruto valor devuelto por JDBC
     * @return el valor convertido al tipo del campo
     */
    public Object convertir(Object bruto) {
        if (bruto == null) {
            return null;
        }
        if (tipo == LocalDateTime.class && bruto instanceof LocalDateTime) {
            return bruto;
        }
        if (tipo == LocalDate.class && bruto instanceof LocalDate) {
            return bruto;
        }
        if (tipo == String.class) {
            return bruto.toString();
        }
        if (tipo == byte[].class) {
            return bruto instanceof byte[] ? bruto : null;
        }
        if (tipo == BigDecimal.class) {
            return bruto instanceof BigDecimal ? bruto : new BigDecimal(bruto.toString().trim());
        }
        if (tipo == Boolean.class) {
            if (bruto instanceof Boolean) {
                return bruto;
            }
            if (bruto instanceof Number) {
                return ((Number) bruto).intValue() != 0;
            }
            String texto = bruto.toString().trim();
            return "1".equals(texto) || "true".equalsIgnoreCase(texto) || "t".equalsIgnoreCase(texto);
        }
        if (tipo == Integer.class) {
            return (int) comoNumero(bruto);
        }
        if (tipo == Long.class) {
            return comoNumero(bruto);
        }
        if (tipo == Short.class) {
            return (short) comoNumero(bruto);
        }
        if (tipo == Double.class) {
            return (double) comoNumero(bruto);
        }
        if (tipo == LocalDateTime.class) {
            return comoFechaHora(bruto);
        }
        if (tipo == LocalDate.class) {
            if (bruto instanceof java.sql.Date) {
                return ((java.sql.Date) bruto).toLocalDate();
            }
            if (bruto instanceof Timestamp) {
                return ((Timestamp) bruto).toLocalDateTime().toLocalDate();
            }
            return LocalDate.parse(bruto.toString().trim());
        }
        return bruto.toString();
    }

    /**
     * Convierte un valor cualquiera a numero entero largo.
     *
     * @param bruto valor de entrada
     * @return el valor numerico
     */
    private long comoNumero(Object bruto) {
        if (bruto instanceof Number) {
            return ((Number) bruto).longValue();
        }
        if (bruto instanceof java.sql.Date) {
            return ((java.sql.Date) bruto).toLocalDate().getYear();
        }
        if (bruto instanceof java.util.Date) {
            return new java.sql.Date(((java.util.Date) bruto).getTime()).toLocalDate().getYear();
        }
        return Long.parseLong(bruto.toString().trim());
    }

    /**
     * Convierte un valor cualquiera a {@link LocalDateTime}.
     *
     * @param bruto valor de entrada
     * @return la fecha y hora convertida
     */
    private LocalDateTime comoFechaHora(Object bruto) {
        if (bruto instanceof Timestamp) {
            return ((Timestamp) bruto).toLocalDateTime();
        }
        if (bruto instanceof java.sql.Date) {
            return ((java.sql.Date) bruto).toLocalDate().atStartOfDay();
        }
        if (bruto instanceof java.util.Date) {
            return new Timestamp(((java.util.Date) bruto).getTime()).toLocalDateTime();
        }
        String texto = bruto.toString().trim().replace('T', ' ');
        if (texto.length() <= 10) {
            return LocalDate.parse(texto).atStartOfDay();
        }
        if (texto.length() == 16) {
            texto = texto + ":00";
        }
        return LocalDateTime.parse(texto.substring(0, Math.min(19, texto.length())), FMT_TEXTO_HORA);
    }

    /**
     * Enlaza el valor del campo en una sentencia preparada, convirtiendolo al
     * tipo JDBC que corresponde.
     *
     * @param sentencia sentencia preparada
     * @param indice    posicion del marcador <code>?</code> (empieza en 1)
     * @param valor     valor a enlazar
     * @throws SQLException si ocurre un error de JDBC
     */
    public void enlazar(PreparedStatement sentencia, int indice, Object valor) throws SQLException {
        if (valor == null) {
            sentencia.setObject(indice, null);
        } else if (valor instanceof LocalDateTime) {
            // Se envia como valor de calendario (sin zona horaria) para que
            // MySQL guarde exactamente la fecha y hora capturada.
            sentencia.setObject(indice, valor);
        } else if (valor instanceof LocalDate) {
            sentencia.setObject(indice, valor);
        } else if (valor instanceof byte[]) {
            sentencia.setBytes(indice, (byte[]) valor);
        } else if (valor instanceof Boolean) {
            sentencia.setBoolean(indice, (Boolean) valor);
        } else if (valor instanceof BigDecimal) {
            sentencia.setBigDecimal(indice, (BigDecimal) valor);
        } else {
            sentencia.setObject(indice, valor);
        }
    }

    /**
     * Convierte el valor de un campo a texto para mostrarlo en la consola.
     *
     * @param entidad objeto del modelo
     * @return el valor formateado como texto
     */
    public String formatear(Object entidad) {
        Object valor = leer(entidad);
        if (valor == null) {
            return "-";
        }
        if (valor instanceof LocalDateTime) {
            return Formats.fechaHora((LocalDateTime) valor);
        }
        if (valor instanceof LocalDate) {
            return Formats.fecha((LocalDate) valor);
        }
        if (valor instanceof BigDecimal) {
            return Formats.dinero((BigDecimal) valor);
        }
        if (valor instanceof Boolean) {
            return ((Boolean) valor) ? "Si" : "No";
        }
        if (valor instanceof byte[]) {
            return "(binario " + ((byte[]) valor).length + " bytes)";
        }
        return valor.toString();
    }

    /**
     * Nombre de la columna en MySQL.
     *
     * @return el nombre de la columna
     */
    public String getColumna() {
        return columna;
    }

    /**
     * Etiqueta visible del campo.
     *
     * @return la etiqueta del campo
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Tabla padre referenciada por la llave foranea.
     *
     * @return el nombre de la tabla padre o cadena vacia
     */
    public String getReferencia() {
        return referencia;
    }

    /**
     * Patron de validacion asociado al campo.
     *
     * @return el nombre del patron o cadena vacia
     */
    public String getPatron() {
        return patron;
    }

    /**
     * Indica si el campo es parte de la llave primaria.
     *
     * @return <code>true</code> si es llave
     */
    public boolean esLlave() {
        return llave;
    }

    /**
     * Indica si la columna es autoincremental.
     *
     * @return <code>true</code> si es autoincremental
     */
    public boolean esAutoincremento() {
        return autoincremento;
    }

    /**
     * Indica si el campo se pide en los formularios.
     *
     * @return <code>true</code> si aparece en formularios
     */
    public boolean esFormulario() {
        return formulario;
    }

    /**
     * Indica si el campo se envia en el INSERT.
     *
     * @return <code>true</code> si es insertable
     */
    public boolean esInsertable() {
        return insertable;
    }

    /**
     * Indica si el campo se envia en el UPDATE.
     *
     * @return <code>true</code> si es actualizable
     */
    public boolean esActualizable() {
        return actualizable;
    }

    /**
     * Indica si el valor del campo es obligatorio (columna NOT NULL).
     *
     * @return <code>true</code> si el valor es obligatorio
     */
    public boolean esObligatorio() {
        return obligatorio;
    }

    /**
     * Longitud maxima del texto del campo.
     *
     * @return la longitud maxima o 0
     */
    public int getLongitud() {
        return longitud;
    }

    /**
     * Orden del campo en formularios y listados.
     *
     * @return el orden del campo
     */
    public int getOrden() {
        return orden;
    }

    /**
     * Tipo Java del atributo.
     *
     * @return la clase del atributo
     */
    public Class<?> getTipo() {
        return tipo;
    }
}
