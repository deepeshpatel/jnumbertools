/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.constrained;

import io.github.deepeshpatel.jnumbertools.generator.product.TypedStream4;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

/**
 * A strongly typed constrained-product builder over four dimensions.
 *
 * @param <A> element type of the first dimension's combinations
 * @param <B> element type of the second dimension's combinations
 * @param <C> element type of the third dimension's combinations
 * @param <D> element type of the fourth dimension's combinations
 * @author Deepesh Patel
 * @see TypedConstrainedProductBuilder1
 */
public final class TypedConstrainedProductBuilder4<A, B, C, D> {

    private final ConstrainedProductBuilder delegate;

    TypedConstrainedProductBuilder4(ConstrainedProductBuilder delegate) {
        this.delegate = delegate;
    }

    public <E> TypedConstrainedProductBuilder5<A, B, C, D, E> andDistinct(int quantity, List<E> elements) {
        return new TypedConstrainedProductBuilder5<>(delegate.andDistinct(quantity, elements));
    }

    public <E> TypedConstrainedProductBuilder5<A, B, C, D, E> andMultiSelect(int quantity, List<E> elements) {
        return new TypedConstrainedProductBuilder5<>(delegate.andMultiSelect(quantity, elements));
    }

    public <E> TypedConstrainedProductBuilder5<A, B, C, D, E> andInRange(int from, int to, List<E> elements) {
        return new TypedConstrainedProductBuilder5<>(delegate.andInRange(from, to, elements));
    }

    /** Drops to the untyped {@link ConstrainedProductBuilder}, e.g. to add a sixth or later dimension. */
    public ConstrainedProductBuilder toUntyped() {
        return delegate;
    }

    public TypedStream4<List<A>, List<B>, List<C>, List<D>> lexOrder() {
        return new TypedStream4<>(delegate.lexOrder());
    }

    public TypedStream4<List<A>, List<B>, List<C>, List<D>> lexOrderMth(long m, long start) {
        return new TypedStream4<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream4<List<A>, List<B>, List<C>, List<D>> lexOrderMth(BigInteger m, BigInteger start) {
        return new TypedStream4<>(delegate.lexOrderMth(m, start));
    }

    public TypedStream4<List<A>, List<B>, List<C>, List<D>> byRanks(Iterable<BigInteger> ranks) {
        return new TypedStream4<>(delegate.byRanks(ranks));
    }

    public TypedStream4<List<A>, List<B>, List<C>, List<D>> choice(int sampleSize, Random random) {
        return new TypedStream4<>(delegate.choice(sampleSize, random));
    }

    public TypedStream4<List<A>, List<B>, List<C>, List<D>> sample(int sampleSize, Random random) {
        return new TypedStream4<>(delegate.sample(sampleSize, random));
    }

    public BigInteger count() {
        return delegate.count();
    }

    public boolean isEmpty() {
        return delegate.isEmpty();
    }
}
