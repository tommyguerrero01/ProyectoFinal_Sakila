package com.sakila.controllers;

import com.sakila.data.dao.FilmActorDao;
import com.sakila.exceptions.ValidationException;
import com.sakila.models.FilmActor;

import java.util.List;

/**
 * Controlador MVC de la tabla de composicion <code>film_actor</code>. Asocia
 * peliculas con actores respetando la llave primaria compuesta
 * (actor_id, film_id).
 *
 * @author Tommy Guerrero (100538673)
 * @version 1.0
 */
public final class FilmActorController extends CrudController<FilmActor> {

    /** Repositorio de la composicion pelicula-actor. */
    private final FilmActorDao filmActorDao;

    /**
     * Crea el controlador de peliculas-actores.
     */
    public FilmActorController() {
        super(new FilmActorDao());
        this.filmActorDao = (FilmActorDao) getDao();
    }

    /**
     * Asocia un actor a una pelicula.
     *
     * @param actorId identificador del actor
     * @param filmId  identificador de la pelicula
     * @return la relacion creada
     */
    public FilmActor asignar(int actorId, int filmId) {
        FilmActor relacion = new FilmActor();
        relacion.setActorId(actorId);
        relacion.setFilmId(filmId);
        return crear(relacion);
    }

    /**
     * Quita la asociacion entre un actor y una pelicula.
     *
     * @param actorId identificador del actor
     * @param filmId  identificador de la pelicula
     * @return <code>true</code> si se elimino la relacion
     */
    public boolean quitar(int actorId, int filmId) {
        return eliminar(actorId, filmId);
    }

    /**
     * Devuelve las participaciones de una pelicula.
     *
     * @param filmId identificador de la pelicula
     * @return la lista de relaciones
     */
    public List<FilmActor> porPelicula(int filmId) {
        return filmActorDao.porPelicula(filmId);
    }

    /**
     * Devuelve las participaciones de un actor.
     *
     * @param actorId identificador del actor
     * @return la lista de relaciones
     */
    public List<FilmActor> porActor(int actorId) {
        return filmActorDao.porActor(actorId);
    }

    /**
     * Valida que la relacion tenga sus dos llaves.
     *
     * @param relacion relacion a validar
     */
    @Override
    protected void validar(FilmActor relacion) {
        super.validar(relacion);
        if (relacion.getActorId() == null || relacion.getActorId() <= 0) {
            throw new ValidationException("Debe indicar el actor.");
        }
        if (relacion.getFilmId() == null || relacion.getFilmId() <= 0) {
            throw new ValidationException("Debe indicar la pelicula.");
        }
    }
}
