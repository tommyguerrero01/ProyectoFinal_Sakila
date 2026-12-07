# Manual de usuario — Sakila ORM Data Manager

**Proyecto final INF514 — Programación II (Java)** · UASD
**Autor:** Tommy Guerrero — matrícula 100538673

Este manual explica cómo instalar, ejecutar y usar la aplicación de consola que administra la
base de datos `sakila`.

---

## 1. Antes de empezar

1. Tenga instalado **MySQL** (o MariaDB) y la base de datos **sakila** cargada.
2. Tenga instalado **Java 8 o superior** (`java -version`).
3. Edite **`config/db.properties`** con el usuario y la contraseña de su MySQL.

```properties
sakila.db.user=root
sakila.db.password=root
```

> Si el programa muestra **"SIN CONEXION"** al iniciar, revise la contraseña, que MySQL esté
> iniciado y que la base se llame `sakila`.

---

## 2. Iniciar la aplicación

```bat
run.bat
```

o bien:

```bat
java -jar dist\sakila-orm.jar
```

Al iniciar se muestra un encabezado con el estado de la conexión:

```
========================================================================
      SAKILA ORM DATA MANAGER  -  INF514 Programacion II (Java)
        Universidad Autonoma de Santo Domingo (UASD)
------------------------------------------------------------------------
  Base de datos : sakila
  Conexion      : root @ jdbc:mysql://localhost:3306/sakila?...
  Estado        : CONECTADO (servidor 8.0.36)
------------------------------------------------------------------------
```

---

## 3. El menú principal

```
+--------------------------------------------------------------------------+
| MENU PRINCIPAL - SAKILA ORM DATA MANAGER                                 |
+--------------------------------------------------------------------------+
| 1) Catalogos y mantenimientos (actor, categoria, idioma, pais...)        |
| 2) Peliculas (catalogo, busquedas, actores)                              |
| 3) Clientes                                                              |
| 4) Inventario (copias por tienda y disponibilidad)                       |
| 5) Rentas (rentar, devolver, vencidas)                                   |
| 6) Pagos y cobranzas                                                     |
| 7) Reportes y estadisticas                                               |
| 8) Utilidades (conexion, validaciones, informacion)                      |
| 0) Salir                                                                 |
+--------------------------------------------------------------------------+
```

Escriba el número de la opción y presione ENTER. El **0** regresa al menú anterior (o sale del
programa si está en el menú principal). Después de cada operación el sistema hace una pausa:
presione ENTER para continuar.

---

## 4. Mantenimientos (CRUD)

Cada entidad tiene el mismo menú de gestión:

```
+--------------------------------------------------------------------------+
| Gestion de Actor  [actor]                                                |
+--------------------------------------------------------------------------+
| 1) Listar registros                                                      |
| 2) Crear registro                                                        |
| 3) Editar registro                                                       |
| 4) Eliminar registro                                                     |
| 5) Buscar por texto                                                      |
| 6) Ver detalle por llave                                                 |
| 7) Ver total de registros                                                |
| 0) Volver                                                                |
+--------------------------------------------------------------------------+
```

### 4.1. Listar

Muestra las primeras 15 filas (configurable con `sakila.page.size`). Si hay más registros,
pregunta si desea ver todos. Las llaves foráneas se muestran con su descripción:

```
=== Listado de Cliente ===
+------------+--------------+-----------+----------+-------------------------------------+
| ID Cliente | ID Tienda    | Nombre    | Apellido | Correo electronico                  |
+============+==============+===========+==========+=====================================+
| 1          | 1 - Tienda 1 | MARY      | SMITH    | MARY.SMITH@sakilacustomer.org       |
+------------+--------------+-----------+----------+-------------------------------------+
```

### 4.2. Crear

El formulario pide cada campo con su etiqueta. Los campos de llave foránea muestran las opciones
válidas:

```
[Nombre]
Nombre: PEDRO
[Apellido]
Apellido: PEREZ
[ID Tienda]
  Tablas relacionadas: 1=Tienda 1, 2=Tienda 2
ID Tienda: 1
...
[OK] Registro creado. Llave: ID Cliente=600
```

Al crear, la llave autoincremental **no se pide**: la asigna MySQL.

### 4.3. Editar

Pide la llave del registro y luego cada campo. **Dejar un campo en blanco conserva el valor
actual** (lo verá entre corchetes `[valor actual]`).

### 4.4. Eliminar

Pide la llave, muestra el detalle y pide confirmación. Si el registro tiene datos relacionados
(por ejemplo una película con rentas), MySQL rechaza la eliminación y el sistema muestra un
mensaje claro.

### 4.5. Validaciones en los formularios

| Campo | Regla | Ejemplo válido |
|---|---|---|
| Fecha | `aaaa-MM-dd` y fecha existente | `2020-05-10` |
| Fecha y hora | `aaaa-MM-dd HH:mm:ss` | `2020-05-10 14:30:00` |
| Teléfono | formato internacional | `(809) 555-1234` |
| Correo | correo electrónico | `nombre@correo.com` |
| Código postal | 5 dígitos | `10101` |
| Cédula (RD) | formato y dígito verificador | `001-1234567-3` |
| SSN | `000-00-0000` | `123-45-6789` |
| Monto | hasta 2 decimales | `4.99` |
| Nombre / título | letras y signos permitidos | `ACADEMY DINOSAUR` |

Si un dato no cumple la regla, el sistema lo explica y vuelve a pedirlo, sin perder lo ya
capturado.

---

## 5. Películas

