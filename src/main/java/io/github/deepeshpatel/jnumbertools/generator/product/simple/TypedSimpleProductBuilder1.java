/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.simple;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream1;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed simple-product builder over a single dimension.
 *
 * <p>Thin, delegating wrapper around {@link SimpleProductBuilder}. Use {@link #and(List)} to append
 * further dimensions, up to five typed dimensions ({@link TypedSimpleProductBuilder5}); beyond that,
 * {@link #toUntyped()} drops to the untyped {@link SimpleProductBuilder} chain.</p>
 *
 * @param <A> type of this dimension's values
 * @author Deepesh Patel
 * @see TypedSimpleProductBuilder2
 */
public final class TypedSimpleProductBuilder1<A> {

    private final SimpleProductBuilder delegate;

    /**
     * @param dimension the sole dimension; copied by the underlying {@link SimpleProductBuilder}
     * @throws NullPointerException if {@code dimension} is null or contains a null element
     */
    public TypedSimpleProductBuilder1(List<A> dimension) {
        this(new SimpleProductBuilder(dimension));
    }

    TypedSimpleProductBuilder1(SimpleProductBuilder delegate) {
        this.delegate = delegate;
    }

    /** Appends a dimension. */
    public <B> TypedSimpleProductBuilder2<A, B> and(List<B> dimension) {
        return new TypedSimpleProductBuilder2<>(delegate.and(dimension));
    }

    /** Drops to the untyped {@link SimpleProductBuilder}, e.g. to add a sixth or later dimension. */
    public SimpleProductBuilder toUntyped() {
        return delegate;
    }

    public TypedStream1<A> lexOrder() {
        return new TypedStream1<>(delegate.lexOrder());
    }

    public TypedStream1<A> lexOrderMth(long m, long start) {
        return new TypedStream1<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream1<A> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream1<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream1<A> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream1<>(delegate.byRanks(ranks));
    }

    public TypedStream1<A> choice(int sampleSize, Random random) {
        return new TypedStream1<>(delegate.choice(sampleSize, random));
    }

    public TypedStream1<A> sample(int sampleSize, Random random) {
        return new TypedStream1<>(delegate.sample(sampleSize, random));
    }

    public BigInteger count() {
        return delegate.count();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }
}
