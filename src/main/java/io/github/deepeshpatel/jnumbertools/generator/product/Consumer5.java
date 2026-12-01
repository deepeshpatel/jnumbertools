/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product;

/**
 * A consumer of five values, used by {@link TypedStream5#forEach(Consumer5)}.
 *
 * @param <A> type of the first value
 * @param <B> type of the second value
 * @param <C> type of the third value
 * @param <D> type of the fourth value
 * @param <E> type of the fifth value
 * @author Deepesh Patel
 */
@FunctionalInterface
public interface Consumer5<A, B, C, D, E> {
    /** Performs this operation on the given values. */
    void accept(A a, B b, C c, D d, E e);
}
