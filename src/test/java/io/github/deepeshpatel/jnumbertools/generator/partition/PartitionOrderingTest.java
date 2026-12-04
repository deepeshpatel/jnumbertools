/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.partition;

import io.github.deepeshpatel.jnumbertools.entrypoint.Partition;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PartitionOrderingTest {

    private static final List<List<Integer>> LEX = List.of(
            List.of(6),
            List.of(5, 1),
            List.of(4, 2),
            List.of(4, 1, 1),
            List.of(3, 3),
            List.of(3, 2, 1),
            List.of(3, 1, 1, 1),
            List.of(2, 2, 2),
            List.of(2, 2, 1, 1),
            List.of(2, 1, 1, 1, 1),
            List.of(1, 1, 1, 1, 1, 1)
    );

    private static final List<List<Integer>> REVERSE_LEX = List.of(
            List.of(1, 1, 1, 1, 1, 1),
            List.of(2, 1, 1, 1, 1),
            List.of(2, 2, 1, 1),
            List.of(2, 2, 2),
            List.of(3, 1, 1, 1),
            List.of(3, 2, 1),
            List.of(3, 3),
            List.of(4, 1, 1),
            List.of(4, 2),
            List.of(5, 1),
            List.of(6)
    );

    private static final List<List<Integer>> PART_COUNT_ASCENDING = List.of(
            List.of(6),
            List.of(5, 1),
            List.of(4, 2),
            List.of(3, 3),
            List.of(4, 1, 1),
            List.of(3, 2, 1),
            List.of(2, 2, 2),
            List.of(3, 1, 1, 1),
            List.of(2, 2, 1, 1),
            List.of(2, 1, 1, 1, 1),
            List.of(1, 1, 1, 1, 1, 1)
    );

    private static final List<List<Integer>> PART_COUNT_DESCENDING = List.of(
            List.of(1, 1, 1, 1, 1, 1),
            List.of(2, 1, 1, 1, 1),
            List.of(3, 1, 1, 1),
            List.of(2, 2, 1, 1),
            List.of(4, 1, 1),
            List.of(3, 2, 1),
            List.of(2, 2, 2),
            List.of(5, 1),
            List.of(4, 2),
            List.of(3, 3),
            List.of(6)
    );

    @Test
    void generatesAllSupportedOrders() {
        assertEquals(LEX, Partition.of(6).generate().stream().toList());
        assertEquals(LEX, Partition.of(6)
                .orderedBy(PartitionOrder.LEXICOGRAPHICAL).generate().stream().toList());
        assertEquals(REVERSE_LEX, Partition.of(6)
                .orderedBy(PartitionOrder.REVERSE_LEXICOGRAPHICAL).generate().stream().toList());
        assertEquals(PART_COUNT_ASCENDING, Partition.of(6)
                .orderedBy(PartitionOrder.PART_COUNT_ASCENDING).generate().stream().toList());
        assertEquals(PART_COUNT_DESCENDING, Partition.of(6)
                .orderedBy(PartitionOrder.PART_COUNT_DESCENDING).generate().stream().toList());
    }

    @Test
    void rankAndByRanksUseTheSelectedOrder() {
        for (PartitionOrder order : PartitionOrder.values()) {
            var builder = Partition.of(8).orderedBy(order);
            List<List<Integer>> generated = builder.generate().stream().toList();
            assertEquals(builder.count(), BigInteger.valueOf(generated.size()));

            for (int i = 0; i < generated.size(); i++) {
                List<Integer> partition = generated.get(i);
                BigInteger expectedRank = BigInteger.valueOf(i);
                assertEquals(expectedRank, builder.rank(partition),
                        "order=" + order + ", partition=" + partition);
                assertEquals(partition, builder.byRanks(List.<BigInteger>of(expectedRank))
                        .stream().findFirst().orElseThrow());
            }
        }
    }

    @Test
    void everyMthUsesSelectedOrderAndLexOrderMthRemainsLexicographical() {
        var reverse = Partition.of(6).orderedBy(PartitionOrder.REVERSE_LEXICOGRAPHICAL);
        assertEquals(REVERSE_LEX.stream().filter(p -> REVERSE_LEX.indexOf(p) % 2 == 0).toList(),
                reverse.everyMth(2, 0).stream().toList());
        assertEquals(LEX.stream().filter(p -> LEX.indexOf(p) % 2 == 0).toList(),
                reverse.lexOrderMth(BigInteger.TWO, BigInteger.ZERO).stream().toList());
    }

    @Test
    void countOverloadsRespectExistingConstraints() {
        var all = Partition.of(5);
        assertEquals(BigInteger.valueOf(7), all.count());
        assertEquals(BigInteger.valueOf(2), all.count(3));
        assertEquals(BigInteger.valueOf(3), all.countAtMostParts(2));
        assertEquals(BigInteger.valueOf(4), all.countAtLeastParts(3));

        var constrained = Partition.of(8).minPart(2).maxPart(4).atMostParts(3);
        assertEquals(constrained.count(), constrained.countAtMostParts(3));
        assertEquals(BigInteger.ZERO, constrained.count(4));
        assertEquals(constrained.count(2).add(constrained.count(3)), constrained.count());
    }

    @Test
    void partCountOrderRespectsOtherPartitionConstraints() {
        var builder = Partition.of(7)
                .minPart(2)
                .maxPart(5)
                .distinctParts()
                .orderedBy(PartitionOrder.PART_COUNT_ASCENDING);
        List<List<Integer>> generated = builder.generate().stream().toList();

        int previousLength = 0;
        for (List<Integer> partition : generated) {
            org.junit.jupiter.api.Assertions.assertTrue(partition.size() >= previousLength);
            previousLength = partition.size();
            assertEquals(BigInteger.valueOf(generated.indexOf(partition)), builder.rank(partition));
        }
    }

    @Test
    void rankingFirstPartCountBucketDoesNotNeedBucketTotals() {
        var ascending = Partition.of(10_000)
                .orderedBy(PartitionOrder.PART_COUNT_ASCENDING);
        assertEquals(BigInteger.ZERO, ascending.rank(List.of(10_000)));

        var constrained = Partition.of(10_000)
                .atLeastParts(2)
                .orderedBy(PartitionOrder.PART_COUNT_ASCENDING);
        assertEquals(BigInteger.ZERO, constrained.rank(List.of(9_999, 1)));

        var descending = Partition.of(6)
                .orderedBy(PartitionOrder.PART_COUNT_DESCENDING);
        assertEquals(BigInteger.ZERO, descending.rank(List.of(1, 1, 1, 1, 1, 1)));
    }

    @Test
    void unboundedPartCountBucketsHandleMinimumAndDistinctParts() {
        var ascendingCases = List.of(
                Partition.of(12).minPart(2)
                        .orderedBy(PartitionOrder.PART_COUNT_ASCENDING),
                Partition.of(12).minPart(2).distinctParts()
                        .orderedBy(PartitionOrder.PART_COUNT_ASCENDING)
        );

        for (var builder : ascendingCases) {
            List<List<Integer>> expected = builder.lexOrder().stream()
                    .sorted(java.util.Comparator.comparingInt(List<Integer>::size))
                    .toList();
            List<List<Integer>> actual = builder.generate().stream().toList();
            assertEquals(expected, actual);
            for (int i = 0; i < actual.size(); i++) {
                assertEquals(BigInteger.valueOf(i), builder.rank(actual.get(i)));
            }
        }

        var descending = Partition.of(12).minPart(2).distinctParts()
                .orderedBy(PartitionOrder.PART_COUNT_DESCENDING);
        List<List<Integer>> expectedDescending = descending.lexOrder().stream()
                .sorted(java.util.Comparator.comparingInt(List<Integer>::size).reversed())
                .toList();
        assertEquals(expectedDescending, descending.generate().stream().toList());
    }

    @Test
    void partCountOrdersPreserveLexicalOrderWithinConstrainedBuckets() {
        record OrderCase(
                io.github.deepeshpatel.jnumbertools.generator.partition.PartitionBuilder builder,
                boolean ascending) { }

        List<OrderCase> cases = List.of(
                new OrderCase(Partition.of(12).orderedBy(PartitionOrder.PART_COUNT_ASCENDING), true),
                new OrderCase(Partition.of(12).orderedBy(PartitionOrder.PART_COUNT_DESCENDING), false),
                new OrderCase(Partition.of(12).distinctParts()
                        .orderedBy(PartitionOrder.PART_COUNT_ASCENDING), true),
                new OrderCase(Partition.of(12).distinctParts()
                        .orderedBy(PartitionOrder.PART_COUNT_DESCENDING), false),
                new OrderCase(Partition.of(12).minPart(2).maxPart(7)
                        .orderedBy(PartitionOrder.PART_COUNT_ASCENDING), true),
                new OrderCase(Partition.of(12).minPart(2).maxPart(7)
                        .orderedBy(PartitionOrder.PART_COUNT_DESCENDING), false),
                new OrderCase(Partition.of(12).minPart(2).distinctParts()
                        .orderedBy(PartitionOrder.PART_COUNT_ASCENDING), true),
                new OrderCase(Partition.of(12).maxPart(5).distinctParts()
                        .orderedBy(PartitionOrder.PART_COUNT_DESCENDING), false),
                new OrderCase(Partition.of(12).minPart(2).maxPart(6).atLeastParts(2).atMostParts(4)
                        .orderedBy(PartitionOrder.PART_COUNT_ASCENDING), true),
                new OrderCase(Partition.of(12).minPart(2).maxPart(6).distinctParts()
                        .atLeastParts(2).atMostParts(3)
                        .orderedBy(PartitionOrder.PART_COUNT_DESCENDING), false)
        );

        for (OrderCase testCase : cases) {
            var builder = testCase.builder();
            List<List<Integer>> expected = builder.lexOrder().stream()
                    .sorted(testCase.ascending()
                            ? java.util.Comparator.comparingInt(List<Integer>::size)
                            : java.util.Comparator.comparingInt(
                                    (List<Integer> partition) -> partition.size()).reversed())
                    .toList();
            List<List<Integer>> actual = builder.generate().stream().toList();

            assertEquals(expected, actual, "ascending=" + testCase.ascending());
            assertEquals(BigInteger.valueOf(actual.size()), builder.count());

            for (int i = 0; i < actual.size(); i++) {
                List<Integer> partition = actual.get(i);
                BigInteger rank = BigInteger.valueOf(i);
                assertEquals(rank, builder.rank(partition), "partition=" + partition);
                assertEquals(partition, builder.byRanks(List.of(rank)).stream().findFirst().orElseThrow());
            }
        }
    }

    @Test
    void contradictoryPartBoundsProduceEmptyResultsInBothPartCountOrders() {
        List<io.github.deepeshpatel.jnumbertools.generator.partition.PartitionBuilder> cases = List.of(
                Partition.of(7).minPart(8).maxPart(4),
                Partition.of(12).minPart(8).maxPart(6)
        );

        for (PartitionOrder order : List.of(
                PartitionOrder.PART_COUNT_ASCENDING,
                PartitionOrder.PART_COUNT_DESCENDING)) {
            for (var base : cases) {
                var builder = base.orderedBy(order);

                assertEquals(BigInteger.ZERO, builder.count(),
                        "order=" + order + ", number=" + base);
                assertEquals(List.of(), builder.generate().stream().toList(),
                        "order=" + order + ", number=" + base);
                org.junit.jupiter.api.Assertions.assertTrue(builder.isEmpty(),
                        "order=" + order + ", number=" + base);
            }
        }
    }

    @Test
    void nearUnboundedMaximumPartUsesComplementCountsForBothOrders() {
        List<io.github.deepeshpatel.jnumbertools.generator.partition.PartitionBuilder> cases = List.of(
                Partition.of(12).maxPart(6),
                Partition.of(12).maxPart(6).minPart(2),
                Partition.of(12).maxPart(6).distinctParts(),
                Partition.of(12).maxPart(6).minPart(2).distinctParts()
                        .atLeastParts(2).atMostParts(4),
                Partition.of(9).maxPart(4).minPart(2).distinctParts()
        );

        for (var base : cases) {
            for (PartitionOrder order : List.of(
                    PartitionOrder.PART_COUNT_ASCENDING,
                    PartitionOrder.PART_COUNT_DESCENDING)) {
                var builder = base.orderedBy(order);
                var comparator = order == PartitionOrder.PART_COUNT_ASCENDING
                        ? java.util.Comparator.comparingInt(List<Integer>::size)
                        : java.util.Comparator.comparingInt(
                                (List<Integer> partition) -> partition.size()).reversed();
                List<List<Integer>> expected = builder.lexOrder().stream()
                        .sorted(comparator)
                        .toList();
                List<List<Integer>> actual = builder.generate().stream().toList();

                assertEquals(expected, actual, "order=" + order + ", base=" + base);
                assertEquals(BigInteger.valueOf(actual.size()), builder.count());
                for (int i = 0; i < actual.size(); i++) {
                    List<Integer> partition = actual.get(i);
                    BigInteger rank = BigInteger.valueOf(i);
                    assertEquals(rank, builder.rank(partition),
                            "order=" + order + ", partition=" + partition);
                    assertEquals(partition, builder.byRanks(List.of(rank))
                            .stream().findFirst().orElseThrow());
                }
            }
        }
    }

    @Test
    void nearUnboundedMaximumPartHandlesLargeNumbersWithoutDenseBucketMatrix() {
        var builder = Partition.of(10_000)
                .maxPart(9_999)
                .orderedBy(PartitionOrder.PART_COUNT_ASCENDING);

        assertEquals(BigInteger.ZERO, builder.rank(List.of(9_999, 1)));
    }

    @Test
    void partCountOrderingUsesBigIntegerBucketTotalsBeyondLongRange() {
        for (PartitionOrder order : List.of(
                PartitionOrder.PART_COUNT_ASCENDING,
                PartitionOrder.PART_COUNT_DESCENDING)) {
            var builder = Partition.of(500).orderedBy(order);
            BigInteger total = builder.count();

            org.junit.jupiter.api.Assertions.assertTrue(
                    total.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0,
                    "The test must exceed the primitive count range");

            BigInteger middleRank = total.divide(BigInteger.TWO);
            List<Integer> partition = builder.byRanks(List.of(middleRank))
                    .stream().findFirst().orElseThrow();

            assertEquals(middleRank, builder.rank(partition),
                    "order=" + order + ", partition=" + partition);
            assertEquals(partition, builder.byRanks(List.of(builder.rank(partition)))
                    .stream().findFirst().orElseThrow());
        }
    }

    @Test
    void validatesOrderAndCountArguments() {
        assertThrows(NullPointerException.class, () -> Partition.of(5).orderedBy(null));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).count(-1));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).countAtMostParts(-1));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).countAtLeastParts(-1));
    }
}
