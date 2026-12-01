/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product;

/**
 * An immutable, strongly typed quintuple produced by a five-dimension typed product builder.
 *
 * @param a the value from the first dimension
 * @param b the value from the second dimension
 * @param c the value from the third dimension
 * @param d the value from the fourth dimension
 * @param e the value from the fifth dimension
 * @param <A> type of the first dimension's value
 * @param <B> type of the second dimension's value
 * @param <C> type of the third dimension's value
 * @param <D> type of the fourth dimension's value
 * @param <E> type of the fifth dimension's value
 * @author Deepesh Patel
 */
public record Tuple5<A, B, C, D, E>(A a, B b, C c, D d, E e) {
}
