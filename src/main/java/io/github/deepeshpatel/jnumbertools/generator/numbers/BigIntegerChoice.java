/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.numbers;

import java.math.BigInteger;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Random;

/**
 * An iterable that generates a fixed number of random BigInteger values within a specified range [0, max),
 * sampling with replacement.
 * <p>
 * This class generates exactly {@code sampleSize} random numbers from the range [0, max) lazily in the
 * {@code next()} method of the iterator. Each value is chosen independently, allowing duplicates.
 * A sample size of zero is valid and produces an empty iterable, even when {@code max} is zero.
 * </p>
 *
 * @author Deepesh Patel
 */
public class BigIntegerChoice implements Iterable<BigInteger> {

    private final BigInteger max;
    private final int sampleSize;
    private final Random random;

    /**
     * Constructs a BigIntegerChoice instance.
     *
     * @param max        the upper bound (exclusive) of the range [0, max); must be non-negative
     * @param sampleSize the number of random values to generate; must be non-negative
     * @param random the random generator to use
     * @throws IllegalArgumentException if max is negative, sampleSize is negative, or a positive
     *         sample size is requested from an empty range
     * @throws NullPointerException if random is null
     */
    public BigIntegerChoice(BigInteger max, int sampleSize, Random random) {
        BigIntegerSample.parameterValidationForChoiceAndSample(max, sampleSize, random);

        this.max = max;
        this.sampleSize = sampleSize;
        this.random = random;
    }

    /**
     * Returns an iterator that generates the specified number of random BigInteger values with replacement.
     *
     * @return an iterator over random BigInteger values
     */
    @Override
    public Iterator<BigInteger> iterator() {
        return new BigIntegerChoiceIterator(max, sampleSize, random);
    }
}

/**
 * Iterator that generates a fixed number of random BigInteger values with replacement on-demand.
 */
class BigIntegerChoiceIterator implements Iterator<BigInteger> {

    private final BigInteger max;
    private final int sampleSize;
    private final Random random;
    private int generatedCount;


    public BigIntegerChoiceIterator(BigInteger max, int sampleSize, Random random) {
        this.max = max;
        this.sampleSize = sampleSize;
        this.random = random;
        this.generatedCount = 0;
    }

    /**
     * Checks if there are more values to generate.
     *
     * @return {@code true} if fewer than sampleSize values have been generated; {@code false} otherwise
     */
    @Override
    public boolean hasNext() {
        return generatedCount < sampleSize;
    }

    /**
     * Generates the next random BigInteger value.
     *
     * @return the next BigInteger in the sequence
     * @throws NoSuchElementException if no more values are available
     */
    @Override
    public BigInteger next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more values available");
        }

        BigInteger value = randomBigInteger(max);
        generatedCount++;
        return value;
    }

    /**
     * Generates a random BigInteger in [0, bound).
     *
     * @param bound the upper bound (exclusive)
     * @return a random BigInteger in [0, bound)
     */
    private BigInteger randomBigInteger(BigInteger bound) {
        return BigIntegerSample.randomBelow(bound, random);
    }
}