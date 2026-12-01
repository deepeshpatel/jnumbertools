/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Typed counterpart of {@link ConditionalProductBuilder.Trigger}; completes a pairwise rule by naming the
 * dimension whose value is then constrained (see {@link TypedThenDimension}).
 *
 * @param <S> the typed builder this chain started from, and returns to once the rule is applied
 * @author Deepesh Patel
 */
public final class TypedTrigger<S> {

    private final ConditionalProductBuilder.Trigger real;
    private final Function<ConditionalProductBuilder, S> rewrap;

    TypedTrigger(ConditionalProductBuilder.Trigger real, Function<ConditionalProductBuilder, S> rewrap) {
        this.real = Objects.requireNonNull(real, "real must not be null");
        this.rewrap = Objects.requireNonNull(rewrap, "rewrap must not be null");
    }

    /**
     * Names the dimension this rule constrains when the trigger fires.
     *
     * @param dimension the list instance given to the typed builder for this dimension
     */
    public TypedThenDimension<S> then(List<?> dimension) {
        return new TypedThenDimension<>(real.then(dimension), rewrap);
    }
}
