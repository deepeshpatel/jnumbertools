/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.permutation.derangement;

import io.github.deepeshpatel.jnumbertools.datastructure.Calculator;
import io.github.deepeshpatel.jnumbertools.generator.base.AbstractGenerator;
import io.github.deepeshpatel.jnumbertools.numbersystem.derangadic.DerangadicAlgorithms;

import java.math.BigInteger;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Generates derangements at a sequence of lexicographical ranks.
 * <p>
 * Each rank in the supplied {@link Iterable} is converted to a derangement via
 * {@link DerangadicAlgorithms#unrank(BigInteger, int)}. Used by
 * {@link DerangementBuilder} to implement {@code lexOrderMth},
 * {@code byRanks}, {@code sample} and {@code choice}.
 * </p>
 * <p>
 * Rank validation (negative / out-of-range) is deferred to iteration time, so
 * that streaming a long rank sequence does not pay for upfront validation.
 * </p>
 *
 * <h2>Edge cases</h2>
 * <ul>
 *   <li>For {@code n = 0} ({@code D_0 = 1}), the only valid rank is {@code 0}
 *       which decodes to an empty list.</li>
 *   <li>For {@code n = 1} ({@code D_1 = 0}), no rank is valid; iteration over
 *       a non-empty rank sequence throws {@link IllegalArgumentException}.</li>
 * </ul>
 *
 * @param <T> the element type
 * @author Deepesh Patel &amp; Aditya Patel
 * @see DerangementBuilder
 */
public final class DerangementByRanks<T> extends AbstractGenerator<T> {

    private final Iterable<BigInteger> ranks;
    private final DerangadicAlgorithms algorithms;
    private final BigInteger totalDerangements;

    /**
     * Constructs the generator.
     * <p><strong>Internal use only.</strong> Library users should obtain
     * instances through the {@link DerangementBuilder} factory methods
     * ({@code lexOrderMth}, {@code byRanks}, {@code sample}, {@code choice}).
     * Null checks on {@code ranks} are performed by the builder.</p>
     *
     * @param elements source elements being deranged
     * @param ranks zero-based derangement ranks to generate
     * @param calculator calculator used by the derangadic conversion engine
     */
    public DerangementByRanks(List<T> elements, Iterable<BigInteger> ranks, Calculator calculator) {
        super(elements);
        this.ranks = ranks;
        this.algorithms = new DerangadicAlgorithms(calculator);
        this.totalDerangements = calculator.subFactorial(elements.size());
    }

    @Override
    public Iterator<List<T>> iterator() {
        return new SequenceIterator();
    }

    private final class SequenceIterator implements Iterator<List<T>> {

        private final Iterator<BigInteger> rankIterator = ranks.iterator();
        private final int n = elements.size();

        @Override
        public boolean hasNext() {
            return rankIterator.hasNext();
        }

        @Override
        public List<T> next() {
            if (!rankIterator.hasNext()) {
                throw new NoSuchElementException("No more derangements available in rank sequence");
            }
            BigInteger rank = rankIterator.next();
            if (rank.signum() < 0) {
                throw new IllegalArgumentException(
                        "Rank " + rank + " cannot be negative. Valid range is [0, "
                                + totalDerangements + ")");
            }
            if (rank.compareTo(totalDerangements) >= 0) {
                throw new IllegalArgumentException(
                        "Rank " + rank + " exceeds total derangements " + totalDerangements);
            }

            if (n == 0) {
                // D_0 = 1; the lone derangement is the empty list.
                return Collections.emptyList();
            }
            // n >= 2 here: n=1 has total=0 so the rank check above always rejects.
            // Straight encode and decode: no incremental state machine is needed to answer a single rank.
            return indicesToValues(algorithms.unrank(rank, n));
        }
    }
}
