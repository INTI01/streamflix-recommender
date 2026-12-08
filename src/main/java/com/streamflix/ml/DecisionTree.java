package com.streamflix.ml;

import java.util.ArrayList;
import java.util.List;

/**
 * Árbol de decisión (clasificación binaria) construido recursivamente con Gini.
 * Condiciones de parada: profundidad máxima, pocas muestras, nodo puro
 * o ninguna división que reduzca la impureza.
 */
public class DecisionTree {

    private final int maxDepth;
    private final int minSamplesSplit;
    private TreeNode root;

    public DecisionTree(int maxDepth, int minSamplesSplit) {
        if (maxDepth < 1) {
            throw new IllegalArgumentException("maxDepth debe ser >= 1");
        }
        if (minSamplesSplit < 2) {
            throw new IllegalArgumentException("minSamplesSplit debe ser >= 2");
        }
        this.maxDepth = maxDepth;
        this.minSamplesSplit = minSamplesSplit;
    }

    public void fit(List<Sample> samples) {
        if (samples.isEmpty()) {
            throw new IllegalArgumentException("No hay muestras para entrenar");
        }
        root = build(samples, 0);
    }

    public TreeNode getRoot() { return root; }

    private TreeNode build(List<Sample> samples, int depth) {
        int n = samples.size();
        int liked = 0;
        for (Sample s : samples) {
            if (s.isLiked()) {
                liked++;
            }
        }
        double fraction = (double) liked / n;

        boolean pure = (liked == 0 || liked == n);
        if (depth >= maxDepth || n < minSamplesSplit || pure) {
            return TreeNode.leaf(fraction, n);
        }

        Split split = SplitFinder.findBestSplit(samples);
        if (split == null) {
            return TreeNode.leaf(fraction, n);
        }

        List<Sample> left = new ArrayList<>();
        List<Sample> right = new ArrayList<>();
        for (Sample s : samples) {
            if (split.goesLeft(s)) {
                left.add(s);
            } else {
                right.add(s);
            }
        }

        return TreeNode.internal(split,
                build(left, depth + 1),
                build(right, depth + 1),
                fraction, n);
    }
}
