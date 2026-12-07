# Evidencias de ejecución — Sakila ORM Data Manager

Capturas reales de la aplicación ejecutada contra la base de datos `sakila` completa
(1 000 películas, 4 581 copias de inventario, 200 actores, 599 clientes, 16 044 rentas y
16 044 pagos) en **MySQL 8.0.46**, con la configuración de `config/db.properties`.

---

## 1. Inicio y conexión

```
========================================================================
      SAKILA ORM DATA MANAGER  -  INF514 Programacion II (Java)
        Universidad Autonoma de Santo Domingo (UASD)
------------------------------------------------------------------------
  Base de datos : sakila
  Conexion      : root @ jdbc:mysql://localhost:3306/sakila?useSSL=false...
  Estado        : CONECTADO (servidor 8.0.46)
  Reportes      : carpeta salidas
========================================================================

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

---

## 2. Listado de una entidad (actores)

```
=== Listado de Actor ===
+----------+-----------+--------------+
| ID Actor | Nombre    | Apellido     |
+==========+===========+==============+
| 1        | PENELOPE  | GUINESS      |
| 2        | NICK      | WAHLBERG     |
| 3        | ED        | CHASE        |
| 4        | JENNIFER  | DAVIS        |
| 5        | JOHNNY    | LOLLOBRIGIDA |
| 6        | BETTE     | NICHOLSON    |
| 7        | GRACE     | MOSTEL       |
| 8        | MATTHEW   | JOHANSSON    |
| 9        | JOE       | SWANK        |
| 10       | CHRISTIAN | GABLE        |
| 11       | ZERO      | CAGE         |
| 12       | KARL      | BERRY        |
| 13       | UMA       | WOOD         |
| 14       | VIVIEN    | BERGEN       |
| 15       | CUBA      | OLIVIER      |
+----------+-----------+--------------+
Total de registros: 15
Mostrando 15 de 201 registros.
¿Desea ver todos los registros? (S/N) [N]:
```

---

## 3. Alta de un registro (actor)

```
--- Nuevo registro de Actor ---

[Nombre]
Nombre: PRUEBA
[Apellido]
Apellido: ESTUDIANTE

[OK] Registro creado. Llave: ID Actor=201
```

---

## 4. Renta de una película (transacción renta + pago)

```
--- NUEVA RENTA ---

=== Clientes activos (primeros 10) ===
+------------+--------------+-----------+----------+------------------------------------+
| ID Cliente | ID Tienda    | Nombre    | Apellido | Correo electronico                 |
+------------+--------------+-----------+----------+------------------------------------+
| 1          | 1 - Tienda 1 | MARY      | SMITH    | MARY.SMITH@sakilacustomer.org      |
| 2          | 1 - Tienda 1 | PATRICIA  | JOHNSON  | PATRICIA.JOHNSON@sakilacustomer... |
| 3          | 1 - Tienda 1 | LINDA     | WILLIAMS | LINDA.WILLIAMS@sakilacustomer.org  |
| ...        | ...          | ...       | ...      | ...                                |
+------------+--------------+-----------+----------+------------------------------------+

ID del cliente: 1
Titulo de la pelicula (o parte): ACADEMY

=== Peliculas encontradas ===
+------------------+------------------------------------+--------------+-------------+
| ID Pelicula      | Titulo                             | Anio de ...  | ID Idioma   |
+------------------+------------------------------------+--------------+-------------+
| 1                | ACADEMY DINOSAUR                   | 2006         | 1 - English |
| 158              | VICTORY ACADEMY                    | 2006         | 1 - English |
+------------------+------------------------------------+--------------+-------------+

ID de la pelicula: 1
ID de la tienda (ENTER = tienda del cliente: 1):
ID del empleado que atiende: 1

[OK] Renta #16050 registrada correctamente.
     Cliente   : MARY SMITH (ID 1)
     Pelicula  : ACADEMY DINOSAUR
     Fecha     : 2026-11-29 18:47
     Cobro     : 0.99
     Devolucion: 2026-12-05 18:47
```

---

## 5. Devolución

```
ID de la renta: 16050

Renta #16050 del 2026-11-29 18:47
[OK] Devolucion registrada el 2026-11-29 18:47
```

---

## 6. Disponibilidad de inventario

```
Pelicula : ACADEMY DINOSAUR
Copias   : 8
Libres   : 7
Rentadas : 1
```

> La única copia ocupada corresponde a una renta histórica de sakila (2005) que sigue sin
> devolverse; el sistema la detecta y no la ofrece para una renta nueva.

---

## 7. Aging de cuentas por cobrar

```
=== AGING DE CUENTAS POR COBRAR ===
+---------------------+--------------------+-----------------+------------+
| Rango de antiguedad | Cantidad de rentas | Monto pendiente | Porcentaje |
+=====================+====================+=================+============+
| 0 - 7 dias          | 0                  | 0.00            | 0.00       |
| 8 - 30 dias         | 0                  | 0.00            | 0.00       |
| 31 - 60 dias        | 0                  | 0.00            | 0.00       |
| 61 - 90 dias        | 0                  | 0.00            | 0.00       |
| mas de 90 dias      | 183                | 515.17          | 100.00     |
| TOTAL               | 183                | 515.17          | 100.00     |
+---------------------+--------------------+-----------------+------------+
```

---

## 8. Validación con expresiones regulares

```
Opcion: Tipo de documento (C = cedula dominicana, S = SSN): C
Cedula (000-0000000-0): 001-1234567-3

[OK] Cedula valida: 001-1234567-3
```

Cédula con dígito verificador incorrecto:

```
[!] La cedula no es valida: el digito verificador no coincide.
```

---

## 9. Resumen general del negocio

| Indicador | Valor |
|---|---|
| Películas | 1 000 |
| Copias en inventario | 4 581 |
| Actores | 200 |
| Clientes | 599 |
| Rentas | 16 044 |
| Pagos | 16 044 |
| Total cobrado | 67 406.56 |
| Cuenta por cobrar | 515.17 |
| Promedio por pago | 4.20 |
| Rentas por cliente | 26.78 |

---

## 10. Exportación de reportes

```
Sakila ORM Data Manager - generacion de reportes
Conexion: root @ jdbc:mysql://localhost:3306/sakila?useSSL=false&...
Servidor: 8.0.46
Objetos de la base de datos: 23
Generando archivos...
[OK] Se generaron 80 archivos.
   - ...\salidas\tablas\film.csv
   - ...\salidas\tablas\film.json
   - ...\salidas\estadisticas\aging_cuentas_por_cobrar.csv
   - ...\salidas\estadisticas\resumen_general.json
```

Se generan 40 archivos CSV y 40 archivos JSON (23 tablas/vistas × 2 formatos + 17 indicadores
× 2 formatos). Los 40 archivos JSON fueron validados con un analizador JSON: todos son arreglos
de objetos válidos.
