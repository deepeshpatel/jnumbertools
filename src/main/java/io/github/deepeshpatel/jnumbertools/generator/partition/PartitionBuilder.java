/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.partition;

import io.github.deepeshpatel.jnumbertools.entrypoint.PartitionOrder;

import io.github.deepeshpatel.jnumbertools.generator.base.EveryMthIterable;
import io.github.deepeshpatel.jnumbertools.generator.base.Util;
import io.github.deepeshpatel.jnumbertools.generator.numbers.BigIntegerChoice;
import io.github.deepeshpatel.jnumbertools.generator.numbers.BigIntegerSample;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/**
 * Immutable builder for integer partitions with selectable enumeration order.
 *
 * <p>For a fixed sum, partitions are ordered by comparing their parts from left
 * to right, with a larger part preceding a smaller part. For example, the
 * partitions of {@code 5} are {@code [5]}, {@code [4, 1]}, {@code [3, 2]},
 * {@code [3, 1, 1]}, {@code [2, 2, 1]}, {@code [2, 1, 1, 1]}, and
 * {@code [1, 1, 1, 1, 1]}.</p>
 *
 * <p>All counts and ranks use {@link BigInteger}. Generation is lazy; only
 * the current partition is materialized.</p>
 */
public final class PartitionBuilder {

    /** Same primitive-count threshold used by conditional-product counting. */
    private static final long LONG_LIMIT = 1L << 62;

    private final int number;
    private final int minimumParts;
    private final int maximumParts;
    private final PartitionOrder order;

    /**
     * Creates a builder for all partitions of {@code number}.
     *
     * @param number the non-negative integer to partition
     * @throws IllegalArgumentException if number is negative
     */
    public PartitionBuilder(int number) {
        this(number, PartitionOrder.LEXICOGRAPHICAL, 0, Math.max(0, number));
    }

    /**
     * Creates a builder using the selected order and inclusive part-count bounds.
     *
     * @param number the non-negative integer to partition
     * @param order enumeration order
     * @param minPartCount minimum number of parts
     * @param maxPartCount maximum number of parts
     * @throws IllegalArgumentException if number or either bound is negative
     * @throws NullPointerException if order is null
     */
    public PartitionBuilder(int number, PartitionOrder order, int minPartCount, int maxPartCount) {
        if (number < 0) throw new IllegalArgumentException("number must be non-negative");
        requireNonNegative(minPartCount, "minPartCount");
        requireNonNegative(maxPartCount, "maxPartCount");
        this.number = number;
        this.minimumParts = minPartCount;
        this.maximumParts = maxPartCount;
        this.order = Objects.requireNonNull(order, "order");
    }

    private PartitionBuilder withExactPartCount(int partCount) {
        return new PartitionBuilder(number, order, Math.max(minimumParts, partCount),
                Math.min(maximumParts, partCount));
    }

    /**
     * Computes exact-part-count bucket totals using the recurrence
     * p(n, k) = p(n - 1, k - 1) + p(n - k, k).
     *
     * @return bucket totals, or null if a primitive count reaches LONG_LIMIT
     */
    private long[] partCountTotalsLong() {
        int maxCount = Math.min(maximumParts, number);
        long[] totals = new long[maxCount + 1];
        if (number == 0) {
            if (minimumParts == 0) totals[0] = 1L;
            return totals;
        }
        long[] previous = new long[number + 1];
        previous[0] = 1L;
        for (int count = 1; count <= maxCount; count++) {
            long[] current = new long[number + 1];
            for (int sum = count; sum <= number; sum++) {
                long left = previous[sum - 1];
                long right = current[sum - count];
                if (left >= LONG_LIMIT - right) return null;
                current[sum] = left + right;
            }
            if (count >= minimumParts) totals[count] = current[number];
            previous = current;
        }
        return totals;
    }

