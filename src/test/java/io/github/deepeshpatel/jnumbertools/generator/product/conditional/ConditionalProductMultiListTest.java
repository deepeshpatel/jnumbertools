/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import io.github.deepeshpatel.jnumbertools.entrypoint.Product;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple3;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConditionalProductMultiListTest {

    @Test
    void pairwiseRulesKeepTheTypedTupleResult() {
        List<String> a = List.of("a0", "a1");
        List<String> b = List.of("b0", "b1");
        List<String> c = List.of("c0", "c1");

        var product = Product.conditional(a, b, c)
                .when(a).is("a1").then(c).is("c1");

        assertEquals(List.of(
                new Tuple3<>("a0", "b0", "c0"),
                new Tuple3<>("a0", "b0", "c1"),
                new Tuple3<>("a0", "b1", "c0"),
                new Tuple3<>("a0", "b1", "c1"),
                new Tuple3<>("a1", "b0", "c1"),
                new Tuple3<>("a1", "b1", "c1")
        ), product.lexOrder().stream().toList());
    }
}
