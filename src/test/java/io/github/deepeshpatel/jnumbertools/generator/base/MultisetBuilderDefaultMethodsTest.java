/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.base;

import io.github.deepeshpatel.jnumbertools.generator.combination.multiset.MultisetCombinationBuilder;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MultisetBuilderDefaultMethodsTest {

    @Test
    void rankConvenienceOverloadsDelegateToBigIntegerRanks() {
        LinkedHashMap<String, Integer> options = new LinkedHashMap<>();
        options.put("A", 2);
        options.put("B", 2);
        MultisetBuilder<String> builder = new MultisetCombinationBuilder<>(options, 2);

        var expected = toList(builder.byRanks(List.of(java.math.BigInteger.ZERO, java.math.BigInteger.valueOf(2))));

        assertEquals(expected, toList(builder.byRanks(List.of("0", "2"))));
        assertEquals(expected, toList(builder.byRanks("0", "2")));
        assertEquals(expected, toList(builder.byRanks(0L, 2L)));
    }

    private static <T> List<T> toList(Iterable<T> iterable) {
        return StreamSupport.stream(iterable.spliterator(), false).toList();
    }
}
