package com.streamflix.ml;

import com.streamflix.data.Dataset;
import com.streamflix.model.Rating;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Separa los ratings en entrenamiento y prueba (al azar, reproducible).
 * trainData contiene TODAS las películas y usuarios, pero solo los ratings de
 * entrenamiento: es la única fuente permitida para calcular afinidadGenero.
 */
public class DatasetSplit {

    private final Dataset trainData;
    private final List<Rating> trainRatings;
    private final List<Rating> testRatings;

    public DatasetSplit(Dataset full, double testFraction, long seed) {
        if (testFraction <= 0.0 || testFraction >= 1.0) {
            throw new IllegalArgumentException("testFraction debe estar entre 0 y 1 (exclusivo)");
        }
        List<Rating> shuffled = new ArrayList<>(full.getRatings());
        Collections.shuffle(shuffled, new Random(seed));

        int testSize = (int) Math.round(shuffled.size() * testFraction);
        this.testRatings = Collections.unmodifiableList(
                new ArrayList<>(shuffled.subList(0, testSize)));
        this.trainRatings = Collections.unmodifiableList(
                new ArrayList<>(shuffled.subList(testSize, shuffled.size())));
        this.trainData = new Dataset(full.getMovies(), full.getUsers(), trainRatings);
    }

    public Dataset getTrainData() { return trainData; }
    public List<Rating> getTrainRatings() { return trainRatings; }
    public List<Rating> getTestRatings() { return testRatings; }
}