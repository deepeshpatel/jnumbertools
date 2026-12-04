/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.partition;

import io.github.deepeshpatel.jnumbertools.generator.base.Builder;
import io.github.deepeshpatel.jnumbertools.generator.base.EveryMthIterable;
import io.github.deepeshpatel.jnumbertools.generator.base.Util;
import io.github.deepeshpatel.jnumbertools.generator.numbers.BigIntegerChoice;
import io.github.deepeshpatel.jnumbertools.generator.numbers.BigIntegerSample;

import java.math.BigInteger;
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
public final class PartitionBuilder implements Builder<Integer> {

    /** Same primitive-count threshold used by conditional-product counting. */
    private static final long LONG_LIMIT = 1L << 62;

    private final int number;
    private final int minimumPart;
    private final int maximumPart;
    private final int minimumParts;
    private final int maximumParts;
    private final boolean distinct;
    private final PartitionOrder order;

    /**
     * Creates a builder for all partitions of {@code number}.
     *
     * @param number the non-negative integer to partition
     * @throws IllegalArgumentException if number is negative
     */
    public PartitionBuilder(int number) {
        this(number, 1, Math.max(1, number), 0, number, false, PartitionOrder.LEXICOGRAPHICAL);
        if (number < 0) {
            throw new IllegalArgumentException("number must be non-negative");
        }
    }

    private PartitionBuilder(int number, int minimumPart, int maximumPart,
                             int minimumParts, int maximumParts, boolean distinct, PartitionOrder order) {
        this.number = number;
        this.minimumPart = minimumPart;
        this.maximumPart = maximumPart;
        this.minimumParts = minimumParts;
        this.maximumParts = maximumParts;
        this.distinct = distinct;
        this.order = Objects.requireNonNull(order, "order");
    }

    /**
     * Restricts partitions to exactly {@code count} parts.
     *
     * @param count required number of parts
     * @return a configured builder
     * @throws IllegalArgumentException if count is negative
     */
    public PartitionBuilder withParts(int count) {
        requireNonNegative(count, "count");
        return copy(minimumPart, maximumPart, count, count, distinct);
    }

    /**
     * Restricts partitions to at most {@code count} parts.
     *
     * @param count maximum number of parts
     * @return a configured builder
     * @throws IllegalArgumentException if count is negative
     */
    public PartitionBuilder atMostParts(int count) {
        requireNonNegative(count, "count");
        return copy(minimumPart, maximumPart, minimumParts, Math.min(maximumParts, count), distinct);
    }

    /**
     * Restricts partitions to at least {@code count} parts.
     *
     * @param count minimum number of parts
     * @return a configured builder
     * @throws IllegalArgumentException if count is negative
     */
    public PartitionBuilder atLeastParts(int count) {
        requireNonNegative(count, "count");
        return copy(minimumPart, maximumPart, Math.max(minimumParts, count), maximumParts, distinct);
    }

    /**
     * Requires every part to be at least {@code value}.
     *
     * @param value minimum permitted part
     * @return a configured builder
     * @throws IllegalArgumentException if value is not positive
     */
    public PartitionBuilder minPart(int value) {
        requirePositive(value, "value");
        return copy(Math.max(minimumPart, value), maximumPart, minimumParts, maximumParts, distinct);
    }

    /**
     * Requires every part to be at most {@code value}.
     *
     * @param value maximum permitted part
     * @return a configured builder
     * @throws IllegalArgumentException if value is not positive
     */
    public PartitionBuilder maxPart(int value) {
        requirePositive(value, "value");
        return copy(minimumPart, Math.min(maximumPart, value), minimumParts, maximumParts, distinct);
    }

    /**
     * Requires all parts in each partition to be different.
     *
     * @return a configured builder that generates distinct-part partitions
     */
    public PartitionBuilder distinctParts() {
        return copy(minimumPart, maximumPart, minimumParts, maximumParts, true);
    }

    private PartitionBuilder copy(int minPart, int maxPart, int minParts, int maxParts, boolean distinctParts) {
        return new PartitionBuilder(number, minPart, maxPart, minParts, maxParts, distinctParts, order);
    }

