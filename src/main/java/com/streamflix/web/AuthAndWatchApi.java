package com.streamflix.web;

import com.streamflix.data.Dataset;
import com.streamflix.model.Genre;
import com.streamflix.model.User;
import io.javalin.config.JavalinConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AuthAndWatchApi {

    private final Dataset data;
    private final StreamingStore store;
    private final RecommendApi recommendApi;

    public AuthAndWatchApi(Dataset data, StreamingStore store, RecommendApi recommendApi) {
        this.data = data;
        this.store = store;
        this.recommendApi = recommendApi;
    }

    @SuppressWarnings("unchecked")
    public void register(JavalinConfig config) {
        config.routes.get("/api/catalog", ctx -> ctx.json(store.getFullCatalog()));

        config.routes.get("/api/movies/popular", ctx -> ctx.json(store.getPopularCatalog(10)));

        config.routes.post("/api/login", ctx -> {
            Map<String, Object> body = ctx.bodyAsClass(Map.class);
            String email = String.valueOf(body.getOrDefault("email", ""));
            String password = String.valueOf(body.getOrDefault("password", ""));

            User user = store.authenticate(email, password);
            if (user == null) {
                ctx.status(401).json(Map.of("error", "Credenciales incorrectas"));
                return;
            }
            ctx.json(Map.of(
                    "id", user.getId(),
                    "name", user.getName(),
                    "age", user.getAge(),
                    "country", user.getCountry(),
                    "email", store.buildDefaultEmail(user)
            ));
        });

        config.routes.post("/api/register", ctx -> {
            Map<String, Object> body = ctx.bodyAsClass(Map.class);
            String name = String.valueOf(body.getOrDefault("name", "")).trim();
            String email = String.valueOf(body.getOrDefault("email", "")).trim();
            String password = String.valueOf(body.getOrDefault("password", "")).trim();
            String country = String.valueOf(body.getOrDefault("country", "Perú")).trim();
            int age = Integer.parseInt(String.valueOf(body.getOrDefault("age", 25)));

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                ctx.status(400).json(Map.of("error", "Completa nombre, correo y contraseña"));
                return;
            }

            List<Genre> genres = new ArrayList<>();
            Object rawGenres = body.get("genres");
            if (rawGenres instanceof List<?> list) {
                for (Object item : list) {
                    try {
                        genres.add(Genre.valueOf(String.valueOf(item)));
                    } catch (IllegalArgumentException ignored) {}
                }
            }

            User created = store.registerUser(name, age, country, email, password, genres);
            if (created == null) {
                ctx.status(409).json(Map.of("error", "Ese correo ya está registrado"));
                return;
            }

            recommendApi.retrain();

            ctx.status(201).json(Map.of(
                    "id", created.getId(),
                    "name", created.getName(),
                    "age", created.getAge(),
                    "country", created.getCountry(),
                    "email", email.toLowerCase()
            ));
        });

        config.routes.post("/api/watch", ctx -> {
            Map<String, Object> body = ctx.bodyAsClass(Map.class);
            int userId = Integer.parseInt(String.valueOf(body.get("userId")));
            int movieId = Integer.parseInt(String.valueOf(body.get("movieId")));
            double score = Double.parseDouble(String.valueOf(body.getOrDefault("score", 4.5)));

            if (data.getUser(userId) == null || data.getMovie(movieId) == null) {
                ctx.status(404).json(Map.of("error", "Usuario o película no encontrados"));
                return;
            }
            store.recordWatch(userId, movieId, score);
            recommendApi.retrain();
            ctx.json(Map.of("status", "recorded", "userId", userId, "movieId", movieId, "score", score));
        });
    }
}