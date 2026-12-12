/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.base;

import java.math.BigInteger;
import java.util.*;

/**
 * Utility class providing helper methods for combinatorial generators.
 *
 * @author Deepesh Patel
 */
public class Util {

    /** Creates a utility instance. */
    public Util() { }

    /**
     * Returns an iterator over a collection that contains a single element: an empty list.
     * <p>
     * This iterator is designed to mimic the empty-set(∅)by returning a collection with
     * a size of one (a single empty list), which is necessary for correct count assertions.
     * </p>
     *
     * @param <E> the type of elements contained in the empty list.
     * @return an iterator over a collection with a single empty list.
     */
    public static <E> Iterator<List<E>> emptyListIterator() {
        // Note: Do not replace this with Collections.emptyIterator().
        // This iterator returns a list containing an empty list (size is 1),
        // which is required to mimic the empty-set(∅)for correct count assertions.
        return Collections.singletonList(Collections.<E>emptyList()).iterator();
    }

    /** Returns an iterator containing exactly one empty map.
     * @param <K> map key type
     * @param <V> map value type
     * @return iterator over a singleton empty map
     */
    public static <K,V> Iterator<Map<K,V>> emptyMapIterator() {
        // Note: Do not replace this with Collections.emptyIterator().
        // This iterator returns a list containing an empty map (size is 1),
        // which is required to mimic the empty-set(∅)for correct count assertions.
        return Collections.singletonList(Collections.<K,V>emptyMap()).iterator();
    }

    /**
     * Converts decimal rank strings to {@link BigInteger} values.
     *
     * @param ranks decimal rank strings
     * @return the corresponding ranks as BigInteger values
     * @throws NullPointerException if the list or one of its entries is null
     * @throws NumberFormatException if an entry is not a valid integer
     */
    public static List<BigInteger> toBigIntegers(List<String> ranks) {
        Objects.requireNonNull(ranks, "ranks");
        List<BigInteger> converted = new ArrayList<>(ranks.size());
        for (String rank : ranks) {
            converted.add(new BigInteger(Objects.requireNonNull(rank, "rank")));
        }
        return converted;
    }

    /** Validates that an input dimension is non-null; an empty dimension is permitted.
     * @param elements dimension values
     * @throws NullPointerException if elements is null
     */
    public static void validateInput(List<?> elements) {
        if(elements == null) {
            String error = "elements should not be null for combinatorics generators to work." +
                    "\nEmpty list is allowed and will be treated as empty-set(∅)";
            throw new NullPointerException(error);
        }
    }

    /** Validates that an integer parameter is non-negative.
     * @param n value to validate
     * @param varName parameter name used in the exception message
     * @throws IllegalArgumentException if n is negative
     */
    public static void validateNotNegative(int n, String varName) {
        if(n < 0) {
            throw new IllegalArgumentException(varName + " must be ≥ 0");
        }
    }

    /** Validates that a multiset map and its frequencies are non-null and non-negative.
     * @param options ordered map of elements to frequencies
     * @throws NullPointerException if options is null
     * @throws IllegalArgumentException if any frequency is negative
     */
    public static void validateMapOptions(LinkedHashMap<?, Integer> options) {
        String message = "Options must be non-null, and contain frequencies ≥ 0";
        if(options == null) {
            throw new NullPointerException(message);
        }
        if (options.values().stream().anyMatch(f -> f < 0)) {
            throw new IllegalArgumentException(message);
        }
    }

    /** Validates a multiset map and the requested selection size.
     * @param options ordered map of elements to frequencies
     * @param r selection size
     * @throws NullPointerException if options is null
     * @throws IllegalArgumentException if a frequency or r is negative
     */
    public static void validateMapOptions(LinkedHashMap<?, Integer> options, int r) {
        validateMapOptions(options);
        if (r < 0) {
            throw new IllegalArgumentException("r must be ≥ 0 for multiset combinations");
        }
    }

    /** Validates that both combinatorial parameters are non-negative.
     * @param n population size
     * @param k selection size
     * @throws IllegalArgumentException if n or k is negative
     */
    public static void validateNK(int n, int k) {
        if (n < 0 || k < 0) {
            throw new IllegalArgumentException(
                    String.format("n and k must be ≥ 0 for ⁿPₖ/ⁿC. Found [n=%d, k=%d]", n, k)
            );
        }
    }

