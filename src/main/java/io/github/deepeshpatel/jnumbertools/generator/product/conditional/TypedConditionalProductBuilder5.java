/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream5;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed conditional-product builder over five dimensions.
 *
 * <p>Five is the arity cap for the typed entry points (matching the existing typed Lambda Engine
 * predicates, {@code Predicate3}-{@code Predicate5}); use {@link #and(List)} to add a sixth dimension by
 * dropping to the untyped {@link ConditionalProductBuilder} chain. The pairwise rule DSL itself has no such
 * cap; only {@link #withLambda()} and the typed result do.</p>
 *
 * @param <A> type of the first dimension's values
 * @param <B> type of the second dimension's values
 * @param <C> type of the third dimension's values
 * @param <D> type of the fourth dimension's values
 * @param <E> type of the fifth dimension's values
 * @author Deepesh Patel
 * @see TypedConditionalProductBuilder1
 */
public final class TypedConditionalProductBuilder5<A, B, C, D, E> {

    private final ConditionalProductBuilder delegate;
    private final List<A> d1;
    private final List<B> d2;
    private final List<C> d3;
    private final List<D> d4;
    private final List<E> d5;

    TypedConditionalProductBuilder5(
            ConditionalProductBuilder delegate, List<A> d1, List<B> d2, List<C> d3, List<D> d4, List<E> d5) {
        this.delegate = delegate;
        this.d1 = d1;
        this.d2 = d2;
        this.d3 = d3;
        this.d4 = d4;
        this.d5 = d5;
    }

    /** Adds a sixth (or later) dimension; beyond five dimensions, results are no longer typed. */
    public ConditionalProductBuilder and(List<?> dimension) {
        return delegate.and(dimension);
    }

    /** Starts a pairwise rule: {@code when(dim).is(x).then(dim2).isOneOf(y, z)}. */
    public TypedWhenDimension<TypedConditionalProductBuilder5<A, B, C, D, E>> when(List<?> dimension) {
        return new TypedWhenDimension<>(delegate.when(dimension),
                next -> new TypedConditionalProductBuilder5<>(next, d1, d2, d3, d4, d5));
    }

    /** Switches to the typed Lambda Engine builder over all five dimensions. */
    public LambdaConditionalProductBuilder.Typed5<A, B, C, D, E> withLambda() {
        return delegate.withLambda(d1, d2, d3, d4, d5);
    }

    /** Drops to the untyped {@link ConditionalProductBuilder}. */
    public ConditionalProductBuilder toUntyped() {
        return delegate;
    }

    /** Returns the valid tuples, with no guarantee about their order. */
    public TypedStream5<A, B, C, D, E> anyOrder() { return new TypedStream5<>(delegate.anyOrder()); }

    /** Returns the exact number of valid tuples. */
    public BigInteger count() { return delegate.count(); }

    /** Returns valid tuples in lexicographic order. */
    public TypedStream5<A, B, C, D, E> lexOrder() { return new TypedStream5<>(delegate.lexOrder()); }

    /** Returns valid tuples in lexicographic order using the requested strategy. */
    public TypedStream5<A, B, C, D, E> lexOrder(LexOrderStrategy strategy) {
        return new TypedStream5<>(delegate.lexOrder(strategy));
    }

    /** Returns valid tuples in lexicographic order using the adaptive strategy policy. */
    public TypedStream5<A, B, C, D, E> lexOrder(LexOrderStrategy strategy, long estimatedLimit) {
        return new TypedStream5<>(delegate.lexOrder(strategy, estimatedLimit));
    }

    /** Returns every m-th valid tuple in lexicographic rank order. */
    public TypedStream5<A, B, C, D, E> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream5<>(delegate.lexOrderMth(m, start));
    }

    /** Resolves the supplied valid-tuple ranks lazily. */
    public TypedStream5<A, B, C, D, E> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream5<>(delegate.byRanks(ranks));
    }

    /** Uniform random choice with replacement. */
    public TypedStream5<A, B, C, D, E> choice(int sampleSize, Random random) {
        return new TypedStream5<>(delegate.choice(sampleSize, random));
    }

    /** Uniform random sampling without replacement. */
    public TypedStream5<A, B, C, D, E> sample(int sampleSize, Random random) {
        return new TypedStream5<>(delegate.sample(sampleSize, random));
    }

    /** Returns whether no tuple is valid. */
    public boolean isEmpty() { return delegate.isEmpty(); }
}
