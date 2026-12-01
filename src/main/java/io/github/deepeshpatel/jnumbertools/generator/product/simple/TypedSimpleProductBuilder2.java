/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.simple;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream2;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed simple-product builder over two dimensions.
 *
 * @param <A> type of the first dimension's values
 * @param <B> type of the second dimension's values
 * @author Deepesh Patel
 * @see TypedSimpleProductBuilder1
 */
public final class TypedSimpleProductBuilder2<A, B> {

    private final SimpleProductBuilder delegate;

    TypedSimpleProductBuilder2(SimpleProductBuilder delegate) {
        this.delegate = delegate;
    }

    /** Appends a dimension. */
    public <C> TypedSimpleProductBuilder3<A, B, C> and(List<C> dimension) {
        return new TypedSimpleProductBuilder3<>(delegate.and(dimension));
    }

    /** Drops to the untyped {@link SimpleProductBuilder}, e.g. to add a sixth or later dimension. */
    public SimpleProductBuilder toUntyped() {
        return delegate;
    }

    public TypedStream2<A, B> lexOrder() {
        return new TypedStream2<>(delegate.lexOrder());
    }

    public TypedStream2<A, B> lexOrderMth(long m, long start) {
        return new TypedStream2<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream2<A, B> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream2<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream2<A, B> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream2<>(delegate.byRanks(ranks));
    }

    public TypedStream2<A, B> choice(int sampleSize, Random random) {
        return new TypedStream2<>(delegate.choice(sampleSize, random));
    }

    public TypedStream2<A, B> sample(int sampleSize, Random random) {
        return new TypedStream2<>(delegate.sample(sampleSize, random));
    }

    public BigInteger count() {
        return delegate.count();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }
}