    /**
     * Selects the order used by {@link #generate()}, ranking, rank-based generation
     * and random selection.
     *
     * @param order partition ordering
     * @return a builder using the selected ordering
     * @throws NullPointerException if order is null
     */
    public PartitionBuilder orderedBy(PartitionOrder order) {
        return new PartitionBuilder(number, minimumPart, maximumPart, minimumParts,
                maximumParts, distinct, Objects.requireNonNull(order, "order"));
    }

    private PartitionBuilder withExactPartCount(int partCount) {
        return copy(minimumPart, maximumPart,
                Math.max(minimumParts, partCount),
                Math.min(maximumParts, partCount), distinct);
    }


    /**
     * Computes the number of valid partitions in every part-count bucket using
     * one bounded/unbounded coin-change DP. A null result means an intermediate
     * count reached the primitive fast-path threshold.
     */
    private long[] partCountTotalsLong() {
        int maxCount = Math.min(maximumParts, number / minimumPart);
        if (number > 0 && minimumPart > maximumPart) {
            return new long[maxCount + 1];
        }
        if (maximumPart >= number) {
            return unboundedPartCountTotalsLong(maxCount);
        }
        if (maximumPart >= number / 2) {
            return nearUnboundedPartCountTotalsLong(maxCount);
        }

        long[][] dp = new long[number + 1][maxCount + 1];
        dp[0][0] = 1L;

        int largestPart = Math.min(number, maximumPart);
        for (int part = minimumPart; part <= largestPart; part++) {
            if (distinct) {
                for (int sum = number; sum >= part; sum--) {
                    for (int count = maxCount; count >= 1; count--) {
                        long ways = dp[sum - part][count - 1];
                        if (ways == 0) continue;
                        long current = dp[sum][count];
                        if (current >= LONG_LIMIT - ways) return null;
                        dp[sum][count] = current + ways;
                    }
                }
            } else {
                for (int sum = part; sum <= number; sum++) {
                    for (int count = 1; count <= maxCount; count++) {
                        long ways = dp[sum - part][count - 1];
                        if (ways == 0) continue;
                        long current = dp[sum][count];
                        if (current >= LONG_LIMIT - ways) return null;
                        dp[sum][count] = current + ways;
                    }
                }
            }
        }

        long[] totals = new long[maxCount + 1];
        for (int count = Math.max(0, minimumParts); count <= maxCount; count++) {
            if (count <= maximumParts) totals[count] = dp[number][count];
        }
        return totals;
    }

    /**
     * Computes exact-part-count totals for an unbounded part range in O(n^2)
     * time and O(n) auxiliary memory. The recurrence counts partitions of
     * {@code sum} into exactly {@code count} positive parts:
     * p(sum,count) = p(sum-1,count-1) + p(sum-count,count).
     */
    private long[] unboundedPartCountTotalsLong(int maxCount) {
        long[] totals = new long[maxCount + 1];
        if (number == 0) {
            if (minimumParts == 0 && maximumParts >= 0) totals[0] = 1L;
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

            long target = (long) number - (long) count * (minimumPart - 1L);
            if (distinct) target -= (long) count * (count - 1L) / 2L;
            if (count >= minimumParts && target >= count && target <= number) {
                totals[count] = current[(int) target];
            }
            previous = current;
        }
        return totals;
    }

    /**
     * Counts the bounded buckets by subtracting partitions containing the
     * unique part greater than {@code maximumPart} from unrestricted buckets.
     * This applies when maximumPart >= number / 2: no valid partition can
     * contain two parts greater than the configured maximum.
     *
     * The excluded partitions are grouped by the number of remaining parts.
     * Their remaining sum is less than {@code number - maximumPart}, so a
     * rolling exact-part-count recurrence needs only O(number - maximumPart)
     * auxiliary memory.
     */
    private long[] nearUnboundedPartCountTotalsLong(int maxCount) {
        long[] totals = unboundedPartCountTotalsLong(maxCount);
        if (totals == null) return null;

        int remainderLimit = number - maximumPart;
        long[] previous = new long[remainderLimit];
        previous[0] = 1L; // p(0, 0)

        for (int remainingParts = 0; remainingParts < maxCount; remainingParts++) {
            if (remainingParts > 0) {
                long[] current = new long[remainderLimit];
                for (int sum = remainingParts; sum < remainderLimit; sum++) {
                    long left = previous[sum - 1];
                    long right = current[sum - remainingParts];
                    if (left >= LONG_LIMIT - right) return null;
                    current[sum] = left + right;
                }
                previous = current;
            }

            int originalPartCount = remainingParts + 1;
            if (originalPartCount < minimumParts) continue;

            long offset = (long) remainingParts * (minimumPart - 1L);
            if (distinct) offset += (long) remainingParts * (remainingParts - 1L) / 2L;
            long lastSum = remainderLimit - 1L - offset;
            if (lastSum < 0) continue;

            long excluded = 0L;
            int end = (int) Math.min(lastSum, remainderLimit - 1L);
            for (int sum = 0; sum <= end; sum++) {
                long ways = previous[sum];
                if (excluded >= LONG_LIMIT - ways) return null;
                excluded += ways;
            }

            if (excluded > totals[originalPartCount]) {
                throw new IllegalStateException("Excluded partition count exceeds unrestricted bucket");
            }
            totals[originalPartCount] -= excluded;
        }
        return totals;
    }

