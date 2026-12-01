/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import java.util.Collection;
import java.util.Objects;
import java.util.function.Function;

/**
 * Typed counterpart of {@link ConditionalProductBuilder.ThenDimension}; applies the rule and returns to the
 * typed builder type ({@code S}) the pairwise chain was started from.
 *
 * @param <S> the typed builder this chain started from
 * @author Deepesh Patel
 */
public final class TypedThenDimension<S> {

    private final ConditionalProductBuilder.ThenDimension real;
    private final Function<ConditionalProductBuilder, S> rewrap;

    TypedThenDimension(ConditionalProductBuilder.ThenDimension real, Function<ConditionalProductBuilder, S> rewrap) {
        this.real = Objects.requireNonNull(real, "real must not be null");
        this.rewrap = Objects.requireNonNull(rewrap, "rewrap must not be null");
    }

    /** Applies the rule: the dimension's value must equal {@code value}. */
    public S is(Object value) { return rewrap.apply(real.is(value)); }

    /** Applies the rule: the dimension's value must not equal {@code value}. */
    public S isNot(Object value) { return rewrap.apply(real.isNot(value)); }

    /** Applies the rule: the dimension's value must be one of {@code values}. */
    public S isOneOf(Object... values) { return rewrap.apply(real.isOneOf(values)); }

    /** Applies the rule: the dimension's value must be one of {@code values}. */
    public S isOneOf(Collection<?> values) { return rewrap.apply(real.isOneOf(values)); }

    /** Applies the rule: the dimension's value must be none of {@code values}. */
    public S isNoneOf(Object... values) { return rewrap.apply(real.isNoneOf(values)); }

    /** Applies the rule: the dimension's value must be none of {@code values}. */
    public S isNoneOf(Collection<?> values) { return rewrap.apply(real.isNoneOf(values)); }

    /** Alias for {@link #isNoneOf(Object...)}. */
    public S isNotIn(Object... values) { return rewrap.apply(real.isNotIn(values)); }

    /** Alias for {@link #isNoneOf(Collection)}. */
    public S isNotIn(Collection<?> values) { return rewrap.apply(real.isNotIn(values)); }

    /** Applies the rule: the dimension's value must be greater than {@code value}. */
    public S isGreaterThan(Object value) { return rewrap.apply(real.isGreaterThan(value)); }

    /** Applies the rule: the dimension's value must be greater than or equal to {@code value}. */
    public S isGreaterThanOrEqual(Object value) { return rewrap.apply(real.isGreaterThanOrEqual(value)); }

    /** Applies the rule: the dimension's value must be less than {@code value}. */
    public S isLessThan(Object value) { return rewrap.apply(real.isLessThan(value)); }

    /** Applies the rule: the dimension's value must be less than or equal to {@code value}. */
    public S isLessThanOrEqual(Object value) { return rewrap.apply(real.isLessThanOrEqual(value)); }
}
