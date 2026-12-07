package com.streamflix.service;

import com.streamflix.model.Movie;

/** Una película recomendada junto con su puntaje de afinidad (0.0 - 1.0). */
public class Recommendation {

    private final Movie movie;
    private final double score;

    public Recommendation(Movie movie, double score) {
        this.movie = movie;
        this.score = score;
    }

    public Movie getMovie() { return movie; }

    public double getScore() { return score; }
}
