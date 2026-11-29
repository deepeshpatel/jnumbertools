package io.github.deepeshpatel.jnumbertools.generator.product.simple;

import io.github.deepeshpatel.jnumbertools.entrypoint.Product;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TypedSimpleProductBuilderTest {

    @Test
    void infersTypesForTwoThroughFiveDimensions() {
        List<String> names = List.of("Ada");
        List<Integer> ages = List.of(30);
        List<Double> scores = List.of(98.5);
        List<Boolean> active = List.of(true);
        List<Character> grades = List.of('A');

        List<String> seen = new ArrayList<>();

        Product.simple(names, ages).lexOrder()
                .forEach((name, age) -> seen.add(name.toUpperCase() + age.intValue()));

        Product.simple(names, ages, scores).lexOrder()
                .forEach((name, age, score) -> seen.add(name.toUpperCase() + age.intValue() + score.doubleValue()));

        Product.simple(names, ages, scores, active).lexOrder()
                .forEach((name, age, score, enabled) ->
                        seen.add(name.toUpperCase() + age.intValue() + score.doubleValue() + enabled));

        Product.simple(names, ages, scores, active, grades).lexOrder()
                .forEach((name, age, score, enabled, grade) ->
                        seen.add(name.toUpperCase() + age.intValue() + score.doubleValue() + enabled + grade));

        assertEquals(4, seen.size());
    }

    @Test
    void typedForEachIsAvailableForRankBasedIterationToo() {
        List<String> names = List.of("Ada", "Lin");
        List<Integer> ages = List.of(30, 31);
        List<String> seen = new ArrayList<>();

        Product.simple(names, ages).byRanks(0L, 3L)
                .forEach((name, age) -> seen.add(name + age));

        assertEquals(List.of("Ada30", "Lin31"), seen);
    }

    @Test
    void oneDimensionUsesTypedValueConsumer() {
        List<String> seen = new ArrayList<>();
        Product.simple(List.of("Ada", "Lin")).forEachValue(String::toUpperCase);
        Product.simple(List.of("Ada", "Lin")).forEachValue(seen::add);
        assertEquals(List.of("Ada", "Lin"), seen);
    }
}
