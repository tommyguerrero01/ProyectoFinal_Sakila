package com.sakila.views;

import com.sakila.config.AppConfig;
import com.sakila.controllers.ActorController;
import com.sakila.controllers.AddressController;
import com.sakila.controllers.CategoryController;
import com.sakila.controllers.CityController;
import com.sakila.controllers.CountryController;
import com.sakila.controllers.CustomerController;
import com.sakila.controllers.FilmActorController;
import com.sakila.controllers.FilmCategoryController;
import com.sakila.controllers.FilmController;
import com.sakila.controllers.InventoryController;
import com.sakila.controllers.LanguageController;
import com.sakila.controllers.PaymentController;
import com.sakila.controllers.RentalController;
import com.sakila.controllers.StaffController;
import com.sakila.controllers.StoreController;
import com.sakila.data.Db;
import com.sakila.exceptions.DataAccessException;
import com.sakila.exceptions.ValidationException;
import com.sakila.models.Customer;
import com.sakila.models.Film;
import com.sakila.models.Rental;
import com.sakila.models.Staff;
import com.sakila.util.Formats;
import com.sakila.util.Validators;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Vista principal de la aplicacion. Arma los menus, conecta las vistas con los
 * controladores y ejecuta los flujos de negocio (rentar, devolver, cobrar).
 *
 * <p>Es la capa de presentacion del patron MVC: no contiene SQL ni reglas de
 * base de datos, solo captura datos y muestra resultados.</p>
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class MainView {

    /** Configuracion de la aplicacion. */
    private final AppConfig config = AppConfig.get();

    /** Vista de reportes. */
    private final ReportView reportes = new ReportView();

    /** Controlador de peliculas. */
    private final FilmController peliculas = new FilmController();

    /** Controlador de actores. */
    private final ActorController actores = new ActorController();

    /** Controlador de categorias. */
    private final CategoryController categorias = new CategoryController();

    /** Controlador de idiomas. */
    private final LanguageController idiomas = new LanguageController();

    /** Controlador de paises. */
    private final CountryController paises = new CountryController();

    /** Controlador de ciudades. */
    private final CityController ciudades = new CityController();

    /** Controlador de direcciones. */
    private final AddressController direcciones = new AddressController();

    /** Controlador de empleados. */
    private final StaffController empleados = new StaffController();

    /** Controlador de tiendas. */
    private final StoreController tiendas = new StoreController();

    /** Controlador de clientes. */
    private final CustomerController clientes = new CustomerController();

    /** Controlador de inventario. */
    private final InventoryController inventario = new InventoryController();

    /** Controlador de rentas. */
    private final RentalController rentas = new RentalController();

    /** Controlador de pagos. */
    private final PaymentController pagos = new PaymentController();

    /** Controlador de la composicion pelicula-actor. */
    private final FilmActorController filmActores = new FilmActorController();

    /** Controlador de la composicion pelicula-categoria. */
    private final FilmCategoryController filmCategorias = new FilmCategoryController();

    /**
     * Inicia la aplicacion: muestra el encabezado y el menu principal.
     */
    public void iniciar() {
        encabezado();
        while (true) {
            int opcion = new Menu("MENU PRINCIPAL - SAKILA ORM DATA MANAGER")
                    .agregar("Catalogos y mantenimientos (actor, categoria, idioma, pais...)")
                    .agregar("Peliculas (catalogo, busquedas, actores)")
                    .agregar("Clientes")
                    .agregar("Inventario (copias por tienda y disponibilidad)")
                    .agregar("Rentas (rentar, devolver, vencidas)")
                    .agregar("Pagos y cobranzas")
                    .agregar("Reportes y estadisticas")
                    .agregar("Utilidades (conexion, validaciones, informacion)")
                    .conSalida("Salir")
                    .mostrar();
            if (opcion == 0) {
                System.out.println("\nGracias por usar Sakila ORM Data Manager. Hasta pronto.");
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        menuCatalogos();
                        break;
                    case 2:
                        menuPeliculas();
                        break;
                    case 3:
                        menuClientes();
                        break;
                    case 4:
                        menuInventario();
                        break;
                    case 5:
                        menuRentas();
                        break;
                    case 6:
                        menuPagos();
                        break;
                    case 7:
                        reportes.mostrar();
                        break;
                    case 8:
                        menuUtilidades();
                        break;
                    default:
                        break;
                }
            } catch (ValidationException ex) {
                System.out.println("\n[!] " + ex.getMessage());
                ConsoleInput.pausa();
            } catch (DataAccessException ex) {
                System.out.println("\n[!] Error de base de datos: " + ex.getMessage());
                ConsoleInput.pausa();
            }
        }
    }

    /**
     * Muestra el encabezado de la aplicacion y el estado de la conexion.
     */
    private void encabezado() {
        System.out.println();
        System.out.println("========================================================================");
        System.out.println("      SAKILA ORM DATA MANAGER  -  INF514 Programacion II (Java)");
        System.out.println("        Universidad Autonoma de Santo Domingo (UASD)");
        System.out.println("        Autor: Tommy Guerrero - Matricula 100538673");
        System.out.println("------------------------------------------------------------------------");
        System.out.println("  Base de datos : sakila");
        System.out.println("  Conexion      : " + config.descripcionConexion());
        try {
            String version = Db.get().probarConexion();
            System.out.println("  Estado        : CONECTADO (servidor " + version + ")");
        } catch (DataAccessException ex) {
            System.out.println("  Estado        : SIN CONEXION");
            System.out.println("  Detalle       : " + ex.getMessage());
            System.out.println("  Ayuda         : revise el archivo config/db.properties");
        }
        System.out.println("  Reportes      : carpeta " + config.carpetaReportes());
        System.out.println("========================================================================");
    }

    /**
     * Menu de catalogos y mantenimientos.
     */
    private void menuCatalogos() {
        while (true) {
            int opcion = new Menu("CATALOGOS Y MANTENIMIENTOS")
                    .agregar("Actores")
                    .agregar("Categorias")
                    .agregar("Idiomas")
                    .agregar("Paises")
                    .agregar("Ciudades")
                    .agregar("Direcciones")
                    .agregar("Empleados")
                    .agregar("Tiendas")
                    .agregar("Composicion Pelicula - Actor")
                    .agregar("Composicion Pelicula - Categoria")
                    .mostrar();
            switch (opcion) {
                case 0:
                    return;
                case 1:
                    new CrudView<com.sakila.models.Actor>(actores).mostrar();
                    break;
                case 2:
                    new CrudView<com.sakila.models.Category>(categorias).mostrar();
                    break;
                case 3:
                    new CrudView<com.sakila.models.Language>(idiomas).mostrar();
                    break;
                case 4:
                    new CrudView<com.sakila.models.Country>(paises).mostrar();
                    break;
                case 5:
                    new CrudView<com.sakila.models.City>(ciudades).mostrar();
                    break;
                case 6:
                    new CrudView<com.sakila.models.Address>(direcciones).mostrar();
                    break;
                case 7:
                    new CrudView<com.sakila.models.Staff>(empleados).mostrar();
                    break;
                case 8:
                    new CrudView<com.sakila.models.Store>(tiendas).mostrar();
                    break;
                case 9:
                    new CrudView<com.sakila.models.FilmActor>(filmActores).mostrar();
                    break;
                case 10:
                    new CrudView<com.sakila.models.FilmCategory>(filmCategorias).mostrar();
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * Menu del catalogo de peliculas.
     */
    private void menuPeliculas() {
        while (true) {
            int opcion = new Menu("PELICULAS")
                    .agregar("Gestion de peliculas (CRUD)")
                    .agregar("Buscar por titulo")
                    .agregar("Peliculas de un actor")
                    .agregar("Peliculas de una categoria")
                    .agregar("Peliculas con existencias en una tienda")
                    .agregar("Actores de una pelicula")
                    .agregar("Peliculas mas caras de rentar")
                    .mostrar();
            if (opcion == 0) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        new CrudView<Film>(peliculas).mostrar();
                        break;
                    case 2:
                        buscarPeliculas();
                        break;
                    case 3:
                        peliculasDeActor();
                        break;
                    case 4:
                        peliculasDeCategoria();
                        break;
                    case 5:
                        peliculasDeTienda();
                        break;
                    case 6:
                        actoresDePelicula();
                        break;
                    case 7:
                        Listado.imprimir("Peliculas mas caras de rentar", peliculas.masCaras(10));
                        break;
                    default:
                        break;
                }
            } catch (ValidationException ex) {
                System.out.println("\n[!] " + ex.getMessage());
            } catch (DataAccessException ex) {
                System.out.println("\n[!] Error de base de datos: " + ex.getMessage());
            }
            ConsoleInput.pausa();
        }
    }

    /**
     * Busca peliculas por su titulo.
     */
    private void buscarPeliculas() {
        String texto = ConsoleInput.leerObligatorio("Titulo (o parte del titulo)");
        List<Film> encontradas = peliculas.buscarPorTitulo(texto);
        Listado.imprimir("Peliculas encontradas", acotar(encontradas, 30));
    }

    /**
     * Lista las peliculas de un actor.
     */
    private void peliculasDeActor() {
        Listado.imprimir("Actores registrados (primeros 10)", acotar(actores.listar(), 10));
        Integer actorId = ConsoleInput.leerEntero("ID del actor", null);
        if (actorId == null) {
            return;
        }
        com.sakila.models.Actor actor = actores.obtener(actorId);
        Listado.imprimir("Peliculas de " + actor.getFirstName() + " " + actor.getLastName(),
                acotar(peliculas.porActor(actorId), 30));
    }

    /**
     * Lista las peliculas de una categoria.
     */
    private void peliculasDeCategoria() {
        Listado.imprimir("Categorias", categorias.listar());
        Integer categoryId = ConsoleInput.leerEntero("ID de la categoria", null);
        if (categoryId == null) {
            return;
        }
        com.sakila.models.Category categoria = categorias.obtener(categoryId);
        Listado.imprimir("Peliculas de la categoria " + categoria.getName(),
                acotar(peliculas.porCategoria(categoryId), 30));
    }

    /**
     * Lista las peliculas con copias en una tienda.
     */
    private void peliculasDeTienda() {
        Listado.imprimir("Tiendas", tiendas.listar());
        Integer storeId = ConsoleInput.leerEntero("ID de la tienda", null);
        if (storeId == null) {
            return;
        }
        Listado.imprimir("Peliculas con existencias en la tienda " + storeId,
                acotar(peliculas.porTienda(storeId), 30));
    }

    /**
     * Lista los actores que participan en una pelicula.
     */
    private void actoresDePelicula() {
        Integer filmId = ConsoleInput.leerEntero("ID de la pelicula", null);
        if (filmId == null) {
            return;
        }
        Film pelicula = peliculas.obtener(filmId);
        Listado.imprimir("Actores de '" + pelicula.getTitle() + "'", actores.dePelicula(filmId));
    }

    /**
     * Menu de clientes.
     */
    private void menuClientes() {
        while (true) {
            int opcion = new Menu("CLIENTES")
                    .agregar("Gestion de clientes (CRUD)")
                    .agregar("Clientes activos")
                    .agregar("Clientes de una tienda")
                    .agregar("Buscar por apellido")
                    .agregar("Historial de rentas de un cliente")
                    .agregar("Pagos de un cliente")
                    .mostrar();
            if (opcion == 0) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        new CrudView<Customer>(clientes).mostrar();
                        break;
                    case 2:
                        Listado.imprimir("Clientes activos", acotar(clientes.activos(), 30));
                        break;
                    case 3:
                        Listado.imprimir("Tiendas", tiendas.listar());
                        Integer storeId = ConsoleInput.leerEntero("ID de la tienda", null);
                        if (storeId != null) {
                            Listado.imprimir("Clientes de la tienda " + storeId,
                                    acotar(clientes.porTienda(storeId), 30));
                        }
                        break;
                    case 4:
                        String apellido = ConsoleInput.leerObligatorio("Apellido (o parte)");
                        Listado.imprimir("Clientes encontrados", acotar(clientes.buscarPorApellido(apellido), 30));
                        break;
                    case 5:
                        historialCliente();
                        break;
                    case 6:
                        pagosDeCliente();
                        break;
                    default:
                        break;
                }
            } catch (ValidationException ex) {
                System.out.println("\n[!] " + ex.getMessage());
            } catch (DataAccessException ex) {
                System.out.println("\n[!] Error de base de datos: " + ex.getMessage());
            }
            ConsoleInput.pausa();
        }
    }

    /**
     * Muestra el historial de rentas de un cliente.
     */
    private void historialCliente() {
        Integer customerId = ConsoleInput.leerEntero("ID del cliente", null);
        if (customerId == null) {
            return;
        }
        Customer cliente = clientes.obtener(customerId);
        Listado.imprimir("Rentas de " + cliente.getFirstName() + " " + cliente.getLastName(),
                acotar(rentas.porCliente(customerId), 30));
    }

    /**
     * Muestra los pagos de un cliente.
     */
    private void pagosDeCliente() {
        Integer customerId = ConsoleInput.leerEntero("ID del cliente", null);
        if (customerId == null) {
            return;
        }
        Listado.imprimir("Pagos del cliente " + customerId, acotar(pagos.porCliente(customerId), 30));
        System.out.println("Total pagado: " + Formats.dinero(pagos.totalPorCliente(customerId)));
    }

    /**
     * Menu de inventario.
     */
    private void menuInventario() {
        while (true) {
            int opcion = new Menu("INVENTARIO")
                    .agregar("Gestion de inventario (CRUD)")
                    .agregar("Copias de una tienda")
                    .agregar("Copias de una pelicula")
                    .agregar("Disponibilidad de una pelicula")
                    .agregar("Copias disponibles de una tienda")
                    .mostrar();
            if (opcion == 0) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        new CrudView<com.sakila.models.Inventory>(inventario).mostrar();
                        break;
                    case 2:
                        copiasDeTienda();
                        break;
                    case 3:
                        copiasDePelicula();
                        break;
                    case 4:
                        disponibilidad();
                        break;
                    case 5:
                        Listado.imprimir("Tiendas", tiendas.listar());
                        Integer storeId = ConsoleInput.leerEntero("ID de la tienda", null);
                        if (storeId != null) {
                            Listado.imprimir("Copias disponibles en la tienda " + storeId,
                                    acotar(inventario.disponiblesPorTienda(storeId), 30));
                        }
                        break;
                    default:
                        break;
                }
            } catch (ValidationException ex) {
                System.out.println("\n[!] " + ex.getMessage());
            } catch (DataAccessException ex) {
                System.out.println("\n[!] Error de base de datos: " + ex.getMessage());
            }
            ConsoleInput.pausa();
        }
    }

    /**
     * Lista las copias de inventario de una tienda.
     */
    private void copiasDeTienda() {
        Listado.imprimir("Tiendas", tiendas.listar());
        Integer storeId = ConsoleInput.leerEntero("ID de la tienda", null);
        if (storeId != null) {
            Listado.imprimir("Copias de la tienda " + storeId, acotar(inventario.porTienda(storeId), 30));
        }
    }

    /**
     * Lista las copias de inventario de una pelicula.
     */
    private void copiasDePelicula() {
        Integer filmId = ConsoleInput.leerEntero("ID de la pelicula", null);
        if (filmId != null) {
            Listado.imprimir("Copias de la pelicula " + filmId, inventario.porPelicula(filmId));
        }
    }

    /**
     * Muestra la disponibilidad de una pelicula.
     */
    private void disponibilidad() {
        Integer filmId = ConsoleInput.leerEntero("ID de la pelicula", null);
        if (filmId == null) {
            return;
        }
        Film pelicula = peliculas.obtener(filmId);
        long total = inventario.totalCopias(filmId);
        long libres = inventario.disponibles(filmId);
        System.out.println();
        System.out.println("Pelicula : " + pelicula.getTitle());
        System.out.println("Copias   : " + total);
        System.out.println("Libres   : " + libres);
        System.out.println("Rentadas : " + (total - libres));
    }

    /**
     * Menu de rentas.
     */
    private void menuRentas() {
        while (true) {
            int opcion = new Menu("RENTAS")
                    .agregar("Rentar una pelicula")
                    .agregar("Devolver una pelicula")
                    .agregar("Rentas activas (sin devolver)")
                    .agregar("Rentas vencidas")
                    .agregar("Rentas de un cliente")
                    .agregar("Rentas de una tienda")
                    .agregar("Gestion manual de rentas (CRUD)")
                    .agregar("Cuenta por cobrar total")
                    .mostrar();
            if (opcion == 0) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        rentarPelicula();
                        break;
                    case 2:
                        devolverPelicula();
                        break;
                    case 3:
                        Listado.imprimir("Rentas activas", acotar(rentas.activas(), 30));
                        break;
                    case 4:
                        Listado.imprimir("Rentas vencidas", acotar(rentas.vencidas(), 30));
                        break;
                    case 5:
                        historialCliente();
                        break;
                    case 6:
                        rentasDeTienda();
                        break;
                    case 7:
                        new CrudView<Rental>(rentas).mostrar();
                        break;
                    case 8:
                        System.out.println("\nCuenta por cobrar total: " + Formats.dinero(rentas.totalPendiente()));
                        break;
                    default:
                        break;
                }
            } catch (ValidationException ex) {
                System.out.println("\n[!] " + ex.getMessage());
            } catch (DataAccessException ex) {
                System.out.println("\n[!] Error de base de datos: " + ex.getMessage());
            }
            ConsoleInput.pausa();
        }
    }

    /**
     * Flujo guiado para rentar una pelicula.
     */
    private void rentarPelicula() {
        System.out.println();
        System.out.println("--- NUEVA RENTA ---");
        List<Customer> activos = clientes.activos();
        if (activos.isEmpty()) {
            System.out.println("No hay clientes activos registrados.");
            return;
        }
        Listado.imprimir("Clientes activos (primeros 10)", acotar(activos, 10));
        Integer customerId = ConsoleInput.leerEntero("ID del cliente", null);
        if (customerId == null) {
            return;
        }
        Customer cliente = clientes.obtener(customerId);

        String texto = ConsoleInput.leerObligatorio("Titulo de la pelicula (o parte)");
        List<Film> encontradas = peliculas.buscarPorTitulo(texto);
        if (encontradas.isEmpty()) {
            System.out.println("No se encontraron peliculas con ese titulo.");
            return;
        }
        Listado.imprimir("Peliculas encontradas", acotar(encontradas, 10));
        Integer filmId = ConsoleInput.leerEntero("ID de la pelicula", null);
        if (filmId == null) {
            return;
        }
        Film pelicula = peliculas.obtener(filmId);

        int storeId = cliente.getStoreId() == null ? 1 : cliente.getStoreId().intValue();
        Integer otra = ConsoleInput.leerEntero("ID de la tienda (ENTER = tienda del cliente: " + storeId + ")", null);
        if (otra != null) {
            storeId = otra.intValue();
        }
        List<Staff> personal = empleados.getDao().buscarPor("store_id", storeId);
        Listado.imprimir("Empleados de la tienda " + storeId, personal);
        Integer staffId = ConsoleInput.leerEntero("ID del empleado que atiende", null);
        if (staffId == null) {
            return;
        }

        Rental renta = rentas.rentar(customerId.intValue(), filmId.intValue(), storeId, staffId.intValue());
        System.out.println();
        System.out.println("[OK] Renta #" + renta.getRentalId() + " registrada correctamente.");
        System.out.println("     Cliente   : " + cliente.getFirstName() + " " + cliente.getLastName()
                + " (ID " + cliente.getCustomerId() + ")");
        System.out.println("     Pelicula  : " + pelicula.getTitle());
        System.out.println("     Fecha     : " + Formats.fechaHora(renta.getRentalDate()));
        System.out.println("     Cobro     : " + Formats.dinero(pelicula.getRentalRate()));
        int dias = pelicula.getRentalDuration() == null ? 3 : pelicula.getRentalDuration().intValue();
        System.out.println("     Devolucion: " + Formats.fechaHora(renta.getRentalDate().plusDays(dias)));
    }

    /**
     * Flujo para registrar la devolucion de una renta.
     */
    private void devolverPelicula() {
        Integer rentalId = ConsoleInput.leerEntero("ID de la renta", null);
        if (rentalId == null) {
            return;
        }
        Rental renta = rentas.obtener(rentalId);
        System.out.println("\nRenta #" + renta.getRentalId() + " del " + Formats.fechaHora(renta.getRentalDate()));
        Rental devuelta = rentas.devolver(rentalId.intValue());
        System.out.println("[OK] Devolucion registrada el " + Formats.fechaHora(devuelta.getReturnDate()));
    }

    /**
     * Lista las rentas de una tienda.
     */
    private void rentasDeTienda() {
        Listado.imprimir("Tiendas", tiendas.listar());
        Integer storeId = ConsoleInput.leerEntero("ID de la tienda", null);
        if (storeId != null) {
            Listado.imprimir("Rentas de la tienda " + storeId, acotar(rentas.porTienda(storeId), 30));
        }
    }

    /**
     * Menu de pagos y cobranzas.
     */
    private void menuPagos() {
        while (true) {
            int opcion = new Menu("PAGOS Y COBRANZAS")
                    .agregar("Registrar un cobro")
                    .agregar("Pagos de un cliente")
                    .agregar("Total cobrado en la cadena")
                    .agregar("Pagos por rango de fechas")
                    .agregar("Gestion manual de pagos (CRUD)")
                    .mostrar();
            if (opcion == 0) {
                return;
            }
            try {
                switch (opcion) {
                    case 1:
                        registrarCobro();
                        break;
                    case 2:
                        pagosDeCliente();
                        break;
                    case 3:
                        System.out.println("\nTotal cobrado: " + Formats.dinero(pagos.total()));
                        break;
                    case 4:
                        pagosPorRango();
                        break;
                    case 5:
                        new CrudView<com.sakila.models.Payment>(pagos).mostrar();
                        break;
                    default:
                        break;
                }
            } catch (ValidationException ex) {
                System.out.println("\n[!] " + ex.getMessage());
            } catch (DataAccessException ex) {
                System.out.println("\n[!] Error de base de datos: " + ex.getMessage());
            }
            ConsoleInput.pausa();
        }
    }

    /**
     * Registra un cobro para un cliente.
     */
    private void registrarCobro() {
        Integer customerId = ConsoleInput.leerEntero("ID del cliente", null);
        if (customerId == null) {
            return;
        }
        Integer rentalId = ConsoleInput.leerEntero("ID de la renta (ENTER si no aplica)", null);
        BigDecimal monto = ConsoleInput.leerDecimal("Monto a cobrar", null);
        if (monto == null) {
            System.out.println("Debe indicar el monto a cobrar.");
            return;
        }
        List<Staff> personal = empleados.listar();
        Listado.imprimir("Empleados", personal);
        Integer staffId = ConsoleInput.leerEntero("ID del empleado que recibe el pago", null);
        if (staffId == null) {
            return;
        }
        com.sakila.models.Payment pago = pagos.cobrar(customerId.intValue(), rentalId, monto, staffId.intValue());
        System.out.println("\n[OK] Pago #" + pago.getPaymentId() + " registrado por "
                + Formats.dinero(pago.getAmount()) + " el " + Formats.fechaHora(pago.getPaymentDate()));
    }

    /**
     * Lista los pagos de un periodo.
     */
    private void pagosPorRango() {
        System.out.println("\nEscriba las fechas en formato aaaa-MM-dd HH:mm:ss (por ejemplo 2005-05-24 00:00:00).");
        LocalDateTime inicio = ConsoleInput.leerFechaHora("Fecha inicial", null, false);
        LocalDateTime fin = ConsoleInput.leerFechaHora("Fecha final", null, false);
        Listado.imprimir("Pagos del periodo", acotar(pagos.porRango(inicio, fin), 30));
    }

    /**
     * Menu de utilidades.
     */
    private void menuUtilidades() {
        while (true) {
            int opcion = new Menu("UTILIDADES")
                    .agregar("Probar la conexion a la base de datos")
                    .agregar("Validar documento (cedula dominicana / SSN)")
                    .agregar("Ver configuracion actual")
                    .mostrar();
            if (opcion == 0) {
                return;
            }
            switch (opcion) {
                case 1:
                    probarConexion();
                    break;
                case 2:
                    validarDocumento();
                    break;
                case 3:
                    verConfiguracion();
                    break;
                default:
                    break;
            }
            ConsoleInput.pausa();
        }
    }

    /**
     * Prueba la conexion con MySQL e informa la version del servidor.
     */
    private void probarConexion() {
        try {
            String version = Db.get().probarConexion();
            System.out.println("\n[OK] Conexion establecida con el servidor " + version + ".");
        } catch (DataAccessException ex) {
            System.out.println("\n[!] No se pudo conectar: " + ex.getMessage());
        }
    }

    /**
     * Valida un documento de identidad usando expresiones regulares.
     */
    private void validarDocumento() {
        String tipo = ConsoleInput.leer("Tipo de documento (C = cedula dominicana, S = SSN)");
        try {
            if ("C".equalsIgnoreCase(tipo)) {
                String cedula = ConsoleInput.leerObligatorio("Cedula (000-0000000-0)");
                String normalizada = Validators.validarCedula(cedula);
                System.out.println("\n[OK] Cedula valida: " + normalizada);
            } else if ("S".equalsIgnoreCase(tipo)) {
                String ssn = ConsoleInput.leerObligatorio("SSN (000-00-0000)");
                String validado = Validators.validarSsn(ssn);
                System.out.println("\n[OK] SSN valido: " + validado);
            } else {
                System.out.println("Tipo no reconocido. Use C o S.");
            }
        } catch (ValidationException ex) {
            System.out.println("\n[!] " + ex.getMessage());
        }
    }

    /**
     * Muestra la configuracion con la que trabaja la aplicacion.
     */
    private void verConfiguracion() {
        System.out.println();
        System.out.println("Archivo de configuracion : db.properties (o config/db.properties)");
        System.out.println("URL JDBC                 : " + config.url());
        System.out.println("Usuario                  : " + config.usuario());
        System.out.println("Driver                   : " + config.driver());
        System.out.println("Carpeta de reportes      : " + config.carpetaReportes());
        System.out.println("Filas por pagina         : " + config.filasPorPagina());
    }

    /**
     * Recorta una lista a la cantidad maxima indicada.
     *
     * @param lista  lista original
     * @param maximo cantidad maxima de elementos
     * @param <T>    tipo de los elementos
     * @return la lista recortada
     */
    private static <T> List<T> acotar(List<T> lista, int maximo) {
        if (lista.size() <= maximo) {
            return lista;
        }
        return new ArrayList<T>(lista.subList(0, maximo));
    }
}
