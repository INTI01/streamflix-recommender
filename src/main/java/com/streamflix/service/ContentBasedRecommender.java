package com.streamflix.service;

import com.streamflix.data.Dataset;
import com.streamflix.model.Genre;
import com.streamflix.model.Movie;
import com.streamflix.model.Rating;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Filtrado basado en contenido: arma un perfil del usuario con las películas
 * que valoró bien (score >= 4.0) y puntúa las no vistas por su parecido
 * en géneros, año y duración.
 */
public class ContentBasedRecommender {

    private static final double LIKE_THRESHOLD = 4.0;
    private static final double W_GENRE = 0.70;
    private static final double W_YEAR = 0.15;
    private static final double W_DURATION = 0.15;

    private final Dataset data;
    private final double yearRange;
    private final double durationRange;

    public ContentBasedRecommender(Dataset data) {
        this.data = data;
        int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;
        int minD = Integer.MAX_VALUE, maxD = Integer.MIN_VALUE;
        for (Movie m : data.getMovies()) {
            minY = Math.min(minY, m.getYear());
            maxY = Math.max(maxY, m.getYear());
            minD = Math.min(minD, m.getDurationMinutes());
            maxD = Math.max(maxD, m.getDurationMinutes());
        }
        this.yearRange = Math.max(1, maxY - minY);
        this.durationRange = Math.max(1, maxD - minD);
    }

    /** Top-n películas no vistas, de mayor a menor afinidad. Lista vacía si el usuario no tiene gustos aún. */
    public List<Recommendation> recommend(int userId, int n) {
        List<Rating> ratings = data.getRatingsByUser(userId);

        Map<Genre, Double> genreWeight = new EnumMap<>(Genre.class);
        Set<Integer> seen = new HashSet<>();
        double sumYear = 0, sumDuration = 0;
        int liked = 0;

        for (Rating r : ratings) {
            seen.add(r.getMovieId());
            if (r.getScore() < LIKE_THRESHOLD) continue;
            Movie m = data.getMovie(r.getMovieId());
            if (m == null) continue;
            for (Genre g : m.getGenres()) {
                genreWeight.merge(g, r.getScore(), Double::sum);
            }
            sumYear += m.getYear();
            sumDuration += m.getDurationMinutes();
            liked++;
        }

        List<Recommendation> result = new ArrayList<>();
        if (liked == 0) return result;

        double maxWeight = 0;
        for (double w : genreWeight.values()) maxWeight = Math.max(maxWeight, w);
        double avgYear = sumYear / liked;
        double avgDuration = sumDuration / liked;

        for (Movie m : data.getMovies()) {
            if (seen.contains(m.getId())) continue;

            double genreSum = 0;
            for (Genre g : m.getGenres()) {
                genreSum += genreWeight.getOrDefault(g, 0.0) / maxWeight;
            }
            double genreScore = genreSum / m.getGenres().size();
            double yearScore = 1.0 - Math.min(1.0, Math.abs(m.getYear() - avgYear) / yearRange);
            double durationScore = 1.0 - Math.min(1.0, Math.abs(m.getDurationMinutes() - avgDuration) / durationRange);

            double total = W_GENRE * genreScore + W_YEAR * yearScore + W_DURATION * durationScore;
            result.add(new Recommendation(m, total));
        }

        result.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        return result.size() > n ? new ArrayList<>(result.subList(0, n)) : result;
    }
}
