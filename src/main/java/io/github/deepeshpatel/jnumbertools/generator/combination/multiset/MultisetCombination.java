/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.combination.multiset;

import io.github.deepeshpatel.jnumbertools.builders.CombinationsBuilder;
import io.github.deepeshpatel.jnumbertools.datastructure.FreqVector;
import io.github.deepeshpatel.jnumbertools.datastructure.FrequencyMap;
import io.github.deepeshpatel.jnumbertools.generator.base.Util;

import java.util.*;

/**
 * Generates multiset combinations of size r from a multiset of n distinct elements with specified multiplicities.
 * <p>
 * A multiset combination selects r items from a multiset (e.g., {A:2, B:1}), where each element can be selected
 * up to its multiplicity, and order does not matter. The total number of combinations is determined by the
 * multichoose formula, constrained by element frequencies. Combinations are output as frequency maps (e.g.,
 * {A:1, B:2}) and generated in lexicographical order based on element indices.
 * </p>
 *
 * @param <T> the type of elements in the combinations
 * @author Deepesh Patel
 */
public final class MultisetCombination<T> extends AbstractMultisetCombination<T> {

    /**
     * Constructs a generator for multiset combinations.
     *
     * <p>
     * <strong>Note:</strong> This constructor is intended for internal use only.
     * Instances should be created via
     * {@link CombinationsBuilder#multiset(LinkedHashMap, int)}.
     * All parameter validation (null check, non-negative frequencies, zero-frequency filtering, r ≥ 0)
     * is handled by the builder.
     * </p>
     *
     * @param map a {@code LinkedHashMap} of elements and their frequencies (assumes zero frequencies filtered)
     * @param r the size of each combination (assumed r ≥ 0)
     */
    MultisetCombination(LinkedHashMap<T, Integer> map, int r) {
        super(map, r);
    }

    /**
     * Returns an iterator over multiset combinations in lexicographical order.
     * <p>
     * A multiset combination selects r items from a multiset with specified frequencies.
     * The iterator handles all mathematical edge cases:
     * <ul>
     *   <li>r = 0 → returns one empty map [{}] (⁰C₀ = 1)</li>
     *   <li>Empty multiset or r > total available → returns empty iterator</li>
     *   <li>Normal case (0 &lt; r ≤ total) → generates all valid combinations</li>
     * </ul>
     *
     * @return an iterator over frequency maps representing multiset combinations;
     *         returns {@link Util#emptyMapIterator()} for r = 0;
     *         returns empty iterator when no combinations are possible
     */
    @Override
    public Iterator<Map<T, Integer>> iterator() {
        // Case 1: r = 0 → one empty combination
        if (r == 0) {
            return Util.emptyMapIterator();
        }

        // Case 2: No elements available
        if (options.length == 0) {
            return Collections.emptyIterator();
        }

        int totalAvailable = Arrays.stream(frequencies).sum();

        // Case 3: r exceeds total available
        if (r > totalAvailable) {
            return Collections.emptyIterator();
        }

        // Case 4: Normal case - use appropriate iterator based on size
        return (r < crossoverThreshold(options.length))
                ? new ArrayIterator()
                : new FreqVectorIterator();

        //return (r < CROSSOVER_THRESHOLD) ? new ArrayIterator() : new FreqVectorIterator();
    }

    private static int crossoverThreshold(int n) {
        if (n <= 10)  return 150;   // few types: FreqVector pulls ahead early
        if (n < 128)  return 250;   // cumulative path in FreqVector
        return 450;                 // Fenwick path; Array stays competitive longer
    }

    /**
     * Iterator for generating multiset combinations using an array-based approach.
     * <p>
     * Preferred when {@code r} is below the n-dependent crossover (see
     * {@link #crossoverThreshold(int)}). Generates combinations by incrementing an
     * {@code int[r]} of indices lexicographically, respecting element multiplicities.
     * </p>
     */
    public class ArrayIterator implements Iterator<Map<T, Integer>> {
        private int[] indices;

