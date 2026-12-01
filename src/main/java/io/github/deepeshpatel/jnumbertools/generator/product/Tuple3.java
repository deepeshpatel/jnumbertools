/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product;

/**
 * An immutable, strongly typed triple produced by a three-dimension typed product builder.
 *
 * @param a the value from the first dimension
 * @param b the value from the second dimension
 * @param c the value from the third dimension
 * @param <A> type of the first dimension's value
 * @param <B> type of the second dimension's value
 * @param <C> type of the third dimension's value
 * @author Deepesh Patel
 */
public record Tuple3<A, B, C>(A a, B b, C c) {
}