```
1) Gestion de peliculas (CRUD)
2) Buscar por titulo
3) Peliculas de un actor
4) Peliculas de una categoria
5) Peliculas con existencias en una tienda
6) Actores de una pelicula
7) Peliculas mas caras de rentar
```

Ejemplo — *Peliculas de un actor*: muestra los primeros actores, pide el **ID del actor** y
lista sus películas.

---

## 6. Inventario

Permite registrar copias (película + tienda) y consultar existencias:

* **Copias de una tienda**: todas las copias físicas.
* **Copias de una película**: en qué tiendas está.
* **Disponibilidad de una película**:

```
Pelicula : ACADEMY DINOSAUR
Copias   : 8
Libres   : 7
Rentadas : 1
```

* **Copias disponibles de una tienda**: solo las que pueden rentarse ahora.

---

## 7. Rentas

### 7.1. Rentar una película

Flujo guiado:

1. Se listan los clientes activos; escriba el **ID del cliente**.
2. Escriba parte del **título** de la película; se listan las coincidencias.
3. Escriba el **ID de la película**.
4. Indique la **tienda** (ENTER usa la tienda del cliente).
5. Elija el **empleado** que atiende.
6. El sistema busca una copia libre, registra la renta **y el cobro** en una sola transacción.

```
[OK] Renta #16050 registrada correctamente.
     Cliente   : MARY SMITH (ID 1)
     Pelicula  : ACADEMY DINOSAUR
     Fecha     : 2026-11-29 17:54
     Cobro     : 0.99
     Devolucion: 2026-12-05 17:54
```

Si no hay copias libres, se muestra un mensaje y no se registra nada.

### 7.2. Devolver una película

Escriba el **ID de la renta**; el sistema registra la fecha de devolución:

```
[OK] Devolucion registrada el 2026-11-29 17:57
```

### 7.3. Otras consultas

* **Rentas activas**: las que no tienen fecha de devolución.
* **Rentas vencidas**: sin devolver y con el plazo de la película cumplido.
* **Rentas de un cliente / de una tienda**.
* **Cuenta por cobrar total**: suma de la tarifa de las películas rentadas sin devolver.
* **Gestión manual (CRUD)**: alta, edición y baja directa de rentas.

---

## 8. Pagos y cobranzas

* **Registrar un cobro**: pide cliente, renta (opcional), monto y empleado.
* **Pagos de un cliente**: historial y total pagado.
* **Total cobrado en la cadena**.
* **Pagos por rango de fechas**: `aaaa-MM-dd HH:mm:ss`.
* **Gestión manual (CRUD)** de pagos.

---

## 9. Reportes y estadísticas

Menú del módulo:

```
1) Listado de una tabla o vista
2) Exportar una tabla a CSV
3) Exportar una tabla a JSON
4) Exportar TODAS las tablas (CSV + JSON)
5) Resumen general del negocio
6) Estadisticas de peliculas en inventario
7) Aging de cuentas por cobrar
8) Aging de cuentas por cobrar por cliente
9) Rentas por tienda / ciudad / pais / cliente
10) Cobros por tienda / ciudad / pais / cliente
11) Peliculas mas rentadas
12) Actores y peliculas (resumen y ranking)
13) Rentas por categoria
14) Estado de las rentas abiertas
15) Generar paquete completo de reportes
```

Cada reporte se imprime en pantalla y luego pregunta si desea **exportarlo** a CSV o JSON.

### 9.1. Ejemplo: aging de cuentas por cobrar

```
=== AGING DE CUENTAS POR COBRAR ===
+---------------------+-------------------+-----------------+------------+
| Rango de antiguedad | Cantidad de rentas | Monto pendiente | Porcentaje |
+=====================+===================+=================+============+
| 0 - 7 dias          | 0                 | 0.00            | 0.00       |
| 8 - 30 dias         | 0                 | 0.00            | 0.00       |
| 31 - 60 dias        | 0                 | 0.00            | 0.00       |
| 61 - 90 dias        | 0                 | 0.00            | 0.00       |
| mas de 90 dias      | 183               | 515.17          | 100.00     |
| TOTAL               | 183               | 515.17          | 100.00     |
+---------------------+-------------------+-----------------+------------+
```

### 9.2. Archivos generados

```
salidas/
├── tablas/          una exportación por tabla o vista (film.csv, film.json, ...)
└── estadisticas/    un archivo por indicador (aging_cuentas_por_cobrar.csv, ...)
```

* **CSV**: UTF-8 con BOM, separador `;`, se abre directamente en Excel.
* **JSON**: arreglo de objetos con dos espacios de indentación.

---

## 10. Utilidades

* **Probar la conexión**: muestra la versión del servidor.
* **Validar documento**: comprueba una cédula dominicana (incluido el dígito verificador) o un
  SSN con expresiones regulares.
* **Ver configuración actual**: URL, usuario, driver, carpeta de reportes y filas por página.

---

## 11. Preguntas frecuentes

**¿Puedo usar otra base de datos con el mismo esquema?**
Sí. Cambie la URL JDBC y el usuario en `config/db.properties`.

**¿Dónde quedan los reportes?**
En la carpeta indicada por `sakila.report.dir` (por defecto `salidas/`).

**¿Por qué la fecha de renta no es la que escribí?**
La base sakila tiene triggers (`rental_date`, `payment_date`) que fijan la fecha con `NOW()`.
La aplicación recarga el registro y muestra la fecha realmente guardada.

**¿Se puede usar sin conexión?**
No: todos los datos viven en MySQL. Si no hay conexión, la aplicación lo informa al iniciar.

**El texto con tildes se ve raro en la consola.**
Ejecute `run.bat` (configura la consola en UTF-8 con `chcp 65001`) o use Windows Terminal.
