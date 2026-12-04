/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConstraintCountsTest {

    @Test
    void usesPrimitiveTablesWhenTheProductFitsInLong() {
        ConstraintPlan plan = plan(3, 2);
        ConstraintCounts counts = plan.counts();

        assertNotNull(counts.lsuffix);
        assertNull(counts.suffix);
        assertEquals(BigInteger.valueOf(9), counts.total);
        assertEquals(BigInteger.valueOf(9), counts.completions(0, new int[2]));
        assertArrayEquals(new int[]{0, 0}, counts.unrank(BigInteger.ZERO));
        assertTrue(counts.hasCompletion(0, new int[2]));
        assertTrue(counts.mostTuplesValid());
    }

    @Test
    void switchesToBigIntegerTablesWhenTheProductExceedsTheLongLimit() {
        ConstraintPlan plan = plan(10, 20);
        ConstraintCounts counts = plan.counts();
        BigInteger expected = BigInteger.TEN.pow(20);

        assertNull(counts.lsuffix);
        assertNotNull(counts.suffix);
        assertEquals(expected, counts.total);
        assertEquals(expected, counts.completions(0, new int[20]));
        assertArrayEquals(new int[20], counts.unrank(BigInteger.ZERO));
        assertTrue(counts.hasCompletion(0, new int[20]));
        assertTrue(counts.mostTuplesValid());
    }


    @Test
    void bigIntegerMessagesHandleContiguousSparseAndEmptyRelations() {
        int domainSize = 10;
        int dimensions = 20;
        List<Integer> domain = new ArrayList<>(domainSize);
        for (int i = 0; i < domainSize; i++) domain.add(i);
        List<List<?>> values = new ArrayList<>(dimensions);
        for (int i = 0; i < dimensions; i++) values.add(domain);

        BitSet trigger0 = new BitSet();
        trigger0.set(0);
        BitSet contiguous = new BitSet();
        contiguous.set(0, 2);

        BitSet trigger1 = new BitSet();
        trigger1.set(1);
        BitSet sparse = new BitSet();
        sparse.set(0);
        sparse.set(2);

        BitSet trigger2 = new BitSet();
        trigger2.set(2);
        BitSet empty = new BitSet();

        Relation relation = Relation.full(domainSize, domainSize)
                .restrict(trigger0, contiguous, true)
                .restrict(trigger1, sparse, true)
                .restrict(trigger2, empty, true);

        ConstraintPlan plan = new ConstraintPlan(values,
                Map.of(ConstraintGraph.key(0, 1), relation), List.of());
        ConstraintCounts counts = plan.counts();
        BigInteger otherDimensions = BigInteger.TEN.pow(18);
        BigInteger expected = BigInteger.valueOf(74).multiply(otherDimensions);

        assertNull(counts.lsuffix);
        assertEquals(expected, counts.total);
        assertEquals(expected, counts.completions(0, new int[dimensions]));
        assertEquals(BigInteger.valueOf(2).multiply(otherDimensions),
                counts.completions(1, new int[]{0}));
        assertEquals(BigInteger.ZERO, counts.completions(1, new int[]{2}));
        assertArrayEquals(new int[dimensions], counts.unrank(BigInteger.ZERO));
        assertTrue(counts.hasCompletion(0, new int[dimensions]));
        assertTrue(counts.mostTuplesValid());
    }

    private static ConstraintPlan plan(int domainSize, int dimensions) {
        List<List<?>> values = new ArrayList<>(dimensions);
        List<Integer> domain = new ArrayList<>(domainSize);
        for (int i = 0; i < domainSize; i++) domain.add(i);
        for (int i = 0; i < dimensions; i++) values.add(domain);
        return new ConstraintPlan(values, Map.of(), List.of());
    }
}
