/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.simple;

import io.github.deepeshpatel.jnumbertools.generator.base.TypedStreamableIterable;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;

/**
 * Typed facade over a simple Cartesian-product builder.
 *
 * @param <T> the generated value: a scalar for one dimension, or a typed tuple for multiple dimensions
 */
public final class TypedSimpleProductBuilder<T> {
    private final SimpleProductBuilder delegate;
    private final Function<List<Object>, T> mapper;

    /** Creates a typed facade over a simple Cartesian-product builder.
     * @param delegate underlying simple-product builder
     * @param mapper converts each generated tuple to its typed result
     * @throws NullPointerException if delegate or mapper is null
     */
    public TypedSimpleProductBuilder(SimpleProductBuilder delegate, Function<List<Object>, T> mapper) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
    }

    /**
     * Returns the underlying list-based builder, producing {@code List<Object>} values
     * instead of the typed scalar or tuple facade.
     *
     * @return the untyped simple-product builder
     */
    public SimpleProductBuilder toUntyped() {
        return delegate;
    }

    /** Generates product values in lexicographic order.
     * @return typed product values in lexicographic order
     */
    public TypedStreamableIterable<T> lexOrder() {
        return TypedStreamableIterable.map(delegate.lexOrder(), mapper);
    }

    /**
     * Generates every {@code m}-th product value in lexicographic rank order.
     * @param m positive interval between selected ranks
     * @param start zero-based starting product rank
     * @return typed product values at the selected ranks
     */
    public TypedStreamableIterable<T> lexOrderMth(BigInteger m, BigInteger start) {
        return TypedStreamableIterable.map(delegate.lexOrderMth(m, start), mapper);
    }

    /**
     * Convenience overload accepting {@code long} values.
     * @param m positive interval between selected ranks
     * @param start zero-based starting product rank
     * @return typed product values at the selected ranks
     */
    public TypedStreamableIterable<T> lexOrderMth(long m, long start) {
        return TypedStreamableIterable.map(delegate.lexOrderMth(m, start), mapper);
    }

    /** Generates product values at the supplied zero-based ranks.
     * @param ranks requested zero-based ranks
     * @return typed product values at those ranks
     */
    public TypedStreamableIterable<T> byRanks(Iterable<BigInteger> ranks) {
        return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
    }

    /** Convenience overload accepting {@code long} ranks.
     * @param ranks requested zero-based ranks
     * @return typed product values at those ranks
     */
    public TypedStreamableIterable<T> byRanks(long... ranks) {
        return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
    }

    /** Generates product values at ranks represented by decimal strings.
     * @param ranks decimal representations of zero-based ranks
     * @return typed product values at those ranks
     */
    public TypedStreamableIterable<T> byRanks(List<String> ranks) {
        return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
    }

    /** Convenience overload accepting decimal rank strings.
     * @param ranks decimal representations of zero-based ranks
     * @return typed product values at those ranks
     */
    public TypedStreamableIterable<T> byRanks(String... ranks) {
        return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
    }

    /**
     * Selects product values uniformly at random, with replacement.
     * @param sampleSize number of selections
     * @param random source of randomness
     * @return randomly selected typed product values
     */
    public TypedStreamableIterable<T> choice(int sampleSize, Random random) {
        return TypedStreamableIterable.map(delegate.choice(sampleSize, random), mapper);
    }

    /**
     * Selects product values uniformly at random, without replacement.
     * @param sampleSize number of distinct selections
     * @param random source of randomness
     * @return randomly selected typed product values
     */
    public TypedStreamableIterable<T> sample(int sampleSize, Random random) {
        return TypedStreamableIterable.map(delegate.sample(sampleSize, random), mapper);
    }

    /** Returns the exact number of product values.
     * @return exact product cardinality
     */
    public BigInteger count() { return delegate.count(); }

    /** Checks whether the Cartesian product contains no values.
     * @return {@code true} if the product is empty
     */
    public boolean isEmpty() { return delegate.isEmpty(); }
}
