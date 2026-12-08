package com.streamflix.ml;

/**
 * Una división candidata: "atributo <= umbral" va a la izquierda, el resto a la derecha.
 */
public class Split {

    private final int featureIndex;
    private final double threshold;
    private final double gain;

    public Split(int featureIndex, double threshold, double gain) {
        this.featureIndex = featureIndex;
        this.threshold = threshold;
        this.gain = gain;
    }

    public int getFeatureIndex() { return featureIndex; }

    public double getThreshold() { return threshold; }

    /** Reducción de impureza Gini lograda por esta división. */
    public double getGain() { return gain; }

    /** true si la muestra va a la rama izquierda. */
    public boolean goesLeft(Sample sample) {
        return sample.getFeature(featureIndex) <= threshold;
    }

    @Override
    public String toString() {
        return String.format("%s <= %.2f (ganancia %.4f)",
                Sample.FEATURE_NAMES[featureIndex], threshold, gain);
    }
}
