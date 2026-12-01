/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product;

/**
 * A consumer of three values, used by {@link TypedStream3#forEach(Consumer3)}.
 *
 * <p>Arities one and two reuse the JDK's {@link java.util.function.Consumer} and
 * {@link java.util.function.BiConsumer}.</p>
 *
 * @param <A> type of the first value
 * @param <B> type of the second value
 * @param <C> type of the third value
 * @author Deepesh Patel
 */
@FunctionalInterface
public interface Consumer3<A, B, C> {
    /** Performs this operation on the given values. */
    void accept(A a, B b, C c);
}