    /** BigInteger counterpart of {@link #nearUnboundedPartCountTotalsLong(int)}. */
    private BigInteger[] nearUnboundedPartCountTotals(int maxCount) {
        BigInteger[] totals = unboundedPartCountTotals(maxCount);

        int remainderLimit = number - maximumPart;
        BigInteger[] previous = new BigInteger[remainderLimit];
        previous[0] = BigInteger.ONE; // p(0, 0)

        for (int remainingParts = 0; remainingParts < maxCount; remainingParts++) {
            if (remainingParts > 0) {
                BigInteger[] current = new BigInteger[remainderLimit];
                for (int sum = remainingParts; sum < remainderLimit; sum++) {
                    BigInteger left = previous[sum - 1];
                    BigInteger right = current[sum - remainingParts];
                    if (left == null) current[sum] = right;
                    else current[sum] = right == null ? left : left.add(right);
                }
                previous = current;
            }

            int originalPartCount = remainingParts + 1;
            if (originalPartCount < minimumParts) continue;

            long offset = (long) remainingParts * (minimumPart - 1L);
            if (distinct) offset += (long) remainingParts * (remainingParts - 1L) / 2L;
            long lastSum = remainderLimit - 1L - offset;
            if (lastSum < 0) continue;

            BigInteger excluded = BigInteger.ZERO;
            int end = (int) Math.min(lastSum, remainderLimit - 1L);
            for (int sum = 0; sum <= end; sum++) {
                BigInteger ways = previous[sum];
                if (ways != null) excluded = excluded.add(ways);
            }

            if (excluded.compareTo(totals[originalPartCount]) > 0) {
                throw new IllegalStateException("Excluded partition count exceeds unrestricted bucket");
            }
            totals[originalPartCount] = totals[originalPartCount].subtract(excluded);
        }
        return totals;
    }

    /** BigInteger counterpart of {@link #partCountTotalsLong()}. */
    private BigInteger[] partCountTotals() {
        int maxCount = Math.min(maximumParts, number / minimumPart);
        if (number > 0 && minimumPart > maximumPart) {
            BigInteger[] totals = new BigInteger[maxCount + 1];
            java.util.Arrays.fill(totals, BigInteger.ZERO);
            return totals;
        }
        if (maximumPart >= number) {
            return unboundedPartCountTotals(maxCount);
        }
        if (maximumPart >= number / 2) {
            return nearUnboundedPartCountTotals(maxCount);
        }

        BigInteger[][] dp = new BigInteger[number + 1][maxCount + 1];
        dp[0][0] = BigInteger.ONE;

        int largestPart = Math.min(number, maximumPart);
        for (int part = minimumPart; part <= largestPart; part++) {
            if (distinct) {
                for (int sum = number; sum >= part; sum--) {
                    for (int count = maxCount; count >= 1; count--) {
                        BigInteger ways = dp[sum - part][count - 1];
                        if (ways != null) {
                            BigInteger current = dp[sum][count];
                            dp[sum][count] = current == null ? ways : current.add(ways);
                        }
                    }
                }
            } else {
                for (int sum = part; sum <= number; sum++) {
                    for (int count = 1; count <= maxCount; count++) {
                        BigInteger ways = dp[sum - part][count - 1];
                        if (ways != null) {
                            BigInteger current = dp[sum][count];
                            dp[sum][count] = current == null ? ways : current.add(ways);
                        }
                    }
                }
            }
        }

        BigInteger[] totals = new BigInteger[maxCount + 1];
        java.util.Arrays.fill(totals, BigInteger.ZERO);
        for (int count = Math.max(0, minimumParts); count <= maxCount; count++) {
            if (count <= maximumParts && dp[number][count] != null) {
                totals[count] = dp[number][count];
            }
        }
        return totals;
    }