    /** BigInteger counterpart of {@link #partCountTotalsLong()}. */
    private BigInteger[] partCountTotals() {
        int maxCount = Math.min(maximumParts, number);
        BigInteger[] totals = new BigInteger[maxCount + 1];
        Arrays.fill(totals, BigInteger.ZERO);
        if (number == 0) {
            if (minimumParts == 0) totals[0] = BigInteger.ONE;
            return totals;
        }
        BigInteger[] previous = new BigInteger[number + 1];
        previous[0] = BigInteger.ONE;
        for (int count = 1; count <= maxCount; count++) {
            BigInteger[] current = new BigInteger[number + 1];
            for (int sum = count; sum <= number; sum++) {
                BigInteger left = previous[sum - 1];
                BigInteger right = current[sum - count];
                if (left == null) current[sum] = right;
                else current[sum] = right == null ? left : left.add(right);
            }
            BigInteger ways = current[number];
            if (count >= minimumParts && ways != null) totals[count] = ways;
            previous = current;
        }
        return totals;
    }

    private static void requireNonNegative(int value, String name) {
        if (value < 0) throw new IllegalArgumentException(name + " must be non-negative");
    }

    /**
     * Returns the number of partitions satisfying the configured part-count bounds.
     *
     * @return the exact number of partitions
     */
    public BigInteger count() {
        if (number == 0) {
            return minimumParts == 0 ? BigInteger.ONE : BigInteger.ZERO;
        }
        if (minimumParts > maximumParts || minimumParts > number || maximumParts == 0) {
            return BigInteger.ZERO;
        }

        // The unrestricted partition number has an O(n * sqrt(n)) recurrence.
        // Use it when the configured part-count range includes every partition.
        if (minimumParts <= 1 && maximumParts >= number) {
            return unrestrictedPartitionCount(number);
        }

        // For bounded part counts, sum the exact-count buckets. Keep the
        // primitive path where possible and fall back to exact arithmetic.
        long[] longTotals = partCountTotalsLong();
        if (longTotals != null) {
            long total = 0;
            int upper = Math.min(maximumParts, number);
            for (int parts = Math.max(1, minimumParts); parts <= upper; parts++) {
                total = addLongCounts(total, longTotals[parts]);
                if (total < 0) break;
            }
            if (total >= 0) return BigInteger.valueOf(total);
        }

        BigInteger[] totals = partCountTotals();
        BigInteger total = BigInteger.ZERO;
        int upper = Math.min(maximumParts, number);
        for (int parts = Math.max(1, minimumParts); parts <= upper; parts++) {
            total = total.add(totals[parts]);
        }
        return total;
    }

    /**
     * Computes the unrestricted partition number using Euler's pentagonal
     * number theorem. The recurrence requires O(n * sqrt(n)) additions and
     * O(n) stored values, with no recursion.
     */
    private static BigInteger unrestrictedPartitionCount(int n) {
        BigInteger[] values = new BigInteger[n + 1];
        values[0] = BigInteger.ONE;

        for (int value = 1; value <= n; value++) {
            BigInteger total = BigInteger.ZERO;
            for (int k = 1; ; k++) {
                long first = (long) k * (3L * k - 1) / 2;
                if (first > value) break;

                BigInteger contribution = values[value - (int) first];
                long second = (long) k * (3L * k + 1) / 2;
                if (second <= value) {
                    contribution = contribution.add(values[value - (int) second]);
                }

                total = (k & 1) == 1
                        ? total.add(contribution)
                        : total.subtract(contribution);
            }
            values[value] = total;
        }
        return values[n];
    }

