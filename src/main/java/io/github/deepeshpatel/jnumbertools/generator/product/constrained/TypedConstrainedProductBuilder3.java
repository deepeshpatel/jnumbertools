/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.constrained;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream3;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed constrained-product builder over three dimensions.
 *
 * @param <A> element type of the first dimension's combinations
 * @param <B> element type of the second dimension's combinations
 * @param <C> element type of the third dimension's combinations
 * @author Deepesh Patel
 * @see TypedConstrainedProductBuilder1
 */
public final class TypedConstrainedProductBuilder3<A, B, C> {

    private final ConstrainedProductBuilder delegate;

    TypedConstrainedProductBuilder3(ConstrainedProductBuilder delegate) {
        this.delegate = delegate;
    }

    public <D> TypedConstrainedProductBuilder4<A, B, C, D> andDistinct(int quantity, List<D> elements) {
        return new TypedConstrainedProductBuilder4<>(delegate.andDistinct(quantity, elements));
    }

    public <D> TypedConstrainedProductBuilder4<A, B, C, D> andMultiSelect(int quantity, List<D> elements) {
        return new TypedConstrainedProductBuilder4<>(delegate.andMultiSelect(quantity, elements));
    }

    public <D> TypedConstrainedProductBuilder4<A, B, C, D> andInRange(int from, int to, List<D> elements) {
        return new TypedConstrainedProductBuilder4<>(delegate.andInRange(from, to, elements));
    }

    /** Drops to the untyped {@link ConstrainedProductBuilder}, e.g. to add a sixth or later dimension. */
    public ConstrainedProductBuilder toUntyped() {
        return delegate;
    }

    public TypedStream3<List<A>, List<B>, List<C>> lexOrder() {
        return new TypedStream3<>(delegate.lexOrder());
    }

    public TypedStream3<List<A>, List<B>, List<C>> lexOrderMth(long m, long start) {
        return new TypedStream3<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream3<List<A>, List<B>, List<C>> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream3<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream3<List<A>, List<B>, List<C>> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream3<>(delegate.byRanks(ranks));
    }

    public TypedStream3<List<A>, List<B>, List<C>> choice(int sampleSize, Random random) {
        return new TypedStream3<>(delegate.choice(sampleSize, random));
    }

    public TypedStream3<List<A>, List<B>, List<C>> sample(int sampleSize, Random random) {
        return new TypedStream3<>(delegate.sample(sampleSize, random));
    }

    public BigInteger count() {
        return delegate.count();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }
}
