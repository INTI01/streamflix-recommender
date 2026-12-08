package com.streamflix.web;

import com.streamflix.data.DataGenerator;
import com.streamflix.data.Dataset;

public class WebMain {

    public static void main(String[] args) {
        Dataset data = new DataGenerator(42L).generate();
        new WebServer(data, 7070).start();
    }
}