    /** Returns a count below LONG_LIMIT, or -1 when a required sum reaches the threshold. */
    private long countLong(int remaining, int largestAllowed, int partsUsed, Map<State, Long> memo) {
        long terminal = terminalCount(remaining, largestAllowed, partsUsed);
        if (terminal >= 0) return terminal;

        State root = new State(remaining, largestAllowed, partsUsed);
        Long cached = memo.get(root);
        if (cached != null) return cached;

        java.util.ArrayDeque<LongCountFrame> stack = new java.util.ArrayDeque<>();
        stack.push(new LongCountFrame(root));
        while (!stack.isEmpty()) {
            LongCountFrame frame = stack.peek();
            if (frame.nextPart == 0) {
                stack.pop();
                memo.put(frame.state, frame.total);
                if (stack.isEmpty()) return frame.total;
                LongCountFrame parent = stack.peek();
                if (frame.total < 0 || parent.total >= LONG_LIMIT - frame.total) {
                    parent.total = -1;
                    parent.nextPart = 0;
                } else {
                    parent.total += frame.total;
                }
                continue;
            }

            int part = frame.nextPart--;
            int childRemaining = frame.state.remaining - part;
            int childPartsUsed = frame.state.partsUsed + 1;
            int childLargest = part;
            long childTerminal = terminalCount(childRemaining, childLargest, childPartsUsed);
            if (childTerminal >= 0) {
                if (childTerminal < 0 || frame.total >= LONG_LIMIT - childTerminal) {
                    frame.total = -1;
                    frame.nextPart = 0;
                } else {
                    frame.total += childTerminal;
                }
                continue;
            }

            State childState = new State(childRemaining, childLargest, childPartsUsed);
            Long childCached = memo.get(childState);
            if (childCached != null) {
                if (childCached < 0 || frame.total >= LONG_LIMIT - childCached) {
                    frame.total = -1;
                    frame.nextPart = 0;
                } else {
                    frame.total += childCached;
                }
            } else {
                stack.push(new LongCountFrame(childState));
            }
        }
        throw new IllegalStateException("Unable to resolve partition count");
    }

    private long terminalCount(int remaining, int largestAllowed, int partsUsed) {
        if (remaining == 0) {
            return partsUsed >= minimumParts && partsUsed <= maximumParts ? 1L : 0L;
        }
        if (remaining < 0 || partsUsed >= maximumParts || largestAllowed < 1
                || remaining < minimumParts - partsUsed) {
            return 0L;
        }
        return -1L;
    }

    private static final class LongCountFrame {
        private final State state;
        private int nextPart;
        private long total;

        private LongCountFrame(State state) {
            this.state = state;
            this.nextPart = Math.min(state.remaining, state.largestAllowed);
        }
    }

    /** Checked addition for non-negative counts below LONG_LIMIT. */
    private static long addLongCounts(long left, long right) {
        if (left < 0 || right < 0 || left >= LONG_LIMIT - right) return -1;
        return left + right;
    }

    /**
     * Returns the zero-based rank of a valid partition in the selected ordering.
     *
     * @param partition partition to rank, with parts in non-increasing order
     * @return the zero-based rank in the selected ordering
     * @throws NullPointerException if partition or one of its parts is null
     * @throws IllegalArgumentException if the partition does not satisfy this builder's part-count bounds
     */
    public BigInteger rank(java.util.List<Integer> partition) {
        Objects.requireNonNull(partition, "partition");
        long fastRank = rankLong(partition);
        if (fastRank >= 0) return BigInteger.valueOf(fastRank);
        int partCount = partition.size();
        BigInteger lexRank;
        if (order == PartitionOrder.LEXICOGRAPHICAL) {
            lexRank = rankLex(partition);
        } else if (order == PartitionOrder.REVERSE_LEXICOGRAPHICAL) {
            BigInteger forwardRank = rankLex(partition);
            lexRank = count().subtract(BigInteger.ONE).subtract(forwardRank);
        } else {
            PartitionBuilder group = withExactPartCount(partCount);
            BigInteger groupRank = group.rankLex(partition);
            if (isFirstPartCountBucket(partCount)) {
                return groupRank;
            }
            BigInteger[] groupTotals = partCountTotals();
            BigInteger preceding = BigInteger.ZERO;
            int minimumCount = Math.max(0, minimumParts);
            int maximumCount = Math.min(maximumParts, number);
            if (order == PartitionOrder.PART_COUNT_ASCENDING) {
                for (int k = minimumCount; k < partCount && k <= maximumCount; k++) {
                    preceding = preceding.add(groupTotals[k]);
                }
            } else {
                for (int k = maximumCount; k > partCount && k >= minimumCount; k--) {
                    preceding = preceding.add(groupTotals[k]);
                }
            }
            lexRank = preceding.add(groupRank);
        }
        return lexRank;
    }

