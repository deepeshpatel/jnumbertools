/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.simple;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream4;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed simple-product builder over four dimensions.
 *
 * @param <A> type of the first dimension's values
 * @param <B> type of the second dimension's values
 * @param <C> type of the third dimension's values
 * @param <D> type of the fourth dimension's values
 * @author Deepesh Patel
 * @see TypedSimpleProductBuilder1
 */
public final class TypedSimpleProductBuilder4<A, B, C, D> {

    private final SimpleProductBuilder delegate;

    TypedSimpleProductBuilder4(SimpleProductBuilder delegate) {
        this.delegate = delegate;
    }

    /** Appends a dimension. */
    public <E> TypedSimpleProductBuilder5<A, B, C, D, E> and(List<E> dimension) {
        return new TypedSimpleProductBuilder5<>(delegate.and(dimension));
    }

    /** Drops to the untyped {@link SimpleProductBuilder}, e.g. to add a sixth or later dimension. */
    public SimpleProductBuilder toUntyped() {
        return delegate;
    }

    public TypedStream4<A, B, C, D> lexOrder() {
        return new TypedStream4<>(delegate.lexOrder());
    }

    public TypedStream4<A, B, C, D> lexOrderMth(long m, long start) {
        return new TypedStream4<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream4<A, B, C, D> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream4<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream4<A, B, C, D> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream4<>(delegate.byRanks(ranks));
    }

    public TypedStream4<A, B, C, D> choice(int sampleSize, Random random) {
        return new TypedStream4<>(delegate.choice(sampleSize, random));
    }

    public TypedStream4<A, B, C, D> sample(int sampleSize, Random random) {
        return new TypedStream4<>(delegate.sample(sampleSize, random));
    }

    public BigInteger count() {
        return delegate.count();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }
}
