package com.streamflix.data;

import com.streamflix.model.Genre;
import com.streamflix.model.Movie;
import com.streamflix.model.Rating;
import com.streamflix.model.User;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Detecta patrones y correlaciones básicas en el dataset (estadística pura, sin librerías). */
public class DataAnalyzer {

    private final Dataset data;

    public DataAnalyzer(Dataset data) {
        this.data = data;
    }

    /** Patrón 1: puntaje promedio recibido por cada género. */
    public Map<Genre, Double> averageScoreByGenre() {
        Map<Genre, double[]> acc = new EnumMap<>(Genre.class); // [suma, cantidad]
        for (Rating r : data.getRatings()) {
            Movie m = data.getMovie(r.getMovieId());
            for (Genre g : m.getGenres()) {
                double[] a = acc.computeIfAbsent(g, k -> new double[2]);
                a[0] += r.getScore();
                a[1]++;
            }
        }
        Map<Genre, Double> result = new EnumMap<>(Genre.class);
        acc.forEach((g, a) -> result.put(g, a[0] / a[1]));
        return result;
    }

    /** Patrón 2: género con mejor promedio de puntaje dentro de cada grupo de edad. */
    public Map<String, Genre> topGenreByAgeGroup() {
        String[] groups = {"Joven (<25)", "Adulto (25-39)", "Maduro (40+)"};
        Map<String, Genre> result = new LinkedHashMap<>();
        for (String group : groups) {
            Map<Genre, double[]> acc = new EnumMap<>(Genre.class);
            for (Rating r : data.getRatings()) {
                User u = data.getUser(r.getUserId());
                if (!ageGroup(u.getAge()).equals(group)) continue;
                for (Genre g : data.getMovie(r.getMovieId()).getGenres()) {
                    double[] a = acc.computeIfAbsent(g, k -> new double[2]);
                    a[0] += r.getScore();
                    a[1]++;
                }
            }
            Genre best = null;
            double bestAvg = -1;
            for (Map.Entry<Genre, double[]> e : acc.entrySet()) {
                double[] a = e.getValue();
                if (a[1] >= 5 && a[0] / a[1] > bestAvg) { // mínimo 5 muestras para ser confiable
                    bestAvg = a[0] / a[1];
                    best = e.getKey();
                }
            }
            result.put(group, best);
        }
        return result;
    }

    /** Correlación 1: popularidad de la película vs. su puntaje promedio (Pearson). */
    public double correlationPopularityVsAvgScore() {
        List<Movie> movies = data.getMovies();
        double[] x = new double[movies.size()];
        double[] y = new double[movies.size()];
        int n = 0;
        for (Movie m : movies) {
            List<Rating> rs = data.getRatingsByMovie(m.getId());
            if (rs.isEmpty()) continue;
            double sum = 0;
            for (Rating r : rs) sum += r.getScore();
            x[n] = m.getPopularity();
            y[n] = sum / rs.size();
            n++;
        }
        return pearson(x, y, n);
    }

    /** Correlación 2: puntaje dado vs. fracción de la película realmente vista (Pearson). */
    public double correlationScoreVsWatchedFraction() {
        List<Rating> ratings = data.getRatings();
        double[] x = new double[ratings.size()];
        double[] y = new double[ratings.size()];
        for (int i = 0; i < ratings.size(); i++) {
            Rating r = ratings.get(i);
            x[i] = r.getScore();
            y[i] = (double) r.getWatchedMinutes() / data.getMovie(r.getMovieId()).getDurationMinutes();
        }
        return pearson(x, y, ratings.size());
    }

    /** Promedio global de puntaje (línea base del sistema). */
    public double globalAverageScore() {
        double sum = 0;
        for (Rating r : data.getRatings()) sum += r.getScore();
        return sum / data.getRatings().size();
    }

    public static String ageGroup(int age) {
        return age < 25 ? "Joven (<25)" : (age < 40 ? "Adulto (25-39)" : "Maduro (40+)");
    }

    /** Coeficiente de correlación de Pearson sobre los primeros n pares. Rango [-1, 1]. */
    static double pearson(double[] x, double[] y, int n) {
        double sx = 0, sy = 0;
        for (int i = 0; i < n; i++) { sx += x[i]; sy += y[i]; }
        double mx = sx / n, my = sy / n;
        double cov = 0, vx = 0, vy = 0;
        for (int i = 0; i < n; i++) {
            cov += (x[i] - mx) * (y[i] - my);
            vx += (x[i] - mx) * (x[i] - mx);
            vy += (y[i] - my) * (y[i] - my);
        }
        return (vx == 0 || vy == 0) ? 0 : cov / Math.sqrt(vx * vy);
    }
}