    /** Returns the selected-order rank below LONG_LIMIT, or -1 to use BigInteger arithmetic. */
    private long rankLong(List<Integer> partition) {
        int partCount = partition.size();
        if (order == PartitionOrder.LEXICOGRAPHICAL) return rankLexLong(partition);
        if (order == PartitionOrder.REVERSE_LEXICOGRAPHICAL) {
            long forward = rankLexLong(partition);
            if (forward < 0) return -1;
            long total = countLong(number, number, 0, new HashMap<>());
            return total < 0 ? -1 : total - 1 - forward;
        }

        long groupRank = withExactPartCount(partCount).rankLexLong(partition);
        if (groupRank < 0) return -1;
        if (isFirstPartCountBucket(partCount)) return groupRank;
        long[] groupTotals = partCountTotalsLong();
        if (groupTotals == null) return -1;
        long preceding = 0;
        int minimumCount = Math.max(0, minimumParts);
        int maximumCount = Math.min(maximumParts, number);
        if (order == PartitionOrder.PART_COUNT_ASCENDING) {
            for (int k = minimumCount; k < partCount && k <= maximumCount; k++) {
                preceding = addLongCounts(preceding, groupTotals[k]);
                if (preceding < 0) return -1;
            }
        } else {
            for (int k = maximumCount; k > partCount && k >= minimumCount; k--) {
                preceding = addLongCounts(preceding, groupTotals[k]);
                if (preceding < 0) return -1;
            }
        }
        return addLongCounts(preceding, groupRank);
    }

    /**
     * Returns whether the supplied part count is the first non-empty bucket
     * in the selected part-count ordering.
     */
    private boolean isFirstPartCountBucket(int partCount) {
        if (number == 0) {
            return partCount == 0 && minimumParts == 0;
        }
        if (order == PartitionOrder.PART_COUNT_ASCENDING) {
            int firstAllowedCount = Math.max(1, minimumParts);
            if (partCount != firstAllowedCount) return false;
            // With no explicit positive minimum, the one-part bucket comes first.
            return minimumParts > 0 || partCount == 1;
        }
        return partCount == Math.min(maximumParts, number);
    }

    private long rankLexLong(List<Integer> partition) {
        Map<State, Long> memo = new HashMap<>();
        if (partition.isEmpty()) {
            if (number == 0 && minimumParts == 0 && maximumParts >= 0) return 0;
            throw new IllegalArgumentException("The empty list is not a partition of " + number);
        }

        int remaining = number;
        int largestAllowed = number;
        int partsUsed = 0;
        long result = 0;
        for (Integer boxedPart : partition) {
            int part = Objects.requireNonNull(boxedPart, "partition part");
            if (part < 1 || part > largestAllowed || part > remaining) {
                throw new IllegalArgumentException("Invalid part " + part + " in partition " + partition);
            }
            for (int candidate = Math.min(remaining, largestAllowed); candidate > part; candidate--) {
                int nextLargest = candidate;
                long branch = countLong(remaining - candidate, nextLargest, partsUsed + 1, memo);
                result = addLongCounts(result, branch);
                if (result < 0) return -1;
            }
            remaining -= part;
            largestAllowed = part;
            partsUsed++;
        }
        if (remaining != 0 || partsUsed < minimumParts || partsUsed > maximumParts) {
            throw new IllegalArgumentException("Partition does not satisfy the configured part-count bounds: " + partition);
        }
        return result;
    }

