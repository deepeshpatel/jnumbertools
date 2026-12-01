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
 * A strongly typed view over a four-dimension product's results, wrapping each raw tuple as a {@link Tuple4}.
 *
 * @param <A> type of the first dimension's value
 * @param <B> type of the second dimension's value
 * @param <C> type of the third dimension's value
 * @param <D> type of the fourth dimension's value
 * @author Deepesh Patel
 */
public final class TypedStream4<A, B, C, D> implements Iterable<Tuple4<A, B, C, D>> {

    private final StreamableIterable<Object> delegate;

    /** @param delegate the untyped result this view wraps */
    public TypedStream4(StreamableIterable<Object> delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    @Override
    @SuppressWarnings("unchecked")
    public Iterator<Tuple4<A, B, C, D>> iterator() {
        Iterator<List<Object>> raw = delegate.iterator();
        return new Iterator<>() {
            @Override public boolean hasNext() { return raw.hasNext(); }
            @Override public Tuple4<A, B, C, D> next() {
                List<Object> v = raw.next();
                return new Tuple4<>((A) v.get(0), (B) v.get(1), (C) v.get(2), (D) v.get(3));
            }
        };
    }

    /** Returns a stream of the typed tuples. */
    @SuppressWarnings("unchecked")
    public Stream<Tuple4<A, B, C, D>> stream() {
        return delegate.stream().map(v -> new Tuple4<>((A) v.get(0), (B) v.get(1), (C) v.get(2), (D) v.get(3)));
    }

    /** Invokes {@code action} once per tuple, with its components passed as separate typed arguments. */
    public void forEach(Consumer4<? super A, ? super B, ? super C, ? super D> action) {
        Objects.requireNonNull(action, "action must not be null");
        for (Tuple4<A, B, C, D> t : this) {
            action.accept(t.a(), t.b(), t.c(), t.d());
        }
    }
}
