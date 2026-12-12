/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.partition;

import io.github.deepeshpatel.jnumbertools.entrypoint.Partition;
import io.github.deepeshpatel.jnumbertools.entrypoint.PartitionOrder;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartitionOrderingTest {

    private static final List<List<Integer>> LEX_6 = List.of(
            List.of(6), List.of(5, 1), List.of(4, 2), List.of(4, 1, 1),
            List.of(3, 3), List.of(3, 2, 1), List.of(3, 1, 1, 1),
            List.of(2, 2, 2), List.of(2, 2, 1, 1), List.of(2, 1, 1, 1, 1),
            List.of(1, 1, 1, 1, 1, 1));

    @Test
    void generatesAllSupportedOrders() {
        assertEquals(LEX_6, Partition.of(6).generate().stream().toList());
        for (PartitionOrder order : PartitionOrder.values()) {
            List<List<Integer>> expected = expectedOrder(6, order, 0, 6);
            List<List<Integer>> actual = Partition.of(6, order).generate().stream().toList();
            assertEquals(expected.toString(), actual.toString(), "order=" + order);
        }
    }

    @Test
    void goldenOrderingAcrossTargetsAndPartCountRanges() {
        for (int n : List.of(5, 6, 7)) {
            List<int[]> ranges = List.of(
                    new int[]{1, n}, new int[]{1, 1}, new int[]{n, n},
                    new int[]{3, 4}, new int[]{2, 3}, new int[]{2, n - 1},
                    new int[]{0, n}, new int[]{n / 2, n});
            for (int[] range : ranges) {
                for (PartitionOrder order : PartitionOrder.values()) {
                    List<List<Integer>> expected = expectedOrder(n, order, range[0], range[1]);
                    List<List<Integer>> actual = Partition.of(n, order, range[0], range[1])
                            .generate().stream().toList();
                    assertEquals(expected.toString(), actual.toString(),
                            "n=" + n + ", order=" + order + ", minPartCount=" + range[0]
                                    + ", maxPartCount=" + range[1]);
                }
            }
        }
    }

    @Test
    void rankAndByRanksUseTheSelectedOrder() {
        for (PartitionOrder order : PartitionOrder.values()) {
            var builder = Partition.of(8, order);
            List<List<Integer>> generated = builder.generate().stream().toList();
            assertEquals(builder.count(), BigInteger.valueOf(generated.size()));
            for (int i = 0; i < generated.size(); i++) {
                List<Integer> partition = generated.get(i);
                BigInteger rank = BigInteger.valueOf(i);
                assertEquals(rank, builder.rank(partition), "order=" + order + ", partition=" + partition);
                assertEquals(partition, builder.byRanks(List.of(rank)).stream().findFirst().orElseThrow());
            }
            assertEquals(generated.stream().filter(p -> generated.indexOf(p) % 2 == 0).toList(),
                    builder.generateMth(BigInteger.TWO, BigInteger.ZERO).stream().toList());
        }
    }



    @Test
    void largeAndBigIntegerPartCountOrdering() {
        var large = Partition.of(10_000, PartitionOrder.PART_COUNT_ASCENDING);
        assertEquals(BigInteger.ZERO, large.rank(List.of(10_000)));
        assertEquals(BigInteger.ONE, large.rank(List.of(9_999, 1)));
        for (PartitionOrder order : List.of(
                PartitionOrder.PART_COUNT_ASCENDING, PartitionOrder.PART_COUNT_DESCENDING)) {
            var builder = Partition.of(500, order);
            BigInteger total = builder.count();
            assertTrue(total.compareTo(BigInteger.valueOf(Long.MAX_VALUE)) > 0);
            BigInteger rank = total.divide(BigInteger.TWO);
            List<Integer> partition = builder.byRanks(List.of(rank)).stream().findFirst().orElseThrow();
            assertEquals(rank, builder.rank(partition));
        }
    }

    @Test
    void validatesOrderAndPartCountArguments() {
        assertThrows(NullPointerException.class, () -> Partition.of(5, null));
        assertThrows(IllegalArgumentException.class,
                () -> Partition.of(5, PartitionOrder.LEXICOGRAPHICAL, -1, 2));
        assertThrows(IllegalArgumentException.class,
                () -> Partition.of(5, PartitionOrder.LEXICOGRAPHICAL, 1, -1));
        assertThrows(IllegalArgumentException.class,
                () -> Partition.of(5, PartitionOrder.LEXICOGRAPHICAL, -1, 2));
        assertThrows(IllegalArgumentException.class,
                () -> Partition.of(5, PartitionOrder.LEXICOGRAPHICAL, 0, -1));
    }


    @Test
    void randomSelectionUsesTheSelectedOrderingForEveryOrder() {
        for (PartitionOrder order : PartitionOrder.values()) {
            var builder = Partition.of(9, order);
            List<List<Integer>> generated = builder.generate().stream().toList();
            List<List<Integer>> choices = builder.choice(40, new Random(41)).stream().toList();
            List<List<Integer>> sample = builder.sample(20, new Random(43)).stream().toList();

            assertEquals(40, choices.size(), "choice size for " + order);
            assertTrue(generated.containsAll(choices), "choice values for " + order);
            assertEquals(20, sample.size(), "sample size for " + order);
            assertEquals(20, sample.stream().distinct().count(), "sample uniqueness for " + order);
            assertTrue(generated.containsAll(sample), "sample values for " + order);

            for (List<Integer> partition : choices) {
                assertTrue(builder.rank(partition).signum() >= 0);
            }
            for (List<Integer> partition : sample) {
                assertTrue(builder.rank(partition).compareTo(builder.count()) < 0);
            }
        }
    }

    private static List<List<Integer>> expectedOrder(int n, PartitionOrder order,
                                                       int minPartCount, int maxPartCount) {
        List<List<Integer>> partitions = referencePartitions(n).stream()
                .filter(p -> p.size() >= minPartCount && p.size() <= maxPartCount)
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        switch (order) {
            case LEXICOGRAPHICAL -> { }
            case REVERSE_LEXICOGRAPHICAL -> Collections.reverse(partitions);
            case PART_COUNT_ASCENDING -> partitions.sort(Comparator.comparingInt(List<Integer>::size));
            case PART_COUNT_DESCENDING -> partitions.sort(
                    Comparator.comparingInt((List<Integer> p) -> p.size()).reversed());
        }
        return partitions;
    }

    private static List<List<Integer>> referencePartitions(int n) {
        List<List<Integer>> result = new ArrayList<>();
        collectReferencePartitions(n, n, new ArrayList<>(), result);
        return result;
    }

    private static void collectReferencePartitions(int remaining, int largest,
                                                    List<Integer> prefix, List<List<Integer>> result) {
        if (remaining == 0) {
            result.add(List.copyOf(prefix));
            return;
        }
        for (int part = Math.min(remaining, largest); part >= 1; part--) {
            prefix.add(part);
            collectReferencePartitions(remaining - part, part, prefix, result);
            prefix.remove(prefix.size() - 1);
        }
    }
}
