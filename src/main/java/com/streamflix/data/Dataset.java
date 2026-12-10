package com.streamflix.data;

import com.streamflix.model.Movie;
import com.streamflix.model.Rating;
import com.streamflix.model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Contenedor en memoria de películas, usuarios y ratings, con índices de consulta rápida. */
public class Dataset {

    private final List<Movie> movies;
    private final List<User> users;
    private final List<Rating> ratings;
    private final Map<Integer, Movie> movieById = new HashMap<>();
    private final Map<Integer, User> userById = new HashMap<>();
    private final Map<Integer, List<Rating>> ratingsByUser = new HashMap<>();
    private final Map<Integer, List<Rating>> ratingsByMovie = new HashMap<>();

    public Dataset(List<Movie> movies, List<User> users, List<Rating> ratings) {
        this.movies = new ArrayList<>(movies);
        this.users = new ArrayList<>(users);
        this.ratings = new ArrayList<>(ratings);
        for (Movie m : movies) movieById.put(m.getId(), m);
        for (User u : users) userById.put(u.getId(), u);
        rebuildIndexes();
    }

    private void rebuildIndexes() {
        ratingsByUser.clear();
        ratingsByMovie.clear();
        for (Rating r : ratings) {
            ratingsByUser.computeIfAbsent(r.getUserId(), k -> new ArrayList<>()).add(r);
            ratingsByMovie.computeIfAbsent(r.getMovieId(), k -> new ArrayList<>()).add(r);
        }
    }

   public synchronized void addOrUpdateRating(Rating rating) {
        for (int i = 0; i < ratings.size(); i++) {
            Rating existing = ratings.get(i);
            if (existing.getUserId() == rating.getUserId()
                    && existing.getMovieId() == rating.getMovieId()) {
                ratings.remove(i);
                ratings.add(rating);
                rebuildIndexes();
                return;
            }
        }
        ratings.add(rating);
        rebuildIndexes();
    }

    public List<Movie> getMovies() { return Collections.unmodifiableList(movies); }
    public List<User> getUsers() { return Collections.unmodifiableList(users); }
    public List<Rating> getRatings() { return Collections.unmodifiableList(ratings); }

    public Movie getMovie(int id) { return movieById.get(id); }
    public User getUser(int id) { return userById.get(id); }

    public List<Rating> getRatingsByUser(int userId) {
        return ratingsByUser.getOrDefault(userId, Collections.emptyList());
    }

    public List<Rating> getRatingsByMovie(int movieId) {
        return ratingsByMovie.getOrDefault(movieId, Collections.emptyList());
    }
}