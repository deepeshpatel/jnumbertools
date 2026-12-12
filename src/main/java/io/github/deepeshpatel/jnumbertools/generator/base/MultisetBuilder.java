/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.base;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Interface for builders that generate multiset combinations (frequency maps).
 * <p>
 * Similar to {@link Builder}, but specialized for multiset combinations where each element is a
 * {@code Map<T,Integer>} representing frequencies of elements in the combination.
 * </p>
 * <p>
 * All methods return generators producing {@code Map<T,Integer>} (immutable frequency maps).
 * </p>
 * <p>
 * Implementations are expected to be immutable and thread-safe. Configuration methods should return new instances.
 * </p>
 *
 * @param <T> the type of elements in the multiset
 * @author Deepesh Patel
 * @see Builder
 */
public interface MultisetBuilder<T> {

    /**
     * Generates all multiset combinations in lexicographical order.
     *
     * @return a generator producing all multiset combinations as frequency maps
     */
    Iterable<Map<T, Integer>> lexOrder();

    /**
     * Convenience overload for {@link #lexOrderMth(BigInteger, BigInteger)} using long values.
     *
     * @param m positive interval between emitted ranks
     * @param start zero-based rank of the first emitted result
     * @return results at ranks {@code start}, {@code start + m}, and so on
     */
    default Iterable<Map<T, Integer>> lexOrderMth(long m, long start) {
        return lexOrderMth(BigInteger.valueOf(m), BigInteger.valueOf(start));
    }

    /**
     * Generates every mᵗʰ multiset combination in lexicographical order, starting from a given rank.
     *
     * @param m     the increment (m > 0)
     * @param start the starting rank (start ≥ 0)
     * @return a generator producing every mᵗʰ combination
     * @throws IllegalArgumentException if m ≤ 0 or start &lt; 0
     */
    Iterable<Map<T, Integer>> lexOrderMth(BigInteger m, BigInteger start);

    /**
     * Generates multiset combinations at the specified ranks.
     * <p>
     * Ranks are 0-based in lexicographical order.
     * </p>
     *
     * @param ranks the sequence of ranks (each must be ≥ 0 and &lt; total)
     * @return a generator producing combinations at the given ranks
     */
    Iterable<Map<T, Integer>> byRanks(Iterable<BigInteger> ranks);

    /**
     * Convenience overload accepting decimal rank strings.
     *
     * @param ranks decimal rank strings
     * @return a generator producing combinations at the specified ranks
     */
    default Iterable<Map<T, Integer>> byRanks(List<String> ranks) {
        return byRanks(Util.toBigIntegers(ranks));
    }

    /**
     * Convenience overload accepting multiple decimal rank strings.
     *
     * @param ranks decimal rank strings
     * @return a generator producing combinations at the specified ranks
     */
    default Iterable<Map<T, Integer>> byRanks(String... ranks) {
        return byRanks(Util.toBigIntegers(Arrays.asList(ranks)));
    }

    /**
     * Convenience overload accepting multiple long rank values.
     *
     * @param ranks rank values
     * @return a generator producing combinations at the specified ranks
     */
    default Iterable<Map<T, Integer>> byRanks(long... ranks) {
        List<BigInteger> converted = new ArrayList<>(ranks.length);
        for (long rank : ranks) {
            converted.add(BigInteger.valueOf(rank));
        }
        return byRanks(converted);
    }

    /**
     * Generates a random sample of multiset combinations with replacement.
     *
     * @param sampleSize number of combinations to generate (must be > 0)
     * @param random the random generator to use
     * @return a generator producing random combinations (duplicates allowed)
     * @throws IllegalArgumentException if sampleSize ≤ 0
     */
    Iterable<Map<T, Integer>> choice(int sampleSize, Random random);

    /**
     * Generates a random sample of unique multiset combinations without replacement.
     *
     * @param sampleSize number of combinations to generate (must be > 0 and ≤ total)
     * @param random the random generator to use
     * @return a generator producing unique random combinations
     * @throws IllegalArgumentException if sampleSize ≤ 0 or exceeds total
     */
    Iterable<Map<T, Integer>> sample(int sampleSize, Random random);

    /**
     * Returns the total number of possible multiset combinations.
     *
     * @return the multichoose value constrained by multiplicities
     */
    BigInteger count();

    /**
     * Returns {@code true} if and only if this builder yields no results at all,
     * i.e. {@code count().signum() == 0}.
     * <p>
     * A builder whose single result is the empty multiset ({@code [{}]}, i.e. selection size 0)
     * is <b>not</b> empty: it has {@code count() == 1}. See {@code ValidationRules.md}.
     * </p>
     *
     * @return true if {@code count()} is zero
     */
    boolean isEmpty();
}
