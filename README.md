# Sakila ORM Data Manager

**Proyecto final de la asignatura INF514 — Programación II (Java Programming)**
Universidad Autónoma de Santo Domingo (UASD) — Facultad de Ciencias — Escuela de Informática

Aplicación de consola en Java que implementa un **Data Manager (ORM ligero) para la base de datos
`mysql.sakila`**: CRUD genérico, controladores MVC, inventario, rentas, cobranzas, reportes y
estadísticas, con exportación a **CSV** y **JSON** y documentación **Javadoc**.

![Diagrama de clases](doc/DIAGRAMA_UML.png)

---

## 1. Contenido de la entrega

Esta entrega contiene **código fuente y documentación** (no incluye archivos compilados ni
ejecutables: ni `.class`, ni `.jar` generados por el proyecto).

| Elemento | Ubicación |
|---|---|
| Código fuente (75 clases Java) | `src/main/java/com/sakila/**` |
| Configuración | `src/main/resources/db.properties` y `config/db.properties` |
| Base de datos (esquema y datos sakila) | `sql/sakila-schema.sql`, `sql/sakila-data.sql` |
| Proyecto Maven (resuelve el driver JDBC) | `pom.xml` |
| Documentación Javadoc (HTML) | `doc/api/index.html` |
| Diagramas UML (fuente y PNG) | `doc/DIAGRAMA_UML.puml`, `doc/DIAGRAMA_JERARQUIA.png`, `doc/DIAGRAMA_MODELO.png` |
| Informe técnico | `docs/INFORME_TECNICO.md` |
| Manual de usuario | `docs/MANUAL_USUARIO.md` |
| Evidencias de ejecución | `docs/evidencias/EVIDENCIAS.md` |
| Scripts de compilación y ejecución | `build.bat`, `build.ps1`, `run.bat` |
| Descarga del driver JDBC | `descargar_driver.bat` / `descargar_driver.ps1` |

> El JAR ejecutable **no se incluye**: se genera con `build.bat` o con `mvn package` a partir del
> código fuente, tal como solicita la entrega (solo fuente y documentación). El driver JDBC
> tampoco se incluye por ser un binario de terceros; `pom.xml` lo descarga automáticamente y
> `build.ps1` ofrece descargarlo si falta.

---

## 2. Requisitos del sistema

* **JDK 8 o superior** (probado con JDK 21 de Eclipse Temurin).
* **MySQL 5.7 / 8.x** o MariaDB 10.4+ con la base de datos **sakila** cargada.
* Para **compilar** basta con el JDK (el código solo usa `java.sql`).
* Para **ejecutar** se necesita el driver JDBC `mysql-connector-j-8.4.0.jar`: Maven lo descarga
  automáticamente, o ejecute `descargar_driver.bat` (requiere Internet la primera vez).
  El driver también está en
  <https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar>.

### 2.1. Cargar la base de datos sakila

Los scripts oficiales de sakila se incluyen en la carpeta `sql/`:

```sql
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS sakila;"
mysql -u root -p sakila < sql/sakila-schema.sql
mysql -u root -p sakila < sql/sakila-data.sql
```

Verificación rápida:

```sql
SELECT COUNT(*) FROM film;      -- 1000
SELECT COUNT(*) FROM rental;    -- 16044
SELECT COUNT(*) FROM payment;   -- 16044
```

---

## 3. Configuración

Edite **`config/db.properties`** con los datos de su servidor MySQL:

```properties
sakila.db.driver=com.mysql.cj.jdbc.Driver
sakila.db.url=jdbc:mysql://localhost:3306/sakila?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
sakila.db.user=root
sakila.db.password=12345678
sakila.report.dir=salidas
sakila.page.size=15
```

Los valores también se pueden pasar por línea de comandos:

```bat
java -Dsakila.db.user=root -Dsakila.db.password=12345678 -jar dist\sakila-orm.jar
```

---

## 4. Compilación y ejecución

### Opción A — Maven (recomendada, descarga el driver automáticamente)

```bash
mvn clean package
java -jar target/sakila-orm.jar
```

### Opción B — scripts incluidos (Windows)

```bat
descargar_driver.bat
build.bat
run.bat
```

`build.bat` compila, genera el JAR con el driver incluido, produce la documentación Javadoc y
copia los recursos. Si no encuentra el driver en `lib/`, intenta descargarlo automáticamente.

### Opción C — manual con `javac`

```bat
javac -encoding UTF-8 -d out\classes -cp lib\mysql-connector-j-8.4.0.jar (dir /s /b src\main\java\*.java)
xcopy /E /I src\main\resources out\classes
java -cp "out\classes;lib\mysql-connector-j-8.4.0.jar" com.sakila.App
```

### Modo de generación masiva de reportes

```bat
java -jar dist\sakila-orm.jar --reportes
```

Genera todas las tablas y vistas en CSV/JSON, más 17 reportes estadísticos, en la carpeta
configurada en `sakila.report.dir` (por defecto `salidas/`).

---

## 5. Funcionalidades

### 5.1. CRUD genérico

