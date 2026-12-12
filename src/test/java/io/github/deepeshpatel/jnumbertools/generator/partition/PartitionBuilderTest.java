/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.partition;

import io.github.deepeshpatel.jnumbertools.entrypoint.Partition;
import io.github.deepeshpatel.jnumbertools.entrypoint.PartitionOrder;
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
        ), Partition.of(5).generate().stream().toList());
    }

    @Test
    void partitionNumbersMatchKnownValues() {
        int[] values = {1, 1, 2, 3, 5, 7, 11, 15, 22, 30, 42};
        for (int n = 0; n < values.length; n++) {
            assertEquals(BigInteger.valueOf(values[n]), Partition.of(n).count(), "p(" + n + ")");
        }
    }

    @Test
    void largeUnrestrictedPartitionCountsUseExactPentagonalRecurrence() {
        assertEquals(new BigInteger("24061467864032622473692149727991"),
                Partition.of(1000).count());
        assertEquals(new BigInteger("4720819175619413888601432406799959512200344166"),
                Partition.of(2000).count());
    }

    @Test
    void rankAndUnrankRemainExactAcrossLongOverflowThreshold() {
        BigInteger belowThreshold = new BigInteger("4361106170762284114"); // p(393)
        BigInteger aboveThreshold = new BigInteger("4640713124699623515"); // p(394)

        assertTrue(belowThreshold.compareTo(BigInteger.valueOf(1L << 62)) < 0);
        assertTrue(aboveThreshold.compareTo(BigInteger.valueOf(1L << 62)) > 0);
        assertEquals(belowThreshold, Partition.of(393).count());
        assertEquals(aboveThreshold, Partition.of(394).count());

        for (int n : List.of(393, 394)) {
            for (PartitionOrder order : PartitionOrder.values()) {
                var builder = Partition.of(n, order);
                BigInteger total = builder.count();
                List<BigInteger> ranks = List.of(
                        BigInteger.ZERO,
                        total.divide(BigInteger.TWO),
                        total.subtract(BigInteger.ONE));

                for (BigInteger rank : ranks) {
                    List<Integer> partition = builder.byRanks(List.of(rank))
                            .stream().findFirst().orElseThrow();
                    assertEquals(rank, builder.rank(partition),
                            "n=" + n + ", order=" + order + ", rank=" + rank);
                }
            }
        }
    }

    @Test
    void unrestrictedAndBoundedCountsAreStackSafeForLargeInputs() {
        assertEquals(new BigInteger(
                        "36167251325636293988820471890953695495016030339315650422081868605887952568754066420592310556052906916435144"),
                Partition.of(10_000).count());

        // With one or two parts, the only partitions are [n] and
        // [n - k, k] for 1 <= k <= floor(n / 2).
        assertEquals(BigInteger.valueOf(5_001),
                Partition.of(10_000, PartitionOrder.LEXICOGRAPHICAL, 1, 2).count());
    }

    @Test
    void rankAndUnrankAreStackSafeForPartitionsWithManyParts() {
        int n = 10_000;
        List<Integer> allOnes = java.util.Collections.nCopies(n, 1);
        var builder = Partition.of(n, PartitionOrder.LEXICOGRAPHICAL, n, n);

        assertEquals(BigInteger.ZERO, builder.rank(allOnes));
        assertEquals(allOnes, builder.byRanks(List.of(BigInteger.ZERO))
                .stream().findFirst().orElseThrow());
    }

    @Test
    void boundedPartCountTotalsUseBigIntegerFallbackForLargeTargets() {
        // This bounded range has a total above LONG_LIMIT, forcing exact BigInteger bucket totals.
        assertEquals(new BigInteger("9079676694759473907656758"),
                Partition.of(1_000, PartitionOrder.LEXICOGRAPHICAL, 400, 500).count());
    }
    @Test
    void boundedPartCountTotalsRemainExact() {
        assertEquals(BigInteger.valueOf(9),
                Partition.of(8, PartitionOrder.LEXICOGRAPHICAL, 2, 3).count());
        assertEquals(BigInteger.ZERO,
                Partition.of(8, PartitionOrder.LEXICOGRAPHICAL, 9, 12).count());
        assertEquals(BigInteger.ZERO,
                Partition.of(8, PartitionOrder.LEXICOGRAPHICAL, 4, 2).count());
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
            var builder = Partition.of(40, order);
            List<Integer> last = builder.byRanks(List.of(lastRank)).stream().findFirst().orElseThrow();
            assertEquals(lastRank, builder.rank(last), "rank round-trip for " + order);
        }
    }


    @Test
    void partCountOrderingSupportsBigIntegerBucketTotals() {
        BigInteger total = Partition.of(500).count();
        List<Integer> onePart = List.of(500);
        List<Integer> maximumParts = java.util.Collections.nCopies(500, 1);

        var ascending = Partition.of(500, PartitionOrder.PART_COUNT_ASCENDING);
        assertEquals(BigInteger.ZERO, ascending.rank(onePart));
        assertEquals(List.of(onePart, maximumParts),
                ascending.byRanks(List.of(BigInteger.ZERO, total.subtract(BigInteger.ONE))).stream().toList());

        var descending = Partition.of(500, PartitionOrder.PART_COUNT_DESCENDING);
        assertEquals(BigInteger.ZERO, descending.rank(maximumParts));
        assertEquals(List.of(maximumParts, onePart),
                descending.byRanks(List.of(BigInteger.ZERO, total.subtract(BigInteger.ONE))).stream().toList());
    }



    @Test
    void rankSelectionAndEveryMthAgreeWithLexicographicalOrder() {
        var builder = Partition.of(8);
        List<List<Integer>> all = builder.generate().stream().toList();
        for (int i = 0; i < all.size(); i++) {
            assertEquals(all.get(i), builder.byRanks(List.<BigInteger>of(BigInteger.valueOf(i))).stream().findFirst().orElseThrow());
            assertEquals(BigInteger.valueOf(i), builder.rank(all.get(i)));
        }
        assertEquals(all.stream().filter((p) -> all.indexOf(p) % 2 == 1).toList(),
                builder.generateMth(2, 1).stream().toList());
    }

    @Test
    void byRanksConvenienceOverloadsRemainAvailable() {
        var builder = Partition.of(5);
        List<List<Integer>> expected = List.of(List.of(5), List.of(4, 1));

        assertEquals(expected, builder.byRanks(0L, 1L).stream().toList());
        assertEquals(expected, builder.byRanks("0", "1").stream().toList());
        assertEquals(expected, builder.byRanks(List.of("0", "1")).stream().toList());
    }

    @Test
    void rankingValidatesPartitionShapeAndConfiguredConstraints() {
        var builder = Partition.of(7);
        assertEquals(BigInteger.ZERO, builder.rank(List.of(7)));
        assertEquals(BigInteger.valueOf(1), builder.rank(List.of(6, 1)));
        assertThrows(IllegalArgumentException.class, () -> builder.rank(List.of(2, 3, 2)));
        assertThrows(IllegalArgumentException.class, () -> builder.rank(List.of(4, 2)));
        assertThrows(IllegalArgumentException.class, () -> builder.rank(List.of(4, 2, 2)));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5, PartitionOrder.LEXICOGRAPHICAL, 2, 2).rank(List.of(3, 1, 1)));
        assertThrows(NullPointerException.class, () -> builder.rank(null));
    }

    @Test
    void supportsZeroAndEmptyPartition() {
        assertEquals(BigInteger.ONE, Partition.of(0).count());
        assertEquals(List.of(List.of()), Partition.of(0).generate().stream().toList());
        assertFalse(Partition.of(0).isEmpty());
        assertEquals(BigInteger.ZERO, Partition.of(0, PartitionOrder.LEXICOGRAPHICAL, 1, 1).count());
        assertTrue(Partition.of(0, PartitionOrder.LEXICOGRAPHICAL, 1, 1).isEmpty());
        assertThrows(IllegalArgumentException.class,
                () -> Partition.of(0, PartitionOrder.LEXICOGRAPHICAL, 1, 1).rank(List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> Partition.of(0, PartitionOrder.LEXICOGRAPHICAL, 1, 0).rank(List.of()));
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
        var generator = builder.generate();
        List<List<Integer>> first = generator.stream().toList();
        assertEquals(first, generator.stream().toList());
        assertThrows(UnsupportedOperationException.class, () -> first.get(0).add(99));

        var configured = Partition.of(6, PartitionOrder.LEXICOGRAPHICAL, 2, 2);
        assertNotEquals(builder.count(), configured.count());
    }

    @Test
    void validatesArguments() {
        assertThrows(IllegalArgumentException.class, () -> Partition.of(-1));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5, PartitionOrder.LEXICOGRAPHICAL, -1, 2));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5, PartitionOrder.LEXICOGRAPHICAL, 0, -1));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5, PartitionOrder.LEXICOGRAPHICAL, -1, 5));
        assertThrows(IllegalArgumentException.class, () -> Partition.of(5).generateMth(0, 0));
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
        var empty = Partition.of(0, PartitionOrder.LEXICOGRAPHICAL, 1, 1);
        assertEquals(List.of(), empty.choice(0, new Random(1)).stream().toList());
        assertEquals(List.of(), empty.sample(0, new Random(1)).stream().toList());
    }
}
