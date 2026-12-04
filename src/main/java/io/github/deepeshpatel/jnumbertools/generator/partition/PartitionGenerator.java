/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.partition;

import io.github.deepeshpatel.jnumbertools.generator.base.StreamableIterable;

import java.math.BigInteger;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * Lazy, re-iterable generator for integer partitions selected by rank.
 */
public final class PartitionGenerator implements StreamableIterable<Integer> {

    private final PartitionBuilder builder;
    private final Iterable<BigInteger> ranks;
    private final BigInteger knownTotal;

    PartitionGenerator(PartitionBuilder builder, Iterable<BigInteger> ranks) {
        this(builder, ranks, null);
    }

    PartitionGenerator(PartitionBuilder builder, Iterable<BigInteger> ranks, BigInteger knownTotal) {
        this.builder = builder;
        this.ranks = ranks;
        this.knownTotal = knownTotal;
    }

    /**
     * Returns an iterator that converts each supplied rank into its partition.
     *
     * @return an iterator over immutable partitions
     */
    @Override
    public Iterator<List<Integer>> iterator() {
        Iterator<BigInteger> source = ranks.iterator();
        return new Iterator<>() {
            private PartitionBuilder.Unranker unranker;

            @Override
            public boolean hasNext() {
                return source.hasNext();
            }

            @Override
            public List<Integer> next() {
                if (!hasNext()) throw new NoSuchElementException();
                if (unranker == null) {
                    unranker = knownTotal == null
                            ? builder.newUnranker()
                            : builder.newUnranker(knownTotal);
                }
                return unranker.unrank(Objects.requireNonNull(source.next(), "rank"));
            }
        };
    }

    /**
     * Returns a sequential stream of generated partitions.
     *
     * @return a sequential stream of immutable partitions
     */
    @Override
    public Stream<List<Integer>> stream() {
        return StreamSupport.stream(spliterator(), false);
    }
}
