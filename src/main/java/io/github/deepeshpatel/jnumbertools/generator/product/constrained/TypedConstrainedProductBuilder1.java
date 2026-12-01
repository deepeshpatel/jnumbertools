/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.constrained;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream1;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed constrained-product builder over a single dimension.
 *
 * <p>Thin, delegating wrapper around {@link ConstrainedProductBuilder}. Unlike
 * {@code TypedSimpleProductBuilder}, each dimension here is a <em>combination or subset</em> rather
 * than a single value, so the typed result for this dimension is {@code List<A>} (the chosen
 * combination), not {@code A} itself. Use {@code andDistinct}/{@code andMultiSelect}/
 * {@code andInRange} to add further dimensions, up to five typed dimensions
 * ({@link TypedConstrainedProductBuilder5}); beyond that, {@link #toUntyped()} drops to the
 * untyped {@link ConstrainedProductBuilder} chain.</p>
 *
 * @param <A> element type of this dimension's combinations
 * @author Deepesh Patel
 */
public final class TypedConstrainedProductBuilder1<A> {

    private final ConstrainedProductBuilder delegate;

    /** @param delegate the single-dimension constrained product this view wraps */
    public TypedConstrainedProductBuilder1(ConstrainedProductBuilder delegate) {
        this.delegate = delegate;
    }

    public <B> TypedConstrainedProductBuilder2<A, B> andDistinct(int quantity, List<B> elements) {
        return new TypedConstrainedProductBuilder2<>(delegate.andDistinct(quantity, elements));
    }

    public <B> TypedConstrainedProductBuilder2<A, B> andMultiSelect(int quantity, List<B> elements) {
        return new TypedConstrainedProductBuilder2<>(delegate.andMultiSelect(quantity, elements));
    }

    public <B> TypedConstrainedProductBuilder2<A, B> andInRange(int from, int to, List<B> elements) {
        return new TypedConstrainedProductBuilder2<>(delegate.andInRange(from, to, elements));
    }

    /** Drops to the untyped {@link ConstrainedProductBuilder}, e.g. to add a sixth or later dimension. */
    public ConstrainedProductBuilder toUntyped() {
        return delegate;
    }

    public TypedStream1<List<A>> lexOrder() {
        return new TypedStream1<>(delegate.lexOrder());
    }

    public TypedStream1<List<A>> lexOrderMth(long m, long start) {
        return new TypedStream1<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream1<List<A>> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream1<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream1<List<A>> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream1<>(delegate.byRanks(ranks));
    }

    public TypedStream1<List<A>> choice(int sampleSize, Random random) {
        return new TypedStream1<>(delegate.choice(sampleSize, random));
    }

    public TypedStream1<List<A>> sample(int sampleSize, Random random) {
        return new TypedStream1<>(delegate.sample(sampleSize, random));
    }

    public BigInteger count() {
        return delegate.count();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }
}