    private BigInteger rankLex(java.util.List<Integer> partition) {
        Objects.requireNonNull(partition, "partition");
        Map<State, BigInteger> memo = new HashMap<>();
        if (partition.isEmpty()) {
            if (number == 0 && minimumParts == 0 && maximumParts >= 0) {
                return BigInteger.ZERO;
            }
            throw new IllegalArgumentException("The empty list is not a partition of " + number);
        }

        int remaining = number;
        int largestAllowed = number;
        int partsUsed = 0;
        BigInteger result = BigInteger.ZERO;

        for (Integer boxedPart : partition) {
            int part = Objects.requireNonNull(boxedPart, "partition part");
            if (part < 1 || part > largestAllowed || part > remaining) {
                throw new IllegalArgumentException("Invalid part " + part + " in partition " + partition);
            }

            for (int candidate = Math.min(remaining, largestAllowed); candidate > part; candidate--) {
                int nextLargest = candidate;
                result = result.add(count(remaining - candidate, nextLargest, partsUsed + 1, memo));
            }

            remaining -= part;
            largestAllowed = part;
            partsUsed++;
        }

        if (remaining != 0 || partsUsed < minimumParts || partsUsed > maximumParts) {
            throw new IllegalArgumentException("Partition does not satisfy the configured part-count bounds: " + partition);
        }
        return result;
    }

    private BigInteger count(int remaining, int largestAllowed, int partsUsed,
                             Map<State, BigInteger> memo) {
        BigInteger terminal = terminalBigCount(remaining, largestAllowed, partsUsed);
        if (terminal != null) return terminal;

        State root = new State(remaining, largestAllowed, partsUsed);
        BigInteger cached = memo.get(root);
        if (cached != null) return cached;

        java.util.ArrayDeque<BigCountFrame> stack = new java.util.ArrayDeque<>();
        stack.push(new BigCountFrame(root));
        while (!stack.isEmpty()) {
            BigCountFrame frame = stack.peek();
            if (frame.nextPart == 0) {
                stack.pop();
                memo.put(frame.state, frame.total);
                if (stack.isEmpty()) return frame.total;
                stack.peek().total = stack.peek().total.add(frame.total);
                continue;
            }

            int part = frame.nextPart--;
            int childRemaining = frame.state.remaining - part;
            int childPartsUsed = frame.state.partsUsed + 1;
            BigInteger childTerminal = terminalBigCount(childRemaining, part, childPartsUsed);
            if (childTerminal != null) {
                frame.total = frame.total.add(childTerminal);
                continue;
            }

            State childState = new State(childRemaining, part, childPartsUsed);
            BigInteger childCached = memo.get(childState);
            if (childCached != null) {
                frame.total = frame.total.add(childCached);
            } else {
                stack.push(new BigCountFrame(childState));
            }
        }
        throw new IllegalStateException("Unable to resolve partition count");
    }

    private BigInteger terminalBigCount(int remaining, int largestAllowed, int partsUsed) {
        if (remaining == 0) {
            return partsUsed >= minimumParts && partsUsed <= maximumParts
                    ? BigInteger.ONE : BigInteger.ZERO;
        }
        if (remaining < 0 || partsUsed >= maximumParts || largestAllowed < 1
                || remaining < minimumParts - partsUsed) {
            return BigInteger.ZERO;
        }
        return null;
    }

    private static final class BigCountFrame {
        private final State state;
        private int nextPart;
        private BigInteger total = BigInteger.ZERO;

        private BigCountFrame(State state) {
            this.state = state;
            this.nextPart = Math.min(state.remaining, state.largestAllowed);
        }
    }

    /**
     * Creates a generator using the enumeration order selected at construction.
     *
     * @return a lazy, re-iterable partition generator
     */
    public PartitionGenerator generate() {
        BigInteger total = count();
        return new PartitionGenerator(this,
                new RankRange(BigInteger.ZERO, BigInteger.ONE, total), total);
    }

    /**
     * Creates a generator for every {@code m}-th partition in the selected order, starting at the given zero-based rank.
     *
     * @param m positive rank increment
     * @param start starting rank
     * @return a lazy partition generator
     * @throws IllegalArgumentException if m is not positive or start is outside the rank range
     */
    public PartitionGenerator generateMth(BigInteger m, BigInteger start) {
        BigInteger total = count();
        Util.validateLexOrderMthParams(m, start, total);
        return new PartitionGenerator(this, new EveryMthIterable(start, m, total), total);
    }

    /**
     * Convenience overload accepting long values.
     *
     * @param m positive rank increment
     * @param start starting rank
     * @return a lazy partition generator
     */
    public PartitionGenerator generateMth(long m, long start) {
        return generateMth(BigInteger.valueOf(m), BigInteger.valueOf(start));
    }

