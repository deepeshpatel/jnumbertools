/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConstraintGraphTest {

    @Test
    void bridgesKeepDimensionsInSeparateBlocksAndCyclesJoinThem() {
        int[] path = ConstraintGraph.blockOf(4, List.of(
                ConstraintGraph.key(0, 1), ConstraintGraph.key(1, 2)));
        assertNotEquals(path[0], path[1]);
        assertNotEquals(path[1], path[2]);
        assertEquals(3, path[3]);

        int[] cycle = ConstraintGraph.blockOf(3, List.of(
                ConstraintGraph.key(0, 1), ConstraintGraph.key(1, 2), ConstraintGraph.key(0, 2)));
        assertEquals(cycle[0], cycle[1]);
        assertEquals(cycle[1], cycle[2]);
    }

    @Test
    void multiTriggerScopeJoinsItsDimensionsWithoutAbsorbingTheBridgeMiddle() {
        MultiTriggerRule rule = rule(0, 2);

        int[] nodes = ConstraintGraph.nodeOf(3,
                List.of(ConstraintGraph.key(0, 1), ConstraintGraph.key(1, 2)),
                List.of(rule));

        assertEquals(nodes[0], nodes[2]);
        assertNotEquals(nodes[0], nodes[1]);
    }

    @Test
    void oneScopeNodeInAClosedCycleKeepsTheOtherCycleDimensionsTogether() {
        List<Long> chain = List.of(
                ConstraintGraph.key(0, 1),
                ConstraintGraph.key(1, 2),
                ConstraintGraph.key(2, 3),
                ConstraintGraph.key(3, 4));

        // The two scopes join dimensions 0 and 4 through dimension 5, closing a cycle
        // in the quotient graph while leaving dimensions 1, 2, and 3 outside the scope.
        int[] nodes = ConstraintGraph.nodeOf(6, chain, List.of(rule(0, 5), rule(4, 5)));

        assertEquals(nodes[0], nodes[4]);
        assertEquals(nodes[4], nodes[5]);
        assertEquals(nodes[1], nodes[2]);
        assertEquals(nodes[2], nodes[3]);
        assertNotEquals(nodes[0], nodes[1]);
    }

    @Test
    void cycleContainingMultipleScopeNodesIsMergedAsOneNode() {
        List<Long> cycle = List.of(
                ConstraintGraph.key(0, 1),
                ConstraintGraph.key(1, 2),
                ConstraintGraph.key(2, 3),
                ConstraintGraph.key(0, 3));

        // Each multi-trigger scope creates a distinct scope node on the quotient cycle.
        int[] nodes = ConstraintGraph.nodeOf(6, cycle, List.of(rule(0, 4), rule(2, 5)));

        for (int dimension = 1; dimension < nodes.length; dimension++) {
            assertEquals(nodes[0], nodes[dimension]);
        }
    }

    @Test
    void loopBlockAndMultiTriggerPairLimitsAreEnforced() {
        List<List<?>> largeCycle = List.of(
                range(101), range(101), range(101));
        List<Long> triangle = List.of(
                ConstraintGraph.key(0, 1),
                ConstraintGraph.key(1, 2),
                ConstraintGraph.key(0, 2));
        assertThrows(IllegalArgumentException.class,
                () -> ConstraintGraph.checkLoopBlocks(largeCycle, triangle, List.of()));

        List<List<?>> dimensions = List.of(range(100), range(100), range(100), range(100));
        BitSet values = new BitSet();
        values.set(0);
        BitSet targets = new BitSet();
        targets.set(0);
        MultiTriggerRule first = new MultiTriggerRule(
                List.of(List.of(new MultiTriggerRule.Condition(0, values))), 1, targets);
        MultiTriggerRule second = new MultiTriggerRule(
                List.of(List.of(new MultiTriggerRule.Condition(2, values))), 3, targets);
        List<Long> twoLinks = List.of(
                ConstraintGraph.key(0, 2), ConstraintGraph.key(1, 3));

        assertThrows(IllegalArgumentException.class,
                () -> ConstraintGraph.checkLoopBlocks(dimensions, twoLinks, List.of(first, second)));
    }

    private static MultiTriggerRule rule(int conditionDimension, int targetDimension) {
        BitSet conditionValues = new BitSet();
        conditionValues.set(1);
        BitSet allowedTargets = new BitSet();
        allowedTargets.set(0);
        return new MultiTriggerRule(
                List.of(List.of(new MultiTriggerRule.Condition(conditionDimension, conditionValues))),
                targetDimension, allowedTargets);
    }

    private static List<Integer> range(int size) {
        List<Integer> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) values.add(i);
        return values;
    }
}
