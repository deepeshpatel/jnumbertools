/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.constrained;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream2;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed constrained-product builder over two dimensions.
 *
 * <p>Each dimension is a combination or subset, so the typed results are {@code List<A>} and
 * {@code List<B>} (the chosen combinations), not {@code A} and {@code B} directly.</p>
 *
 * @param <A> element type of the first dimension's combinations
 * @param <B> element type of the second dimension's combinations
 * @author Deepesh Patel
 * @see TypedConstrainedProductBuilder1
 */
public final class TypedConstrainedProductBuilder2<A, B> {

    private final ConstrainedProductBuilder delegate;

    TypedConstrainedProductBuilder2(ConstrainedProductBuilder delegate) {
        this.delegate = delegate;
    }

    public <C> TypedConstrainedProductBuilder3<A, B, C> andDistinct(int quantity, List<C> elements) {
        return new TypedConstrainedProductBuilder3<>(delegate.andDistinct(quantity, elements));
    }

    public <C> TypedConstrainedProductBuilder3<A, B, C> andMultiSelect(int quantity, List<C> elements) {
        return new TypedConstrainedProductBuilder3<>(delegate.andMultiSelect(quantity, elements));
    }

    public <C> TypedConstrainedProductBuilder3<A, B, C> andInRange(int from, int to, List<C> elements) {
        return new TypedConstrainedProductBuilder3<>(delegate.andInRange(from, to, elements));
    }

    /** Drops to the untyped {@link ConstrainedProductBuilder}, e.g. to add a sixth or later dimension. */
    public ConstrainedProductBuilder toUntyped() {
        return delegate;
    }

    public TypedStream2<List<A>, List<B>> lexOrder() {
        return new TypedStream2<>(delegate.lexOrder());
    }

    public TypedStream2<List<A>, List<B>> lexOrderMth(long m, long start) {
        return new TypedStream2<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream2<List<A>, List<B>> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream2<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream2<List<A>, List<B>> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream2<>(delegate.byRanks(ranks));
    }

    public TypedStream2<List<A>, List<B>> choice(int sampleSize, Random random) {
        return new TypedStream2<>(delegate.choice(sampleSize, random));
    }

    public TypedStream2<List<A>, List<B>> sample(int sampleSize, Random random) {
        return new TypedStream2<>(delegate.sample(sampleSize, random));
    }

    public BigInteger count() {
        return delegate.count();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }
}
