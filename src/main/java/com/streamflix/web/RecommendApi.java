package com.streamflix.web;

import com.streamflix.data.Dataset;
import com.streamflix.ml.DecisionTree;
import com.streamflix.ml.Sample;
import com.streamflix.ml.SampleBuilder;
import com.streamflix.model.Movie;
import com.streamflix.model.Rating;
import com.streamflix.model.User;
import com.streamflix.service.CollaborativeRecommender;
import com.streamflix.service.ContentBasedRecommender;
import com.streamflix.service.Recommendation;
import io.javalin.config.JavalinConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RecommendApi {

    private final Dataset data;
    private final ContentBasedRecommender contentRecommender;
    private final CollaborativeRecommender collaborativeRecommender;
    private final SampleBuilder sampleBuilder;
    private volatile DecisionTree tree;

    public RecommendApi(Dataset data) {
        this.data = data;
        this.contentRecommender = new ContentBasedRecommender(data);
        this.collaborativeRecommender = new CollaborativeRecommender(data);
        this.sampleBuilder = new SampleBuilder(data);
        retrain();
    }

    public synchronized void retrain() {
        DecisionTree freshTree = new DecisionTree(4, 10);
        freshTree.fit(this.sampleBuilder.build());
        this.tree = freshTree;
    }

    public void register(JavalinConfig config) {
        config.routes.get("/api/users/{id}/recommendations", ctx -> {
            Integer userId = parseIntOrNull(ctx.pathParam("id"));
            if (userId == null) {
                ctx.status(400).json(Map.of("error", "id de usuario inválido"));
                return;
            }
            if (data.getUser(userId) == null) {
                ctx.status(404).json(Map.of("error", "Usuario no encontrado: " + userId));
                return;
            }

            String type = ctx.queryParam("type");
            if (type == null || type.isBlank()) {
                type = "collab";
            }

            int n = 10;
            String rawN = ctx.queryParam("n");
            if (rawN != null && !rawN.isBlank()) {
                Integer parsedN = parseIntOrNull(rawN);
                if (parsedN == null || parsedN <= 0) {
                    ctx.status(400).json(Map.of("error", "Parámetro n debe ser un entero positivo"));
                    return;
                }
                n = parsedN;
            }

            List<Recommendation> rawRecs;
            String scale;
            if ("content".equalsIgnoreCase(type)) {
                rawRecs = contentRecommender.recommend(userId, n);
                scale = "0-1";
            } else if ("collab".equalsIgnoreCase(type)) {
                rawRecs = collaborativeRecommender.recommend(userId, n);
                scale = "1-5";
            } else {
                ctx.status(400).json(Map.of("error", "Parámetro type inválido (usa 'content' o 'collab')"));
                return;
            }

            List<RecommendationView> views = new ArrayList<>();
            for (Recommendation rec : rawRecs) {
                Movie m = rec.getMovie();
                double roundedScore = Math.round(rec.getScore() * 1000.0) / 1000.0;
                views.add(new RecommendationView(
                        m.getId(), m.getTitle(), m.getGenres(),
                        m.getYear(), roundedScore, scale));
            }
            ctx.json(views);
        });

        config.routes.get("/api/predict", ctx -> {
            Integer userId = parseIntOrNull(ctx.queryParam("userId"));
            Integer movieId = parseIntOrNull(ctx.queryParam("movieId"));
            if (userId == null || movieId == null) {
                ctx.status(400).json(Map.of("error", "Se requieren userId y movieId enteros"));
                return;
            }

            User user = data.getUser(userId);
            if (user == null) {
                ctx.status(404).json(Map.of("error", "Usuario no encontrado: " + userId));
                return;
            }
            Movie movie = data.getMovie(movieId);
            if (movie == null) {
                ctx.status(404).json(Map.of("error", "Película no encontrada: " + movieId));
                return;
            }

            boolean alreadyWatched = false;
            for (Rating r : data.getRatingsByUser(userId)) {
                if (r.getMovieId() == movieId) {
                    alreadyWatched = true;
                    break;
                }
            }

            Rating probe = new Rating(userId, movieId, 3.0, 0);
            Sample sample = sampleBuilder.build(List.of(probe)).get(0);
            DecisionTree currentTree = this.tree;
            boolean liked = currentTree.predict(sample);
            double prob = Math.round(currentTree.predictProbability(sample) * 1000.0) / 1000.0;

            ctx.json(new PredictionView(
                    userId, user.getName(), movieId, movie.getTitle(),
                    liked, prob, alreadyWatched));
        });
    }

    private Integer parseIntOrNull(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return Integer.valueOf(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}