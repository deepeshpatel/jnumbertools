/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.combination.multiset;

import io.github.deepeshpatel.jnumbertools.builders.CombinationsBuilder;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Abstract base class for generating multiset combinations as frequency maps.
 * <p>
 * A multiset combination selects r items from a multiset of n distinct elements with specified
 * multiplicities (e.g., {A:2, B:1}), where each element can be selected up to its multiplicity,
 * and order does not matter. The total number of combinations is determined by the multichoose
 * formula, constrained by element multiplicities. This class provides common functionality,
 * including ordering options (LEX, REVERSE_LEX, INSERTION) and multiplicity extraction.
 * Subclasses implement specific iteration strategies, producing immutable frequency maps
 * (e.g., {A:1, B:2}).
 * </p>
 *
 * @param <T> the type of elements in the combinations; must be comparable for ordering
 * @author Deepesh Patel
 */
public abstract class AbstractMultisetCombination<T> implements Iterable<Map<T, Integer>> {

    /** Distinct elements and their multiplicities, in the configured iteration order. */
    protected final Map.Entry<T, Integer>[] options;
    /** Multiplicity of each corresponding entry in {@link #options}. */
    protected final int[] frequencies;
    /** Number of elements selected in each generated combination. */
    protected final int r;

    /**
     * Constructs a base for multiset combination generators.
     *
     * <p>
     * <strong>Note:</strong> This constructor is intended for internal use only.
     * Concrete instances should be created via
     * {@link CombinationsBuilder#multiset(LinkedHashMap, int)}.
     * All parameter validation (null check, non-negative frequencies, zero-frequency filtering, r ≥ 0)
     * is handled by the builder.
     * </p>
     *
     * @param map the {@code LinkedHashMap} of elements to their multiplicities (assumes zero frequencies filtered)
     * @param r   the size of each combination (assumed r ≥ 0)
     */
    protected AbstractMultisetCombination(LinkedHashMap<T, Integer> map, int r) {
        this.options = orderOptions(map);
        this.frequencies = extractFrequencies(this.options);
        this.r = r;
    }

    /**
     * Converts the input map to an array of entries.
     *
     * @param map the map of elements to their multiplicities
     * @return an array of map entries
     */
    @SuppressWarnings("unchecked")
    private Map.Entry<T, Integer>[] orderOptions(Map<T, Integer> map) {
        return map.entrySet().toArray(Map.Entry[]::new);
    }

    /**
     * Extracts multiplicities from the options array.
     *
     * @param entries the array of map entries
     * @return an array of multiplicities
     */
    private int[] extractFrequencies(Map.Entry<T, Integer>[] entries) {
        int[] frequencies = new int[entries.length];
        for (int i = 0; i < entries.length; i++) {
            frequencies[i] = entries[i].getValue();
        }
        return frequencies;
    }

    /**
     * Returns a stream of multiset combinations.
     *
     * @return a stream of immutable frequency maps representing combinations
     */
    public Stream<Map<T, Integer>> stream() {
        return StreamSupport.stream(this.spliterator(), false);
    }

    /**
     * Returns an iterator over multiset combinations.
     * <p>
     * Subclasses implement specific iteration strategies (e.g., lexicographical order).
     * </p>
     *
     * @return an iterator of immutable frequency maps
     */
    @Override
    public abstract Iterator<Map<T, Integer>> iterator();
}
