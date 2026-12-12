/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

/**
 * Selects what happens when compiling a Lambda rule would exceed the configured predicate-probe limit.
 *
 * <p>In {@link #INTERPRETED} mode, the predicate is evaluated lazily during traversal rather than during
 * builder construction. Such predicates should be deterministic and side-effect-free; their invocation
 * count and timing are not guaranteed.</p>
 *
 * @see LambdaConditionalProductBuilder.Scoped#matches(java.util.function.Predicate, ProbeLimitFallback)
 */
public enum ProbeLimitFallback {
    /** The default policy. Retains an over-limit rule for interpreted evaluation during traversal. */
    INTERPRETED,

    /**
     * Rejects an over-limit rule instead of retaining it for interpreted evaluation.
     *
     * <p>When this policy is selected and compiling the rule would exceed the probe limit, adding the rule
     * throws {@link IllegalArgumentException}. Rules within the limit are compiled normally.</p>
     */
    THROW
}