        /** Creates an iterator positioned before the first multiset combination. */
        public ArrayIterator() {
            indices = new int[r];
            indices[0] = -1;
            indices = nextMultisetCombination(indices);
        }

        /**
         * Checks if more combinations are available.
         *
         * @return true if further combinations exist, false otherwise
         */
        @Override
        public boolean hasNext() {
            return indices.length != 0;
        }

        /**
         * Returns the next multiset combination as a frequency map.
         *
         * @return a map of elements to their frequencies in the combination
         * @throws NoSuchElementException if no further combinations are available
         */
        @Override
        public Map<T, Integer> next() {
            if (!hasNext()) throw new NoSuchElementException();
            // Build the result before advancing: the indices are advanced in place.
            Map<T, Integer> result = createFrequencyMap(indices);
            indices = nextMultisetCombination(indices);
            return result;
        }

        /**
         * Computes the next multiset combination in lexicographical order, in place.
         * <p>
         * Given the current combination of indices [a₀, a₁, ..., aᵣ₋₁], this method finds the
         * rightmost index i, where aᵢ can be incremented (aᵢ < n-1) while respecting element
         * multiplicities, increments it, and fills subsequent positions with valid indices.
         * Returns an empty array if no further combination exists (the contents of {@code a} are then
         * meaningless, which is fine because the iteration is over).
         *
         * @param a the current combination of indices, updated in place
         * @return {@code a}, now holding the next combination, or an empty array if none exists
         */
        private int[] nextMultisetCombination(int[] a) {
            int[] next = a;
            int maxSupportedValue = options.length - 1;

            int i = next.length - 1;
            while (i >= 0 && next[i] == maxSupportedValue) i--;
            if (i == -1) return new int[]{};

            if (next[0] == -1) i = 0;

            int fillValue = next[i] + 1;
            int k = i;

            while (k < next.length) {
                if (fillValue >= options.length) {
                    if (i == 0) return new int[]{};
                    i--;
                    while (i >= 0 && next[i] == maxSupportedValue) i--;
                    if (i < 0) return new int[]{};
                    fillValue = next[i] + 1;
                    k = i;
                }

                int availableFillValueCount = options[fillValue].getValue();
                while (availableFillValueCount > 0 && k < next.length) {
                    next[k] = fillValue;
                    availableFillValueCount--;
                    k++;
                }
                if (k < next.length && availableFillValueCount == 0) fillValue++;
            }

            return next;
        }

        /**
         * Creates a frequency map from a sorted array of indices.
         * <p>
         * Converts the array of indices into a map where each key is an element from the multiset
         * and its value is the frequency of that element in the combination, preserving the order
         * of options.
         *
         * @param sortedArray the sorted array of indices
         * @return a map of elements to their frequencies
         */
        public Map<T, Integer> createFrequencyMap(int[] sortedArray) {
            int distinct = 0;
            for (int i = 0; i < sortedArray.length; i++) {
                if (i == 0 || sortedArray[i] != sortedArray[i - 1]) distinct++;
            }

            Object[] keys = new Object[distinct];
            int[] counts = new int[distinct];
            int d = -1;
            for (int i = 0; i < sortedArray.length; i++) {
                if (i == 0 || sortedArray[i] != sortedArray[i - 1]) keys[++d] = options[sortedArray[i]].getKey();
                counts[d]++;
            }

            // Fresh arrays per result, so they can be handed over to the immutable map without copying.
            return FrequencyMap.wrap(keys, counts);
        }
    }

    /**
     * Iterator for generating multiset combinations using a frequency vector approach.
     * <p>
     * Preferred when {@code r} is at or above the n-dependent crossover (see
     * {@link #crossoverThreshold(int)}). Generates combinations by manipulating a
     * {@link io.github.deepeshpatel.jnumbertools.datastructure.FreqVector}, which keeps
     * state size proportional to the number of distinct types rather than {@code r}.
     * </p>
     */
    public class FreqVectorIterator implements Iterator<Map<T, Integer>> {
        private FreqVector indices;

