# Informe técnico — Sakila ORM Data Manager

**Asignatura:** INF514 — Programación II (Java Programming)
**Institución:** Universidad Autónoma de Santo Domingo (UASD) — Facultad de Ciencias — Escuela de Informática
**Caso:** Proyecto Final — ORM Data Manager de `mysql.sakila`
**Autor:** Tommy Guerrero — matrícula 100538673
**Fecha:** 2020 (versión 1.0.0)

---

## 1. Introducción

El proyecto consiste en un **Data Manager** de consola desarrollado en Java para administrar la
base de datos de ejemplo **sakila** (videoclub). Se implementan los cuatro niveles pedidos:

1. una interfaz para el estándar CRUD (`iDatapost`),
2. un padre abstracto híbrido (`DataContext`) con los métodos concretos marcados `final`,
3. controladores MVC por cada objeto del modelo,
4. una interfaz de usuario de consola.

Además se agregan reportes, estadísticas, exportación a CSV/JSON, validaciones con expresiones
regulares y documentación Javadoc, cumpliendo las normas generales del requerimiento.

---

## 2. Cumplimiento del requerimiento

| # | Requerimiento | Implementación | Evidencia |
|---|---|---|---|
| 1 | Interface para el CRUD (`iDatapost`) | `com.sakila.data.iDatapost<T>` con `post`, `put`, `get`, `delete` y sobrecargas de `get` | `iDatapost.java` |
| 2 | Padre abstracto híbrido, métodos concretos no redefinibles | `DataContext<T>`: CRUD `final`, métodos auxiliares concretos y ganchos `protected` para los hijos | `DataContext.java` |
| 2a | Put (update) | `DataContext.put` + `EntityMeta.sqlActualizar()` | `entityMeta.sqlActualizar` |
| 2b | Get con sobrecargas | `get()`, `get(int)`, `get(String, Object...)`, `getById`, `buscarPor`, `buscarSimilar`, `buscarPrimero` | `DataContext.java` |
| 2c | Post (create) | `DataContext.post` con `getGeneratedKeys` | idem |
| 2d | Delete | `DataContext.delete(Object...)` | idem |
| 2e | Respeta PK autoincremental, FK y composición | PK excluida del INSERT; FK validadas antes de escribir; PK compuesta soportada; errores de integridad traducidos | `FilmActor`, `film_category`, `validarReferencias` |
| 2f | Hijos concretos y finales | 15 DAOs `final` que extienden `DataContext` | `com.sakila.data.dao` |
| 3 | Controladores MVC y `List` de objetos | `CrudController<T>` con `List<T> lista`, un controlador por entidad | `com.sakila.controllers` |
| 3a | Gestión de inventario | `InventoryController` (copias, disponibilidad) | `InventoryController.java` |
| 3b | Gestión de rentas | `RentalController` (rentar, devolver, activas, vencidas) | `RentalController.java` |
| 3c | Gestión de film | `FilmController` (catálogo, por actor/categoría/tienda) | `FilmController.java` |
| 3d | Etc. | Clientes, pagos, tiendas, actores, direcciones, ciudades, países, idiomas, composiciones | `com.sakila.controllers` |
| 4 | Interfaz de usuario de consola | `MainView`, `CrudView<T>`, `EntityForm<T>`, `Menu`, `TablePrinter` | `com.sakila.views` |
| 4a | CRUD por objeto y enlaces compuestos | Formularios por reflexión + `FilmActorController` y `FilmCategoryController` | `EntityForm.java` |
| 5a | Listado por tabla y exportación CSV/JSON | `ReportService`, `CsvExporter`, `JsonExporter` | `com.sakila.reports` |
| 5b | Total, promedio y aging | `StatisticsService.resumenGeneral`, `estadisticasPeliculas`, `agingCuentasPorCobrar` | `StatisticsService.java` |
| 5b-i | Películas en inventario | `estadisticasPeliculas()` (totales y promedios) | ídem |
| 5b-ii | Actores y sus películas | `resumenActores()`, `actoresConMasPeliculas()`, `ActorController.peliculasDe()` | ídem |
| 5b-iii | Renta por tienda, ciudad, país y clientes | `rentasPorTienda/Ciudad/Pais/Cliente()` | ídem |
| 5b-iv | Pagos por tienda, ciudad, país y clientes | `pagosPorTienda/Ciudad/Pais/Cliente()` | ídem |
| 5b-v | Otras métricas | Películas más rentadas, rentas por categoría, estado de rentas abiertas | ídem |
| 6a | Diagrama UML de clases y jerarquía | `doc/DIAGRAMA_UML.png`, `doc/DIAGRAMA_JERARQUIA.png`, `doc/DIAGRAMA_MODELO.png` + fuentes `.puml` | `doc/` |
| 6b | Paquete general `com.sakila` | Subpaquetes `data`, `models`, `controllers`, `views`, `reports`, `util`, `config`, `exceptions` | `src/main/java` |
| 6c | Derecho de autor y Javadoc por clase y método | Comentario Javadoc con `@author`, `@version`, `@param`, `@return` en todas las clases y métodos públicos | `doc/api/index.html` |
| 6d | HashMap, ArrayList y colecciones genéricas | `Compras`, `lista` de controladores, `HashMap` en aging y catálogos, `LinkedHashMap` en reportes | `StatisticsService`, `Catalogos`, `CrudController` |
| 6e | Expresiones regulares | `Validators` (fecha, teléfono, correo, código postal, cédula, SSN, monto, nombre) | `Validators.java` |
| 6f | Comodines `<?>` | `TablePrinter.imprimir(List<? extends Map<String, ?>>)`, `CsvExporter`, `JsonExporter` | `TablePrinter.java` |
| 7 | JAR con todos los componentes y documentación | `dist/sakila-orm.jar` (incluye el driver) | `dist/` |

