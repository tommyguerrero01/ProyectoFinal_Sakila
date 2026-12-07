package com.sakila.views;

import com.sakila.config.AppConfig;
import com.sakila.controllers.CrudController;
import com.sakila.data.Catalogos;
import com.sakila.data.EntityMeta;
import com.sakila.data.FieldMeta;
import com.sakila.exceptions.DataAccessException;
import com.sakila.exceptions.ValidationException;
import com.sakila.util.Formats;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Vista generica de consola para el CRUD de cualquier entidad del modelo.
 *
 * <p>Reutiliza el controlador y los metadatos de la entidad, de manera que un
 * solo codigo atiende el mantenimiento de las 15 tablas de sakila. Muestra las
 * llaves foraneas con su texto descriptivo (por ejemplo <code>1 - English</code>).</p>
 *
 * @param <T> tipo de entidad administrada
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class CrudView<T> {

    /** Controlador de la entidad. */
    private final CrudController<T> controlador;

    /** Formulario de captura de la entidad. */
    private final EntityForm<T> formulario;

    /** Metadatos de la entidad. */
    private final EntityMeta<T> meta;

    /** Cantidad de filas por pagina. */
    private final int filasPorPagina;

    /**
     * Crea la vista de gestion de una entidad.
     *
     * @param controlador controlador de la entidad
     */
    public CrudView(CrudController<T> controlador) {
        this.controlador = controlador;
        this.formulario = new EntityForm<T>(controlador.getDao());
        this.meta = EntityMeta.de(controlador.getDao().getTipo());
        this.filasPorPagina = AppConfig.get().filasPorPagina();
    }

    /**
     * Muestra el menu de gestion y ejecuta las acciones hasta que el usuario
     * elija volver.
     */
    public void mostrar() {
        while (true) {
            int opcion = new Menu("Gestion de " + meta.getEtiqueta() + "  [" + meta.getTabla() + "]")
                    .agregar("Listar registros")
                    .agregar("Crear registro")
                    .agregar("Editar registro")
                    .agregar("Eliminar registro")
                    .agregar("Buscar por texto")
                    .agregar("Ver detalle por llave")
                    .agregar("Ver total de registros")
                    .mostrar();
            if (opcion == 0) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        listar();
                        break;
                    case 2:
                        crear();
                        break;
                    case 3:
                        editar();
                        break;
                    case 4:
                        eliminar();
                        break;
                    case 5:
                        buscar();
                        break;
                    case 6:
                        detalle();
                        break;
                    case 7:
                        System.out.println("\nTotal de " + meta.getEtiqueta() + ": " + controlador.contar());
                        break;
                    default:
                        break;
                }
            } catch (com.sakila.exceptions.FinDeEntradaException ex) {
                throw ex;
            } catch (ValidationException ex) {
                System.out.println("\n[!] " + ex.getMessage());
            } catch (DataAccessException ex) {
                System.out.println("\n[!] Error de base de datos: " + ex.getMessage());
            } catch (RuntimeException ex) {
                System.out.println("\n[!] " + ex.getMessage());
            }
            ConsoleInput.pausa();
        }
    }

    /**
     * Lista los registros con paginacion simple.
     */
    public void listar() {
        List<T> lista = controlador.listar();
        if (lista.isEmpty()) {
            System.out.println("\nNo hay registros en " + meta.getTabla() + ".");
            return;
        }
        List<T> pagina = lista;
        if (lista.size() > filasPorPagina) {
            pagina = new ArrayList<T>(lista.subList(0, filasPorPagina));
        }
        TablePrinter.imprimir("Listado de " + meta.getEtiqueta(), filas(pagina));
        if (pagina.size() < lista.size()) {
            System.out.println("Mostrando " + pagina.size() + " de " + lista.size() + " registros.");
            if (ConsoleInput.confirmar("¿Desea ver todos los registros?")) {
                TablePrinter.imprimir("Listado completo de " + meta.getEtiqueta(), filas(lista));
            }
        }
    }

    /**
     * Crea un registro nuevo.
     */
    public void crear() {
        T entidad = formulario.crear();
        T creada = controlador.crear(entidad);
        Catalogos.invalidar();
        System.out.println("\n[OK] Registro creado. Llave: " + describirLlave(creada));
    }

    /**
     * Edita un registro existente.
     */
    public void editar() {
        Object[] llaves = pedirLlaves();
        T actual = controlador.obtener(llaves);
        T editada = formulario.editar(actual);
        controlador.actualizar(editada);
        Catalogos.invalidar();
        System.out.println("\n[OK] Registro actualizado.");
    }

    /**
     * Elimina un registro existente.
     */
    public void eliminar() {
        Object[] llaves = pedirLlaves();
        T actual = controlador.obtener(llaves);
        TablePrinter.detalle("Registro a eliminar", meta.comoMapa(actual));
        if (!ConsoleInput.confirmar("¿Confirma que desea eliminar este registro?")) {
            System.out.println("Operacion cancelada.");
            return;
        }
        boolean eliminado = controlador.eliminar(llaves);
        Catalogos.invalidar();
        System.out.println(eliminado ? "\n[OK] Registro eliminado." : "\n[!] No se encontro el registro.");
    }

    /**
     * Busca registros por coincidencia de texto en un campo.
     */
    public void buscar() {
        List<FieldMeta> camposTexto = new ArrayList<FieldMeta>();
        for (FieldMeta campo : meta.getCampos()) {
            if (campo.getTipo() == String.class && campo.esFormulario()) {
                camposTexto.add(campo);
            }
        }
        if (camposTexto.isEmpty()) {
            System.out.println("Esta entidad no tiene campos de texto para buscar.");
            return;
        }
        Menu menu = new Menu("Buscar " + meta.getEtiqueta() + " por campo");
        for (FieldMeta campo : camposTexto) {
            menu.agregar(campo.getEtiqueta());
        }
        int opcion = menu.mostrar();
        if (opcion == 0) {
            return;
        }
        FieldMeta campo = camposTexto.get(opcion - 1);
        String texto = ConsoleInput.leerObligatorio("Texto a buscar en " + campo.getEtiqueta());
        List<T> encontrados = controlador.getDao().buscarSimilar(campo.getColumna(), texto);
        if (encontrados.isEmpty()) {
            System.out.println("\nNo se encontraron coincidencias.");
            return;
        }
        TablePrinter.imprimir("Resultados de la busqueda", filas(encontrados));
    }

    /**
     * Muestra el detalle de un registro por su llave primaria.
     */
    public void detalle() {
        Object[] llaves = pedirLlaves();
        T entidad = controlador.obtener(llaves);
        Map<String, String> datos = meta.comoMapa(entidad);
        TablePrinter.detalle(meta.getEtiqueta() + " " + describirLlave(entidad), datos);
    }

    /**
     * Pide los valores de la llave primaria (una o varias columnas).
     *
     * @return los valores de la llave
     */
    private Object[] pedirLlaves() {
        List<FieldMeta> llaves = meta.getLlaves();
        Object[] valores = new Object[llaves.size()];
        for (int i = 0; i < llaves.size(); i++) {
            FieldMeta llave = llaves.get(i);
            Integer valor = null;
            while (valor == null) {
                valor = ConsoleInput.leerEntero(llave.getEtiqueta(), null);
                if (valor == null) {
                    System.out.println("  [X] Debe indicar " + llave.getEtiqueta() + ".");
                }
            }
            valores[i] = valor;
        }
        return valores;
    }

    /**
     * Convierte las entidades en filas para imprimir la tabla.
     *
     * @param lista lista de entidades
     * @return las filas con las columnas visibles
     */
    private List<Map<String, Object>> filas(List<T> lista) {
        List<FieldMeta> campos = meta.camposParaListado(6);
        List<Map<String, Object>> filas = new ArrayList<Map<String, Object>>();
        for (T entidad : lista) {
            Map<String, Object> fila = new LinkedHashMap<String, Object>();
            for (FieldMeta campo : campos) {
                Object valor = campo.leer(entidad);
                String texto = campo.formatear(entidad);
                if (valor != null && !campo.getReferencia().isEmpty()) {
                    texto = valor + " - " + Catalogos.describir(campo.getReferencia(), valor);
                }
                fila.put(campo.getEtiqueta(), texto);
            }
            filas.add(fila);
        }
        return filas;
    }

    /**
     * Arma el texto de la llave primaria de una entidad.
     *
     * @param entidad entidad de la que se toma la llave
     * @return el texto de la llave
     */
    private String describirLlave(T entidad) {
        StringBuilder texto = new StringBuilder();
        for (FieldMeta llave : meta.getLlaves()) {
            if (texto.length() > 0) {
                texto.append(", ");
            }
            texto.append(llave.getEtiqueta()).append('=').append(Formats.recortar(llave.formatear(entidad), 40));
        }
        return texto.toString();
    }
}
