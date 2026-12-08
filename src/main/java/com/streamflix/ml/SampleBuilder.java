package com.streamflix.ml;

import com.streamflix.data.Dataset;
import com.streamflix.model.Movie;
import com.streamflix.model.Rating;
import com.streamflix.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Convierte cada Rating del Dataset en un Sample.
 * Atributos (en este orden): edad, año, duración, popularidad, afinidadGenero.
 * Etiqueta: liked = score >= 4.0.
 */
public class SampleBuilder {

    public static final double LIKE_THRESHOLD = 4.0;

    private final Dataset data;

    public SampleBuilder(Dataset data) {
        this.data = data;
    }

/** Una muestra por cada rating del dataset (comportamiento de la Fase 3). */
    public List<Sample> build() {
        return build(data.getRatings());
    }

    /**
     * Una muestra por cada rating de 'targets'. La afinidad se calcula SOLO con
     * los ratings del Dataset recibido en el constructor (usar el de entrenamiento).
     */
    public List<Sample> build(List<Rating> targets) {
        List<Sample> samples = new ArrayList<>();
        for (Rating rating : targets) {
            User user = data.getUser(rating.getUserId());
            Movie movie = data.getMovie(rating.getMovieId());
            double[] features = {
                user.getAge(),
                movie.getYear(),
                movie.getDurationMinutes(),
                movie.getPopularity(),
                genreAffinity(rating, movie)
            };
            samples.add(new Sample(user.getId(), movie.getId(), features,
                    rating.getScore() >= LIKE_THRESHOLD));
        }
        return samples;
    }

    /**
     * Fracción (0.0 - 1.0) de las películas que el usuario valoró bien
     * que comparten algún género con 'movie'.
     * Excluye el propio rating evaluado para evitar fuga de datos.
     * Si no le queda ninguna película valorada bien, devuelve 0.0.
     */
    private double genreAffinity(Rating target, Movie movie) {
        int liked = 0;
        int shared = 0;
        for (Rating other : data.getRatingsByUser(target.getUserId())) {
            if (other.getMovieId() == target.getMovieId()) {
                continue;
            }
            if (other.getScore() < LIKE_THRESHOLD) {
                continue;
            }
            liked++;
            Movie otherMovie = data.getMovie(other.getMovieId());
            if (!Collections.disjoint(otherMovie.getGenres(), movie.getGenres())) {
                shared++;
            }
        }
        return liked == 0 ? 0.0 : (double) shared / liked;
    }
}
