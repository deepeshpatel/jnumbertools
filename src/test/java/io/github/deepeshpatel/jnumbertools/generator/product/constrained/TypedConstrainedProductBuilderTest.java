package io.github.deepeshpatel.jnumbertools.generator.product.constrained;

import io.github.deepeshpatel.jnumbertools.datastructure.Tuple2;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple5;
import io.github.deepeshpatel.jnumbertools.entrypoint.Product;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TypedConstrainedProductBuilderTest {

    @Test
    void oneDimensionProducesASelectionList() {
        List<String> first = Product.constrained()
                .distinct(2, List.of("A", "B", "C"))
                .lexOrder()
                .iterator()
                .next();

        assertEquals(List.of("A", "B"), first);
    }

    @Test
    void twoDimensionsProduceTupleOfSelectionLists() {
        List<Tuple2<List<String>, List<Integer>>> results = Product.constrained()
                .distinct(2, List.of("A", "B", "C"))
                .multiSelect(2, List.of(1, 2))
                .lexOrder()
                .stream()
                .toList();

        assertEquals(new Tuple2<>(List.of("A", "B"), List.of(1, 1)), results.get(0));
        assertEquals(new Tuple2<>(List.of("A", "B"), List.of(1, 2)), results.get(1));
        assertEquals(new Tuple2<>(List.of("A", "C"), List.of(1, 1)), results.get(3));
        assertThrows(UnsupportedOperationException.class, () -> results.get(0).first().add("C"));
        assertThrows(UnsupportedOperationException.class, () -> results.get(0).second().add(3));
    }

    @Test
    void inRangeKeepsVariableLengthSelectionsSeparate() {
        List<Tuple2<List<String>, List<Integer>>> results = Product.constrained()
                .inRange(0, 2, List.of("X", "Y"))
                .distinct(1, List.of(10, 20))
                .lexOrder()
                .stream()
                .toList();

        assertEquals(new Tuple2<>(List.of(), List.of(10)), results.get(0));
        assertEquals(new Tuple2<>(List.of("X"), List.of(10)), results.get(2));
        assertEquals(new Tuple2<>(List.of("X", "Y"), List.of(20)), results.get(7));
    }

    @Test
    void rankAndStrideViewsPreserveTheSameTypedShape() {
        var builder = Product.constrained()
                .distinct(2, List.of("A", "B", "C"))
                .distinct(1, List.of(1, 2));

        var all = builder.lexOrder().stream().toList();
        var byRanks = builder.byRanks(List.of(BigInteger.ZERO, BigInteger.valueOf(2)))
                .stream().toList();
        var everyOther = builder.lexOrderMth(2, 0).stream().toList();

        assertEquals(List.of(all.get(0), all.get(2)), byRanks);
        assertEquals(List.of(all.get(0), all.get(2), all.get(4)), everyOther);
    }
    @Test
    void fiveDimensionsRetainTypedSelectionComponents() {
        List<Tuple5<List<String>, List<Integer>, List<Double>, List<Boolean>, List<Character>>> results =
                Product.constrained()
                        .distinct(1, List.of("A"))
                        .distinct(1, List.of(1))
                        .multiSelect(1, List.of(2.0))
                        .inRange(1, 1, List.of(true, false))
                        .distinct(1, List.of('x', 'y'))
                        .lexOrder()
                        .stream()
                        .toList();

        assertEquals(new Tuple5<>(List.of("A"), List.of(1), List.of(2.0), List.of(true), List.of('x')),
                results.get(0));
    }


    @Test
    void rankConvenienceOverloadsUseTheSameTypedResultWrapper() {
        var builder = Product.constrained()
                .distinct(1, List.of("A", "B", "C"))
                .distinct(1, List.of(1, 2));

        var expected = builder.byRanks(List.of(BigInteger.ZERO, BigInteger.valueOf(2)))
                .stream().toList();

        assertEquals(expected, builder.byRanks("0", "2").stream().toList());
        assertEquals(expected, builder.byRanks(0L, 2L).stream().toList());
    }

    @Test
    void typedChoiceAndSamplePreserveDimensionBoundaries() {
        var builder = Product.constrained()
                .distinct(1, List.of("A", "B", "C"))
                .multiSelect(1, List.of(1, 2, 3));

        var chosen = builder.choice(12, new Random(10)).stream().toList();
        var sampled = builder.sample(4, new Random(11)).stream().toList();

        assertEquals(12, chosen.size());
        assertEquals(4, sampled.size());
        assertEquals(4, sampled.stream().distinct().count());
        assertThrows(UnsupportedOperationException.class, () -> chosen.get(0).first().add("D"));
        assertThrows(UnsupportedOperationException.class, () -> chosen.get(0).second().add(4));
        assertThrows(UnsupportedOperationException.class, () -> sampled.get(0).first().add("D"));
    }

    @Test
    void typedChoiceAndSampleAcceptZeroAndReturnEmptyGenerators() {
        var builder = Product.constrained().distinct(1, List.of("A", "B"));
        assertTrue(builder.choice(0, new Random(1)).stream().toList().isEmpty());
        assertTrue(builder.sample(0, new Random(2)).stream().toList().isEmpty());

        var empty = Product.constrained().distinct(1, List.<String>of());
        assertTrue(empty.choice(0, new Random(3)).stream().toList().isEmpty());
        assertTrue(empty.sample(0, new Random(4)).stream().toList().isEmpty());
    }

    @Test
    void zeroSelectionFromEmptyInputStillHasOneEmptyResultForPositiveSampling() {
        var zeroSelection = Product.constrained().distinct(0, List.<String>of());

        assertEquals(BigInteger.ONE, zeroSelection.count());
        assertEquals(List.of(List.of(), List.of()),
                zeroSelection.choice(2, new Random(21)).stream().toList());
        assertEquals(List.of(List.of()),
                zeroSelection.sample(1, new Random(22)).stream().toList());
    }

    @Test
    void typedProductKeepsAddingDimensionsAfterAnEarlyEmptyDimension() {
        var builder = Product.constrained()
                .distinct(1, List.<String>of())
                .distinct(1, List.of(1, 2))
                .multiSelect(2, List.of("x", "y"))
                .inRange(0, 1, List.of(true, false));

        // The chain remains typed through four dimensions even though the first dimension is empty.
        assertEquals(BigInteger.ZERO, builder.count());
        assertTrue(builder.isEmpty());
        assertTrue(builder.lexOrder().stream().toList().isEmpty());
    }

    @Test
    void typedGeneratorsAreReIterableAndReturnImmutableSelections() {
        var builder = Product.constrained()
                .distinct(1, List.of("A", "B"))
                .distinct(1, List.of(1, 2));

        var lex = builder.lexOrder();
        var expected = lex.stream().toList();
        assertEquals(expected, lex.stream().toList());
        assertThrows(UnsupportedOperationException.class, () -> expected.get(0).first().add("C"));

        var stride = builder.lexOrderMth(2, 0);
        var strideResults = stride.stream().toList();
        assertEquals(strideResults, stride.stream().toList());
        assertThrows(UnsupportedOperationException.class, () -> strideResults.get(0).first().add("C"));

        var ranks = builder.byRanks(List.of(BigInteger.ZERO, BigInteger.ONE));
        var rankResults = ranks.stream().toList();
        assertEquals(rankResults, ranks.stream().toList());
        assertThrows(UnsupportedOperationException.class, () -> rankResults.get(0).second().add(3));

        var choices = builder.choice(5, new Random(12));
        var choiceResults = choices.stream().toList();
        assertEquals(5, choiceResults.size());
        assertEquals(5, choices.stream().count());
        assertThrows(UnsupportedOperationException.class, () -> choiceResults.get(0).second().add(3));

        var samples = builder.sample(2, new Random(13));
        var sampleResults = samples.stream().toList();
        assertEquals(2, sampleResults.size());
        assertEquals(2, samples.stream().count());
        assertThrows(UnsupportedOperationException.class, () -> sampleResults.get(0).first().add("C"));
    }

    @Test
    void typedFiveDimensionBuilderTransitionsToUntypedAtSixDimensions() {
        var five = Product.constrained()
                .distinct(1, List.of("A"))
                .distinct(1, List.of(1))
                .distinct(1, List.of(2L))
                .distinct(1, List.of(true))
                .distinct(1, List.of('x'));

        Tuple5<List<String>, List<Integer>, List<Long>, List<Boolean>, List<Character>> tuple =
                five.lexOrder().stream().findFirst().orElseThrow();
        assertEquals(new Tuple5<>(List.of("A"), List.of(1), List.of(2L), List.of(true), List.of('x')), tuple);

        ConstrainedProductBuilder six = five.distinct(1, List.of(3.0));
        assertEquals(BigInteger.ONE, six.count());
        assertEquals(List.of("A", 1, 2L, true, 'x', 3.0), six.lexOrder().stream().findFirst().orElseThrow());
    }

    @Test
    void typedBuilderRejectsDelegateWithWrongDimensionCount() {
        var oneDimension = new ConstrainedProductBuilder(
                1, List.of("A", "B"), false, new io.github.deepeshpatel.jnumbertools.datastructure.Calculator());

        assertThrows(IllegalArgumentException.class,
                () -> new ConstrainedProductBuilder.Typed2<>(oneDimension));
    }

    @Test
    void rankViewsKeepVariableLengthSelectionsSeparate() {
        var builder = Product.constrained()
                .inRange(0, 2, List.of("X", "Y"))
                .distinct(1, List.of(10, 20));

        var all = builder.lexOrder().stream().toList();
        var byRanks = builder.byRanks(List.of(BigInteger.ZERO, BigInteger.valueOf(2), BigInteger.valueOf(7)))
                .stream().toList();

        assertEquals(List.of(all.get(0), all.get(2), all.get(7)), byRanks);
    }

}