* Interfaz **`iDatapost<T>`** con el estándar CRUD (`post`, `put`, `get`, `delete`).
* Padre abstracto e híbrido **`DataContext<T>`**: implementa todo el CRUD con métodos
  `final` (los hijos **no pueden** redefinirlos) y respeta:
  * llave primaria `AUTO_INCREMENT` (no se envía en el `INSERT`, se recupera con
    `getGeneratedKeys`),
  * llave primaria **compuesta** (`film_actor`, `film_category`),
  * validación previa de **llaves foráneas** contra la tabla padre,
  * campos obligatorios (`NOT NULL`),
  * **transacciones** (`Db.enTransaccion`) y traducción de errores de integridad,
  * recarga del registro después de guardar para reflejar valores generados por la base
    (triggers de sakila, `last_update`, etc.).
* Hijos concretos y `final`: un DAO por cada tabla (15 entidades).
* Mapeo objeto-relacional declarativo con las anotaciones `@Table` y `@Column`.

### 5.2. Controladores MVC

`CrudController<T>` y un controlador por entidad. Administran la **List** de objetos del modelo
y las reglas de negocio:

* `RentalController`: rentar (busca copia libre, registra renta y cobro en una transacción),
  devolver, rentas activas/vencidas, cuenta por cobrar.
* `FilmController`: validación de tarifa, duración, clasificación; consultas por actor,
  categoría y tienda.
* `InventoryController`: disponibilidad y copias libres por tienda.
* `PaymentController`, `CustomerController`, `StoreController`, `FilmActorController`,
  `FilmCategoryController`, etc.

### 5.3. Interfaz de usuario (consola)

Menú principal → catálogos, películas, clientes, inventario, rentas, pagos, reportes y
utilidades. Formularios generados por reflexión (etiqueta, tipo y expresión regular por campo),
listados con llaves foráneas traducidas (`1 - English`), paginación y mensajes de error en
español.

### 5.4. Reportes y estadísticas

* Listado de cualquier tabla o vista (`base tables` y vistas de sakila).
* Exportación a **CSV** (UTF-8 con BOM, separador `;`, apto para Excel) y **JSON**.
* Resumen general (totales, promedios, cuenta por cobrar).
* Estadísticas de películas en inventario (total, promedios, películas sin copias).
* **Aging** de cuentas por cobrar por rango de días y por cliente.
* Rentas por tienda, ciudad, país y cliente.
* Cobros por tienda, ciudad, país y cliente.
* Películas más rentadas, actores con más películas, rentas por categoría, estado de rentas.

### 5.5. Expresiones regulares y colecciones

* `Validators`: fecha, fecha-hora, teléfono (internacional y RD), correo, código postal,
  cédula dominicana (**con dígito verificador**), SSN, monto, nombre, título y usuario.
* Uso de `ArrayList`, `HashMap`, `LinkedHashMap`, genéricos y comodines
  (`List<? extends Map<String, ?>>`, `List<?>`) en reportes, estadísticas y búsquedas.

---

## 6. Estructura del código

```
com.sakila
├── App.java                  Punto de entrada (consola / --reportes / --ayuda)
├── config/AppConfig.java     Lectura de configuración (JVM, entorno, archivo)
├── data/
│   ├── iDatapost.java        Interfaz CRUD genérica
│   ├── DataContext.java      Padre abstracto híbrido con CRUD final
│   ├── EntityMeta.java       Metadatos de entidad (SQL generado)
│   ├── FieldMeta.java        Metadatos de columna (conversión JDBC)
│   ├── Db.java               Conexiones y transacciones (singleton)
│   ├── JdbcHelper.java       Consultas crudas para reportes
│   ├── Catalogos.java        Cache de textos de llaves foráneas
│   ├── annotations/          @Table y @Column
│   └── dao/                  15 repositorios concretos y finales
├── models/                   15 POJO con getters/setters
├── controllers/              Controlador base + 15 controladores MVC
├── views/                    Menús, formularios, tablas, vistas de reportes
├── reports/                  Exportadores CSV/JSON y servicios de estadísticas
├── util/                     Validators y Formats
└── exceptions/               Excepciones de negocio
```

---

## 7. Verificación realizada

Pruebas ejecutadas contra la base de datos sakila real (MySQL 8.0.46):

| Prueba | Resultado |
|---|---|
| Conexión y metadatos | 23 tablas y vistas detectadas |
| Listado de las 15 entidades | correcto |
| Alta de actor | `ID Actor=201` generado por MySQL |
| Baja de actor | eliminado correctamente |
| Renta de película | renta y pago creados en una transacción |
| Devolución | `return_date` actualizado |
| Validación de cédula | `001-1234567-3` aceptada |
| Exportación CSV/JSON | 80 archivos generados y validados |
| Totales | 1 000 películas, 4 581 copias, 599 clientes, 16 044 rentas, 67 406.56 cobrados |

---

## 8. Documentación

* **Javadoc**: `doc/api/index.html` (generado con `javadoc`, comentarios en todas las clases y
  métodos públicos).
* **Diagrama UML de clases y jerarquía**: `doc/DIAGRAMA_UML.png` y `doc/DIAGRAMA_JERARQUIA.png`.
* **Modelo de datos**: `doc/DIAGRAMA_MODELO.png`.
* **Manual de usuario**: `docs/MANUAL_USUARIO.md`.
* **Informe técnico**: `docs/INFORME_TECNICO.md`.

---

## 9. Autor

**Tommy Guerrero** — matrícula **100538673**
Proyecto final de INF514 — Programación II (Java)
Universidad Autónoma de Santo Domingo (UASD), 2026.
