package com.sakila.views;

import com.sakila.data.Catalogos;
import com.sakila.data.DataContext;
import com.sakila.data.EntityMeta;
import com.sakila.data.FieldMeta;
import com.sakila.util.Validators;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * Formulario generico de consola. Recorre por reflexion los campos anotados de
 * la entidad y pide cada dato con su etiqueta, su tipo y su expresion regular
 * de validacion.
 *
 * <p>Al editar, mostrar el valor actual entre corchetes y dejar el campo en
 * blanco conserva el valor anterior. Al crear, los campos obligatorios no
 * admiten blanco.</p>
 *
 * @param <T> tipo de entidad que se captura
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class EntityForm<T> {

    /** Repositorio de la entidad (para conocer sus metadatos). */
    private final DataContext<T> dao;

    /** Metadatos de la entidad. */
    private final EntityMeta<T> meta;

    /**
     * Crea el formulario para una entidad.
     *
     * @param dao repositorio de la entidad
     */
    public EntityForm(DataContext<T> dao) {
        this.dao = dao;
        this.meta = EntityMeta.de(dao.getTipo());
    }

    /**
     * Pide los datos de una entidad nueva.
     *
     * @return la entidad con los valores capturados
     */
    public T crear() {
        T entidad = meta.nuevaInstancia();
        System.out.println();
        System.out.println("--- Nuevo registro de " + meta.getEtiqueta() + " ---");
        capturar(entidad, true);
        return entidad;
    }

    /**
     * Pide los datos de una entidad existente.
     *
     * @param entidad entidad a modificar
     * @return la entidad con los valores capturados
     */
    public T editar(T entidad) {
        System.out.println();
        System.out.println("--- Editar registro de " + meta.getEtiqueta() + " ---");
        System.out.println("(deje un campo en blanco para conservar el valor actual)");
        capturar(entidad, false);
        return entidad;
    }

    /**
     * Recorre los campos del formulario y asigna los valores capturados.
     *
     * @param entidad entidad que se esta llenando
     * @param esNuevo indica si es un registro nuevo
     */
    private void capturar(T entidad, boolean esNuevo) {
        for (FieldMeta campo : meta.getFormulario()) {
            System.out.println();
            System.out.println("[" + campo.getEtiqueta() + "]");
            if (!campo.getReferencia().isEmpty()) {
                System.out.println("  Tablas relacionadas: " + Catalogos.opciones(campo.getReferencia()));
            }
            Object actual = campo.leer(entidad);
            Object valor = pedir(campo, actual, esNuevo);
            campo.escribir(entidad, valor);
        }
    }

    /**
     * Pide un campo y devuelve el valor convertido a su tipo Java.
     *
     * @param campo    metadatos del campo
     * @param actual   valor actual
     * @param esNuevo  indica si es un registro nuevo
     * @return el valor capturado
     */
    private Object pedir(FieldMeta campo, Object actual, boolean esNuevo) {
        boolean obligatorio = esNuevo && campo.esObligatorio();
        Class<?> tipo = campo.getTipo();
        String etiqueta = campo.getEtiqueta();

        if (tipo == String.class) {
            String patron = campo.getPatron();
            String textoActual = actual == null ? null : actual.toString();
            if ("MONEDA".equals(patron)) {
                return ConsoleInput.leerDecimal(etiqueta, actual == null ? null : new BigDecimal(textoActual));
            }
            if ("FECHA_HORA".equals(patron)) {
                return ConsoleInput.leerFechaHora(etiqueta, (LocalDateTime) actual, !obligatorio);
            }
            if ("FECHA".equals(patron)) {
                String valor = ConsoleInput.leerValidado(etiqueta, Validators.FECHA, textoActual,
                        !obligatorio, "Fecha invalida. Use aaaa-MM-dd (ejemplo: 2020-05-10).");
                return valor;
            }
            Pattern patronJava = patron(patron);
            if (patronJava != null) {
                return ConsoleInput.leerValidado(etiqueta, patronJava, textoActual, !obligatorio,
                        "El valor no cumple el formato esperado (" + patron + ").");
            }
            return pedirTexto(etiqueta, textoActual, obligatorio);
        }
        if (tipo == Integer.class) {
            Integer valor = ConsoleInput.leerEntero(etiqueta, (Integer) actual);
            while (esNuevo && obligatorio && valor == null) {
                System.out.println("  [X] Este dato es obligatorio.");
                valor = ConsoleInput.leerEntero(etiqueta, null);
            }
            return valor;
        }
        if (tipo == Long.class) {
            Integer valor = ConsoleInput.leerEntero(etiqueta, actual == null ? null : ((Long) actual).intValue());
            return valor == null ? null : Long.valueOf(valor.longValue());
        }
        if (tipo == BigDecimal.class) {
            BigDecimal valor = ConsoleInput.leerDecimal(etiqueta, (BigDecimal) actual);
            while (esNuevo && obligatorio && valor == null) {
                System.out.println("  [X] Este dato es obligatorio.");
                valor = ConsoleInput.leerDecimal(etiqueta, null);
            }
            return valor;
        }
        if (tipo == Boolean.class) {
            return ConsoleInput.leerBooleano(etiqueta, (Boolean) actual);
        }
        if (tipo == LocalDateTime.class) {
            return ConsoleInput.leerFechaHora(etiqueta, (LocalDateTime) actual, !obligatorio);
        }
        if (tipo == java.time.LocalDate.class) {
            String textoActual = actual == null ? null : actual.toString();
            String valor = ConsoleInput.leerValidado(etiqueta, Validators.FECHA, textoActual, !obligatorio,
                    "Fecha invalida. Use aaaa-MM-dd.");
            return valor == null ? null : java.time.LocalDate.parse(valor);
        }
        return null;
    }

    /**
     * Pide un texto simple respetando la longitud maxima de la columna.
     *
     * @param etiqueta    etiqueta del campo
     * @param actual      valor actual
     * @param obligatorio indica si el dato es obligatorio
     * @return el texto capturado
     */
    private String pedirTexto(String etiqueta, String actual, boolean obligatorio) {
        while (true) {
            String valor;
            if (obligatorio) {
                valor = ConsoleInput.leerObligatorio(etiqueta);
            } else {
                valor = ConsoleInput.leer(etiqueta + (actual == null ? "" : " [" + actual + "]"));
                if (valor.isEmpty()) {
                    return actual;
                }
            }
            if (valor != null && valor.isEmpty() && actual != null) {
                return actual;
            }
            return valor;
        }
    }

    /**
     * Traduce el nombre del patron de la anotacion a la expresion regular.
     *
     * @param nombre nombre del patron (EMAIL, TELEFONO, ...)
     * @return la expresion compilada o <code>null</code> si no aplica
     */
    private static Pattern patron(String nombre) {
        if ("EMAIL".equals(nombre)) {
            return Validators.EMAIL;
        }
        if ("TELEFONO".equals(nombre)) {
            return Validators.TELEFONO;
        }
        if ("CODIGO_POSTAL".equals(nombre)) {
            return Validators.CODIGO_POSTAL;
        }
        if ("NOMBRE".equals(nombre)) {
            return Validators.NOMBRE;
        }
        if ("TITULO".equals(nombre)) {
            return Validators.TITULO;
        }
        if ("USERNAME".equals(nombre)) {
            return Validators.USERNAME;
        }
        if ("CEDULA".equals(nombre)) {
            return Validators.CEDULA;
        }
        if ("SSN".equals(nombre)) {
            return Validators.SSN;
        }
        return null;
    }
}
