/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product;

/**
 * An immutable, strongly typed pair produced by a two-dimension typed product builder.
 *
 * <p>Distinct from {@link io.github.deepeshpatel.jnumbertools.datastructure.Tuple}, which is a single-type-param,
 * array-wrapping list used internally by the untyped product builders.</p>
 *
 * @param a the value from the first dimension
 * @param b the value from the second dimension
 * @param <A> type of the first dimension's value
 * @param <B> type of the second dimension's value
 * @author Deepesh Patel
 */
public record Tuple2<A, B>(A a, B b) {
}
