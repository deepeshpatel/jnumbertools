/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.numbersystem;

import io.github.deepeshpatel.jnumbertools.datastructure.Calculator;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

class CombinadicEqualityTest {

    private final Calculator calculator = new Calculator();

    @Test
    void equalityAndHashCodeUseTheDecimalValue() {
        Combinadic value = Combinadic.of(BigInteger.valueOf(7), 3, calculator);
        Combinadic sameValue = Combinadic.of(BigInteger.valueOf(7), 2, calculator);
        Combinadic differentValue = Combinadic.of(BigInteger.valueOf(8), 3, calculator);

        assertEquals(value, value);
        assertEquals(value, sameValue);
        assertEquals(value.hashCode(), sameValue.hashCode());
        assertNotEquals(value, differentValue);
        assertNotEquals(value, null);
        assertNotEquals(value, "7");
    }
}
