/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream3;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed conditional-product builder over three dimensions.
 *
 * @param <A> type of the first dimension's values
 * @param <B> type of the second dimension's values
 * @param <C> type of the third dimension's values
 * @author Deepesh Patel
 * @see TypedConditionalProductBuilder1
 */
public final class TypedConditionalProductBuilder3<A, B, C> {

    private final ConditionalProductBuilder delegate;
    private final List<A> d1;
    private final List<B> d2;
    private final List<C> d3;

    TypedConditionalProductBuilder3(ConditionalProductBuilder delegate, List<A> d1, List<B> d2, List<C> d3) {
        this.delegate = delegate;
        this.d1 = d1;
        this.d2 = d2;
        this.d3 = d3;
    }

    /** Appends a dimension. */
    public <D> TypedConditionalProductBuilder4<A, B, C, D> and(List<D> dimension) {
        return new TypedConditionalProductBuilder4<>(delegate.and(dimension), d1, d2, d3, dimension);
    }

    /** Starts a pairwise rule: {@code when(dim).is(x).then(dim2).isOneOf(y, z)}. */
    public TypedWhenDimension<TypedConditionalProductBuilder3<A, B, C>> when(List<?> dimension) {
        return new TypedWhenDimension<>(delegate.when(dimension),
                next -> new TypedConditionalProductBuilder3<>(next, d1, d2, d3));
    }

    /** Switches to the typed Lambda Engine builder over all three dimensions. */
    public LambdaConditionalProductBuilder.Typed3<A, B, C> withLambda() {
        return delegate.withLambda(d1, d2, d3);
    }

    /** Drops to the untyped {@link ConditionalProductBuilder}, e.g. to add a sixth or later dimension. */
    public ConditionalProductBuilder toUntyped() {
        return delegate;
    }

    /** Returns the valid tuples, with no guarantee about their order. */
    public TypedStream3<A, B, C> anyOrder() { return new TypedStream3<>(delegate.anyOrder()); }

    /** Returns the exact number of valid tuples. */
    public BigInteger count() { return delegate.count(); }

    /** Returns valid tuples in lexicographic order. */
    public TypedStream3<A, B, C> lexOrder() { return new TypedStream3<>(delegate.lexOrder()); }

    /** Returns valid tuples in lexicographic order using the requested strategy. */
    public TypedStream3<A, B, C> lexOrder(LexOrderStrategy strategy) {
        return new TypedStream3<>(delegate.lexOrder(strategy));
    }

    /** Returns valid tuples in lexicographic order using the adaptive strategy policy. */
    public TypedStream3<A, B, C> lexOrder(LexOrderStrategy strategy, long estimatedLimit) {
        return new TypedStream3<>(delegate.lexOrder(strategy, estimatedLimit));
    }

    /** Returns every m-th valid tuple in lexicographic rank order. */
    public TypedStream3<A, B, C> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream3<>(delegate.lexOrderMth(m, start));
    }

    /** Resolves the supplied valid-tuple ranks lazily. */
    public TypedStream3<A, B, C> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream3<>(delegate.byRanks(ranks));
    }

    /** Uniform random choice with replacement. */
    public TypedStream3<A, B, C> choice(int sampleSize, Random random) {
        return new TypedStream3<>(delegate.choice(sampleSize, random));
    }

    /** Uniform random sampling without replacement. */
    public TypedStream3<A, B, C> sample(int sampleSize, Random random) {
        return new TypedStream3<>(delegate.sample(sampleSize, random));
    }

    /** Returns whether no tuple is valid. */
    public boolean isEmpty() { return delegate.isEmpty(); }
}
