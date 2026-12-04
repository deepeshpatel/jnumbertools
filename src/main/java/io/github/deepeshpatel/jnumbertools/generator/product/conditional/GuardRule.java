/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

/**
 * A Lambda rule retained without compilation and evaluated lazily during traversal.
 *
 * <p>Interpreted predicates should be deterministic and side-effect-free. Their invocation count
 * and timing are not guaranteed.</p>
 *
 * <p>The rule is excluded from {@link ConstraintGraph} and {@link ConstraintPlan}, so exact counting
 * and rank-based operations cannot account for it.</p>
 */
final class GuardRule {
    private final int[] scopeDims;
    private final Predicate<Object[]> predicate;

    GuardRule(int[] scopeDims, Predicate<Object[]> predicate) {
        this.scopeDims = Arrays.copyOf(scopeDims, scopeDims.length);
        this.predicate = predicate;
    }

    /** Evaluates the predicate using values read directly from the scoped dimensions. */
    boolean test(List<List<?>> dimensions, int[] values) {
        Object[] scoped = new Object[scopeDims.length];
        for (int i = 0; i < scopeDims.length; i++) {
            int dimension = scopeDims[i];
            scoped[i] = dimensions.get(dimension).get(values[dimension]);
        }
        return predicate.test(scoped);
    }
}
