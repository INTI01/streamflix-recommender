package com.streamflix.service;

import com.streamflix.data.Dataset;
import com.streamflix.model.Movie;
import com.streamflix.model.Rating;
import com.streamflix.model.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CollaborativeRecommender {

    private static final int MIN_COMMON = 3;
    private static final int DEFAULT_K = 10;

    private final Dataset data;
    private final Map<Integer, Map<Integer, Double>> scores = new HashMap<>();
    private final Map<Integer, Double> means = new HashMap<>();

    public CollaborativeRecommender(Dataset data) {
        this.data = data;
        refresh();
    }

    /** Recarga matrices y promedios desde Dataset (para reflejar nuevas calificaciones y usuarios). */
    public synchronized void refresh() {
        scores.clear();
        means.clear();
        for (User u : data.getUsers()) {
            Map<Integer, Double> byMovie = new HashMap<>();
            double sum = 0;
            for (Rating r : data.getRatingsByUser(u.getId())) {
                byMovie.put(r.getMovieId(), r.getScore());
                sum += r.getScore();
            }
            scores.put(u.getId(), byMovie);
            means.put(u.getId(), byMovie.isEmpty() ? 0.0 : sum / byMovie.size());
        }
    }

    public double similarity(int userA, int userB) {
        Map<Integer, Double> a = scores.get(userA);
        Map<Integer, Double> b = scores.get(userB);
        if (a == null || b == null) return 0.0;

        double dot = 0, normA = 0, normB = 0;
        int common = 0;
        for (Map.Entry<Integer, Double> e : a.entrySet()) {
            Double sb = b.get(e.getKey());
            if (sb == null) continue;
            double da = e.getValue() - means.get(userA);
            double db = sb - means.get(userB);
            dot += da * db;
            normA += da * da;
            normB += db * db;
            common++;
        }
        if (common < MIN_COMMON || normA == 0 || normB == 0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public List<Recommendation> recommend(int userId, int n) {
        return recommend(userId, n, DEFAULT_K);
    }

    public synchronized List<Recommendation> recommend(int userId, int n, int k) {
        refresh(); // Garantiza usar los ratings recién agregados en sesión
        List<Recommendation> result = new ArrayList<>();
        Map<Integer, Double> mine = scores.get(userId);
        if (mine == null) return result;

        List<int[]> ids = new ArrayList<>();
        List<Double> sims = new ArrayList<>();
        for (User u : data.getUsers()) {
            if (u.getId() == userId) continue;
            double s = similarity(userId, u.getId());
            if (s > 0) {
                ids.add(new int[]{u.getId()});
                sims.add(s);
            }
        }
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) order.add(i);
        order.sort((x, y) -> Double.compare(sims.get(y), sims.get(x)));
        if (order.size() > k) order = order.subList(0, k);

        double myMean = means.get(userId);
        for (Movie m : data.getMovies()) {
            if (mine.containsKey(m.getId())) continue;

            double num = 0, den = 0;
            for (int idx : order) {
                int neighbor = ids.get(idx)[0];
                Double r = scores.get(neighbor).get(m.getId());
                if (r == null) continue;
                double s = sims.get(idx);
                num += s * (r - means.get(neighbor));
                den += s;
            }
            if (den == 0) continue;

            double predicted = Math.max(1.0, Math.min(5.0, myMean + num / den));
            result.add(new Recommendation(m, predicted));
        }

        result.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        return result.size() > n ? new ArrayList<>(result.subList(0, n)) : result;
    }
}