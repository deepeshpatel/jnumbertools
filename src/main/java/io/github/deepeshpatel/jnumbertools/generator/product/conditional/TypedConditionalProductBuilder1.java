/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream1;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed conditional-product builder over one dimension.
 *
 * <p>Thin, delegating wrapper around {@link ConditionalProductBuilder} that carries the overall result's
 * tuple type. The pairwise rule DSL ({@code when(dim).is(x).then(dim2).is(y)}) is available unchanged, typed
 * only in its return to this same builder type; {@link #withLambda()} switches to the Lambda Engine's
 * {@link LambdaConditionalProductBuilder.Typed1}, whose own rule-scope typing was already supported. Use
 * {@link #and(List)} to append further dimensions, up to five typed dimensions
 * ({@link TypedConditionalProductBuilder5}); beyond that, {@link #toUntyped()} drops to the untyped
 * {@link ConditionalProductBuilder} chain.</p>
 *
 * @param <A> type of this dimension's values
 * @author Deepesh Patel
 * @see TypedConditionalProductBuilder2
 */
public final class TypedConditionalProductBuilder1<A> {

    private final ConditionalProductBuilder delegate;
    private final List<A> d1;

    /**
     * @param dimension the sole dimension; the same list instance is retained so {@link #withLambda()} can
     *                  pass it back to {@link ConditionalProductBuilder#withLambda(List)} by identity
     */
    public TypedConditionalProductBuilder1(List<A> dimension) {
        this(new ConditionalProductBuilder(dimension), dimension);
    }

    TypedConditionalProductBuilder1(ConditionalProductBuilder delegate, List<A> d1) {
        this.delegate = delegate;
        this.d1 = d1;
    }

    /** Appends a dimension. */
    public <B> TypedConditionalProductBuilder2<A, B> and(List<B> dimension) {
        return new TypedConditionalProductBuilder2<>(delegate.and(dimension), d1, dimension);
    }

    /** Starts a pairwise rule: {@code when(dim).is(x).then(dim2).isOneOf(y, z)}. */
    public TypedWhenDimension<TypedConditionalProductBuilder1<A>> when(List<?> dimension) {
        return new TypedWhenDimension<>(delegate.when(dimension), next -> new TypedConditionalProductBuilder1<>(next, d1));
    }

    /** Switches to the typed Lambda Engine builder for this dimension. */
    public LambdaConditionalProductBuilder.Typed1<A> withLambda() {
        return delegate.withLambda(d1);
    }

    /** Drops to the untyped {@link ConditionalProductBuilder}, e.g. to add a sixth or later dimension. */
    public ConditionalProductBuilder toUntyped() {
        return delegate;
    }

    /** Returns the valid values, with no guarantee about their order. */
    public TypedStream1<A> anyOrder() { return new TypedStream1<>(delegate.anyOrder()); }

    /** Returns the exact number of valid values. */
    public BigInteger count() { return delegate.count(); }

    /** Returns the valid values in lexicographic order. */
    public TypedStream1<A> lexOrder() { return new TypedStream1<>(delegate.lexOrder()); }

    /** Returns the valid values in lexicographic order using the requested strategy. */
    public TypedStream1<A> lexOrder(LexOrderStrategy strategy) {
        return new TypedStream1<>(delegate.lexOrder(strategy));
    }

    /** Returns the valid values in lexicographic order using the adaptive strategy policy. */
    public TypedStream1<A> lexOrder(LexOrderStrategy strategy, long estimatedLimit) {
        return new TypedStream1<>(delegate.lexOrder(strategy, estimatedLimit));
    }

    /** Returns every m-th valid value in lexicographic rank order. */
    public TypedStream1<A> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream1<>(delegate.lexOrderMth(m, start));
    }

    /** Resolves the supplied valid-value ranks lazily. */
    public TypedStream1<A> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream1<>(delegate.byRanks(ranks));
    }

    /** Uniform random choice with replacement. */
    public TypedStream1<A> choice(int sampleSize, Random random) {
        return new TypedStream1<>(delegate.choice(sampleSize, random));
    }

    /** Uniform random sampling without replacement. */
    public TypedStream1<A> sample(int sampleSize, Random random) {
        return new TypedStream1<>(delegate.sample(sampleSize, random));
    }

    /** Returns whether no value is valid. */
    public boolean isEmpty() { return delegate.isEmpty(); }
}
