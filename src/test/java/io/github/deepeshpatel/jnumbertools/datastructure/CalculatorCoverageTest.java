/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.datastructure;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorCoverageTest {

    private final Calculator calculator = new Calculator();

    @Test
    void coversAdditionalArithmeticBoundaryCases() {
        assertEquals(BigInteger.ONE, calculator.power(BigInteger.TWO, BigInteger.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.power(BigInteger.TWO, BigInteger.valueOf(-1)));
        assertEquals(BigInteger.ZERO, calculator.restrictedDerangementCount(4, -1));
        assertEquals(BigInteger.valueOf(24), calculator.multinomial(1, 1, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> calculator.multinomial(1, -1));
        assertArrayEquals(
                new BigInteger[]{BigInteger.ONE, BigInteger.ONE, BigInteger.valueOf(2), BigInteger.valueOf(4)},
                calculator.telephoneTable(3));
        assertThrows(IllegalArgumentException.class, () -> calculator.subFactorial(-1));
    }

    @Test
    void gcdAndLcmHandleNullAndZeroEntriesAsDocumented() {
        assertEquals(BigInteger.valueOf(6), Calculator.gcd(BigInteger.valueOf(-18), null, BigInteger.valueOf(24)));
        assertEquals(BigInteger.ZERO, Calculator.gcd((BigInteger) null));
        assertThrows(IllegalArgumentException.class, Calculator::gcd);

        assertEquals(BigInteger.ZERO, Calculator.lcm(BigInteger.valueOf(6), null));
        assertEquals(BigInteger.ZERO, Calculator.lcm(BigInteger.valueOf(6), BigInteger.ZERO));
        assertEquals(BigInteger.valueOf(12), Calculator.lcm(BigInteger.valueOf(-3), BigInteger.valueOf(4)));
        assertThrows(IllegalArgumentException.class, Calculator::lcm);
    }

    @Test
    void memoizedMultisetCountHandlesItsBaseCasesAndRecursiveCase() {
        int[] multiplicities = {1, 2};
        int[] suffixSums = {3, 2, 0};
        TwoLevelMap<Integer, Integer, BigInteger> memo = new TwoLevelMap<>();

        assertEquals(BigInteger.ONE, Calculator.multisetCombinationsCountWithMemo(
                0, 0, multiplicities, memo, suffixSums));
        assertEquals(BigInteger.ZERO, Calculator.multisetCombinationsCountWithMemo(
                3, 1, multiplicities, memo, suffixSums));
        assertEquals(BigInteger.ZERO, Calculator.multisetCombinationsCountWithMemo(
                1, 2, multiplicities, memo, suffixSums));
        assertEquals(BigInteger.ONE, Calculator.multisetCombinationsCountWithMemo(
                2, 1, multiplicities, memo, suffixSums));
        assertEquals(BigInteger.valueOf(2), Calculator.multisetCombinationsCountWithMemo(
                2, 0, multiplicities, memo, suffixSums));
    }
}
