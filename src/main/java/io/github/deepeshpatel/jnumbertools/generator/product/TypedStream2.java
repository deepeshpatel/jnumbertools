/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product;

import io.github.deepeshpatel.jnumbertools.generator.base.StreamableIterable;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

/**
 * A strongly typed view over a two-dimension product's results, wrapping each raw tuple as a {@link Tuple2}.
 *
 * @param <A> type of the first dimension's value
 * @param <B> type of the second dimension's value
 * @author Deepesh Patel
 */
public final class TypedStream2<A, B> implements Iterable<Tuple2<A, B>> {

    private final StreamableIterable<Object> delegate;

    /** @param delegate the untyped result this view wraps */
    public TypedStream2(StreamableIterable<Object> delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    @Override
    @SuppressWarnings("unchecked")
    public Iterator<Tuple2<A, B>> iterator() {
        Iterator<List<Object>> raw = delegate.iterator();
        return new Iterator<>() {
            @Override public boolean hasNext() { return raw.hasNext(); }
            @Override public Tuple2<A, B> next() {
                List<Object> v = raw.next();
                return new Tuple2<>((A) v.get(0), (B) v.get(1));
            }
        };
    }

    /** Returns a stream of the typed tuples. */
    @SuppressWarnings("unchecked")
    public Stream<Tuple2<A, B>> stream() {
        return delegate.stream().map(v -> new Tuple2<>((A) v.get(0), (B) v.get(1)));
    }

    /** Invokes {@code action} once per tuple, with its components passed as separate typed arguments. */
    public void forEach(BiConsumer<? super A, ? super B> action) {
        Objects.requireNonNull(action, "action must not be null");
        for (Tuple2<A, B> t : this) {
            action.accept(t.a(), t.b());
        }
    }
}
