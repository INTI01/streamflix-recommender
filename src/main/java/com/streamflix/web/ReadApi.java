package com.streamflix.web;

import com.streamflix.data.Dataset;
import com.streamflix.model.Movie;
import com.streamflix.model.Rating;
import com.streamflix.model.User;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ReadApi {

    private final Dataset data;

    public ReadApi(Dataset data) {
        this.data = data;
    }

    public void register(JavalinConfig config) {
        config.routes.get("/api/movies", ctx -> ctx.json(data.getMovies()));

        config.routes.get("/api/movies/{id}", ctx -> {
            Integer id = readId(ctx);
            if (id == null) return;
            Movie movie = data.getMovie(id);
            if (movie == null) {
                notFound(ctx, "Película no encontrada: " + id);
                return;
            }
            ctx.json(movie);
        });

        config.routes.get("/api/users", ctx -> ctx.json(data.getUsers()));

        config.routes.get("/api/users/{id}", ctx -> {
            Integer id = readId(ctx);
            if (id == null) return;
            User user = data.getUser(id);
            if (user == null) {
                notFound(ctx, "Usuario no encontrado: " + id);
                return;
            }
            ctx.json(user);
        });

        config.routes.get("/api/users/{id}/ratings", ctx -> {
            Integer id = readId(ctx);
            if (id == null) return;
            if (data.getUser(id) == null) {
                notFound(ctx, "Usuario no encontrado: " + id);
                return;
            }
            List<RatingView> views = new ArrayList<>();
            for (Rating r : data.getRatingsByUser(id)) {
                Movie m = data.getMovie(r.getMovieId());
                String title = (m == null) ? "?" : m.getTitle();
                views.add(new RatingView(r.getMovieId(), title,
                        r.getScore(), r.getWatchedMinutes()));
            }
            ctx.json(views);
        });
    }

    private Integer readId(Context ctx) {
        String raw = ctx.pathParam("id");
        try {
            return Integer.valueOf(raw);
        } catch (NumberFormatException e) {
            ctx.status(400).json(Map.of("error", "id inválido: " + raw));
            return null;
        }
    }

    private void notFound(Context ctx, String message) {
        ctx.status(404).json(Map.of("error", message));
    }
}