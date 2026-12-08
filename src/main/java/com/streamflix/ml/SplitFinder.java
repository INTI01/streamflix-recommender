package com.streamflix.ml;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Calcula la impureza Gini y busca la mejor división de un conjunto de muestras.
 */
public class SplitFinder {

    private static final double MIN_GAIN = 1e-12;

    /** Impureza Gini: 0.0 = todas iguales, 0.5 = mitad y mitad. Lista vacía = 0.0. */
    public static double gini(List<Sample> samples) {
        return giniFromCounts(countLiked(samples), samples.size());
    }

    /**
     * Devuelve la división con mayor ganancia sobre todos los atributos,
     * o null si no existe ninguna que reduzca la impureza.
     */
    public static Split findBestSplit(List<Sample> samples) {
        int n = samples.size();
        if (n < 2) {
            return null;
        }
        int totalLiked = countLiked(samples);
        double parentGini = giniFromCounts(totalLiked, n);

        Split best = null;
        double bestGain = MIN_GAIN;

        for (int f = 0; f < Sample.FEATURE_NAMES.length; f++) {
            final int feature = f;
            List<Sample> sorted = new ArrayList<>(samples);
            sorted.sort(Comparator.comparingDouble(s -> s.getFeature(feature)));

            int leftLiked = 0;
            for (int i = 0; i < n - 1; i++) {
                if (sorted.get(i).isLiked()) {
                    leftLiked++;
                }
                double current = sorted.get(i).getFeature(f);
                double next = sorted.get(i + 1).getFeature(f);
                if (current == next) {
                    continue; // no se puede cortar entre valores iguales
                }
                int leftN = i + 1;
                int rightN = n - leftN;
                double weighted = (leftN * giniFromCounts(leftLiked, leftN)
                        + rightN * giniFromCounts(totalLiked - leftLiked, rightN)) / n;
                double gain = parentGini - weighted;
                if (gain > bestGain) {
                    bestGain = gain;
                    best = new Split(f, (current + next) / 2.0, gain);
                }
            }
        }
        return best;
    }

    private static int countLiked(List<Sample> samples) {
        int liked = 0;
        for (Sample s : samples) {
            if (s.isLiked()) {
                liked++;
            }
        }
        return liked;
    }

    private static double giniFromCounts(int liked, int total) {
        if (total == 0) {
            return 0.0;
        }
        double p = (double) liked / total;
        return 1.0 - p * p - (1.0 - p) * (1.0 - p);
    }
}
