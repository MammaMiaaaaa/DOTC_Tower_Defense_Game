package com.mygdx.game.ga;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class GeneticAlgorithm {
    private static final float[] MIN_GENES = {10f, 100f, 1f, 0f, 0f};
    private static final float[] MAX_GENES = {2500f, 500f, 150f, 100f, 100f};
    private static final float SELECTION_EPSILON = 0.000001f;

    private final Random random;
    private final float mutationRate;

    public GeneticAlgorithm() {
        this(new Random(), 0.10f);
    }

    public GeneticAlgorithm(Random random, float mutationRate) {
        if (mutationRate < 0f || mutationRate > 1f) {
            throw new IllegalArgumentException("Mutation rate must be between 0 and 1");
        }
        this.random = random;
        this.mutationRate = mutationRate;
    }

    public List<Float> createInitialGenome() {
        List<Float> genes = new ArrayList<>(EnemyGenome.GENE_COUNT);
        genes.add(randomRange(80f, 120f));
        genes.add(randomRange(80f, 120f));
        genes.add(randomRange(8f, 12f));
        genes.add(randomRange(0.8f, 1.2f));
        genes.add(randomRange(0.8f, 1.2f));
        return genes;
    }

    public List<EnemyGenome> evolve(List<EnemyGenome> population, int childCount, float difficultyMultiplier) {
        if (childCount < 0) {
            throw new IllegalArgumentException("Child count must not be negative");
        }
        if (difficultyMultiplier < 1f) {
            throw new IllegalArgumentException("Difficulty multiplier must be at least 1");
        }

        List<EnemyGenome> children = new ArrayList<>(childCount);
        if (population == null || population.isEmpty()) {
            for (int i = 0; i < childCount; i++) {
                children.add(new EnemyGenome(createInitialGenome(), randomKind()));
            }
            return children;
        }

        for (int i = 0; i < childCount; i++) {
            int firstIndex = selectIndex(population);
            int secondIndex = selectDistinctIndex(population, firstIndex);
            EnemyGenome first = population.get(firstIndex);
            EnemyGenome second = population.get(secondIndex);

            List<Float> childGenes = uniformCrossover(first, second);
            mutate(childGenes);
            scaleDifficulty(childGenes, difficultyMultiplier);
            clampGenes(childGenes);

            children.add(new EnemyGenome(childGenes, chooseChildType(first, second)));
        }
        return children;
    }

    private List<Float> uniformCrossover(EnemyGenome first, EnemyGenome second) {
        List<Float> child = new ArrayList<>(EnemyGenome.GENE_COUNT);
        for (int geneIndex = 0; geneIndex < EnemyGenome.GENE_COUNT; geneIndex++) {
            EnemyGenome donor = random.nextBoolean() ? first : second;
            child.add(donor.getGenes().get(geneIndex));
        }
        return child;
    }

    private void mutate(List<Float> genes) {
        if (random.nextFloat() >= mutationRate) {
            return;
        }

        int mutationCount = 1 + random.nextInt(2);
        for (int i = 0; i < mutationCount; i++) {
            int geneIndex = random.nextInt(genes.size());
            float factor = randomRange(0.8f, 1.2f);
            genes.set(geneIndex, genes.get(geneIndex) * factor);
        }
    }

    private void scaleDifficulty(List<Float> genes, float difficultyMultiplier) {
        if (difficultyMultiplier == 1f) {
            return;
        }
        for (int i = 0; i < genes.size(); i++) {
            genes.set(i, genes.get(i) * difficultyMultiplier);
        }
    }

    private void clampGenes(List<Float> genes) {
        for (int i = 0; i < genes.size(); i++) {
            genes.set(i, Math.max(MIN_GENES[i], Math.min(MAX_GENES[i], genes.get(i))));
        }
    }

    private int selectDistinctIndex(List<EnemyGenome> population, int firstIndex) {
        if (population.size() == 1) {
            return firstIndex;
        }
        for (int attempt = 0; attempt < 20; attempt++) {
            int candidate = selectIndex(population);
            if (candidate != firstIndex) {
                return candidate;
            }
        }
        return (firstIndex + 1) % population.size();
    }

    private int selectIndex(List<EnemyGenome> population) {
        double totalFitness = 0;
        for (EnemyGenome genome : population) {
            totalFitness += Math.max(0f, genome.getFitness());
        }
        if (totalFitness <= SELECTION_EPSILON) {
            return random.nextInt(population.size());
        }

        double threshold = random.nextDouble() * totalFitness;
        double cumulative = 0;
        for (int i = 0; i < population.size(); i++) {
            cumulative += Math.max(0f, population.get(i).getFitness());
            if (threshold <= cumulative) {
                return i;
            }
        }
        return population.size() - 1;
    }

    private EnemyKind chooseChildType(EnemyGenome first, EnemyGenome second) {
        float chance = random.nextFloat();
        if (chance < 0.475f) {
            return first.getType();
        }
        if (chance < 0.95f) {
            return second.getType();
        }
        return randomKind();
    }

    private EnemyKind randomKind() {
        EnemyKind[] kinds = EnemyKind.values();
        return kinds[random.nextInt(kinds.length)];
    }

    private float randomRange(float min, float max) {
        return min + random.nextFloat() * (max - min);
    }
}
