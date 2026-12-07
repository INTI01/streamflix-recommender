package com.streamflix.service;

import com.streamflix.data.Dataset;
import com.streamflix.model.Movie;
import com.streamflix.model.Rating;
import com.streamflix.model.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Filtrado colaborativo basado en usuarios: busca a los k usuarios más parecidos
 * (similitud coseno sobre scores centrados en la media de cada usuario) y predice
 * el score de las películas que el usuario no ha visto.
 * El puntaje de cada Recommendation es el score predicho en escala 1.0 - 5.0.
 */
public class CollaborativeRecommender {

    private static final int MIN_COMMON = 3;   // películas en común mínimas para comparar dos usuarios
    private static final int DEFAULT_K = 10;   // vecinos a considerar

    private final Dataset data;
    private final Map<Integer, Map<Integer, Double>> scores = new HashMap<>(); // userId -> (movieId -> score)
    private final Map<Integer, Double> means = new HashMap<>();                // userId -> score promedio

    public CollaborativeRecommender(Dataset data) {
        this.data = data;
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

    /** Similitud coseno entre dos usuarios (-1 a 1). Devuelve 0 si tienen pocas películas en común. */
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

    /** Top-n películas no vistas por score predicho. Lista vacía si no hay vecinos útiles. */
    public List<Recommendation> recommend(int userId, int n, int k) {
        List<Recommendation> result = new ArrayList<>();
        Map<Integer, Double> mine = scores.get(userId);
        if (mine == null) return result;

        // 1. Vecinos: los k usuarios con mayor similitud positiva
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

        // 2. Predicción: media propia + promedio ponderado de las desviaciones de los vecinos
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
            if (den == 0) continue; // ningún vecino la vio

            double predicted = Math.max(1.0, Math.min(5.0, myMean + num / den));
            result.add(new Recommendation(m, predicted));
        }

        result.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        return result.size() > n ? new ArrayList<>(result.subList(0, n)) : result;
    }
}
