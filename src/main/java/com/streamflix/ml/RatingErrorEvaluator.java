package com.streamflix.ml;

import com.streamflix.data.Dataset;
import com.streamflix.model.Rating;
import com.streamflix.service.CollaborativeRecommender;
import com.streamflix.service.Recommendation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mide el error del CollaborativeRecommender sobre ratings de prueba y lo compara
 * con dos líneas base: media global y media del propio usuario (ambas calculadas
 * solo con ratings de entrenamiento). Todo se compara sobre los MISMOS ratings:
 * los que el recomendador pudo predecir.
 */
public class RatingErrorEvaluator {

    private int total = 0;
    private int covered = 0;
    private double absCf = 0, sqCf = 0;
    private double absGlobal = 0, sqGlobal = 0;
    private double absUser = 0, sqUser = 0;

    /** trainData debe contener SOLO ratings de entrenamiento. */
    public RatingErrorEvaluator(Dataset trainData, List<Rating> testRatings, int k) {
        CollaborativeRecommender recommender = new CollaborativeRecommender(trainData);

        double sum = 0;
        for (Rating r : trainData.getRatings()) sum += r.getScore();
        double globalMean = sum / trainData.getRatings().size();

        Map<Integer, List<Rating>> testByUser = new HashMap<>();
        for (Rating t : testRatings) {
            testByUser.computeIfAbsent(t.getUserId(), x -> new ArrayList<>()).add(t);
        }

        int movieCount = trainData.getMovies().size();
        for (Map.Entry<Integer, List<Rating>> entry : testByUser.entrySet()) {
            int userId = entry.getKey();

            Map<Integer, Double> predicted = new HashMap<>();
            for (Recommendation rec : recommender.recommend(userId, movieCount, k)) {
                predicted.put(rec.getMovie().getId(), rec.getScore());
            }

            double userMean = globalMean; // si el usuario no tiene ratings de entrenamiento
            List<Rating> own = trainData.getRatingsByUser(userId);
            if (!own.isEmpty()) {
                double s = 0;
                for (Rating r : own) s += r.getScore();
                userMean = s / own.size();
            }

            for (Rating t : entry.getValue()) {
                total++;
                Double p = predicted.get(t.getMovieId());
                if (p == null) continue; // el recomendador no pudo predecirla
                covered++;
                double actual = t.getScore();
                absCf += Math.abs(p - actual);
                sqCf += (p - actual) * (p - actual);
                absGlobal += Math.abs(globalMean - actual);
                sqGlobal += (globalMean - actual) * (globalMean - actual);
                absUser += Math.abs(userMean - actual);
                sqUser += (userMean - actual) * (userMean - actual);
            }
        }
    }

    public int getTotal() { return total; }
    public int getCovered() { return covered; }
    public double coverage() { return total == 0 ? 0.0 : (double) covered / total; }

    public double maeCollaborative() { return covered == 0 ? 0.0 : absCf / covered; }
    public double rmseCollaborative() { return covered == 0 ? 0.0 : Math.sqrt(sqCf / covered); }
    public double maeGlobalMean() { return covered == 0 ? 0.0 : absGlobal / covered; }
    public double rmseGlobalMean() { return covered == 0 ? 0.0 : Math.sqrt(sqGlobal / covered); }
    public double maeUserMean() { return covered == 0 ? 0.0 : absUser / covered; }
    public double rmseUserMean() { return covered == 0 ? 0.0 : Math.sqrt(sqUser / covered); }

    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Cobertura: %d de %d ratings de prueba (%.1f%%)%n",
                covered, total, 100 * coverage()));
        sb.append(String.format("%-22s %6s %6s%n", "Predictor", "MAE", "RMSE"));
        sb.append(String.format("%-22s %6.3f %6.3f%n", "Colaborativo",
                maeCollaborative(), rmseCollaborative()));
        sb.append(String.format("%-22s %6.3f %6.3f%n", "Media del usuario",
                maeUserMean(), rmseUserMean()));
        sb.append(String.format("%-22s %6.3f %6.3f", "Media global",
                maeGlobalMean(), rmseGlobalMean()));
        return sb.toString();
    }
}