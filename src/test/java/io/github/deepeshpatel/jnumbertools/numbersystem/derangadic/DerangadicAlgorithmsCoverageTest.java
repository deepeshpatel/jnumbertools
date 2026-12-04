/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.numbersystem.derangadic;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

class DerangadicAlgorithmsCoverageTest {

    @Test
    void defaultConstructorAndLongRankFallbackAreCovered() {
        DerangadicAlgorithms algorithms = new DerangadicAlgorithms();
        assertEquals(BigInteger.valueOf(9), algorithms.derangementCount(4));

        // n > 20 is outside the primitive lookup table and must use the BigInteger implementation.
        int[] digits = algorithms.encode(0L, 21);
        assertEquals(BigInteger.ZERO, algorithms.decode(digits, 21));
        assertTrue(DerangadicAlgorithmsTest.isValidDerangement(algorithms.unrank(0L, 21)));
    }

    @Test
    void decodingAndRankingRejectMalformedDerangementsAndDigits() {
        DerangadicAlgorithms algorithms = new DerangadicAlgorithms();

        assertThrows(IllegalArgumentException.class,
                () -> algorithms.fromDerangement(new int[]{1, 3, 0}, 3));
        assertThrows(IllegalArgumentException.class,
                () -> algorithms.fromDerangement(new int[]{1, 0, 0}, 3));
        assertThrows(IllegalArgumentException.class,
                () -> algorithms.decode(new int[]{-1}, 3));
    }
}
