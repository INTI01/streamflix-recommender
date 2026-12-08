package com.streamflix.web;

public class PredictionView {

    private final int userId;
    private final String userName;
    private final int movieId;
    private final String movieTitle;
    private final boolean liked;
    private final double probability;
    private final boolean alreadyWatched;

    public PredictionView(int userId, String userName, int movieId,
                          String movieTitle, boolean liked,
                          double probability, boolean alreadyWatched) {
        this.userId = userId;
        this.userName = userName;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.liked = liked;
        this.probability = probability;
        this.alreadyWatched = alreadyWatched;
    }

    public int getUserId() { return userId; }
    public String getUserName() { return userName; }
    public int getMovieId() { return movieId; }
    public String getMovieTitle() { return movieTitle; }
    public boolean isLiked() { return liked; }
    public double getProbability() { return probability; }
    public boolean isAlreadyWatched() { return alreadyWatched; }
}