/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.builders;

import io.github.deepeshpatel.jnumbertools.datastructure.Calculator;
import io.github.deepeshpatel.jnumbertools.generator.base.Util;
import io.github.deepeshpatel.jnumbertools.generator.permutation.derangement.DerangementBuilder;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Factory for generating <strong>derangements</strong> — permutations in which
 * no element ends up in its original position.
 *
 * <p>
 * A derangement of {@code n} distinct elements exists in {@code D_n = !n}
 * arrangements (the subfactorial). This class is the user-facing entry point
 * to the derangement generator, mirroring the role of {@link PermutationsBuilder} and
 * {@link CombinationsBuilder} for their respective combinatorial families.
 * </p>
 *
 * <h2>Usage</h2>
 * <pre>
 * import io.github.deepeshpatel.jnumbertools.entrypoint.Derangement;
 *
 * // All derangements of [0, 1, 2, 3] in lexicographical order
 * Derangement.of(4)
 *    .lexOrder()
 *    .forEach(System.out::println);
 *
 * // All derangements of {A, B, C, D}
 * Derangement.of("A", "B", "C", "D")
 *    .lexOrder()
 *    .forEach(System.out::println);
 *
 * // Every 3rd derangement starting from rank 1
 * Derangement.of(5)
 *    .lexOrderMth(3, 1)
 *    .forEach(System.out::println);
 *
 * // 5 random derangements without replacement
 * Derangement.of("A", "B", "C", "D", "E")
 *    .sample(5, new java.util.Random())
 *    .forEach(System.out::println);
 * </pre>
 *
 * <h2>Performance</h2>
 * <p>
 * {@link DerangementBuilder#lexOrder()} is backed by the incremental
 * {@link io.github.deepeshpatel.jnumbertools.numbersystem.derangadic.Derangadic#next()
 * Derangadic.next()} successor engine.
 * </p>
 *
 * <p>This class is immutable and thread-safe. All factory methods return new
 * builder instances.</p>
 *
 * @see PermutationsBuilder
 * @see CombinationsBuilder
 * @see io.github.deepeshpatel.jnumbertools.numbersystem.derangadic.Derangadic
 * @author Deepesh Patel &amp; Aditya Patel
 */
public final class DerangementsBuilder {

    private final Calculator calculator;

    /** Constructs a {@code DerangementsBuilder} with a fresh {@link Calculator}. */
    public DerangementsBuilder() {
        this(new Calculator());
    }

    /**
     * Constructs a {@code DerangementsBuilder} with the supplied
     * {@link Calculator}. Reuse a single {@code Calculator} across the
     * different facade entry points to share memoization.
     *
     * @param calculator calculator to use for combinatorial counts
     */
    public DerangementsBuilder(Calculator calculator) {
        this.calculator = calculator;
    }

    /**
     * Creates a builder for derangements of {@code {0, 1, …, n-1}}.
     *
     * @param n the number of elements ({@code n ≥ 0})
     * @return a {@link DerangementBuilder} over the integer range
     * @throws IllegalArgumentException if {@code n < 0}
     */
    public DerangementBuilder<Integer> of(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be ≥ 0 for derangement generation");
        }
        return of(IntStream.range(0, n).boxed().toList());
    }

    /**
     * Creates a builder for derangements of the given list.
     *
     * @param list the list of distinct elements (each treated as unique by position)
     * @param <T>  the element type
     * @return a {@link DerangementBuilder} over {@code list}
     * @throws NullPointerException if {@code list} is {@code null}
     */
    public <T> DerangementBuilder<T> of(List<T> list) {
        Util.validateInput(list);
        return new DerangementBuilder<>(calculator, list);
    }

    /**
     * Creates a builder for derangements of the given varargs.
     * <p>
     * <b>Overload caution:</b> a single {@code int}, {@code short}, {@code byte} or {@code char} argument
     * (or its boxed type) binds to {@link #of(int)} instead of this varargs method, so it is read as a
     * size and not as an element. To use such a value as an element, pass {@code of(List.of(x))} or an
     * explicit array such as {@code new Integer[]{x}}.
     * </p>
     *
     * @param array the elements to derange
     * @param <T>   the element type
     * @return a {@link DerangementBuilder} over {@code array}
     */
    @SafeVarargs
    public final <T> DerangementBuilder<T> of(T... array) {
        return of(List.of(array));
    }
}

