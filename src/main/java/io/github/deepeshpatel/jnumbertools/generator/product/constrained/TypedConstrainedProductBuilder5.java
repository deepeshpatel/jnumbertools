/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.constrained;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream5;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed constrained-product builder over five dimensions.
 *
 * <p>Five is the arity cap for the typed entry points (matching the existing typed Lambda Engine
 * predicates, {@code Predicate3}-{@code Predicate5}); use {@code andDistinct}/{@code andMultiSelect}/
 * {@code andInRange} to add a sixth dimension by dropping to the untyped
 * {@link ConstrainedProductBuilder} chain.</p>
 *
 * @param <A> element type of the first dimension's combinations
 * @param <B> element type of the second dimension's combinations
 * @param <C> element type of the third dimension's combinations
 * @param <D> element type of the fourth dimension's combinations
 * @param <E> element type of the fifth dimension's combinations
 * @author Deepesh Patel
 * @see TypedConstrainedProductBuilder1
 */
public final class TypedConstrainedProductBuilder5<A, B, C, D, E> {

    private final ConstrainedProductBuilder delegate;

    TypedConstrainedProductBuilder5(ConstrainedProductBuilder delegate) {
        this.delegate = delegate;
    }

    /** Adds a sixth (or later) dimension; beyond five dimensions, results are no longer typed. */
    public ConstrainedProductBuilder andDistinct(int quantity, List<?> elements) {
        return delegate.andDistinct(quantity, elements);
    }

    /** Adds a sixth (or later) dimension; beyond five dimensions, results are no longer typed. */
    public ConstrainedProductBuilder andMultiSelect(int quantity, List<?> elements) {
        return delegate.andMultiSelect(quantity, elements);
    }

    /** Adds a sixth (or later) dimension; beyond five dimensions, results are no longer typed. */
    public ConstrainedProductBuilder andInRange(int from, int to, List<?> elements) {
        return delegate.andInRange(from, to, elements);
    }

    /** Drops to the untyped {@link ConstrainedProductBuilder}. */
    public ConstrainedProductBuilder toUntyped() {
        return delegate;
    }

    public TypedStream5<List<A>, List<B>, List<C>, List<D>, List<E>> lexOrder() {
        return new TypedStream5<>(delegate.lexOrder());
    }

    public TypedStream5<List<A>, List<B>, List<C>, List<D>, List<E>> lexOrderMth(long m, long start) {
        return new TypedStream5<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream5<List<A>, List<B>, List<C>, List<D>, List<E>> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream5<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream5<List<A>, List<B>, List<C>, List<D>, List<E>> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream5<>(delegate.byRanks(ranks));
    }

    public TypedStream5<List<A>, List<B>, List<C>, List<D>, List<E>> choice(int sampleSize, Random random) {
        return new TypedStream5<>(delegate.choice(sampleSize, random));
    }

    public TypedStream5<List<A>, List<B>, List<C>, List<D>, List<E>> sample(int sampleSize, Random random) {
        return new TypedStream5<>(delegate.sample(sampleSize, random));
    }

    public BigInteger count() {
        return delegate.count();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }
}
