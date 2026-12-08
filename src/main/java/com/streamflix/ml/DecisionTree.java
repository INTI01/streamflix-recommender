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

    /** Predice si le gustará: baja por el árbol hasta una hoja y devuelve su clase mayoritaria. */
    public boolean predict(Sample sample) {
        return findLeaf(sample).predictsLiked();
    }

    /** Probabilidad estimada (0.0 - 1.0) de que le guste: fracción de la hoja alcanzada. */
    public double predictProbability(Sample sample) {
        return findLeaf(sample).getLikedFraction();
    }

    /** Fracción de muestras clasificadas correctamente (sobre las muestras dadas). */
    public double accuracy(List<Sample> samples) {
        if (samples.isEmpty()) {
            return 0.0;
        }
        int correct = 0;
        for (Sample s : samples) {
            if (predict(s) == s.isLiked()) {
                correct++;
            }
        }
        return (double) correct / samples.size();
    }

    /** Representación del árbol en texto, con sangría por nivel. */
    public String toText() {
        checkTrained();
        StringBuilder sb = new StringBuilder();
        appendNode(root, 0, sb);
        return sb.toString();
    }

    private TreeNode findLeaf(Sample sample) {
        checkTrained();
        return findLeaf(root, sample);
    }

    private TreeNode findLeaf(TreeNode node, Sample sample) {
        if (node.isLeaf()) {
            return node;
        }
        if (node.getSplit().goesLeft(sample)) {
            return findLeaf(node.getLeft(), sample);
        }
        return findLeaf(node.getRight(), sample);
    }

    private void appendNode(TreeNode node, int level, StringBuilder sb) {
        String indent = "  ".repeat(level);
        if (node.isLeaf()) {
            sb.append(indent)
              .append(String.format("-> %s (gusta %.0f%%, n=%d)%n",
                      node.predictsLiked() ? "GUSTA" : "NO GUSTA",
                      node.getLikedFraction() * 100, node.getSampleCount()));
            return;
        }
        Split split = node.getSplit();
        String name = Sample.FEATURE_NAMES[split.getFeatureIndex()];
        sb.append(indent)
          .append(String.format("%s <= %.2f ? (n=%d)%n", name, split.getThreshold(), node.getSampleCount()));
        sb.append(indent).append("Sí:\n");
        appendNode(node.getLeft(), level + 1, sb);
        sb.append(indent).append("No:\n");
        appendNode(node.getRight(), level + 1, sb);
    }

    private void checkTrained() {
        if (root == null) {
            throw new IllegalStateException("El árbol no está entrenado: llama a fit() primero");
        }
    }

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
