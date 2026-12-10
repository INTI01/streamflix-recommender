package com.streamflix.web;

import com.streamflix.data.Dataset;
import com.streamflix.model.Genre;
import com.streamflix.model.Movie;
import com.streamflix.model.Rating;
import com.streamflix.model.User;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StreamingStore {

    private static final String[] SAMPLE_VIDEOS = {
        "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4",
        "https://media.w3.org/2010/05/sintel/trailer_hd.mp4",
        "https://media.w3.org/2010/05/bunny/trailer.mp4",
        "https://media.w3.org/2010/05/video/movie_300.mp4"
    };

    private final Dataset data;
    private final Map<String, Integer> emailToUserId = new HashMap<>();
    private final Map<Integer, String> userPasswords = new HashMap<>();

    public StreamingStore(Dataset data) {
        this.data = data;
        for (User u : data.getUsers()) {
            String email = buildDefaultEmail(u);
            emailToUserId.put(email, u.getId());
            userPasswords.put(u.getId(), "1234");
        }
    }

    public String buildDefaultEmail(User u) {
        String clean = u.getName().toLowerCase()
                .replace("á", "a").replace("é", "e").replace("í", "i")
                .replace("ó", "o").replace("ú", "u").replace("ñ", "n")
                .replaceAll("[^a-z0-9]", "");
        return clean + u.getId() + "@streamflix.com";
    }

    public User authenticate(String identifier, String password) {
        if (identifier == null || password == null) return null;
        String key = identifier.trim().toLowerCase();
        Integer userId = emailToUserId.get(key);
        if (userId == null) {
            try {
                userId = Integer.valueOf(key);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        String expected = userPasswords.get(userId);
        if (expected != null && expected.equals(password)) {
            return data.getUser(userId);
        }
        return null;
    }

    public synchronized User registerUser(String name, int age, String country,
                                          String email, String password,
                                          List<Genre> favoriteGenres) {
        String normEmail = email.trim().toLowerCase();
        if (emailToUserId.containsKey(normEmail)) {
            return null;
        }
        int newId = data.getUsers().size() + 1;
        User user = new User(newId, name.trim(), age, country.trim());
        data.getUsers().add(user);
        emailToUserId.put(normEmail, newId);
        userPasswords.put(newId, password);

        // Cold-start: si eligió géneros favoritos, sembramos 3 ratings iniciales
        if (favoriteGenres != null && !favoriteGenres.isEmpty()) {
            List<Movie> candidates = new ArrayList<>();
            for (Movie m : data.getMovies()) {
                for (Genre g : favoriteGenres) {
                    if (m.getGenres().contains(g)) {
                        candidates.add(m);
                        break;
                    }
                }
            }
            candidates.sort(Comparator.comparingDouble(Movie::getPopularity).reversed());
            int seeded = 0;
            for (Movie m : candidates) {
                if (seeded >= 3) break;
                data.getRatings().add(new Rating(newId, m.getId(), 4.5, m.getDurationMinutes()));
                seeded++;
            }
        }
        return user;
    }

    public synchronized void recordWatch(int userId, int movieId, double score) {
        Movie movie = data.getMovie(movieId);
        if (movie == null) return;
        data.addOrUpdateRating(new Rating(userId, movieId, score, movie.getDurationMinutes()));
    }

public CatalogMovieView toCatalogView(Movie m) {
        Genre primary = m.getGenres().isEmpty() ? Genre.DRAMA : m.getGenres().get(0);
        String video;
        String themePrefix;

        switch (primary) {
            case ACCION, CIENCIA_FICCION, TERROR -> {
                video = "https://media.w3.org/2010/05/sintel/trailer_hd.mp4";
                themePrefix = "action-scifi-";
            }
            case DRAMA, ROMANCE -> {
                video = "https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4";
                themePrefix = "drama-romance-";
            }
            default -> { // COMEDIA, ANIMACION, DOCUMENTAL
                video = (primary == Genre.DOCUMENTAL)
                        ? "https://media.w3.org/2010/05/video/movie_300.mp4"
                        : "https://media.w3.org/2010/05/bunny/trailer.mp4";
                themePrefix = "comedy-doc-";
            }
        }

        String poster = "https://picsum.photos/seed/" + themePrefix + m.getId() + "/480/270";
        return new CatalogMovieView(
                m.getId(), m.getTitle(), m.getGenres(), m.getYear(),
                m.getDurationMinutes(), m.getPopularity(), poster, video
        );
    }

    public List<CatalogMovieView> getFullCatalog() {
        List<CatalogMovieView> list = new ArrayList<>();
        for (Movie m : data.getMovies()) {
            list.add(toCatalogView(m));
        }
        return list;
    }

    public List<CatalogMovieView> getPopularCatalog(int limit) {
        List<Movie> sorted = new ArrayList<>(data.getMovies());
        sorted.sort(Comparator.comparingDouble(Movie::getPopularity).reversed());
        List<CatalogMovieView> list = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, sorted.size()); i++) {
            list.add(toCatalogView(sorted.get(i)));
        }
        return list;
    }
}