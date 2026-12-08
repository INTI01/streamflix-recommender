package com.streamflix.ml;

import java.util.List;

/**
 * Métricas de un árbol sobre un conjunto de muestras, tomando "gusta" como clase positiva.
 * Matriz de confusión: VP (predijo gusta y gustó), FP (predijo gusta pero no gustó),
 * FN (predijo no gusta pero sí gustó), VN (predijo no gusta y no gustó).
 */
public class ClassificationReport {

    private final int truePositives;
    private final int falsePositives;
    private final int falseNegatives;
    private final int trueNegatives;

    public ClassificationReport(DecisionTree tree, List<Sample> samples) {
        if (samples.isEmpty()) {
            throw new IllegalArgumentException("No hay muestras para evaluar");
        }
        int tp = 0, fp = 0, fn = 0, tn = 0;
        for (Sample s : samples) {
            boolean predicted = tree.predict(s); // IllegalStateException si no se llamó a fit()
            if (predicted && s.isLiked()) tp++;
            else if (predicted) fp++;
            else if (s.isLiked()) fn++;
            else tn++;
        }
        this.truePositives = tp;
        this.falsePositives = fp;
        this.falseNegatives = fn;
        this.trueNegatives = tn;
    }

    public int getTruePositives() { return truePositives; }
    public int getFalsePositives() { return falsePositives; }
    public int getFalseNegatives() { return falseNegatives; }
    public int getTrueNegatives() { return trueNegatives; }

    public int total() {
        return truePositives + falsePositives + falseNegatives + trueNegatives;
    }

    public double accuracy() {
        return (double) (truePositives + trueNegatives) / total();
    }

    /** De lo que el árbol dijo "gusta", qué fracción realmente gustó. 0.0 si nunca dijo "gusta". */
    public double precision() {
        int predictedPositive = truePositives + falsePositives;
        return predictedPositive == 0 ? 0.0 : (double) truePositives / predictedPositive;
    }

    /** De lo que realmente gustó, qué fracción detectó el árbol. 0.0 si no hay positivos. */
    public double recall() {
        int actualPositive = truePositives + falseNegatives;
        return actualPositive == 0 ? 0.0 : (double) truePositives / actualPositive;
    }

    public double f1() {
        double p = precision();
        double r = recall();
        return (p + r) == 0.0 ? 0.0 : 2.0 * p * r / (p + r);
    }

    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append("                 Pred: gusta   Pred: no gusta\n");
        sb.append(String.format("Real: gusta      %11d   %14d%n", truePositives, falseNegatives));
        sb.append(String.format("Real: no gusta   %11d   %14d%n", falsePositives, trueNegatives));
        sb.append(String.format("Accuracy %.1f%% | Precision %.1f%% | Recall %.1f%% | F1 %.1f%%",
                100 * accuracy(), 100 * precision(), 100 * recall(), 100 * f1()));
        return sb.toString();
    }
}