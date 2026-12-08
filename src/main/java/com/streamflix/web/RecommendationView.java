package com.streamflix.web;

import com.streamflix.model.Genre;
import java.util.List;

public class RecommendationView {

    private final int movieId;
    private final String title;
    private final List<Genre> genres;
    private final int year;
    private final double score;
    private final String scale;

    public RecommendationView(int movieId, String title, List<Genre> genres,
                              int year, double score, String scale) {
        this.movieId = movieId;
        this.title = title;
        this.genres = genres;
        this.year = year;
        this.score = score;
        this.scale = scale;
    }

    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public List<Genre> getGenres() { return genres; }
    public int getYear() { return year; }
    public double getScore() { return score; }
    public String getScale() { return scale; }
}