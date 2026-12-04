/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.base;

import java.util.Iterator;
import java.util.List;
import java.util.Spliterator;
import java.util.stream.StreamSupport;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * A re-iterable, streamable sequence whose element type is the complete generated product value.
 *
 * @param <T> generated value type
 */
public interface TypedStreamableIterable<T> extends Iterable<T> {
    /**
     * Returns a sequential stream of generated values.
     * @return a stream over the generated values
     */
    Stream<T> stream();

    /**
     * Adapts the list-shaped values produced by the internal product generators to a public typed value.
     * Mapping is lazy and is performed independently for each traversal.
     *
     * @param <E> element type of each source list
     * @param <T> mapped result type
     * @param source source sequence of list-shaped values
     * @param mapper converts each source list to its typed result
     * @return a re-iterable typed view of the source
     * @throws NullPointerException if source or mapper is null
     */
    static <E, T> TypedStreamableIterable<T> map(
            StreamableIterable<E> source, Function<? super List<E>, ? extends T> mapper) {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(mapper, "mapper must not be null");
        return new TypedStreamableIterable<>() {
            @Override
            public Iterator<T> iterator() {
                Iterator<List<E>> iterator = source.iterator();
                return new Iterator<>() {
                    @Override public boolean hasNext() { return iterator.hasNext(); }
                    @Override public T next() { return mapper.apply(iterator.next()); }
                };
            }

            @Override
            public Spliterator<T> spliterator() {
                return StreamSupport.stream(source.spliterator(), false).<T>map(value -> mapper.apply(value)).spliterator();
            }

            @Override
            public Stream<T> stream() {
                return source.stream().<T>map(value -> mapper.apply(value));
            }
        };
    }
}