    /** O(n^2)-time, O(n)-space BigInteger counterpart for unbounded parts. */
    private BigInteger[] unboundedPartCountTotals(int maxCount) {
        BigInteger[] totals = new BigInteger[maxCount + 1];
        java.util.Arrays.fill(totals, BigInteger.ZERO);
        if (number == 0) {
            if (minimumParts == 0 && maximumParts >= 0) totals[0] = BigInteger.ONE;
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

            long target = (long) number - (long) count * (minimumPart - 1L);
            if (distinct) target -= (long) count * (count - 1L) / 2L;
            if (count >= minimumParts && target >= count && target <= number) {
                BigInteger ways = current[(int) target];
                if (ways != null) totals[count] = ways;
            }
            previous = current;
        }
        return totals;
    }

    private BigInteger countForParts(int partCount) {
        return withExactPartCount(partCount).count();
    }

    /**
     * Returns the number of partitions satisfying the configured constraints
     * and containing exactly {@code partCount} parts.
     *
     * @param partCount required number of parts
     * @return the exact number of matching partitions
     * @throws IllegalArgumentException if partCount is negative
     */
    public BigInteger count(int partCount) {
        requireNonNegative(partCount, "partCount");
        return countForParts(partCount);
    }

    /**
     * Returns the number of partitions satisfying the configured constraints
     * and containing at most {@code partCount} parts.
     *
     * @param partCount maximum number of parts
     * @return the exact number of matching partitions
     * @throws IllegalArgumentException if partCount is negative
     */
    public BigInteger countAtMostParts(int partCount) {
        requireNonNegative(partCount, "partCount");
        return atMostParts(partCount).count();
    }

    /**
     * Returns the number of partitions satisfying the configured constraints
     * and containing at least {@code partCount} parts.
     *
     * @param partCount minimum number of parts
     * @return the exact number of matching partitions
     * @throws IllegalArgumentException if partCount is negative
     */
    public BigInteger countAtLeastParts(int partCount) {
        requireNonNegative(partCount, "partCount");
        return atLeastParts(partCount).count();
    }

    private static void requireNonNegative(int value, String name) {
        if (value < 0) throw new IllegalArgumentException(name + " must be non-negative");
    }

    private static void requirePositive(int value, String name) {
        if (value < 1) throw new IllegalArgumentException(name + " must be positive");
    }

    /**
     * Returns the number of partitions satisfying the configured constraints.
     *
     * @return the exact number of partitions
     */
    @Override
    public BigInteger count() {
        long fastCount = countLong(number, Math.min(number, maximumPart), 0, new HashMap<>());
        return fastCount >= 0 ? BigInteger.valueOf(fastCount)
                : count(number, Math.min(number, maximumPart), 0, new HashMap<>());
    }

    /** Returns a count below LONG_LIMIT, or -1 when a required sum reaches the threshold. */
    private long countLong(int remaining, int largestAllowed, int partsUsed, Map<State, Long> memo) {
        if (remaining == 0) {
            return partsUsed >= minimumParts && partsUsed <= maximumParts ? 1L : 0L;
        }
        if (remaining < 0 || partsUsed >= maximumParts || largestAllowed < minimumPart) return 0L;

        State state = new State(remaining, largestAllowed, partsUsed);
        Long cached = memo.get(state);
        if (cached != null) return cached;

        long total = 0;
        int largest = Math.min(remaining, largestAllowed);
        for (int part = largest; part >= minimumPart; part--) {
            int nextLargest = distinct ? part - 1 : part;
            long child = countLong(remaining - part, nextLargest, partsUsed + 1, memo);
            if (child < 0 || total >= LONG_LIMIT - child) return -1;
            total += child;
        }
        memo.put(state, total);
        return total;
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
     * @throws IllegalArgumentException if the partition does not satisfy this builder's constraints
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
            int maximumCount = Math.min(maximumParts, number / minimumPart);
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
            long total = countLong(number, Math.min(number, maximumPart), 0, new HashMap<>());
            return total < 0 ? -1 : total - 1 - forward;
        }

