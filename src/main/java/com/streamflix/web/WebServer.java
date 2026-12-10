package com.streamflix.web;

import com.streamflix.data.Dataset;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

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
            config.staticFiles.add(staticFiles -> {
                staticFiles.hostedPath = "/";
                staticFiles.directory = "/public";
                staticFiles.location = Location.CLASSPATH;
            });

            config.routes.get("/api/health", ctx -> {
                ctx.contentType("application/json");
                ctx.result(healthJson());
            });
            StreamingStore store = new StreamingStore(data);
            RecommendApi recommendApi = new RecommendApi(data);
            new AuthAndWatchApi(data, store, recommendApi).register(config);
            new ReadApi(data).register(config);
            recommendApi.register(config);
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