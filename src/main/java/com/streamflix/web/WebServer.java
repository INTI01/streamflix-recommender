package com.streamflix.web;

import com.streamflix.data.Dataset;
import io.javalin.Javalin;

public class WebServer {

    private final Dataset data;
    private final int port;
    private Javalin app;

    public WebServer(Dataset data, int port) {
        this.data = data;
        this.port = port;
    }

    public void start() {
        app = Javalin.create(config -> {
            config.routes.get("/api/health", ctx -> {
                ctx.contentType("application/json");
                ctx.result(healthJson());
            });
            new ReadApi(data).register(config);
            new RecommendApi(data).register(config);
        });
        app.start(port);
    }

    public void stop() {
        if (app != null) {
            app.stop();
        }
    }

    private String healthJson() {
        return "{\"status\":\"ok\","
                + "\"movies\":" + data.getMovies().size() + ","
                + "\"users\":" + data.getUsers().size() + ","
                + "\"ratings\":" + data.getRatings().size() + "}";
    }
}