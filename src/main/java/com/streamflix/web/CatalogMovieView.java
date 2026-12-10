package com.streamflix.web;

import com.streamflix.model.Genre;
import java.util.List;

public class CatalogMovieView {

    private final int id;
    private final String title;
    private final List<Genre> genres;
    private final int year;
    private final int durationMinutes;
    private final double popularity;
    private final String posterUrl;
    private final String videoUrl;

    public CatalogMovieView(int id, String title, List<Genre> genres, int year,
                            int durationMinutes, double popularity,
                            String posterUrl, String videoUrl) {
        this.id = id;
        this.title = title;
        this.genres = genres;
        this.year = year;
        this.durationMinutes = durationMinutes;
        this.popularity = popularity;
        this.posterUrl = posterUrl;
        this.videoUrl = videoUrl;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public List<Genre> getGenres() { return genres; }
    public int getYear() { return year; }
    public int getDurationMinutes() { return durationMinutes; }
    public double getPopularity() { return popularity; }
    public String getPosterUrl() { return posterUrl; }
    public String getVideoUrl() { return videoUrl; }
}