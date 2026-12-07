package com.streamflix.ml;

/**
 * Una fila de entrenamiento: atributos numéricos + etiqueta (¿le gustó?).
 */
public class Sample {

    public static final String[] FEATURE_NAMES = {
        "edad", "anio", "duracion", "popularidad", "afinidadGenero"
    };

    private final int userId;
    private final int movieId;
    private final double[] features;
    private final boolean liked;

    public Sample(int userId, int movieId, double[] features, boolean liked) {
        if (features.length != FEATURE_NAMES.length) {
            throw new IllegalArgumentException(
                    "Se esperaban " + FEATURE_NAMES.length + " atributos y llegaron " + features.length);
        }
        this.userId = userId;
        this.movieId = movieId;
        this.features = features.clone();
        this.liked = liked;
    }

    public int getUserId() { return userId; }

    public int getMovieId() { return movieId; }

    public double[] getFeatures() { return features.clone(); }

    public double getFeature(int index) { return features[index]; }

    public boolean isLiked() { return liked; }
}
