package com.mygdx.game.ga;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.*;

public class GeneticAlgorithmTest {
    private static List<Float> genes(float hp, float speed, float damage, float physical, float magical) {
        return Arrays.asList(hp, speed, damage, physical, magical);
    }

    @Test
    public void initialGenomeHasExpectedShapeAndRanges() {
        GeneticAlgorithm ga = new GeneticAlgorithm(new Random(1), 0.1f);
        List<Float> genome = ga.createInitialGenome();

        assertEquals(EnemyGenome.GENE_COUNT, genome.size());
        assertInRange(genome.get(0), 80f, 120f);
        assertInRange(genome.get(1), 80f, 120f);
        assertInRange(genome.get(2), 8f, 12f);
        assertInRange(genome.get(3), 0.8f, 1.2f);
        assertInRange(genome.get(4), 0.8f, 1.2f);
    }

    @Test
    public void evolutionHandlesZeroFitnessPopulation() {
        GeneticAlgorithm ga = new GeneticAlgorithm(new Random(2), 0.1f);
        List<EnemyGenome> parents = Arrays.asList(
                new EnemyGenome(genes(100, 100, 10, 1, 1), EnemyKind.Orc, 0f),
                new EnemyGenome(genes(120, 110, 11, 2, 2), EnemyKind.Ogre, 0f)
        );

        List<EnemyGenome> children = ga.evolve(parents, 20, 1f);

        assertEquals(20, children.size());
        for (EnemyGenome child : children) {
            assertEquals(EnemyGenome.GENE_COUNT, child.getGenes().size());
            assertNotNull(child.getType());
            for (float gene : child.getGenes()) {
                assertTrue(Float.isFinite(gene));
            }
        }
    }

    @Test
    public void crossoverUsesParentGenesWhenMutationIsDisabled() {
        GeneticAlgorithm ga = new GeneticAlgorithm(new Random(3), 0f);
        List<Float> firstGenes = genes(100, 100, 10, 1, 1);
        List<Float> secondGenes = genes(200, 200, 20, 2, 2);
        List<EnemyGenome> parents = Arrays.asList(
                new EnemyGenome(firstGenes, EnemyKind.Orc, 10f),
                new EnemyGenome(secondGenes, EnemyKind.Goblin, 20f)
        );

        List<EnemyGenome> children = ga.evolve(parents, 10, 1f);

        for (EnemyGenome child : children) {
            for (int i = 0; i < EnemyGenome.GENE_COUNT; i++) {
                float gene = child.getGenes().get(i);
                assertTrue(gene == firstGenes.get(i) || gene == secondGenes.get(i));
            }
        }
    }

    @Test
    public void genesStayWithinConfiguredBounds() {
        GeneticAlgorithm ga = new GeneticAlgorithm(new Random(4), 1f);
        List<EnemyGenome> parents = Arrays.asList(
                new EnemyGenome(genes(2400, 490, 145, 98, 98), EnemyKind.Orc, 10f),
                new EnemyGenome(genes(2450, 495, 148, 99, 99), EnemyKind.Ogre, 20f)
        );

        List<EnemyGenome> children = ga.evolve(parents, 100, 1.05f);

        for (EnemyGenome child : children) {
            assertInRange(child.getGenes().get(0), 10f, 2500f);
            assertInRange(child.getGenes().get(1), 100f, 500f);
            assertInRange(child.getGenes().get(2), 1f, 150f);
            assertInRange(child.getGenes().get(3), 0f, 100f);
            assertInRange(child.getGenes().get(4), 0f, 100f);
        }
    }

    @Test
    public void genomeIsDefensivelyCopied() {
        List<Float> source = genes(100, 100, 10, 1, 1);
        EnemyGenome genome = new EnemyGenome(source, EnemyKind.Orc);
        source.set(0, 999f);

        assertEquals(100f, genome.getGenes().get(0), 0.0001f);
        try {
            genome.getGenes().set(0, 999f);
            fail("Genome genes should be immutable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }

    private static void assertInRange(float value, float min, float max) {
        assertTrue("expected " + value + " to be >= " + min, value >= min);
        assertTrue("expected " + value + " to be <= " + max, value <= max);
    }
}
