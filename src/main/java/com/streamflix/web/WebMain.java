package com.streamflix.web;

import com.streamflix.data.DataGenerator;
import com.streamflix.data.Dataset;

public class WebMain {

    public static void main(String[] args) {
        int port = 7070;
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            try {
                port = Integer.parseInt(envPort.trim());
            } catch (NumberFormatException ignored) {
                port = 7070;
            }
        }

        Dataset data = new DataGenerator(42L).generate();
        new WebServer(data, port).start();
        System.out.println("StreamFlix corriendo en el puerto: " + port);
    }
}