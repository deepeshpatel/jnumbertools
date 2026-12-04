/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.datastructure;

/** Immutable, strongly typed two-element product tuple.
 * @param <A> the type of the first element
 * @param <B> the type of the second element
 * @param first the first element
 * @param second the second element
 */
public record Tuple2<A, B>(A first, B second) { }
