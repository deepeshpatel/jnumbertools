/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.partition;

import io.github.deepeshpatel.jnumbertools.entrypoint.Partition;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class PartitionBuilderTest {

    @Test
    void generatesPartitionsInNonIncreasingLexicographicalOrder() {
        assertEquals(List.of(
                List.of(5),
                List.of(4, 1),
                List.of(3, 2),
                List.of(3, 1, 1),
                List.of(2, 2, 1),
                List.of(2, 1, 1, 1),
                List.of(1, 1, 1, 1, 1)
        ), Partition.of(5).lexOrder().stream().toList());
    }

    @Test
    void partitionNumbersMatchKnownValues() {
        int[] values = {1, 1, 2, 3, 5, 7, 11, 15, 22, 30, 42};
        for (int n = 0; n < values.length; n++) {
            assertEquals(BigInteger.valueOf(values[n]), Partition.of(n).count(), "p(" + n + ")");
        }
    }

    @Test
    void emptyRankSourceDoesNotInitializeTheUnranker() {
        Iterable<BigInteger> noRanks = List.of();
        var generator = Partition.of(Integer.MAX_VALUE).byRanks(noRanks);
        var iterator = generator.iterator();

        assertFalse(iterator.hasNext());
    }

    @Test
    void countsAndRanksPartitionsBeyondLongRange() {
        var builder = Partition.of(500);
        BigInteger count = new BigInteger("2300165032574323995027");
        BigInteger lastRank = count.subtract(BigInteger.ONE);

        assertEquals(count, builder.count());

        Iterable<BigInteger> lastRankOnly = List.of(lastRank);
        List<Integer> lastPartition = builder.byRanks(lastRankOnly)
                .stream().findFirst().orElseThrow();
        assertEquals(lastRank, builder.rank(lastPartition));
        assertEquals(500, lastPartition.stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    void primitiveLongFastPathSupportsEveryOrdering() {
        BigInteger total = Partition.of(40).count();
        BigInteger lastRank = total.subtract(BigInteger.ONE);
        for (PartitionOrder order : PartitionOrder.values()) {
            var builder = Partition.of(40).orderedBy(order);
            List<Integer> last = builder.byRanks(List.of(lastRank)).stream().findFirst().orElseThrow();
            assertEquals(lastRank, builder.rank(last), "rank round-trip for " + order);
        }
    }

    @Test
    void partCountOrderingUsesOneSharedSetOfBucketCounts() {
        for (boolean distinct : List.of(false, true)) {
            var base = Partition.of(20).minPart(2).maxPart(8).atLeastParts(2).atMostParts(6);
            if (distinct) base = base.distinctParts();

            List<List<Integer>> ascendingExpected = new java.util.ArrayList<>();
            for (int count = 2; count <= 6; count++) {
                ascendingExpected.addAll(base.withParts(count).lexOrder().stream().toList());
            }

            var ascending = base.orderedBy(PartitionOrder.PART_COUNT_ASCENDING);
            assertEquals(ascendingExpected, ascending.generate().stream().toList());
            for (int i = 0; i < ascendingExpected.size(); i++) {
                List<Integer> partition = ascendingExpected.get(i);
                assertEquals(BigInteger.valueOf(i), ascending.rank(partition));
                assertEquals(partition, ascending.byRanks(List.of(BigInteger.valueOf(i)))
                        .stream().findFirst().orElseThrow());
            }

            // Reverse the bucket order, but retain lexicographical order inside each bucket.
            List<List<Integer>> descendingExpected = new java.util.ArrayList<>();
            for (int count = 6; count >= 2; count--) {
                descendingExpected.addAll(base.withParts(count).lexOrder().stream().toList());
            }

            var descending = base.orderedBy(PartitionOrder.PART_COUNT_DESCENDING);
            assertEquals(descendingExpected, descending.generate().stream().toList());
            for (int i = 0; i < descendingExpected.size(); i++) {
                List<Integer> partition = descendingExpected.get(i);
                assertEquals(BigInteger.valueOf(i), descending.rank(partition));
                assertEquals(partition, descending.byRanks(List.of(BigInteger.valueOf(i)))
                        .stream().findFirst().orElseThrow());
            }
        }
    }

    @Test
    void partCountOrderingSupportsBigIntegerBucketTotals() {
        BigInteger total = Partition.of(500).count();
        List<Integer> onePart = List.of(500);
        List<Integer> maximumParts = java.util.Collections.nCopies(500, 1);

        var ascending = Partition.of(500).orderedBy(PartitionOrder.PART_COUNT_ASCENDING);
        assertEquals(BigInteger.ZERO, ascending.rank(onePart));
        assertEquals(List.of(onePart, maximumParts),
                ascending.byRanks(List.of(BigInteger.ZERO, total.subtract(BigInteger.ONE))).stream().toList());

        var descending = Partition.of(500).orderedBy(PartitionOrder.PART_COUNT_DESCENDING);
        assertEquals(BigInteger.ZERO, descending.rank(maximumParts));
        assertEquals(List.of(maximumParts, onePart),
                descending.byRanks(List.of(BigInteger.ZERO, total.subtract(BigInteger.ONE))).stream().toList());
    }

    @Test
    void supportsPartCountAndPartValueConstraints() {
        assertEquals(List.of(List.of(3, 1, 1), List.of(2, 2, 1)),
                Partition.of(5).withParts(3).lexOrder().stream().toList());
        assertEquals(List.of(List.of(5), List.of(4, 1), List.of(3, 2)),
                Partition.of(5).atMostParts(2).lexOrder().stream().toList());
        assertEquals(List.of(List.of(3, 1, 1), List.of(2, 2, 1),
                        List.of(2, 1, 1, 1), List.of(1, 1, 1, 1, 1)),
                Partition.of(5).atLeastParts(3).lexOrder().stream().toList());
        assertEquals(List.of(List.of(3, 2), List.of(3, 1, 1), List.of(2, 2, 1),
                        List.of(2, 1, 1, 1), List.of(1, 1, 1, 1, 1)),
                Partition.of(5).maxPart(3).lexOrder().stream().toList());
        assertEquals(List.of(List.of(5), List.of(3, 2)),
                Partition.of(5).minPart(2).lexOrder().stream().toList());
    }

    @Test
    void supportsDistinctParts() {
        assertEquals(List.of(List.of(5), List.of(4, 1), List.of(3, 2)),
                Partition.of(5).distinctParts().lexOrder().stream().toList());
        var distinct = Partition.of(5).distinctParts();
        assertEquals(BigInteger.valueOf(3), distinct.count());
        assertEquals(List.of(List.of(5), List.of(4, 1), List.of(3, 2)),
                distinct.lexOrder().stream().toList());
        assertEquals(BigInteger.valueOf(2), distinct.rank(List.of(3, 2)));
    }

    @Test
    void rankSelectionAndEveryMthAgreeWithLexicographicalOrder() {
        var builder = Partition.of(8);
        List<List<Integer>> all = builder.lexOrder().stream().toList();
        for (int i = 0; i < all.size(); i++) {
            assertEquals(all.get(i), builder.byRanks(List.<BigInteger>of(BigInteger.valueOf(i))).stream().findFirst().orElseThrow());
            assertEquals(BigInteger.valueOf(i), builder.rank(all.get(i)));
        }
        assertEquals(all.stream().filter((p) -> all.indexOf(p) % 2 == 1).toList(),
                builder.lexOrderMth(2, 1).stream().toList());
    }

    @Test
    void rankingValidatesPartitionShapeAndConfiguredConstraints() {
        var builder = Partition.of(7);
        assertEquals(BigInteger.ZERO, builder.rank(List.of(7)));
        assertEquals(BigInteger.valueOf(1), builder.rank(List.of(6, 1)));
        assertThrows(IllegalArgumentException.class, () -> builder.rank(List.of(2, 3, 2)));
        assertThrows(IllegalArgumentException.class, () -> builder.rank(List.of(4, 2)));
        assertThrows(IllegalArgumentException.class, () -> builder.rank(List.of(4, 2, 2)));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).distinctParts().rank(List.of(2, 2, 1)));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).withParts(2).rank(List.of(3, 1, 1)));
        assertThrows(NullPointerException.class, () -> builder.rank(null));
    }

    @Test
    void supportsZeroAndEmptyPartition() {
        assertEquals(BigInteger.ONE, Partition.of(0).count());
        assertEquals(List.of(List.of()), Partition.of(0).lexOrder().stream().toList());
        assertFalse(Partition.of(0).isEmpty());
        assertEquals(BigInteger.ZERO, Partition.of(0).withParts(1).count());
        assertTrue(Partition.of(0).withParts(1).isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> Partition.of(0).withParts(1).rank(List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> Partition.of(0).atLeastParts(1).rank(List.of()));
        assertEquals(BigInteger.ZERO, Partition.of(0).rank(List.of()));
    }

    @Test
    void randomChoiceAndSampleReturnValidPartitions() {
        var builder = Partition.of(12);
        List<List<Integer>> choice = builder.choice(20, new Random(17)).stream().toList();
        List<List<Integer>> sample = builder.sample(10, new Random(23)).stream().toList();

        assertEquals(20, choice.size());
        assertEquals(10, sample.size());
        assertEquals(10, sample.stream().distinct().count());
        assertTrue(choice.stream().allMatch(p -> p.stream().mapToInt(Integer::intValue).sum() == 12));
        assertTrue(sample.stream().allMatch(p -> p.stream().mapToInt(Integer::intValue).sum() == 12));
    }

    @Test
    void builderAndGeneratedPartitionsAreImmutableAndReiterable() {
        var builder = Partition.of(6);
        var generator = builder.lexOrder();
        List<List<Integer>> first = generator.stream().toList();
        assertEquals(first, generator.stream().toList());
        assertThrows(UnsupportedOperationException.class, () -> first.get(0).add(99));

        var configured = builder.withParts(2);
        assertNotEquals(builder.count(), configured.count());
    }

    @Test
    void validatesArguments() {
        assertThrows(IllegalArgumentException.class, () -> Partition.of(-1));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).withParts(-1));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).atMostParts(-1));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).atLeastParts(-1));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).minPart(0));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).maxPart(0));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).lexOrderMth(0, 0));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).byRanks((Iterable<BigInteger>) null));
        assertThrows(IllegalArgumentException.class,
                () -> Partition.of(5).byRanks(List.<BigInteger>of(BigInteger.valueOf(-1))).stream().toList());
        assertThrows(IllegalArgumentException.class,
                () -> Partition.of(5).byRanks(List.<BigInteger>of(BigInteger.valueOf(7))).stream().toList());
        assertThrows(NullPointerException.class,
                () -> Partition.of(5).byRanks(java.util.Collections.<BigInteger>singletonList(null)).stream().toList());
    }

    @Test
    void zeroSizedRandomRequestsAreEmpty() {
        var empty = Partition.of(0).withParts(1);
        assertEquals(List.of(), empty.choice(0, new Random(1)).stream().toList());
        assertEquals(List.of(), empty.sample(0, new Random(1)).stream().toList());
    }
}
