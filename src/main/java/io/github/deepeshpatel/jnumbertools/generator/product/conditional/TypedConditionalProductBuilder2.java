/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream2;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed conditional-product builder over two dimensions.
 *
 * @param <A> type of the first dimension's values
 * @param <B> type of the second dimension's values
 * @author Deepesh Patel
 * @see TypedConditionalProductBuilder1
 */
public final class TypedConditionalProductBuilder2<A, B> {

    private final ConditionalProductBuilder delegate;
    private final List<A> d1;
    private final List<B> d2;

    TypedConditionalProductBuilder2(ConditionalProductBuilder delegate, List<A> d1, List<B> d2) {
        this.delegate = delegate;
        this.d1 = d1;
        this.d2 = d2;
    }

    /** Appends a dimension. */
    public <C> TypedConditionalProductBuilder3<A, B, C> and(List<C> dimension) {
        return new TypedConditionalProductBuilder3<>(delegate.and(dimension), d1, d2, dimension);
    }

    /** Starts a pairwise rule: {@code when(dim).is(x).then(dim2).isOneOf(y, z)}. */
    public TypedWhenDimension<TypedConditionalProductBuilder2<A, B>> when(List<?> dimension) {
        return new TypedWhenDimension<>(delegate.when(dimension),
                next -> new TypedConditionalProductBuilder2<>(next, d1, d2));
    }

    /** Switches to the typed Lambda Engine builder over both dimensions. */
    public LambdaConditionalProductBuilder.Typed2<A, B> withLambda() {
        return delegate.withLambda(d1, d2);
    }

    /** Drops to the untyped {@link ConditionalProductBuilder}, e.g. to add a sixth or later dimension. */
    public ConditionalProductBuilder toUntyped() {
        return delegate;
    }

    /** Returns the valid tuples, with no guarantee about their order. */
    public TypedStream2<A, B> anyOrder() { return new TypedStream2<>(delegate.anyOrder()); }

    /** Returns the exact number of valid tuples. */
    public BigInteger count() { return delegate.count(); }

    /** Returns valid tuples in lexicographic order. */
    public TypedStream2<A, B> lexOrder() { return new TypedStream2<>(delegate.lexOrder()); }

    /** Returns valid tuples in lexicographic order using the requested strategy. */
    public TypedStream2<A, B> lexOrder(LexOrderStrategy strategy) {
        return new TypedStream2<>(delegate.lexOrder(strategy));
    }

    /** Returns valid tuples in lexicographic order using the adaptive strategy policy. */
    public TypedStream2<A, B> lexOrder(LexOrderStrategy strategy, long estimatedLimit) {
        return new TypedStream2<>(delegate.lexOrder(strategy, estimatedLimit));
    }

    /** Returns every m-th valid tuple in lexicographic rank order. */
    public TypedStream2<A, B> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream2<>(delegate.lexOrderMth(m, start));
    }

    /** Resolves the supplied valid-tuple ranks lazily. */
    public TypedStream2<A, B> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream2<>(delegate.byRanks(ranks));
    }

    /** Uniform random choice with replacement. */
    public TypedStream2<A, B> choice(int sampleSize, Random random) {
        return new TypedStream2<>(delegate.choice(sampleSize, random));
    }

    /** Uniform random sampling without replacement. */
    public TypedStream2<A, B> sample(int sampleSize, Random random) {
        return new TypedStream2<>(delegate.sample(sampleSize, random));
    }

    /** Returns whether no tuple is valid. */
    public boolean isEmpty() { return delegate.isEmpty(); }
}
