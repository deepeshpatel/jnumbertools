/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.simple;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream3;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed simple-product builder over three dimensions.
 *
 * @param <A> type of the first dimension's values
 * @param <B> type of the second dimension's values
 * @param <C> type of the third dimension's values
 * @author Deepesh Patel
 * @see TypedSimpleProductBuilder1
 */
public final class TypedSimpleProductBuilder3<A, B, C> {

    private final SimpleProductBuilder delegate;

    TypedSimpleProductBuilder3(SimpleProductBuilder delegate) {
        this.delegate = delegate;
    }

    /** Appends a dimension. */
    public <D> TypedSimpleProductBuilder4<A, B, C, D> and(List<D> dimension) {
        return new TypedSimpleProductBuilder4<>(delegate.and(dimension));
    }

    /** Drops to the untyped {@link SimpleProductBuilder}, e.g. to add a sixth or later dimension. */
    public SimpleProductBuilder toUntyped() {
        return delegate;
    }

    public TypedStream3<A, B, C> lexOrder() {
        return new TypedStream3<>(delegate.lexOrder());
    }

    public TypedStream3<A, B, C> lexOrderMth(long m, long start) {
        return new TypedStream3<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream3<A, B, C> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream3<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream3<A, B, C> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream3<>(delegate.byRanks(ranks));
    }

    public TypedStream3<A, B, C> choice(int sampleSize, Random random) {
        return new TypedStream3<>(delegate.choice(sampleSize, random));
    }

    public TypedStream3<A, B, C> sample(int sampleSize, Random random) {
        return new TypedStream3<>(delegate.sample(sampleSize, random));
    }

    public BigInteger count() {
        return delegate.count();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }
}