---

## 3. Arquitectura

La aplicación sigue una arquitectura en capas con el patrón **MVC**:

```
Vista (consola)  →  Controlador  →  DAO (DataContext)  →  MySQL
   MainView            FilmController        FilmDao
   CrudView            RentalController      RentalDao
   EntityForm          ...                   ...
```

* **Modelo** (`com.sakila.models`): POJO que representan una fila de cada tabla.
* **Datos** (`com.sakila.data`): ORM propio; `DataContext` construye el SQL a partir de las
  anotaciones y `EntityMeta`, convierte los tipos JDBC y aplica las reglas de la base.
* **Controladores** (`com.sakila.controllers`): validaciones de negocio, operaciones compuestas
  (rentar, devolver, cobrar) y la lista de objetos del modelo.
* **Vistas** (`com.sakila.views`): menús, formularios, tablas y captura de datos.
* **Reportes** (`com.sakila.reports`): consultas agregadas y exportadores.

### 3.1. Diseño del ORM

Cada entidad se declara con anotaciones:

```java
@Table(nombre = "film", etiqueta = "Pelicula")
public class Film {
    @Column(nombre = "film_id", llave = true, autoincremento = true,
            formulario = false, obligatorio = true, orden = 1)
    private Integer filmId;
    ...
}
```

`EntityMeta` se construye una sola vez por clase (caché en `ConcurrentHashMap`) y deriva:

* la lista de columnas insertables (excluye la PK autoincremental),
* la lista de columnas actualizables (excluye PK y `last_update`),
* la condición `WHERE` de la llave (simple o compuesta),
* las sentencias `INSERT`, `UPDATE`, `SELECT` y `DELETE`.

`FieldMeta` se encarga de leer y escribir los atributos por reflexión y de convertir valores
entre Java y JDBC (fechas, decimales, booleanos, binarios).

Ventajas didácticas del diseño:

* El hijo **no repite SQL**: solo declara su clase.
* El CRUD es **uniforme** y se prueba una vez para las 15 entidades.
* Las reglas de la base (PK, FK, NOT NULL) están en un único lugar.

### 3.2. Reglas de la base de datos respetadas

* **AUTO_INCREMENT**: la columna no se envía en el `INSERT`; se recupera con
  `Statement.RETURN_GENERATED_KEYS` y se asigna al objeto.
* **Llave compuesta**: `film_actor(actor_id, film_id)` y
  `film_category(film_id, category_id)` generan `WHERE actor_id = ? AND film_id = ?`.
* **Llaves foráneas**: antes de insertar o actualizar se comprueba que cada valor exista en la
  tabla padre (`<tabla>_id`), produciendo un mensaje claro en lugar de un error SQL.
* **Integridad referencial**: si el borrado viola una FK, `Db.traducir` convierte el error en
  una excepción de negocio.
* **Transacciones**: rentar una película registra la renta y el pago en una sola transacción
  (`Db.enTransaccion`); si falla el pago, se deshace la renta.
* **Triggers**: sakila define `rental_date`, `payment_date`, `customer_create_date`,
  `ins_film`, `upd_film`, `del_film`. Después de guardar, el ORM **recarga** el registro para
  reflejar el valor real generado por la base.

### 3.3. Seguridad

* Todas las sentencias usan `PreparedStatement` y marcadores `?`.
* Los nombres de tabla usados en reportes se validan con la expresión regular
  `^[A-Za-z][A-Za-z0-9_]{0,63}$` y contra `information_schema`.
* Los nombres de columna de las búsquedas se validan contra los metadatos de la entidad.
* No se concatenan datos escritos por el usuario en el SQL.

---

## 4. Módulo de rentas

`RentalController.rentar(cliente, película, tienda, empleado)`:

