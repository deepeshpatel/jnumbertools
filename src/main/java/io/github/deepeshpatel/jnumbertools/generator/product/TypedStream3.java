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
 * A strongly typed view over a three-dimension product's results, wrapping each raw tuple as a {@link Tuple3}.
 *
 * @param <A> type of the first dimension's value
 * @param <B> type of the second dimension's value
 * @param <C> type of the third dimension's value
 * @author Deepesh Patel
 */
public final class TypedStream3<A, B, C> implements Iterable<Tuple3<A, B, C>> {

    private final StreamableIterable<Object> delegate;

    /** @param delegate the untyped result this view wraps */
    public TypedStream3(StreamableIterable<Object> delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    @Override
    @SuppressWarnings("unchecked")
    public Iterator<Tuple3<A, B, C>> iterator() {
        Iterator<List<Object>> raw = delegate.iterator();
        return new Iterator<>() {
            @Override public boolean hasNext() { return raw.hasNext(); }
            @Override public Tuple3<A, B, C> next() {
                List<Object> v = raw.next();
                return new Tuple3<>((A) v.get(0), (B) v.get(1), (C) v.get(2));
            }
        };
    }

    /** Returns a stream of the typed tuples. */
    @SuppressWarnings("unchecked")
    public Stream<Tuple3<A, B, C>> stream() {
        return delegate.stream().map(v -> new Tuple3<>((A) v.get(0), (B) v.get(1), (C) v.get(2)));
    }

    /** Invokes {@code action} once per tuple, with its components passed as separate typed arguments. */
    public void forEach(Consumer3<? super A, ? super B, ? super C> action) {
        Objects.requireNonNull(action, "action must not be null");
        for (Tuple3<A, B, C> t : this) {
            action.accept(t.a(), t.b(), t.c());
        }
    }
}
