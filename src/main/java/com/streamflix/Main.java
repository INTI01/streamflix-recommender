package com.streamflix;

import com.streamflix.data.DataAnalyzer;
import com.streamflix.data.DataGenerator;
import com.streamflix.data.Dataset;
import com.streamflix.model.Genre;
import com.streamflix.model.Rating;
import com.streamflix.service.ContentBasedRecommender;
import com.streamflix.service.Recommendation;
import com.streamflix.service.CollaborativeRecommender;
import com.streamflix.ml.*;
import java.util.List;
import java.util.ArrayList;

import java.util.Map;

public class Main {
    
    private static int countLiked(List<Sample> samples) {
        int n = 0;
        for (Sample s : samples) if (s.isLiked()) n++;
        return n;
    }

    public static void main(String[] args) {
        
        
        Dataset data = new DataGenerator(42L).generate(); // semilla fija = datos reproducibles
        DataAnalyzer analyzer = new DataAnalyzer(data);

        System.out.println("=== DATASET STREAMFLIX ===");
        System.out.println("Películas : " + data.getMovies().size());
        System.out.println("Usuarios  : " + data.getUsers().size());
        System.out.println("Ratings   : " + data.getRatings().size());
        System.out.printf("Densidad  : %.1f%% de la matriz usuario-película%n",
                100.0 * data.getRatings().size() / (data.getMovies().size() * data.getUsers().size()));
        System.out.printf("Promedio global: %.2f%n", analyzer.globalAverageScore());

        System.out.println("\n--- Muestra ---");
        System.out.println(data.getMovie(1));
        System.out.println(data.getUser(1));
        System.out.println("Ratings del usuario 1: " + data.getRatingsByUser(1).size());

        System.out.println("\n--- Patrón 1: puntaje promedio por género ---");
        for (Map.Entry<Genre, Double> e : analyzer.averageScoreByGenre().entrySet()) {
            System.out.printf("%-16s %.2f%n", e.getKey(), e.getValue());
        }

        System.out.println("\n--- Patrón 2: mejor género por grupo de edad ---");
        analyzer.topGenreByAgeGroup().forEach((g, genre) -> System.out.printf("%-16s -> %s%n", g, genre));

        System.out.println("\n--- Correlaciones (Pearson) ---");
        System.out.printf("Popularidad vs puntaje promedio : %+.3f%n", analyzer.correlationPopularityVsAvgScore());
        System.out.printf("Puntaje vs fracción vista       : %+.3f%n", analyzer.correlationScoreVsWatchedFraction());
        
        ContentBasedRecommender cb = new ContentBasedRecommender(data);
        for (Recommendation r : cb.recommend(1, 5)) {
            System.out.printf("%-30s %s  %.3f%n", r.getMovie().getTitle(), r.getMovie().getGenres(), r.getScore());
        }
        
        CollaborativeRecommender cf = new CollaborativeRecommender(data);
        for (Recommendation r : cf.recommend(1, 5)) {
            System.out.printf("%-30s %s  pred=%.2f%n", r.getMovie().getTitle(), r.getMovie().getGenres(), r.getScore());
        }
        // --- Fase 3.1: muestras ---
        System.out.println("\n--- Fase 3.1: muestras ---");
        List<Sample> samples = new SampleBuilder(data).build();

        long liked = samples.stream().filter(Sample::isLiked).count();
        System.out.println("Muestras: " + samples.size());
        System.out.printf("Le gustó: %d (%.1f%%)%n", liked, 100.0 * liked / samples.size());

        Sample s = samples.get(0);
        System.out.println("Muestra 0 -> usuario " + s.getUserId() + ", película " + s.getMovieId()
                + ", liked=" + s.isLiked());
        for (int i = 0; i < Sample.FEATURE_NAMES.length; i++) {
            System.out.printf("  %s = %.2f%n", Sample.FEATURE_NAMES[i], s.getFeature(i));
        }

        // Promedio de afinidad: debería ser mayor en las que sí gustaron
        double sumYes = 0, sumNo = 0;
        for (Sample x : samples) {
            if (x.isLiked()) sumYes += x.getFeature(4); else sumNo += x.getFeature(4);
        }
        System.out.printf("Afinidad media si gustó: %.2f | si no gustó: %.2f%n",
                sumYes / liked, sumNo / (samples.size() - liked));
         
        // --- Fase 3.2: Gini y mejor división ---
        System.out.println("\n--- Fase 3.2: Gini y mejor división ---");
        System.out.printf("Gini de todas las muestras: %.4f%n", SplitFinder.gini(samples));

        Split best = SplitFinder.findBestSplit(samples);
        System.out.println("Mejor división: " + best);

        List<Sample> left = new ArrayList<>();
        List<Sample> right = new ArrayList<>();
        for (Sample sample : samples) {
            if (best.goesLeft(sample)) left.add(sample); else right.add(sample);
        }
        System.out.printf("Izquierda: %d muestras, Gini %.4f%n", left.size(), SplitFinder.gini(left));
        System.out.printf("Derecha:   %d muestras, Gini %.4f%n", right.size(), SplitFinder.gini(right));

        // Casos borde
        System.out.println("Gini lista vacía: " + SplitFinder.gini(new ArrayList<>()));
        System.out.println("Split con 1 muestra: " + SplitFinder.findBestSplit(samples.subList(0, 1)));
        
        // --- Fase 3.3: construcción recursiva ---
        System.out.println("\n--- Fase 3.3: construcción recursiva ---");
        int[] depths = {1, 3, 5, 8};
        for (int d : depths) {
            DecisionTree tree = new DecisionTree(d, 10);
            tree.fit(samples);
            TreeNode root = tree.getRoot();
            System.out.printf("maxDepth=%d -> nodos=%d, hojas=%d, profundidad=%d, muestras en hojas=%d%n",
                    d, root.countNodes(), root.countLeaves(), root.depth(), root.leafSampleCount());
        }

        // La raíz debe coincidir con la mejor división de 3.2
        DecisionTree t3 = new DecisionTree(3, 10);
        t3.fit(samples);
        System.out.println("Raíz: " + t3.getRoot().getSplit());

        // Casos borde
        try {
            new DecisionTree(3, 10).fit(new ArrayList<>());
        } catch (IllegalArgumentException e) {
            System.out.println("Lista vacía rechazada: " + e.getMessage());
        }
        
        // --- Fase 3.4: predicción e impresión ---
        System.out.println("\n--- Fase 3.4: predicción e impresión ---");
        DecisionTree tree = new DecisionTree(3, 10);
        tree.fit(samples);
        System.out.println("Árbol (maxDepth=3):");
        System.out.print(tree.toText());

        // Precisión sobre las muestras de entrenamiento, por profundidad
        for (int d : depths) {
            DecisionTree t = new DecisionTree(d, 10);
            t.fit(samples);
            System.out.printf("maxDepth=%d -> precisión (entrenamiento) = %.1f%%%n", d, 100 * t.accuracy(samples));
        }

        // Predicción individual
        s = samples.get(0);
        System.out.printf("Muestra 0 (real liked=%b): predice %b, prob=%.2f%n",
                s.isLiked(), tree.predict(s), tree.predictProbability(s));

        // Caso borde
        try {
            new DecisionTree(3, 10).predict(s);
        } catch (IllegalStateException e) {
            System.out.println("Sin entrenar rechazado: " + e.getMessage());
        }
         // ---- Subfase 4.1: separación entrenamiento/prueba ----
        Dataset full = new DataGenerator(42L).generate();
        DatasetSplit split = new DatasetSplit(full, 0.20, 42L);

        List<Sample> train = new SampleBuilder(split.getTrainData()).build();
        List<Sample> test = new SampleBuilder(split.getTrainData()).build(split.getTestRatings());

        System.out.println("Ratings totales: " + full.getRatings().size());
        System.out.println("Entrenamiento: " + train.size() + " muestras, "
                + String.format("%.1f%%", 100.0 * countLiked(train) / train.size()) + " le gustó");
        System.out.println("Prueba: " + test.size() + " muestras, "
                + String.format("%.1f%%", 100.0 * countLiked(test) / test.size()) + " le gustó");

        // Verificación 1: ningún rating de prueba está en el dataset de entrenamiento
        int leaks = 0;
        for (Rating r : split.getTestRatings()) {
            for (Rating t : split.getTrainData().getRatingsByUser(r.getUserId())) {
                if (t.getMovieId() == r.getMovieId()) leaks++;
            }
        }
        System.out.println("Ratings de prueba presentes en entrenamiento: " + leaks + " (esperado 0)");

        // Verificación 2: la separación es reproducible
        DatasetSplit again = new DatasetSplit(full, 0.20, 42L);
        boolean same = again.getTestRatings().get(0).getUserId() == split.getTestRatings().get(0).getUserId()
                && again.getTestRatings().get(0).getMovieId() == split.getTestRatings().get(0).getMovieId();
        System.out.println("Misma separación con la misma semilla: " + same);
        
        // ---- Subfase 4.2: métricas de clasificación ----
        System.out.println();
        System.out.printf("Línea base en prueba (decir siempre \"gusta\"): %.1f%%%n",
                100.0 * countLiked(test) / test.size());

        depths = new int[]{1, 3, 5, 8};
        for (int depth : depths) {
            DecisionTree t = new DecisionTree(depth, 10);
            t.fit(train);
            ClassificationReport onTrain = new ClassificationReport(t, train);
            ClassificationReport onTest = new ClassificationReport(t, test);
            System.out.printf("%nmaxDepth=%d | accuracy entrenamiento %.1f%% vs prueba %.1f%%%n",
                    depth, 100 * onTrain.accuracy(), 100 * onTest.accuracy());
            System.out.println("-- Prueba --");
            System.out.println(onTest.toText());
        }
        // ---- Subfase 4.3: selección de maxDepth con validación cruzada ----
        System.out.println();
        CrossValidator cv = new CrossValidator(split.getTrainData(), split.getTrainRatings(), 5, 42L);

        int bestDepth = -1;
        double bestMean = -1.0;
        System.out.println("maxDepth | entrenamiento | validación (media +- desv)");
        for (int depth = 1; depth <= 8; depth++) {
            double[] tr = cv.trainingAccuracies(depth, 10);
            double[] va = cv.validationAccuracies(depth, 10);
            double validationMean = CrossValidator.mean(va);
            System.out.printf("%8d | %12.1f%% | %.1f%% +- %.1f%n", depth,
                    100 * CrossValidator.mean(tr), 100 * validationMean,
                    100 * CrossValidator.stdDev(va));
            if (validationMean > bestMean) { // estricto: en empate gana la profundidad menor
                bestMean = validationMean;
                bestDepth = depth;
            }
        }
        System.out.println("maxDepth elegido: " + bestDepth);

        // Única medición sobre prueba: árbol final entrenado con los 975 ratings
        DecisionTree finalTree = new DecisionTree(bestDepth, 10);
        finalTree.fit(train);
        ClassificationReport finalReport = new ClassificationReport(finalTree, test);
        System.out.println("-- Resultado final en prueba (maxDepth=" + bestDepth + ") --");
        System.out.println(finalReport.toText());
        
         // ---- Subfase 4.4: error del recomendador colaborativo ----
        System.out.println();
        RatingErrorEvaluator errors = new RatingErrorEvaluator(
                split.getTrainData(), split.getTestRatings(), 10);
        System.out.println(errors.toText());
    } 
}