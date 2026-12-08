package com.streamflix.ml;

/**
 * Nodo del árbol de decisión. Es hoja si no tiene división (split == null).
 */
public class TreeNode {

    private final Split split;
    private final TreeNode left;
    private final TreeNode right;
    private final double likedFraction;
    private final int sampleCount;

    private TreeNode(Split split, TreeNode left, TreeNode right,
                     double likedFraction, int sampleCount) {
        this.split = split;
        this.left = left;
        this.right = right;
        this.likedFraction = likedFraction;
        this.sampleCount = sampleCount;
    }

    public static TreeNode leaf(double likedFraction, int sampleCount) {
        return new TreeNode(null, null, null, likedFraction, sampleCount);
    }

    public static TreeNode internal(Split split, TreeNode left, TreeNode right,
                                    double likedFraction, int sampleCount) {
        return new TreeNode(split, left, right, likedFraction, sampleCount);
    }

    public boolean isLeaf() { return split == null; }

    public Split getSplit() { return split; }

    public TreeNode getLeft() { return left; }

    public TreeNode getRight() { return right; }

    /** Fracción (0.0 - 1.0) de muestras de este nodo a las que les gustó. */
    public double getLikedFraction() { return likedFraction; }

    public int getSampleCount() { return sampleCount; }

    /** Clase mayoritaria del nodo. */
    public boolean predictsLiked() { return likedFraction >= 0.5; }

    // --- Métodos recursivos de inspección ---

    public int countNodes() {
        if (isLeaf()) {
            return 1;
        }
        return 1 + left.countNodes() + right.countNodes();
    }

    public int countLeaves() {
        if (isLeaf()) {
            return 1;
        }
        return left.countLeaves() + right.countLeaves();
    }

    /** Profundidad: la raíz sola (hoja) tiene profundidad 0. */
    public int depth() {
        if (isLeaf()) {
            return 0;
        }
        return 1 + Math.max(left.depth(), right.depth());
    }

    /** Suma de muestras en las hojas; debe igualar las muestras de entrenamiento. */
    public int leafSampleCount() {
        if (isLeaf()) {
            return sampleCount;
        }
        return left.leafSampleCount() + right.leafSampleCount();
    }
}
