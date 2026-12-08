package com.streamflix.web;

public class RatingView {

    private final int movieId;
    private final String title;
    private final double score;
    private final int watchedMinutes;

    public RatingView(int movieId, String title, double score, int watchedMinutes) {
        this.movieId = movieId;
        this.title = title;
        this.score = score;
        this.watchedMinutes = watchedMinutes;
    }

    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public double getScore() { return score; }
    public int getWatchedMinutes() { return watchedMinutes; }
}