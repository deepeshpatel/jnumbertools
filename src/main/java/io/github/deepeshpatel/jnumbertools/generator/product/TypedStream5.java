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
 * A strongly typed view over a five-dimension product's results, wrapping each raw tuple as a {@link Tuple5}.
 *
 * @param <A> type of the first dimension's value
 * @param <B> type of the second dimension's value
 * @param <C> type of the third dimension's value
 * @param <D> type of the fourth dimension's value
 * @param <E> type of the fifth dimension's value
 * @author Deepesh Patel
 */
public final class TypedStream5<A, B, C, D, E> implements Iterable<Tuple5<A, B, C, D, E>> {

    private final StreamableIterable<Object> delegate;

    /** @param delegate the untyped result this view wraps */
    public TypedStream5(StreamableIterable<Object> delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    @Override
    @SuppressWarnings("unchecked")
    public Iterator<Tuple5<A, B, C, D, E>> iterator() {
        Iterator<List<Object>> raw = delegate.iterator();
        return new Iterator<>() {
            @Override public boolean hasNext() { return raw.hasNext(); }
            @Override public Tuple5<A, B, C, D, E> next() {
                List<Object> v = raw.next();
                return new Tuple5<>((A) v.get(0), (B) v.get(1), (C) v.get(2), (D) v.get(3), (E) v.get(4));
            }
        };
    }

    /** Returns a stream of the typed tuples. */
    @SuppressWarnings("unchecked")
    public Stream<Tuple5<A, B, C, D, E>> stream() {
        return delegate.stream().map(v ->
                new Tuple5<>((A) v.get(0), (B) v.get(1), (C) v.get(2), (D) v.get(3), (E) v.get(4)));
    }

    /** Invokes {@code action} once per tuple, with its components passed as separate typed arguments. */
    public void forEach(Consumer5<? super A, ? super B, ? super C, ? super D, ? super E> action) {
        Objects.requireNonNull(action, "action must not be null");
        for (Tuple5<A, B, C, D, E> t : this) {
            action.accept(t.a(), t.b(), t.c(), t.d(), t.e());
        }
    }
}
