package com.streamflix.ml;

import com.streamflix.data.Dataset;
import com.streamflix.model.Rating;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Validación cruzada de k bloques sobre un conjunto de ratings.
 * En cada bloque, la afinidadGenero de TODAS las muestras (entrenamiento y validación)
 * se calcula solo con los ratings de entrenamiento de ese bloque.
 */
public class CrossValidator {

    private final List<List<Sample>> foldTrain = new ArrayList<>();
    private final List<List<Sample>> foldValidation = new ArrayList<>();

    /** base aporta películas y usuarios; pool son los ratings a repartir en bloques. */
    public CrossValidator(Dataset base, List<Rating> pool, int folds, long seed) {
        if (folds < 2 || folds > pool.size()) {
            throw new IllegalArgumentException("folds debe estar entre 2 y el tamaño del conjunto");
        }
        List<Rating> shuffled = new ArrayList<>(pool);
        Collections.shuffle(shuffled, new Random(seed));

        for (int f = 0; f < folds; f++) {
            List<Rating> trainRatings = new ArrayList<>();
            List<Rating> validationRatings = new ArrayList<>();
            for (int i = 0; i < shuffled.size(); i++) {
                if (i % folds == f) {
                    validationRatings.add(shuffled.get(i));
                } else {
                    trainRatings.add(shuffled.get(i));
                }
            }
            Dataset foldData = new Dataset(base.getMovies(), base.getUsers(), trainRatings);
            SampleBuilder builder = new SampleBuilder(foldData);
            foldTrain.add(builder.build());
            foldValidation.add(builder.build(validationRatings));
        }
    }

    public int getFolds() { return foldTrain.size(); }

    /** Accuracy de validación de cada bloque para esa configuración del árbol. */
    public double[] validationAccuracies(int maxDepth, int minSamplesSplit) {
        double[] result = new double[getFolds()];
        for (int f = 0; f < result.length; f++) {
            DecisionTree tree = new DecisionTree(maxDepth, minSamplesSplit);
            tree.fit(foldTrain.get(f));
            result[f] = tree.accuracy(foldValidation.get(f));
        }
        return result;
    }

    /** Accuracy sobre los propios datos de entrenamiento de cada bloque. */
    public double[] trainingAccuracies(int maxDepth, int minSamplesSplit) {
        double[] result = new double[getFolds()];
        for (int f = 0; f < result.length; f++) {
            DecisionTree tree = new DecisionTree(maxDepth, minSamplesSplit);
            tree.fit(foldTrain.get(f));
            result[f] = tree.accuracy(foldTrain.get(f));
        }
        return result;
    }

    public static double mean(double[] values) {
        double sum = 0.0;
        for (double v : values) sum += v;
        return sum / values.length;
    }

    public static double stdDev(double[] values) {
        double m = mean(values);
        double sum = 0.0;
        for (double v : values) sum += (v - m) * (v - m);
        return Math.sqrt(sum / values.length);
    }
}