    /**
     * Filters out zero-frequency entries from a multiset map, keeping only positive frequencies.
     * Zero frequencies mean "element not available" and should be excluded from processing.
     *
     * @param <T> the type of elements
     * @param multiset map of elements to their frequencies
     * @return a new LinkedHashMap containing only elements with positive frequencies
     * @throws NullPointerException if multiset is null
     */
    public static <T> LinkedHashMap<T, Integer> filterZeroFrequencies(LinkedHashMap<T, Integer> multiset) {
        if (multiset == null) {
            throw new NullPointerException("Multiset map cannot be null");
        }

        LinkedHashMap<T, Integer> filtered = new LinkedHashMap<>();
        for (Map.Entry<T, Integer> entry : multiset.entrySet()) {
            // Same single pass: null elements/frequencies are rejected while copying, at no extra cost.
            if (entry.getKey() == null) {
                throw new NullPointerException("Multiset elements cannot contain null");
            }
            if (entry.getValue() == null) {
                throw new NullPointerException("Frequency for element '" + entry.getKey() + "' cannot be null");
            }
            if (entry.getValue() > 0) {  // Only keep positive frequencies
                filtered.put(entry.getKey(), entry.getValue());
            }
        }
        return filtered;
    }

    /**
     * Validates parameters commonly used in lexOrderMth(m, start) calls, including upper bound check.
     * <p>
     * Builders should call this method before creating a generator to ensure fail-fast validation.
     * This enhanced version also validates that the starting rank is within the valid range
     * of available elements.
     * </p>
     *
     * @param m     increment/step size (must be positive)
     * @param start starting rank (must be non-negative and less than count)
     * @param count total number of elements available (must be non-negative)
     * @throws IllegalArgumentException if:
     *         <ul>
     *           <li>m is null or ≤ 0</li>
     *           <li>start is null or &lt; 0</li>
     *           <li>start is ≥ count (out of valid range)</li>
     *         </ul>
     */
    public static void validateLexOrderMthParams(BigInteger m, BigInteger start, BigInteger count) {
        if (m == null || m.signum() <= 0) {
            throw new IllegalArgumentException("Increment 'm' must be positive (m > 0)");
        }

        if (start == null ||
                start.signum() < 0 ||
                (count.signum() > 0 && start.compareTo(count) >= 0)) {
            throw new IllegalArgumentException("Element should be in range [0, " + count + ")");
        }
    }

    /**
     * Validates parameters commonly used in byRanks(ranks) calls.
     * <p>
     * Builders should call this method before creating a generator
     * to ensure fail-fast validation for null parameters only.
     * Invalid rank values (negative, out of bounds) will be caught
     * naturally during iteration without performance overhead.
     * </p>
     * @param ranks iterable of ranks to validate
     * @throws IllegalArgumentException if ranks is null
     */
    public static void validateByRanksParams(Iterable<BigInteger> ranks) {
        if (ranks == null) {
            throw new IllegalArgumentException("Ranks sequence cannot be null");
        }
    }

    /**
     * Validates parameters for {@code choice()} and {@code sample()} calls.
     *
     * <p>Rules (matching the rule-book):
     * <ul>
     *   <li>{@code sampleSize < 0} → {@code IllegalArgumentException}</li>
     *   <li>{@code random == null} → {@code NullPointerException}</li>
     *   <li>a positive sample requested from an empty domain → {@code IllegalArgumentException}</li>
     *   <li>{@code !withReplacement && sampleSize > count} → {@code IllegalArgumentException}
     *       (sample is without replacement; choice allows duplicates so no upper bound)</li>
     * </ul>
     *
     * @param sampleSize      number of elements requested
     * @param random          RNG supplied by the caller
     * @param withReplacement {@code true} for {@code choice()}, {@code false} for {@code sample()}
     * @param count           total number of elements in the domain (used only when
     *                        {@code withReplacement} is {@code false})
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public static void validateSampleParams(int sampleSize, Random random,
                                            boolean withReplacement, BigInteger count) {
        if (sampleSize < 0) {
            throw new IllegalArgumentException("Sample size must be non-negative");
        }
        if (random == null) {
            throw new NullPointerException("Random generator must not be null");
        }
        if (sampleSize > 0 && count.signum() == 0) {
            throw new IllegalArgumentException("Cannot sample from an empty domain");
        }
        if (!withReplacement && BigInteger.valueOf(sampleSize).compareTo(count) > 0) {
            throw new IllegalArgumentException(
                    "Sample size " + sampleSize + " exceeds total count " + count
                            + ". sample() is without replacement.");
        }
    }

    /** Returns a mutable copy of the supplied list, rejecting null elements.
     * @param <T> element type
     * @param elements source elements
     * @return a new list containing the same elements
     * @throws NullPointerException if an element is null
     */
    public static <T> List<T> copyOfNoNulls(List<T> elements) {
        List<T> copy = new ArrayList<>(elements.size());
        int index = 0;
        for (T element : elements) {
            if (element == null) {
                throw new NullPointerException("Elements cannot contain null (null found at index " + index + ")");
            }
            copy.add(element);
            index++;
        }
        return copy;
    }
}