        /** Creates an iterator positioned before the first frequency-vector combination. */
        public FreqVectorIterator() {
            indices = nextMultisetCombination(new FreqVector(r, options.length));
        }

        /**
         * Checks if more combinations are available.
         *
         * @return true if further combinations exist, false otherwise
         */
        @Override
        public boolean hasNext() {
            return indices != null;
        }

        /**
         * Returns the next multiset combination as a frequency map.
         *
         * @return a map of elements to their frequencies in the combination
         * @throws NoSuchElementException if no further combinations are available
         */
        @Override
        public Map<T, Integer> next() {
            if (!hasNext()) throw new NoSuchElementException();
            Map<T, Integer> result = mapListToMap(indices); // before advancing: the vector is changed in place
            indices = nextMultisetCombination(indices);
            return result;
        }

        /**
         * Converts a frequency vector to a frequency map.
         * <p>
         * Maps non-zero frequencies in the vector to their corresponding elements in the multiset,
         * preserving the order of options.
         *
         * @param freqVector the frequency vector
         * @return a map of elements to their frequencies
         */
        private Map<T, Integer> mapListToMap(FreqVector freqVector) {
            int[] freq = freqVector.frequencies;
            int distinct = 0;
            for (int i = 0; i < options.length; i++) {
                if (freq[i] != 0) distinct++;
            }

            Object[] keys = new Object[distinct];
            int[] counts = new int[distinct];
            for (int i = 0, d = 0; i < options.length; i++) {
                if (freq[i] != 0) {
                    keys[d] = options[i].getKey();
                    counts[d++] = freq[i];
                }
            }
            // Fresh arrays per result, so they can be handed over to the immutable map without copying.
            return FrequencyMap.wrap(keys, counts);
        }

        /**
         * Computes the next multiset combination in lexicographical order.
         * <p>
         * Given the current frequency vector, this method finds the rightmost index i, where the
         * frequency can be incremented (respecting element multiplicities), adjusts the vector,
         * and fills subsequent positions with valid frequencies. Returns null if no further
         * combination exists.
         *
         * @param current the current frequency vector
         * @return the next frequency vector, or null if none exists
         */
        private FreqVector nextMultisetCombination(FreqVector current) {
            int maxSupportedValue = options.length - 1;

            int i = current.size() - 1;
            while (i >= 0 && current.findValueAtIndex(i) == maxSupportedValue) i--;
            if (i < 0) return null;

            int initialValue = current.findValueAtIndex(0);
            if (initialValue == -1) {
                int k = 0;
                int fillValue = 0;
                while (k < current.size() && fillValue < options.length) {
                    int availableFillValueCount = options[fillValue].getValue();
                    while (availableFillValueCount > 0 && k < current.size()) {
                        current.set(k, fillValue);
                        availableFillValueCount--;
                        k++;
                    }
                    fillValue++;
                }
                return k == current.size() ? current : null;
            }

            int fillValue = current.findValueAtIndex(i) + 1;
            int k = i;

            while (k < current.size()) {
                if (fillValue >= options.length) {
                    if (i == 0) return null;
                    i--;
                    while (i >= 0 && current.findValueAtIndex(i) == maxSupportedValue) i--;
                    if (i < 0) return null;
                    fillValue = current.findValueAtIndex(i) + 1;
                    k = i;
                }

                int availableFillValueCount = options[fillValue].getValue();
                while (availableFillValueCount > 0 && k < current.size()) {
                    current.set(k, fillValue);
                    availableFillValueCount--;
                    k++;
                }
                if (k < current.size() && availableFillValueCount == 0) fillValue++;
            }

            return current;
        }
    }
}
