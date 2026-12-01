/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product;

import io.github.deepeshpatel.jnumbertools.generator.base.StreamableIterable;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * A strongly typed view over a one-dimension product's results, unwrapping each singleton tuple to its
 * single value.
 *
 * @param <A> type of the value
 * @author Deepesh Patel
 */
public final class TypedStream1<A> implements Iterable<A> {

    private final StreamableIterable<Object> delegate;

    /** @param delegate the untyped result this view wraps */
    public TypedStream1(StreamableIterable<Object> delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    @Override
    @SuppressWarnings("unchecked")
    public Iterator<A> iterator() {
        Iterator<List<Object>> raw = delegate.iterator();
        return new Iterator<>() {
            @Override public boolean hasNext() { return raw.hasNext(); }
            @Override public A next() { return (A) raw.next().get(0); }
        };
    }

    /** Returns a stream of the values. */
    @SuppressWarnings("unchecked")
    public Stream<A> stream() {
        return delegate.stream().map(tuple -> (A) tuple.get(0));
    }
}
