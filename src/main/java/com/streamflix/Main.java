package com.streamflix;

import com.streamflix.data.DataAnalyzer;
import com.streamflix.data.DataGenerator;
import com.streamflix.data.Dataset;
import com.streamflix.model.Genre;
import com.streamflix.service.ContentBasedRecommender;
import com.streamflix.service.Recommendation;
import com.streamflix.service.CollaborativeRecommender;

import java.util.Map;

public class Main {

    public static void main(String[] args) {
        Dataset data = new DataGenerator(42L).generate(); // semilla fija = datos reproducibles
        DataAnalyzer analyzer = new DataAnalyzer(data);

        System.out.println("=== DATASET STREAMFLIX ===");
        System.out.println("Películas : " + data.getMovies().size());
        System.out.println("Usuarios  : " + data.getUsers().size());
        System.out.println("Ratings   : " + data.getRatings().size());
        System.out.printf("Densidad  : %.1f%% de la matriz usuario-película%n",
                100.0 * data.getRatings().size() / (data.getMovies().size() * data.getUsers().size()));
        System.out.printf("Promedio global: %.2f%n", analyzer.globalAverageScore());

        System.out.println("\n--- Muestra ---");
        System.out.println(data.getMovie(1));
        System.out.println(data.getUser(1));
        System.out.println("Ratings del usuario 1: " + data.getRatingsByUser(1).size());

        System.out.println("\n--- Patrón 1: puntaje promedio por género ---");
        for (Map.Entry<Genre, Double> e : analyzer.averageScoreByGenre().entrySet()) {
            System.out.printf("%-16s %.2f%n", e.getKey(), e.getValue());
        }

        System.out.println("\n--- Patrón 2: mejor género por grupo de edad ---");
        analyzer.topGenreByAgeGroup().forEach((g, genre) -> System.out.printf("%-16s -> %s%n", g, genre));

        System.out.println("\n--- Correlaciones (Pearson) ---");
        System.out.printf("Popularidad vs puntaje promedio : %+.3f%n", analyzer.correlationPopularityVsAvgScore());
        System.out.printf("Puntaje vs fracción vista       : %+.3f%n", analyzer.correlationScoreVsWatchedFraction());
        
        ContentBasedRecommender cb = new ContentBasedRecommender(data);
        for (Recommendation r : cb.recommend(1, 5)) {
            System.out.printf("%-30s %s  %.3f%n", r.getMovie().getTitle(), r.getMovie().getGenres(), r.getScore());
        }
        
        CollaborativeRecommender cf = new CollaborativeRecommender(data);
        for (Recommendation r : cf.recommend(1, 5)) {
            System.out.printf("%-30s %s  pred=%.2f%n", r.getMovie().getTitle(), r.getMovie().getGenres(), r.getScore());
        }
        
    }
} 
