/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import java.util.Collection;
import java.util.Objects;
import java.util.function.Function;

/**
 * Typed counterpart of {@link ConditionalProductBuilder.WhenDimension}, forwarding to the real,
 * instance-bound {@code WhenDimension} and re-wrapping only when a rule is finally applied (see
 * {@link TypedThenDimension}), so the typed pairwise DSL chain (e.g. {@code TypedConditionalProductBuilder3})
 * is preserved across {@code when(...).is(...).then(...).is(...)}.
 *
 * @param <S> the typed builder this chain started from, and returns to once the rule is applied
 * @author Deepesh Patel
 */
public final class TypedWhenDimension<S> {

    private final ConditionalProductBuilder.WhenDimension real;
    private final Function<ConditionalProductBuilder, S> rewrap;

    TypedWhenDimension(ConditionalProductBuilder.WhenDimension real, Function<ConditionalProductBuilder, S> rewrap) {
        this.real = Objects.requireNonNull(real, "real must not be null");
        this.rewrap = Objects.requireNonNull(rewrap, "rewrap must not be null");
    }

    /** Triggers when the dimension's value equals {@code value}. */
    public TypedTrigger<S> is(Object value) { return new TypedTrigger<>(real.is(value), rewrap); }

    /** Triggers when the dimension's value does not equal {@code value}. */
    public TypedTrigger<S> isNot(Object value) { return new TypedTrigger<>(real.isNot(value), rewrap); }

    /** Triggers when the dimension's value is one of {@code values}. */
    public TypedTrigger<S> isOneOf(Object... values) { return new TypedTrigger<>(real.isOneOf(values), rewrap); }

    /** Triggers when the dimension's value is one of {@code values}. */
    public TypedTrigger<S> isOneOf(Collection<?> values) { return new TypedTrigger<>(real.isOneOf(values), rewrap); }

    /** Triggers when the dimension's value is none of {@code values}. */
    public TypedTrigger<S> isNoneOf(Object... values) { return new TypedTrigger<>(real.isNoneOf(values), rewrap); }

    /** Triggers when the dimension's value is none of {@code values}. */
    public TypedTrigger<S> isNoneOf(Collection<?> values) { return new TypedTrigger<>(real.isNoneOf(values), rewrap); }

    /** Alias for {@link #isNoneOf(Object...)}. */
    public TypedTrigger<S> isNotIn(Object... values) { return new TypedTrigger<>(real.isNotIn(values), rewrap); }

    /** Alias for {@link #isNoneOf(Collection)}. */
    public TypedTrigger<S> isNotIn(Collection<?> values) { return new TypedTrigger<>(real.isNotIn(values), rewrap); }

    /** Triggers when the dimension's value is greater than {@code value}. */
    public TypedTrigger<S> isGreaterThan(Object value) { return new TypedTrigger<>(real.isGreaterThan(value), rewrap); }

    /** Triggers when the dimension's value is greater than or equal to {@code value}. */
    public TypedTrigger<S> isGreaterThanOrEqual(Object value) {
        return new TypedTrigger<>(real.isGreaterThanOrEqual(value), rewrap);
    }

    /** Triggers when the dimension's value is less than {@code value}. */
    public TypedTrigger<S> isLessThan(Object value) { return new TypedTrigger<>(real.isLessThan(value), rewrap); }

    /** Triggers when the dimension's value is less than or equal to {@code value}. */
    public TypedTrigger<S> isLessThanOrEqual(Object value) {
        return new TypedTrigger<>(real.isLessThanOrEqual(value), rewrap);
    }
}
