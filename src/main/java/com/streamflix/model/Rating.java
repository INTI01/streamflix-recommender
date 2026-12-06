package com.streamflix.model;

public class Rating {

    private final int userId;
    private final int movieId;
    private final double score;        // 1.0 - 5.0
    private final int watchedMinutes;  // tiempo de visualización

    public Rating(int userId, int movieId, double score, int watchedMinutes) {
        if (score < 1.0 || score > 5.0) {
            throw new IllegalArgumentException("score debe estar entre 1.0 y 5.0: " + score);
        }
        this.userId = userId;
        this.movieId = movieId;
        this.score = score;
        this.watchedMinutes = watchedMinutes;
    }

    public int getUserId() { return userId; }
    public int getMovieId() { return movieId; }
    public double getScore() { return score; }
    public int getWatchedMinutes() { return watchedMinutes; }

    @Override
    public String toString() {
        return "Rating{user=" + userId + ", movie=" + movieId + ", score=" + score
                + ", watched=" + watchedMinutes + "min}";
    }
}
