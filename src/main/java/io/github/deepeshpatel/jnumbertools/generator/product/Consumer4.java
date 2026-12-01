/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product;

/**
 * A consumer of four values, used by {@link TypedStream4#forEach(Consumer4)}.
 *
 * @param <A> type of the first value
 * @param <B> type of the second value
 * @param <C> type of the third value
 * @param <D> type of the fourth value
 * @author Deepesh Patel
 */
@FunctionalInterface
public interface Consumer4<A, B, C, D> {
    /** Performs this operation on the given values. */
    void accept(A a, B b, C c, D d);
}