    /**
     * Creates a generator for the partitions at the supplied zero-based ranks.
     * Rank validation is performed lazily during iteration.
     *
     * @param ranks source of zero-based ranks
     * @return a lazy partition generator
     * @throws IllegalArgumentException if ranks is null
     */
    public PartitionGenerator byRanks(Iterable<BigInteger> ranks) {
        Util.validateByRanksParams(ranks);
        return new PartitionGenerator(this, ranks);
    }

    /**
     * Creates a generator for the partitions at the supplied zero-based decimal ranks.
     *
     * @param ranks decimal representations of zero-based ranks
     * @return a lazy partition generator
     * @throws NullPointerException if ranks or one of its elements is null
     * @throws NumberFormatException if a rank is not a valid integer
     */
    public PartitionGenerator byRanks(List<String> ranks) {
        return byRanks(Util.toBigIntegers(ranks));
    }

    /**
     * Creates a generator for the partitions at the supplied zero-based decimal ranks.
     *
     * @param ranks decimal representations of zero-based ranks
     * @return a lazy partition generator
     * @throws NullPointerException if ranks or one of its elements is null
     * @throws NumberFormatException if a rank is not a valid integer
     */
    public PartitionGenerator byRanks(String... ranks) {
        return byRanks(Util.toBigIntegers(Arrays.asList(ranks)));
    }

    /**
     * Creates a generator for the partitions at the supplied zero-based long ranks.
     *
     * @param ranks zero-based ranks
     * @return a lazy partition generator
     */
    public PartitionGenerator byRanks(long... ranks) {
        List<BigInteger> converted = new ArrayList<>(ranks.length);
        for (long rank : ranks) converted.add(BigInteger.valueOf(rank));
        return byRanks(converted);
    }

    /**
     * Generates a random sample with replacement.
     *
     * @param sampleSize number of partitions to choose; zero is allowed
     * @param random random source
     * @return a lazy generator of randomly selected partitions
     */
    public PartitionGenerator choice(int sampleSize, Random random) {
        return byRanks(new BigIntegerChoice(count(), sampleSize, random));
    }

    /**
     * Generates a random sample without replacement.
     *
     * @param sampleSize number of distinct partitions to select; zero is allowed
     * @param random random source
     * @return a lazy generator of randomly selected distinct partitions
     */
    public PartitionGenerator sample(int sampleSize, Random random) {
        return byRanks(new BigIntegerSample(count(), sampleSize, random));
    }

    /**
     * Returns whether no partition satisfies the configured part-count bounds.
     *
     * @return true if the configured partition set is empty
     */
    public boolean isEmpty() {
        return count().signum() == 0;
    }

    Unranker newUnranker() {
        return new Unranker(this);
    }

    Unranker newUnranker(BigInteger knownTotal) {
        if (order == PartitionOrder.PART_COUNT_ASCENDING
                || order == PartitionOrder.PART_COUNT_DESCENDING) {
            return new Unranker(this);
        }
        return new Unranker(this, knownTotal);
    }

    private record State(int remaining, int largestAllowed, int partsUsed) { }

    /**
     * Per-iterator rank resolver. Its memoized counting table is shared by every
     * rank resolved by the same iterator, but is never shared across iterators.
     */
    static final class Unranker {
        private final PartitionBuilder builder;
        private final Map<State, BigInteger> memo = new HashMap<>();
        private final Map<State, Long> longMemo = new HashMap<>();
        private final long longTotal;
        private final BigInteger total;
        private final long[] partCountLongTotals;
        private final BigInteger[] partCountTotals;

