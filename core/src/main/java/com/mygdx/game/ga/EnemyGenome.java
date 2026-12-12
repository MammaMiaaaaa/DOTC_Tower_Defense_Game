package com.mygdx.game.ga;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class EnemyGenome {
    public static final int GENE_COUNT = 5;

    private final List<Float> genes;
    private final EnemyKind type;
    private final float fitness;

    public EnemyGenome(List<Float> genes, EnemyKind type) {
        this(genes, type, 0f);
    }

    public EnemyGenome(List<Float> genes, EnemyKind type, float fitness) {
        if (genes == null || genes.size() != GENE_COUNT) {
            throw new IllegalArgumentException("Enemy genome must contain exactly " + GENE_COUNT + " genes");
        }
        for (Float gene : genes) {
            if (gene == null || !Float.isFinite(gene)) {
                throw new IllegalArgumentException("Enemy genome genes must be finite numbers");
            }
        }
        if (type == null) {
            throw new IllegalArgumentException("Enemy genome type must not be null");
        }
        this.genes = Collections.unmodifiableList(new ArrayList<>(genes));
        this.type = type;
        this.fitness = Float.isFinite(fitness) ? fitness : 0f;
    }

    public List<Float> getGenes() {
        return genes;
    }

    public EnemyKind getType() {
        return type;
    }

    public float getFitness() {
        return fitness;
    }
}
