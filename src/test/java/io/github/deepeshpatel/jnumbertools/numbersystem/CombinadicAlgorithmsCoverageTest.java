/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.numbersystem;

import io.github.deepeshpatel.jnumbertools.datastructure.Calculator;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CombinadicAlgorithmsCoverageTest {

    private final CombinadicAlgorithms algorithms = new CombinadicAlgorithms(new Calculator());

    @Test
    void convertsBetweenCombinationCombinadicAndDecimalRepresentations() {
        int[] combination = {0, 2, 4};
        int[] combinadic = {4, 2, 0};

        assertArrayEquals(combinadic, CombinadicAlgorithms.combinationToCombinadic(5, combination));
        assertArrayEquals(combination, CombinadicAlgorithms.combinadicToCombination(combinadic, 5));
        assertEquals(BigInteger.valueOf(4), algorithms.rank(5, combination));
        assertArrayEquals(combination, algorithms.unRank(BigInteger.valueOf(4), BigInteger.TEN, 5, 3));
        assertEquals(BigInteger.valueOf(5), algorithms.combinadicToDecimal(combinadic));
        assertArrayEquals(combinadic, algorithms.decimalToCombinadic(BigInteger.valueOf(5), 3));
    }
}
