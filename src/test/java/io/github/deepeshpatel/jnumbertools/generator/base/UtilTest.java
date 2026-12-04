/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.base;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class UtilTest {

    @Test
    void convertsRankStringsAndRejectsInvalidInput() {
        assertEquals(List.of(BigInteger.ZERO, BigInteger.valueOf(12)),
                Util.toBigIntegers(List.of("0", "12")));
        assertThrows(NullPointerException.class, () -> Util.toBigIntegers(null));
        assertThrows(NullPointerException.class, () -> Util.toBigIntegers(java.util.Arrays.asList("1", null)));
        assertThrows(NumberFormatException.class, () -> Util.toBigIntegers(List.of("not-a-rank")));
    }

    @Test
    void validatesMultisetOptionsAndSelectionSize() {
        LinkedHashMap<String, Integer> valid = new LinkedHashMap<>();
        valid.put("A", 2);
        valid.put("B", 0);
        assertDoesNotThrow(() -> Util.validateMapOptions(valid));
        assertDoesNotThrow(() -> Util.validateMapOptions(valid, 2));

        LinkedHashMap<String, Integer> negative = new LinkedHashMap<>();
        negative.put("A", -1);
        assertThrows(NullPointerException.class, () -> Util.validateMapOptions(null));
        assertThrows(IllegalArgumentException.class, () -> Util.validateMapOptions(negative));
        assertThrows(IllegalArgumentException.class, () -> Util.validateMapOptions(valid, -1));
    }

    @Test
    void validatesLexicographicStepAndStartBoundaries() {
        Util.validateLexOrderMthParams(BigInteger.ONE, BigInteger.ZERO, BigInteger.valueOf(3));
        Util.validateLexOrderMthParams(BigInteger.ONE, BigInteger.ZERO, BigInteger.ZERO);

        assertThrows(IllegalArgumentException.class,
                () -> Util.validateLexOrderMthParams(null, BigInteger.ZERO, BigInteger.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> Util.validateLexOrderMthParams(BigInteger.ZERO, BigInteger.ZERO, BigInteger.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> Util.validateLexOrderMthParams(BigInteger.ONE, null, BigInteger.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> Util.validateLexOrderMthParams(BigInteger.ONE, BigInteger.valueOf(-1), BigInteger.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> Util.validateLexOrderMthParams(BigInteger.ONE, BigInteger.TEN, BigInteger.TEN));
    }

    @Test
    void validatesSamplingArgumentsForBothReplacementModes() {
        Random random = new Random(1);
        assertDoesNotThrow(() -> Util.validateSampleParams(0, random, true, BigInteger.ZERO));
        assertDoesNotThrow(() -> Util.validateSampleParams(5, random, true, BigInteger.ONE));
        assertDoesNotThrow(() -> Util.validateSampleParams(2, random, false, BigInteger.TWO));

        assertThrows(IllegalArgumentException.class,
                () -> Util.validateSampleParams(-1, random, true, BigInteger.TEN));
        assertThrows(NullPointerException.class,
                () -> Util.validateSampleParams(1, null, true, BigInteger.TEN));
        assertThrows(IllegalArgumentException.class,
                () -> Util.validateSampleParams(1, random, true, BigInteger.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> Util.validateSampleParams(3, random, false, BigInteger.TWO));
    }
}
