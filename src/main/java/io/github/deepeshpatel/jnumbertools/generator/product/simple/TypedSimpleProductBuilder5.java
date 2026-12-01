/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.simple;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream5;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed simple-product builder over five dimensions.
 *
 * <p>Five is the arity cap for the typed entry points (matching the existing typed Lambda Engine
 * predicates, {@code Predicate3}-{@code Predicate5}); use {@link #and(List)} to add a sixth dimension by
 * dropping to the untyped {@link SimpleProductBuilder} chain.</p>
 *
 * @param <A> type of the first dimension's values
 * @param <B> type of the second dimension's values
 * @param <C> type of the third dimension's values
 * @param <D> type of the fourth dimension's values
 * @param <E> type of the fifth dimension's values
 * @author Deepesh Patel
 * @see TypedSimpleProductBuilder1
 */
public final class TypedSimpleProductBuilder5<A, B, C, D, E> {

    private final SimpleProductBuilder delegate;

    TypedSimpleProductBuilder5(SimpleProductBuilder delegate) {
        this.delegate = delegate;
    }

    /** Adds a sixth (or later) dimension; beyond five dimensions, results are no longer typed. */
    public SimpleProductBuilder and(List<?> dimension) {
        return delegate.and(dimension);
    }

    /** Drops to the untyped {@link SimpleProductBuilder}. */
    public SimpleProductBuilder toUntyped() {
        return delegate;
    }

    public TypedStream5<A, B, C, D, E> lexOrder() {
        return new TypedStream5<>(delegate.lexOrder());
    }

    public TypedStream5<A, B, C, D, E> lexOrderMth(long m, long start) {
        return new TypedStream5<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream5<A, B, C, D, E> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream5<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream5<A, B, C, D, E> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream5<>(delegate.byRanks(ranks));
    }

    public TypedStream5<A, B, C, D, E> choice(int sampleSize, Random random) {
        return new TypedStream5<>(delegate.choice(sampleSize, random));
    }

    public TypedStream5<A, B, C, D, E> sample(int sampleSize, Random random) {
        return new TypedStream5<>(delegate.sample(sampleSize, random));
    }

    public BigInteger count() {
        return delegate.count();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }
}