        private Unranker(PartitionBuilder builder) {
            this.builder = builder;
            if (builder.order == PartitionOrder.PART_COUNT_ASCENDING
                    || builder.order == PartitionOrder.PART_COUNT_DESCENDING) {
                long[] primitiveTotals = builder.partCountTotalsLong();
                if (primitiveTotals != null) {
                    long primitiveTotal = 0;
                    for (long groupTotal : primitiveTotals) {
                        primitiveTotal = addLongCounts(primitiveTotal, groupTotal);
                        if (primitiveTotal < 0) break;
                    }
                    if (primitiveTotal >= 0) {
                        this.longTotal = primitiveTotal;
                        this.total = BigInteger.valueOf(primitiveTotal);
                        this.partCountLongTotals = primitiveTotals;
                        this.partCountTotals = null;
                    } else {
                        BigInteger[] exactTotals = new BigInteger[primitiveTotals.length];
                        BigInteger exactTotal = BigInteger.ZERO;
                        for (int i = 0; i < primitiveTotals.length; i++) {
                            exactTotals[i] = BigInteger.valueOf(primitiveTotals[i]);
                            exactTotal = exactTotal.add(exactTotals[i]);
                        }
                        this.longTotal = -1;
                        this.total = exactTotal;
                        this.partCountLongTotals = null;
                        this.partCountTotals = exactTotals;
                    }
                } else {
                    BigInteger[] exactTotals = builder.partCountTotals();
                    BigInteger exactTotal = BigInteger.ZERO;
                    for (BigInteger groupTotal : exactTotals) {
                        exactTotal = exactTotal.add(groupTotal);
                    }
                    this.longTotal = -1;
                    this.total = exactTotal;
                    this.partCountLongTotals = null;
                    this.partCountTotals = exactTotals;
                }
            } else {
                this.longTotal = builder.countLong(builder.number,
                        builder.number, 0, longMemo);
                this.total = longTotal >= 0 ? BigInteger.valueOf(longTotal)
                        : builder.count(builder.number, builder.number, 0, memo);
                this.partCountLongTotals = null;
                this.partCountTotals = null;
            }
        }

        private Unranker(PartitionBuilder builder, long knownTotal) {
            this.builder = builder;
            this.longTotal = knownTotal;
            this.total = BigInteger.valueOf(knownTotal);
            this.partCountLongTotals = null;
            this.partCountTotals = null;
        }

        private Unranker(PartitionBuilder builder, BigInteger knownTotal) {
            this.builder = builder;
            this.longTotal = knownTotal.compareTo(BigInteger.valueOf(LONG_LIMIT)) < 0
                    ? knownTotal.longValueExact() : -1;
            this.total = knownTotal;
            this.partCountLongTotals = null;
            this.partCountTotals = null;
        }

        private final Map<Integer, Unranker> groupUnrankers = new HashMap<>();

        List<Integer> unrank(BigInteger rank) {
            Objects.requireNonNull(rank, "rank");
            if (rank.signum() < 0 || rank.compareTo(total) >= 0) {
                throw new IllegalArgumentException("rank must be in [0, " + total + "), found " + rank);
            }

            return switch (builder.order) {
                case LEXICOGRAPHICAL -> unrankLex(rank);
                case REVERSE_LEXICOGRAPHICAL -> longTotal >= 0
                        ? unrankLexLong(longTotal - 1 - rank.longValueExact())
                        : unrankLex(total.subtract(BigInteger.ONE).subtract(rank));
                case PART_COUNT_ASCENDING -> unrankByPartCount(rank, true);
                case PART_COUNT_DESCENDING -> unrankByPartCount(rank, false);
            };
        }

        private List<Integer> unrankByPartCount(BigInteger rank, boolean ascending) {
            if (partCountLongTotals != null) return unrankByPartCountLong(rank.longValueExact(), ascending);
            int minimumCount = Math.max(0, builder.minimumParts);
            int maximumCount = Math.min(builder.maximumParts, builder.number);
            int start = ascending ? minimumCount : maximumCount;
            int end = ascending ? maximumCount : minimumCount;
            int step = ascending ? 1 : -1;
            BigInteger offset = rank;
            for (int partCount = start; ascending ? partCount <= end : partCount >= end; partCount += step) {
                BigInteger groupCount = partCountTotals[partCount];
                if (offset.compareTo(groupCount) < 0) {
                    int selectedPartCount = partCount;
                    Unranker resolver = groupUnrankers.computeIfAbsent(selectedPartCount,
                            ignored -> new Unranker(builder.withExactPartCount(selectedPartCount), groupCount));
                    return resolver.unrankLex(offset);
                }
                offset = offset.subtract(groupCount);
            }
            throw new IllegalStateException("Unable to resolve partition rank " + rank);
        }

