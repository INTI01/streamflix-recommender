package com.streamflix.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Movie {

    private final int id;
    private final String title;
    private final List<Genre> genres;
    private final int year;
    private final int durationMinutes;
    private final double popularity; // 0.0 - 1.0 (base para el Top 10 del sistema actual)

    public Movie(int id, String title, List<Genre> genres, int year,
                 int durationMinutes, double popularity) {
        this.id = id;
        this.title = title;
        this.genres = new ArrayList<>(genres);
        this.year = year;
        this.durationMinutes = durationMinutes;
        this.popularity = popularity;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public List<Genre> getGenres() { return Collections.unmodifiableList(genres); }
    public int getYear() { return year; }
    public int getDurationMinutes() { return durationMinutes; }
    public double getPopularity() { return popularity; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Movie)) return false;
        return id == ((Movie) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() {
        return "Movie{id=" + id + ", title='" + title + "', genres=" + genres
                + ", year=" + year + ", duration=" + durationMinutes + "min"
                + ", popularity=" + popularity + "}";
    }
}