        long groupRank = withExactPartCount(partCount).rankLexLong(partition);
        if (groupRank < 0) return -1;
        if (isFirstPartCountBucket(partCount)) return groupRank;
        long[] groupTotals = partCountTotalsLong();
        if (groupTotals == null) return -1;
        long preceding = 0;
        int minimumCount = Math.max(0, minimumParts);
        int maximumCount = Math.min(maximumParts, number / minimumPart);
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
            // With no explicit positive minimum, a one-part partition is the
            // first bucket only when the configured maximum permits [number].
            return minimumParts > 0 || (partCount == 1 && maximumPart >= number);
        }
        return partCount == Math.min(maximumParts, number / minimumPart);
    }

    private long rankLexLong(List<Integer> partition) {
        Map<State, Long> memo = new HashMap<>();
        if (partition.isEmpty()) {
            if (number == 0 && minimumParts == 0 && maximumParts >= 0) return 0;
            throw new IllegalArgumentException("The empty list is not a partition of " + number);
        }

        int remaining = number;
        int largestAllowed = Math.min(number, maximumPart);
        int partsUsed = 0;
        long result = 0;
        for (Integer boxedPart : partition) {
            int part = Objects.requireNonNull(boxedPart, "partition part");
            if (part < minimumPart || part > largestAllowed || part > remaining) {
                throw new IllegalArgumentException("Invalid part " + part + " in partition " + partition);
            }
            for (int candidate = Math.min(remaining, largestAllowed); candidate > part; candidate--) {
                int nextLargest = distinct ? candidate - 1 : candidate;
                long branch = countLong(remaining - candidate, nextLargest, partsUsed + 1, memo);
                result = addLongCounts(result, branch);
                if (result < 0) return -1;
            }
            remaining -= part;
            largestAllowed = distinct ? part - 1 : part;
            partsUsed++;
        }
        if (remaining != 0 || partsUsed < minimumParts || partsUsed > maximumParts) {
            throw new IllegalArgumentException("Partition does not satisfy the configured constraints: " + partition);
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
        int largestAllowed = Math.min(number, maximumPart);
        int partsUsed = 0;
        BigInteger result = BigInteger.ZERO;

        for (Integer boxedPart : partition) {
            int part = Objects.requireNonNull(boxedPart, "partition part");
            if (part < minimumPart || part > largestAllowed || part > remaining) {
                throw new IllegalArgumentException("Invalid part " + part + " in partition " + partition);
            }

            for (int candidate = Math.min(remaining, largestAllowed); candidate > part; candidate--) {
                int nextLargest = distinct ? candidate - 1 : candidate;
                result = result.add(count(remaining - candidate, nextLargest, partsUsed + 1, memo));
            }

            remaining -= part;
            largestAllowed = distinct ? part - 1 : part;
            partsUsed++;
        }

        if (remaining != 0 || partsUsed < minimumParts || partsUsed > maximumParts) {
            throw new IllegalArgumentException("Partition does not satisfy the configured constraints: " + partition);
        }
        return result;
    }

    private BigInteger count(int remaining, int largestAllowed, int partsUsed,
                             Map<State, BigInteger> memo) {
        if (remaining == 0) {
            return partsUsed >= minimumParts && partsUsed <= maximumParts
                    ? BigInteger.ONE : BigInteger.ZERO;
        }
        if (remaining < 0 || partsUsed >= maximumParts || largestAllowed < minimumPart) {
            return BigInteger.ZERO;
        }

        State state = new State(remaining, largestAllowed, partsUsed);
        BigInteger cached = memo.get(state);
        if (cached != null) return cached;

        BigInteger total = BigInteger.ZERO;
        int largest = Math.min(remaining, largestAllowed);
        for (int part = largest; part >= minimumPart; part--) {
            int nextLargest = distinct ? part - 1 : part;
            total = total.add(count(remaining - part, nextLargest, partsUsed + 1, memo));
        }
        memo.put(state, total);
        return total;
    }

    /**
     * Creates a generator for all valid partitions in non-increasing lexicographical order,
     * regardless of the selected ordering.
     *
     * @return a lazy, re-iterable partition generator
     */
    @Override
    public PartitionGenerator lexOrder() {
        PartitionBuilder lexBuilder = orderedBy(PartitionOrder.LEXICOGRAPHICAL);
        BigInteger total = count();
        return new PartitionGenerator(lexBuilder,
                new RankRange(BigInteger.ZERO, BigInteger.ONE, total), total);
    }

    /**
     * Creates a generator using the ordering selected by {@link #orderedBy(PartitionOrder)}.
     *
     * @return a lazy, re-iterable partition generator
     */
    public PartitionGenerator generate() {
        BigInteger total = count();
        return new PartitionGenerator(this,
                new RankRange(BigInteger.ZERO, BigInteger.ONE, total), total);
    }

    /**
     * Creates a generator for every {@code m}-th partition in lexicographical order, starting at the given zero-based rank.
     *
     * @param m positive rank increment
     * @param start starting rank
     * @return a lazy partition generator
     * @throws IllegalArgumentException if m is not positive or start is outside the rank range
     */
    @Override
    public PartitionGenerator lexOrderMth(BigInteger m, BigInteger start) {
        BigInteger total = count();
        Util.validateLexOrderMthParams(m, start, total);
        return new PartitionGenerator(orderedBy(PartitionOrder.LEXICOGRAPHICAL),
                new EveryMthIterable(start, m, total), total);
    }

    /**
     * Creates a generator for every {@code m}-th partition in the selected order,
     * starting at the supplied zero-based rank.
     *
     * @param m positive rank increment
     * @param start starting rank
     * @return a lazy partition generator
     * @throws IllegalArgumentException if m is not positive or start is outside the rank range
     */
    public PartitionGenerator everyMth(BigInteger m, BigInteger start) {
        BigInteger total = count();
        Util.validateLexOrderMthParams(m, start, total);
        return new PartitionGenerator(this, new EveryMthIterable(start, m, total));
    }

    /**
     * Convenience overload accepting {@code long} values.
     *
     * @param m positive rank increment
     * @param start starting rank
     * @return a lazy partition generator in the selected ordering
     */
    public PartitionGenerator everyMth(long m, long start) {
        return everyMth(BigInteger.valueOf(m), BigInteger.valueOf(start));
    }

    /**
     * Creates a generator for the partitions at the supplied zero-based ranks.
     * Rank validation is performed lazily during iteration.
     *
     * @param ranks source of zero-based ranks
     * @return a lazy partition generator
     * @throws IllegalArgumentException if ranks is null
     */
    @Override
    public PartitionGenerator byRanks(Iterable<BigInteger> ranks) {
        Util.validateByRanksParams(ranks);
        return new PartitionGenerator(this, ranks);
    }

    /**
     * Generates a random sample with replacement.
     *
     * @param sampleSize number of partitions to choose; zero is allowed
     * @param random random source
     * @return a lazy generator of randomly selected partitions
     */
    @Override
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
    @Override
    public PartitionGenerator sample(int sampleSize, Random random) {
        return byRanks(new BigIntegerSample(count(), sampleSize, random));
    }

    /**
     * Returns whether no partition satisfies the configured constraints.
     *
     * @return true if the configured partition set is empty
     */
    @Override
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
                        Math.min(builder.number, builder.maximumPart), 0, longMemo);
                this.total = longTotal >= 0 ? BigInteger.valueOf(longTotal)
                        : builder.count(builder.number, Math.min(builder.number, builder.maximumPart), 0, memo);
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
            int maximumCount = Math.min(builder.maximumParts, builder.number / builder.minimumPart);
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
            int maximumCount = Math.min(builder.maximumParts, builder.number / builder.minimumPart);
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
            int largestAllowed = Math.min(builder.number, builder.maximumPart);
            int partsUsed = 0;
            long offset = rank;
            while (remaining > 0) {
                boolean selected = false;
                int largest = Math.min(remaining, largestAllowed);
                for (int part = largest; part >= builder.minimumPart; part--) {
                    int nextLargest = builder.distinct ? part - 1 : part;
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
            int largestAllowed = Math.min(builder.number, builder.maximumPart);
            int partsUsed = 0;
            BigInteger offset = rank;

            while (remaining > 0) {
                boolean selected = false;
                int largest = Math.min(remaining, largestAllowed);
                for (int part = largest; part >= builder.minimumPart; part--) {
                    int nextLargest = builder.distinct ? part - 1 : part;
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
        @Override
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