        private List<Integer> unrankByPartCountLong(long rank, boolean ascending) {
            int minimumCount = Math.max(0, builder.minimumParts);
            int maximumCount = Math.min(builder.maximumParts, builder.number);
            int start = ascending ? minimumCount : maximumCount;
            int end = ascending ? maximumCount : minimumCount;
            int step = ascending ? 1 : -1;
            long offset = rank;
            for (int partCount = start; ascending ? partCount <= end : partCount >= end; partCount += step) {
                long groupCount = partCountLongTotals[partCount];
                if (offset < groupCount) {
                    int selectedPartCount = partCount;
                    Unranker resolver = groupUnrankers.computeIfAbsent(selectedPartCount,
                            ignored -> new Unranker(builder.withExactPartCount(selectedPartCount), groupCount));
                    return resolver.unrankLexLong(offset);
                }
                offset -= groupCount;
            }
            throw new IllegalStateException("Unable to resolve partition rank " + rank);
        }

        private List<Integer> unrankLexLong(long rank) {
            java.util.ArrayList<Integer> parts = new java.util.ArrayList<>();
            int remaining = builder.number;
            int largestAllowed = builder.number;
            int partsUsed = 0;
            long offset = rank;
            while (remaining > 0) {
                boolean selected = false;
                int largest = Math.min(remaining, largestAllowed);
                for (int part = largest; part >= 1; part--) {
                    int nextLargest = part;
                    long branchCount = builder.countLong(
                            remaining - part, nextLargest, partsUsed + 1, longMemo);
                    if (branchCount < 0) throw new IllegalStateException("Long count overflow after fast-path validation");
                    if (offset < branchCount) {
                        parts.add(part);
                        remaining -= part;
                        largestAllowed = nextLargest;
                        partsUsed++;
                        selected = true;
                        break;
                    }
                    offset -= branchCount;
                }
                if (!selected) throw new IllegalStateException("Unable to resolve partition rank " + rank);
            }
            return List.copyOf(parts);
        }

        private List<Integer> unrankLex(BigInteger rank) {
            if (rank.signum() < 0 || rank.compareTo(total) >= 0) {
                throw new IllegalArgumentException("rank must be in [0, " + total + "), found " + rank);
            }

            if (longTotal >= 0) return unrankLexLong(rank.longValueExact());

            java.util.ArrayList<Integer> parts = new java.util.ArrayList<>();
            int remaining = builder.number;
            int largestAllowed = builder.number;
            int partsUsed = 0;
            BigInteger offset = rank;

            while (remaining > 0) {
                boolean selected = false;
                int largest = Math.min(remaining, largestAllowed);
                for (int part = largest; part >= 1; part--) {
                    int nextLargest = part;
                    BigInteger branchCount = builder.count(
                            remaining - part, nextLargest, partsUsed + 1, memo);
                    if (offset.compareTo(branchCount) < 0) {
                        parts.add(part);
                        remaining -= part;
                        largestAllowed = nextLargest;
                        partsUsed++;
                        selected = true;
                        break;
                    }
                    offset = offset.subtract(branchCount);
                }
                if (!selected) {
                    throw new IllegalStateException("Unable to resolve partition rank " + rank);
                }
            }
            return List.copyOf(parts);
        }
    }

    private record RankRange(BigInteger start, BigInteger step, BigInteger end) implements Iterable<BigInteger> {
        public java.util.Iterator<BigInteger> iterator() {
            return new java.util.Iterator<>() {
                private BigInteger current = start;
                @Override public boolean hasNext() { return current.compareTo(end) < 0; }
                @Override public BigInteger next() {
                    if (!hasNext()) throw new java.util.NoSuchElementException();
                    BigInteger result = current;
                    current = current.add(step);
                    return result;
                }
            };
        }
    }
}
