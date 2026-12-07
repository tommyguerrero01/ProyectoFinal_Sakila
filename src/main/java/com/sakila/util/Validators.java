package com.sakila.util;

import com.sakila.exceptions.ValidationException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validador central del sistema. Agrupa las expresiones regulares que se usan
 * para validar los datos capturados por consola (fechas, telefonos, correos,
 * codigos postales, cedulas, SSN, montos de dinero, etc.) y los metodos que
 * aplican dichas reglas.
 *
 * <p>Todos los patrones son constantes compiladas una sola vez
 * ({@link Pattern}) para que la validacion sea rapida.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 * @since 2020-05-10
 */
public final class Validators {

    /** Patron de fecha ISO simple: <code>aaaa-MM-dd</code>. */
    public static final Pattern FECHA =
            Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])$");

    /** Patron de fecha con hora: <code>aaaa-MM-dd HH:mm</code>. */
    public static final Pattern FECHA_HORA =
            Pattern.compile("^\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])[ T]([01]\\d|2[0-3]):[0-5]\\d(:[0-5]\\d)?$");

    /** Telefono en formato internacional o local (admite +, espacios, guiones y parentesis). */
    public static final Pattern TELEFONO =
            Pattern.compile("^\\+?[0-9][0-9 ()\\-.\\/]{5,19}$");

    /** Telefono de Republica Dominicana (809, 829 u 849). */
    public static final Pattern TELEFONO_RD =
            Pattern.compile("^(\\+?1[\\s\\-.]?)?\\(?(809|829|849)\\)?[\\s\\-.]?\\d{3}[\\s\\-.]?\\d{4}$");

    /** Correo electronico. */
    public static final Pattern EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");

    /** Codigo postal de 5 digitos (formato de EE.UU. / RD). */
    public static final Pattern CODIGO_POSTAL =
            Pattern.compile("^\\d{5}(-\\d{4})?$");

    /** Cedula de Republica Dominicana: 000-0000000-0 (los guiones son opcionales). */
    public static final Pattern CEDULA =
            Pattern.compile("^\\d{3}-?\\d{7}-?\\d$");

    /** Numero de Seguro Social de EE.UU.: 000-00-0000. */
    public static final Pattern SSN =
            Pattern.compile("^\\d{3}-\\d{2}-\\d{4}$");

    /** Cedula dominicana o SSN (para un campo de documento generico). */
    public static final Pattern CEDULA_O_SSN =
            Pattern.compile("^(\\d{3}-?\\d{7}-?\\d|\\d{3}-\\d{2}-\\d{4})$");

    /** Monto de dinero con hasta dos decimales. */
    public static final Pattern MONEDA =
            Pattern.compile("^\\d{1,8}(\\.\\d{1,2})?$");

    /** Nombre o apellido: letras, espacios, apostrofes y guiones. */
    public static final Pattern NOMBRE =
            Pattern.compile("^[\\p{L}][\\p{L} .'\\-]{0,44}$");

    /** Titulo de pelicula: admite letras, numeros y signos comunes. */
    public static final Pattern TITULO =
            Pattern.compile("^[\\p{L}0-9][\\p{L}0-9 .,:'\"!?&()\\-/]{0,127}$");

    /** Nombre de usuario (username): 4 a 16 letras, numeros o guion bajo. */
    public static final Pattern USERNAME =
            Pattern.compile("^[A-Za-z0-9_]{4,16}$");

    /** Formato de fecha usado al mostrar y capturar datos. */
    public static final DateTimeFormatter FMT_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /** Formato de fecha y hora usado al mostrar y capturar datos. */
    public static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Constructor privado: clase de utilidades, no se instancia. */
    private Validators() {
        // Clase utilitaria.
    }

    /**
     * Comprueba si un texto cumple un patron dado.
     *
     * @param patron expresion regular compilada
     * @param valor  texto a evaluar (puede ser nulo)
     * @return <code>true</code> si el valor no es nulo y cumple el patron
     */
    public static boolean coincide(Pattern patron, String valor) {
        return valor != null && patron.matcher(valor).matches();
    }

    /**
     * Valida una fecha en formato <code>aaaa-MM-dd</code> y ademas verifica que
     * exista realmente en el calendario (por ejemplo rechaza 2020-02-30).
     *
     * @param valor texto con la fecha
     * @return la fecha convertida a {@link LocalDate}
     * @throws ValidationException si el texto no es una fecha valida
     */
    public static LocalDate validarFecha(String valor) {
        if (!coincide(FECHA, valor)) {
            throw new ValidationException("Fecha invalida. Use el formato aaaa-MM-dd (ejemplo: 2020-05-10).");
        }
        try {
            return LocalDate.parse(valor, FMT_FECHA);
        } catch (DateTimeParseException ex) {
            throw new ValidationException("La fecha " + valor + " no existe en el calendario.");
        }
    }

    /**
     * Valida una fecha con hora y la convierte a {@link LocalDateTime}.
     *
     * @param valor texto con fecha y hora (aaaa-MM-dd HH:mm[:ss])
     * @return la fecha y hora convertida
     * @throws ValidationException si el texto no es una fecha-hora valida
     */
    public static LocalDateTime validarFechaHora(String valor) {
        if (valor == null) {
            throw new ValidationException("Debe indicar una fecha y hora.");
        }
        String normalizado = valor.trim().replace('T', ' ');
        if (normalizado.length() == 16) {
            normalizado = normalizado + ":00";
        }
        if (!coincide(FECHA_HORA, normalizado)) {
            throw new ValidationException("Fecha/hora invalida. Use el formato aaaa-MM-dd HH:mm:ss.");
        }
        try {
            return LocalDateTime.parse(normalizado, FMT_FECHA_HORA);
        } catch (DateTimeParseException ex) {
            throw new ValidationException("La fecha/hora " + valor + " no existe en el calendario.");
        }
    }

    /**
     * Valida un telefono con formato internacional/local.
     *
     * @param valor telefono capturado
     * @return el telefono sin espacios externos
     * @throws ValidationException si el telefono no tiene un formato valido
     */
    public static String validarTelefono(String valor) {
        if (!coincide(TELEFONO, valor == null ? null : valor.trim())) {
            throw new ValidationException("Telefono invalido. Ejemplo valido: (809) 555-1234 o +1 809-555-1234.");
        }
        return valor.trim();
    }

    /**
     * Valida un correo electronico.
     *
     * @param valor correo capturado
     * @return el correo en minusculas
     * @throws ValidationException si el correo no tiene un formato valido
     */
    public static String validarEmail(String valor) {
        if (!coincide(EMAIL, valor == null ? null : valor.trim())) {
            throw new ValidationException("Correo electronico invalido. Ejemplo valido: nombre@correo.com");
        }
        return valor.trim().toLowerCase();
    }

    /**
     * Valida un codigo postal.
     *
     * @param valor codigo postal
     * @return el codigo postal validado
     * @throws ValidationException si no cumple el patron
     */
    public static String validarCodigoPostal(String valor) {
        if (!coincide(CODIGO_POSTAL, valor == null ? null : valor.trim())) {
            throw new ValidationException("Codigo postal invalido. Debe tener 5 digitos (o 5+4 con guion).");
        }
        return valor.trim();
    }

    /**
     * Valida una cedula dominicana y ademas calcula su digito verificador
     * con el algoritmo oficial (pesos 1,2,1,2... y complemento a 10).
     *
     * @param valor cedula con o sin guiones
     * @return la cedula normalizada como 000-0000000-0
     * @throws ValidationException si el formato o el digito verificador son incorrectos
     */
    public static String validarCedula(String valor) {
        String limpia = valor == null ? "" : valor.replaceAll("[^0-9]", "");
        if (!coincide(CEDULA, valor == null ? null : valor.trim()) || limpia.length() != 11) {
            throw new ValidationException("Cedula invalida. Formato esperado: 000-0000000-0.");
        }
        int suma = 0;
        int[] pesos = {1, 2, 1, 2, 1, 2, 1, 2, 1, 2};
        for (int i = 0; i < 10; i++) {
            int producto = Character.getNumericValue(limpia.charAt(i)) * pesos[i];
            suma += (producto > 9) ? producto - 9 : producto;
        }
        int verificador = (10 - (suma % 10)) % 10;
        int ultimo = Character.getNumericValue(limpia.charAt(10));
        if (verificador != ultimo) {
            throw new ValidationException("La cedula no es valida: el digito verificador no coincide.");
        }
        return limpia.substring(0, 3) + "-" + limpia.substring(3, 10) + "-" + limpia.substring(10);
    }

    /**
     * Valida un numero de Seguro Social de EE.UU. (solo formato).
     *
     * @param valor SSN capturado
     * @return el SSN validado
     * @throws ValidationException si no cumple el patron 000-00-0000
     */
    public static String validarSsn(String valor) {
        if (!coincide(SSN, valor == null ? null : valor.trim())) {
            throw new ValidationException("SSN invalido. Formato esperado: 000-00-0000.");
        }
        return valor.trim();
    }

    /**
     * Valida un monto de dinero y lo devuelve como texto normalizado.
     *
     * @param valor monto capturado
     * @return el monto como {@link java.math.BigDecimal}
     */
    public static java.math.BigDecimal validarMonto(String valor) {
        if (!coincide(MONEDA, valor == null ? null : valor.trim())) {
            throw new ValidationException("Monto invalido. Use numeros con hasta dos decimales (ejemplo: 4.99).");
        }
        return new java.math.BigDecimal(valor.trim());
    }

    /**
     * Obtiene el grupo 1 de la primera coincidencia de un patron.
     *
     * @param patron patron de busqueda
     * @param texto  texto donde buscar
     * @return el grupo encontrado o <code>null</code> si no hubo coincidencia
     */
    public static String extraer(Pattern patron, String texto) {
        if (texto == null) {
            return null;
        }
        Matcher m = patron.matcher(texto);
        return m.find() ? m.group(1) : null;
    }
}
