/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream4;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed conditional-product builder over four dimensions.
 *
 * @param <A> type of the first dimension's values
 * @param <B> type of the second dimension's values
 * @param <C> type of the third dimension's values
 * @param <D> type of the fourth dimension's values
 * @author Deepesh Patel
 * @see TypedConditionalProductBuilder1
 */
public final class TypedConditionalProductBuilder4<A, B, C, D> {

    private final ConditionalProductBuilder delegate;
    private final List<A> d1;
    private final List<B> d2;
    private final List<C> d3;
    private final List<D> d4;

    TypedConditionalProductBuilder4(ConditionalProductBuilder delegate, List<A> d1, List<B> d2, List<C> d3, List<D> d4) {
        this.delegate = delegate;
        this.d1 = d1;
        this.d2 = d2;
        this.d3 = d3;
        this.d4 = d4;
    }

    /** Appends a dimension. */
    public <E> TypedConditionalProductBuilder5<A, B, C, D, E> and(List<E> dimension) {
        return new TypedConditionalProductBuilder5<>(delegate.and(dimension), d1, d2, d3, d4, dimension);
    }

    /** Starts a pairwise rule: {@code when(dim).is(x).then(dim2).isOneOf(y, z)}. */
    public TypedWhenDimension<TypedConditionalProductBuilder4<A, B, C, D>> when(List<?> dimension) {
        return new TypedWhenDimension<>(delegate.when(dimension),
                next -> new TypedConditionalProductBuilder4<>(next, d1, d2, d3, d4));
    }

    /** Switches to the typed Lambda Engine builder over all four dimensions. */
    public LambdaConditionalProductBuilder.Typed4<A, B, C, D> withLambda() {
        return delegate.withLambda(d1, d2, d3, d4);
    }

    /** Drops to the untyped {@link ConditionalProductBuilder}, e.g. to add a sixth or later dimension. */
    public ConditionalProductBuilder toUntyped() {
        return delegate;
    }

    /** Returns the valid tuples, with no guarantee about their order. */
    public TypedStream4<A, B, C, D> anyOrder() { return new TypedStream4<>(delegate.anyOrder()); }

    /** Returns the exact number of valid tuples. */
    public BigInteger count() { return delegate.count(); }

    /** Returns valid tuples in lexicographic order. */
    public TypedStream4<A, B, C, D> lexOrder() { return new TypedStream4<>(delegate.lexOrder()); }

    /** Returns valid tuples in lexicographic order using the requested strategy. */
    public TypedStream4<A, B, C, D> lexOrder(LexOrderStrategy strategy) {
        return new TypedStream4<>(delegate.lexOrder(strategy));
    }

    /** Returns valid tuples in lexicographic order using the adaptive strategy policy. */
    public TypedStream4<A, B, C, D> lexOrder(LexOrderStrategy strategy, long estimatedLimit) {
        return new TypedStream4<>(delegate.lexOrder(strategy, estimatedLimit));
    }

    /** Returns every m-th valid tuple in lexicographic rank order. */
    public TypedStream4<A, B, C, D> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream4<>(delegate.lexOrderMth(m, start));
    }

    /** Resolves the supplied valid-tuple ranks lazily. */
    public TypedStream4<A, B, C, D> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream4<>(delegate.byRanks(ranks));
    }

    /** Uniform random choice with replacement. */
    public TypedStream4<A, B, C, D> choice(int sampleSize, Random random) {
        return new TypedStream4<>(delegate.choice(sampleSize, random));
    }

    /** Uniform random sampling without replacement. */
    public TypedStream4<A, B, C, D> sample(int sampleSize, Random random) {
        return new TypedStream4<>(delegate.sample(sampleSize, random));
    }

    /** Returns whether no tuple is valid. */
    public boolean isEmpty() { return delegate.isEmpty(); }
}
