/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product;

import io.github.deepeshpatel.jnumbertools.datastructure.Tuple2;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple3;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple4;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple5;
import io.github.deepeshpatel.jnumbertools.entrypoint.Product;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TypedProductApiTest {

    private static void acceptInteger(Integer value) { }
    private static void acceptPair(Tuple2<Integer, String> value) { }
    private static void acceptTriple(Tuple3<Integer, String, Boolean> value) { }
    private static void acceptQuad(Tuple4<Integer, String, Boolean, Integer> value) { }
    private static void acceptFive(Tuple5<Integer, String, Boolean, Integer, String> value) { }

    @Test
    void simpleProductInfersScalarAndTupleTypesForIterableAndStream() {
        List<Integer> numbers = List.of(1, 2);
        List<String> words = List.of("one", "two");
        List<Boolean> flags = List.of(true, false);

        Product.simple(numbers).lexOrder().forEach(TypedProductApiTest::acceptInteger);

        var pairs = Product.simple(numbers, words).lexOrder();
        pairs.forEach(TypedProductApiTest::acceptPair);
        pairs.stream().forEach(TypedProductApiTest::acceptPair);
        assertEquals(new Tuple2<>(1, "one"), pairs.stream().findFirst().orElseThrow());

        var triples = Product.simple(numbers, words, flags).lexOrder();
        triples.forEach(TypedProductApiTest::acceptTriple);
        triples.stream().forEach(TypedProductApiTest::acceptTriple);
        assertEquals(new Tuple3<>(1, "one", true), triples.stream().findFirst().orElseThrow());

        var quads = Product.simple(numbers, words, flags, numbers).lexOrder();
        quads.forEach(TypedProductApiTest::acceptQuad);
        quads.stream().forEach(TypedProductApiTest::acceptQuad);

        var fives = Product.simple(numbers, words, flags, numbers, words).lexOrder();
        fives.forEach(TypedProductApiTest::acceptFive);
        fives.stream().forEach(TypedProductApiTest::acceptFive);
    }

    @Test
    void pairwiseConditionalRulesKeepTheTypedTupleResult() {
        List<Integer> numbers = List.of(1, 2, 3);
        List<String> words = List.of("one", "two");

        var product = Product.conditional(numbers, words)
                .when(numbers).is(2).then(words).is("two");

        product.lexOrder().forEach(TypedProductApiTest::acceptPair);
        product.lexOrder().stream().forEach(TypedProductApiTest::acceptPair);
        assertEquals(List.of(new Tuple2<>(1, "one"), new Tuple2<>(1, "two"),
                        new Tuple2<>(2, "two"), new Tuple2<>(3, "one"), new Tuple2<>(3, "two")),
                product.lexOrder().stream().toList());
    }

    @Test
    void pairwiseConditionalProductsSupportThreeFourAndFiveTypedDimensions() {
        List<Integer> numbers = List.of(1, 2);
        List<String> words = List.of("one", "two");
        List<Boolean> flags = List.of(true, false);
        List<Character> letters = List.of('x', 'y');
        List<Long> ids = List.of(10L, 20L);

        var three = Product.conditional(numbers, words, flags)
                .when(numbers).is(1).then(words).is("one")
                .when(words).is("two").then(flags).is(true);
        List<Tuple3<Integer, String, Boolean>> expectedThree = List.of(
                new Tuple3<>(1, "one", true), new Tuple3<>(1, "one", false),
                new Tuple3<>(2, "one", true), new Tuple3<>(2, "one", false),
                new Tuple3<>(2, "two", true));
        assertEquals(expectedThree, three.lexOrder().stream().toList());
        assertEquals(expectedThree, three.lexOrder().stream().toList());

        var four = Product.conditional(numbers, words, flags, letters)
                .when(numbers).is(1).then(words).is("one")
                .when(flags).is(false).then(letters).is('x');
        assertEquals(9, four.count().intValueExact());
        assertEquals(9, four.lexOrder().stream().count());

        var five = Product.conditional(numbers, words, flags, letters, ids)
                .when(numbers).is(1).then(words).is("one")
                .when(flags).is(false).then(letters).is('x')
                .when(letters).is('y').then(ids).is(20L);
        assertEquals(15, five.count().intValueExact());
        List<Tuple5<Integer, String, Boolean, Character, Long>> fiveResults = five.lexOrder().stream().toList();
        assertEquals(five.count().intValueExact(), fiveResults.size());
    }

    @Test
    void typedLambdaRulesSupportOneThroughFiveDimensions() {
        List<Integer> a = List.of(0, 1);
        List<Integer> b = List.of(0, 1);
        List<Integer> c = List.of(0, 1);
        List<Integer> d = List.of(0, 1);
        List<Integer> e = List.of(0, 1);

        var one = Product.conditional(a).withLambda(a).when(value -> value == 1);
        assertEquals(List.of(1), one.lexOrder().stream().toList());

        var two = Product.conditional(a, b).withLambda(a, b).when((x, y) -> x == 0 || y == 0);
        List<Tuple2<Integer, Integer>> twoResults = two.lexOrder().stream().toList();
        assertEquals(3, two.count().intValueExact());
        assertEquals(3, twoResults.size());

        var three = Product.conditional(a, b, c).withLambda(a, b, c)
                .when((x, y, z) -> x + y + z < 3);
        List<Tuple3<Integer, Integer, Integer>> threeResults = three.lexOrder().stream().toList();
        assertEquals(7, three.count().intValueExact());
        assertEquals(7, threeResults.size());

        var four = Product.conditional(a, b, c, d).withLambda(a, b, c, d)
                .when((w, x, y, z) -> w + x + y + z <= 2);
        List<Tuple4<Integer, Integer, Integer, Integer>> fourResults = four.lexOrder().stream().toList();
        assertEquals(11, four.count().intValueExact());
        assertEquals(11, fourResults.size());

        var five = Product.conditional(a, b, c, d, e).withLambda(a, b, c, d, e)
                .when((v, w, x, y, z) -> v + w + x + y + z <= 2);
        List<Tuple5<Integer, Integer, Integer, Integer, Integer>> fiveResults = five.lexOrder().stream().toList();
        assertEquals(16, five.count().intValueExact());
        assertEquals(16, fiveResults.size());
    }

    @Test
    void typedScopedLambdaPredicatesPreserveTheirTypedBuilderAndUseOnlyScopedValues() {
        List<Integer> a = new java.util.ArrayList<>(List.of(0, 1));
        List<Integer> b = new java.util.ArrayList<>(List.of(0, 1));
        List<Integer> c = new java.util.ArrayList<>(List.of(0, 1));
        List<Integer> d = new java.util.ArrayList<>(List.of(0, 1));
        List<Integer> e = new java.util.ArrayList<>(List.of(0, 1));

        var builder = Product.conditional(a, b, c, d, e).withLambda(a, b, c, d, e)
                .when(a, c, e).matches((x, y, z) -> x == 0 || y == 0 || z == 0)
                .when(b, d).matches((x, y) -> x <= y);

        List<Tuple5<Integer, Integer, Integer, Integer, Integer>> results = builder.lexOrder().stream().toList();
        assertEquals(21, builder.count().intValueExact());
        assertEquals(21, results.size());
    }

    @Test
    void pairwiseAndLambdaTypedGeneratorViewsAreReIterable() {
        List<Integer> a = List.of(0, 1, 2);
        List<String> b = List.of("x", "y", "z");

        var pairwise = Product.conditional(a, b).when(a).is(0).then(b).is("x");
        var pairwiseLex = pairwise.lexOrder();
        assertEquals(pairwiseLex.stream().toList(), pairwiseLex.stream().toList());
        var pairwiseStride = pairwise.lexOrderMth(2, 0);
        assertEquals(pairwiseStride.stream().toList(), pairwiseStride.stream().toList());
        var pairwiseRanks = pairwise.byRanks(List.of(java.math.BigInteger.ZERO, java.math.BigInteger.ONE));
        assertEquals(pairwiseRanks.stream().toList(), pairwiseRanks.stream().toList());
        var pairwiseChoice = pairwise.choice(5, new java.util.Random(1));
        assertEquals(5, pairwiseChoice.stream().count());
        assertEquals(5, pairwiseChoice.stream().count());
        var pairwiseSample = pairwise.sample(2, new java.util.Random(2));
        assertEquals(2, pairwiseSample.stream().count());
        assertEquals(2, pairwiseSample.stream().count());

        var lambda = Product.conditional(a, b).withLambda(a, b)
                .when((x, y) -> x != 0 || y.equals("x"));
        var lambdaLex = lambda.lexOrder();
        assertEquals(lambdaLex.stream().toList(), lambdaLex.stream().toList());
        var lambdaStride = lambda.lexOrderMth(2, 0);
        assertEquals(lambdaStride.stream().toList(), lambdaStride.stream().toList());
        var lambdaRanks = lambda.byRanks(List.of(java.math.BigInteger.ZERO, java.math.BigInteger.ONE));
        assertEquals(lambdaRanks.stream().toList(), lambdaRanks.stream().toList());
        var lambdaChoice = lambda.choice(5, new java.util.Random(3));
        assertEquals(5, lambdaChoice.stream().count());
        assertEquals(5, lambdaChoice.stream().count());
        var lambdaSample = lambda.sample(2, new java.util.Random(4));
        assertEquals(2, lambdaSample.stream().count());
        assertEquals(2, lambdaSample.stream().count());
    }

    @Test
    void sixDimensionLambdaUsesArrayBasedBuilder() {
        List<Integer> a = List.of(0, 1);
        List<Integer> b = List.of(0, 1);
        List<Integer> c = List.of(0, 1);
        List<Integer> d = List.of(0, 1);
        List<Integer> e = List.of(0, 1);
        List<Integer> f = List.of(0, 1);

        var builder = Product.conditional(a, b, c, d, e, f).withLambda()
                .when(values -> (Integer) values[0] <= (Integer) values[5]);
        assertEquals(48, builder.count().intValueExact());
    }

    @Test
    void typedLambdaRulesKeepTheTypedTupleResult() {
        List<Integer> numbers = List.of(1, 2, 3);
        List<String> words = List.of("one", "two");

        var product = Product.conditional(numbers, words)
                .withLambda(numbers, words)
                .when((number, word) -> number != 2 || word.equals("two"));

        product.lexOrder().forEach(TypedProductApiTest::acceptPair);
        product.lexOrder().stream().forEach(TypedProductApiTest::acceptPair);
        assertEquals(List.of(new Tuple2<>(1, "one"), new Tuple2<>(1, "two"),
                        new Tuple2<>(2, "two"), new Tuple2<>(3, "one"), new Tuple2<>(3, "two")),
                product.lexOrder().stream().toList());
    }
    @Test
    void typedAndUntypedProductOverloadsAndConversionsRemainDistinct() {
        List<Integer> numbers = List.of(1, 2);
        List<String> words = List.of("one", "two");

        Integer scalar = Product.simple(numbers).lexOrder().stream().findFirst().orElseThrow();
        Tuple2<Integer, String> pair = Product.simple(numbers, words)
                .lexOrder().stream().findFirst().orElseThrow();
        assertEquals(1, scalar);
        assertEquals(new Tuple2<>(1, "one"), pair);

        io.github.deepeshpatel.jnumbertools.generator.product.simple.SimpleProductBuilder untypedSimple =
                Product.simple(new List<?>[] {numbers, words});
        List<Object> simpleResult = untypedSimple.lexOrder().stream().findFirst().orElseThrow();
        assertEquals(List.of(1, "one"), simpleResult);

        List<Object> convertedSimple = Product.simple(numbers, words).toUntyped()
                .lexOrder().stream().findFirst().orElseThrow();
        assertEquals(simpleResult, convertedSimple);

        io.github.deepeshpatel.jnumbertools.generator.product.conditional.ConditionalProductBuilder untypedConditional =
                Product.conditional(new List<?>[] {numbers, words});
        List<Object> conditionalResult = untypedConditional.lexOrder().stream().findFirst().orElseThrow();
        assertEquals(List.of(1, "one"), conditionalResult);

        List<Object> convertedConditional = Product.conditional(numbers, words).toUntyped()
                .lexOrder().stream().findFirst().orElseThrow();
        assertEquals(conditionalResult, convertedConditional);
    }

}