1. verifica que el cliente esté activo;
2. obtiene la película (tarifa y duración);
3. busca una copia de inventario de esa película en la tienda que **no** tenga una renta sin
   devolver;
4. inserta la renta con la fecha actual;
5. inserta el pago por la tarifa de la película;
6. confirma la transacción y recarga el objeto.

`devolver(renta)` actualiza `return_date` y rechaza la operación si la renta ya fue devuelta.

La cuenta por cobrar se calcula como la suma de la tarifa de las películas rentadas y no
devueltas (`RentalDao.totalPendiente`), y el **aging** agrupa esas rentas por antigüedad
(0-7, 8-30, 31-60, 61-90 y más de 90 días), usando un `HashMap` para acumular cantidades y
montos por rango.

---

## 5. Reportes y exportación

* `ReportService` obtiene las tablas y vistas de `information_schema` y exporta cada una.
* `CsvExporter`: UTF-8 con BOM, separador `;`, comillas dobles escapadas, fechas normalizadas.
* `JsonExporter`: generador propio (sin librerías externas), arreglo de objetos indentado.
* `StatisticsService`: 17 indicadores, todos exportables.

El paquete completo (`--reportes`) genera alrededor de **80 archivos**.

---

## 6. Validaciones con expresiones regulares

| Regla | Patrón | Método |
|---|---|---|
| Fecha | `^\d{4}-(0[1-9]\|1[0-2])-(0[1-9]\|[12]\d\|3[01])$` + verificación en calendario | `validarFecha` |
| Fecha y hora | `yyyy-MM-dd HH:mm[:ss]` | `validarFechaHora` |
| Teléfono | `^\+?[0-9][0-9 ()\-.\/]{5,19}$` | `validarTelefono` |
| Correo | `^[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}$` | `validarEmail` |
| Código postal | `^\d{5}(-\d{4})?$` | `validarCodigoPostal` |
| Cédula (RD) | `^\d{3}-?\d{7}-?\d$` + dígito verificador | `validarCedula` |
| SSN | `^\d{3}-\d{2}-\d{4}$` | `validarSsn` |
| Monto | `^\d{1,8}(\.\d{1,2})?$` | `validarMonto` |

La cédula dominicana se valida con el algoritmo oficial: se multiplican los dígitos por los
pesos 1,2,1,2…, se suman los dígitos de cada producto y el dígito verificador es
`(10 - (suma mod 10)) mod 10`.

---

## 7. Pruebas realizadas

Se ejecutó la aplicación contra una base sakila real en **MySQL 8.0.46** (16 044 rentas,
16 044 pagos, 1 000 películas, 599 clientes):

| Prueba | Entrada | Resultado esperado | Resultado |
|---|---|---|---|
| Conexión | `--reportes` | conectar y mostrar versión | OK (23 objetos) |
| Listar actores | menú 1 → 1 → 1 | tabla paginada | OK (201 registros) |
| Crear actor | PRUEBA / ESTUDIANTE | id 201 | OK |
| Eliminar actor | id 201 | eliminado | OK |
| Rentar | cliente 1, film 1, tienda 1, staff 1 | renta + pago | OK (renta 16050) |
| Devolver | renta 16050 | fecha de devolución | OK |
| Validar cédula | `001-1234567-3` | válida | OK |
| Cédula inválida | `001-1234567-4` | error de dígito | OK |
| Aging | reporte 7 | 183 rentas / 515.17 | OK |
| Exportar CSV/JSON | `--reportes` | 80 archivos válidos | OK (JSON validado) |
| Resumen | reporte 5 | totales del negocio | OK (67 406.56 cobrados) |

Capturas de las pruebas en `docs/evidencias/`.

---

## 8. Manual de instalación y uso

Ver `docs/MANUAL_USUARIO.md`.

---

## 9. Conclusiones

* El uso de reflexión y anotaciones permitió un ORM pequeño (≈ 500 líneas) que cubre las 15
  entidades sin duplicar SQL, respetando PK autoincrementales, llaves compuestas y llaves
  foráneas.
* Marcar los métodos del CRUD como `final` en `DataContext` garantiza que ninguna subclase
  altere las reglas de la base de datos, tal como exige el requerimiento.
* La separación MVC mantiene las vistas libres de SQL y los controladores libres de detalles de
  JDBC.
* El uso de transacciones evita estados inconsistentes cuando una renta y su pago se registran
  juntos.
* Los reportes con `HashMap`, `ArrayList` y comodines demuestran el uso de las colecciones
  genéricas para estadísticas y búsquedas.

---

## 10. Referencias

* MySQL AB — *Sakila Sample Database* (esquema y datos).
* Oracle — *JDBC API Reference* y *Java 8 API Specification*.
* Documentación de MySQL Connector/J 8.4.
* Gamma, Helm, Johnson, Vlissides — *Design Patterns* (DAO, MVC, Template Method).
