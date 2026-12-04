/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.datastructure;

/** Immutable, strongly typed four-element product tuple.
 * @param <A> the type of the first element
 * @param <B> the type of the second element
 * @param <C> the type of the third element
 * @param <D> the type of the fourth element
 * @param first the first element
 * @param second the second element
 * @param third the third element
 * @param fourth the fourth element
 */
public record Tuple4<A, B, C, D>(A first, B second, C third, D fourth) { }
