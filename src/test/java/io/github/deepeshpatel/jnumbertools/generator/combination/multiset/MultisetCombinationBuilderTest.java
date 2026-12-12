package io.github.deepeshpatel.jnumbertools.generator.combination.multiset;

import io.github.deepeshpatel.jnumbertools.TestBase;
import io.github.deepeshpatel.jnumbertools.builders.CombinationsBuilder;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.LinkedHashMap;

import static io.github.deepeshpatel.jnumbertools.TestBase.calculator;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

class MultisetCombinationBuilderTest {

    /*
    -------------------------------------------------------------------------------
    Multiset Combination Builder Validation Rules
    -------------------------------------------------------------------------------
    Method        | Input Validation                                  | Throws
    --------------|---------------------------------------------------|------------------
    lexOrder()    | none                                              | -
    lexOrderMth() | m ≤ 0                                             | IllegalArgumentException
                  | start < 0                                         | IllegalArgumentException
                  | start ≥ count()                                   | IllegalArgumentException
    byRanks()     | null ranks                                        | IllegalArgumentException
    choice()      | sampleSize < 0                                    | IllegalArgumentException
                  | sampleSize = 0                                    | accepted, yields nothing
    sample()      | sampleSize < 0                                    | IllegalArgumentException
                  | sampleSize = 0                                    | accepted, yields nothing
                  | sampleSize > count()                              | IllegalArgumentException
    count()       | none (always valid)                               | -
    */

    private final CombinationsBuilder combinationsBuilder = new CombinationsBuilder(calculator);
    private final LinkedHashMap<String, Integer> options = new LinkedHashMap<>();
    private final MultisetCombinationBuilder<String> builder;

    {
        options.put("A", 3);
        options.put("B", 2);
        options.put("C", 1);
        builder = combinationsBuilder.multiset(options, 2);
    }

    @Test
    void lexOrder() {
        assertNotNull(builder.lexOrder());
        var gen1 = builder.lexOrder();
        var gen2 = builder.lexOrder();
        assertNotSame(gen1, gen2);
    }

    @Test
    void lexOrderMth() {
        // Valid parameters should not throw
        assertNotNull(builder.lexOrderMth(BigInteger.valueOf(2), BigInteger.ONE));

        // m <= 0
        assertThrows(IllegalArgumentException.class, () ->
                builder.lexOrderMth(BigInteger.ZERO, BigInteger.ONE));
        assertThrows(IllegalArgumentException.class, () ->
                builder.lexOrderMth(BigInteger.valueOf(-1), BigInteger.ONE));

        // start < 0
        assertThrows(IllegalArgumentException.class, () ->
                builder.lexOrderMth(BigInteger.ONE, BigInteger.valueOf(-1)));

        // start >= count
        assertThrows(IllegalArgumentException.class, () ->
                builder.lexOrderMth(BigInteger.ONE, builder.count()));
        assertThrows(IllegalArgumentException.class, () ->
                builder.lexOrderMth(BigInteger.ONE, builder.count().add(BigInteger.ONE)));
    }

    @Test
    void byRanks() {
        // Valid ranks
        var ranks = List.of(BigInteger.ZERO, BigInteger.ONE, BigInteger.valueOf(2));
        assertNotNull(builder.byRanks(ranks));
    }

    @Test
    void choice() {
        // Valid sample size
        assertNotNull(builder.choice(3, TestBase.random));

        // Zero is accepted; negative sizes are invalid.
        assertTrue(builder.choice(0, TestBase.random).stream().toList().isEmpty());
        assertThrows(IllegalArgumentException.class, () ->
                builder.choice(-1, TestBase.random));

        // Note: sampleSize > total is allowed for choice (with replacement)
    }

    @Test
    void sample() {
        // Valid sample size
        assertNotNull(builder.sample(3, TestBase.random));

        // Zero is accepted; negative sizes are invalid.
        assertTrue(builder.sample(0, TestBase.random).stream().toList().isEmpty());
        assertThrows(IllegalArgumentException.class, () ->
                builder.sample(-1, TestBase.random));

        // sampleSize > total
        int tooLarge = builder.count().intValue() + 1;
        assertThrows(IllegalArgumentException.class, () ->
                builder.sample(tooLarge, TestBase.random));
    }

    @Test
    void emptyDomainAcceptsZeroSizeSamplingOnly() {
        var oneAvailable = new LinkedHashMap<String, Integer>();
        oneAvailable.put("A", 1);
        var emptyDomain = combinationsBuilder.multiset(oneAvailable, 2);

        assertEquals(BigInteger.ZERO, emptyDomain.count());
        assertTrue(emptyDomain.choice(0, TestBase.random).stream().toList().isEmpty());
        assertTrue(emptyDomain.sample(0, TestBase.random).stream().toList().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> emptyDomain.choice(1, TestBase.random));
        assertThrows(IllegalArgumentException.class, () -> emptyDomain.sample(1, TestBase.random));
    }

    @Test
    void count() {
        // Normal case: {A=3, B=2, C=1} with r=2
        assertTrue(builder.count().compareTo(BigInteger.ZERO) > 0);

        // r = 0 -> always 1
        var zeroRBuilder = combinationsBuilder.multiset(options, 0);
        assertEquals(BigInteger.ONE, zeroRBuilder.count());

        // Empty map, r = 0 -> 1
        var emptyZeroBuilder = combinationsBuilder.multiset(new LinkedHashMap<>(), 0);
        assertEquals(BigInteger.ONE, emptyZeroBuilder.count());

        // Empty map, r > 0 -> 0
        var emptyPositiveBuilder = combinationsBuilder.multiset(new LinkedHashMap<>(), 2);
        assertEquals(BigInteger.ZERO, emptyPositiveBuilder.count());

        // r > total available -> 0
        var greaterRBuilder = combinationsBuilder.multiset(options, 10);
        assertEquals(BigInteger.ZERO, greaterRBuilder.count());

        // Single element with frequency
        var singleOptions = new LinkedHashMap<String, Integer>();
        singleOptions.put("X", 5);
        var singleBuilder = combinationsBuilder.multiset(singleOptions, 3);
        assertEquals(BigInteger.ONE, singleBuilder.count()); // Only one way to choose 3 from 5 identical items
    }

    // ---- Rules from ValidationRules.md: isEmpty, null elements, snapshot, zero frequencies, immutability ----

    @Test
    void isEmpty() {
        assertFalse(combinationsBuilder.multiset(new LinkedHashMap<String, Integer>(), 0).isEmpty()); // one empty multiset
        assertTrue(combinationsBuilder.multiset(new LinkedHashMap<String, Integer>(), 2).isEmpty());  // nothing to select from
        assertFalse(combinationsBuilder.multiset(options, 0).isEmpty());                              // [{}]
        assertFalse(combinationsBuilder.multiset(options, 6).isEmpty());                              // 3 + 2 + 1 available
        assertTrue(combinationsBuilder.multiset(options, 7).isEmpty());                               // r > sum of frequencies

        var zeroOnly = new LinkedHashMap<String, Integer>();
        zeroOnly.put("A", 0);                                                                  // zero frequency = absent
        assertTrue(combinationsBuilder.multiset(zeroOnly, 1).isEmpty());
        assertFalse(combinationsBuilder.multiset(zeroOnly, 0).isEmpty());

        // isEmpty() must agree with count() == 0 for every r
        for (int r = 0; r <= 8; r++) {
            var b = combinationsBuilder.multiset(options, r);
            assertEquals(b.count().signum() == 0, b.isEmpty(), "r=" + r);
        }
    }

    @Test
    void builderTakesSnapshotOfOptions() {
        var live = new LinkedHashMap<String, Integer>();
        live.put("a", 2);
        live.put("b", 2);
        var snapshotBuilder = combinationsBuilder.multiset(live, 2);
        BigInteger countBefore = snapshotBuilder.count();
        List<Map<String, Integer>> lexBefore = snapshotBuilder.lexOrder().stream().toList();

        live.put("a", 1);   // change an existing frequency
        live.put("c", 3);   // add a new element

        assertEquals(countBefore, snapshotBuilder.count());
        assertEquals(lexBefore, snapshotBuilder.lexOrder().stream().toList());
    }

    @Test
    void nullKeysAndNullFrequenciesAreRejectedWhenBuilderIsCreated() {
        var nullKey = new LinkedHashMap<String, Integer>();
        nullKey.put(null, 2);
        assertThrows(NullPointerException.class, () -> combinationsBuilder.multiset(nullKey, 1));

        var nullFrequency = new LinkedHashMap<String, Integer>();
        nullFrequency.put("A", null);
        assertThrows(NullPointerException.class, () -> combinationsBuilder.multiset(nullFrequency, 1));
    }

    @Test
    void zeroFrequencyIsTreatedAsAbsent() {
        var withZero = new LinkedHashMap<String, Integer>();
        withZero.put("A", 0);
        withZero.put("B", 2);
        var withoutZero = new LinkedHashMap<String, Integer>();
        withoutZero.put("B", 2);

        for (int r = 0; r <= 3; r++) {
            var a = combinationsBuilder.multiset(withZero, r);
            var b = combinationsBuilder.multiset(withoutZero, r);
            assertEquals(b.count(), a.count(), "r=" + r);
            assertEquals(b.lexOrder().stream().toList(), a.lexOrder().stream().toList(), "r=" + r);
        }
    }

    @Test
    void resultsAreImmutable() {
        for (int r : new int[]{0, 1, 3, 6, 7}) {   // r = 7 exceeds the 6 available: nothing to return
            var b = combinationsBuilder.multiset(options, r);
            List<Map<String, Integer>> all = new ArrayList<>();
            b.lexOrder().forEach(all::add);
            if (!b.isEmpty()) {
                b.lexOrderMth(2, 0).forEach(all::add);
                b.byRanks(List.of(BigInteger.ZERO)).forEach(all::add);
                b.sample(1, new Random(1)).forEach(all::add);
                b.choice(2, new Random(1)).forEach(all::add);
                assertFalse(all.isEmpty(), "r=" + r + " produced no results to check");
            }
            for (Map<String, Integer> combination : all) {
                assertThrows(UnsupportedOperationException.class, () -> combination.put("Z", 1), "r=" + r);
            }
        }
    }

    @Test
    void resultsAreImmutable_forLargeR() {
        // r >= 1000 is generated by a different iterator (frequency-vector based) than small r
        var big = new LinkedHashMap<String, Integer>();
        big.put("A", 1000);
        big.put("B", 1000);

        List<Map<String, Integer>> firstFew = combinationsBuilder.multiset(big, 1000).lexOrder().stream().limit(3).toList();

        assertEquals(3, firstFew.size());
        for (Map<String, Integer> combination : firstFew) {
            assertThrows(UnsupportedOperationException.class, () -> combination.put("Z", 1));
        }
    }

    @Test
    void byRanksAndCountAgreeWithLexOrderForManyShapes() {
        Random random = new Random(3);
        for (int trial = 0; trial < 60; trial++) {
            var multiset = new LinkedHashMap<Integer, Integer>();
            int types = 1 + random.nextInt(6);
            int total = 0;
            for (int i = 0; i < types; i++) {
                int frequency = random.nextInt(4); // zero frequencies are dropped
                multiset.put(i, frequency);
                total += frequency;
            }
            int r = random.nextInt(total + 2);

            var builder = combinationsBuilder.multiset(multiset, r);
            List<Map<Integer, Integer>> inOrder = builder.lexOrder().stream().toList();

            assertEquals(BigInteger.valueOf(inOrder.size()), builder.count(), "count " + multiset + " r=" + r);
            assertEquals(builder.count(), builder.count(), "count is stable across calls");
            for (int rank = 0; rank < inOrder.size(); rank++) {
                var atRank = builder.byRanks(List.of(BigInteger.valueOf(rank))).stream().toList();
                assertEquals(List.of(inOrder.get(rank)), atRank, multiset + " r=" + r + " rank=" + rank);
            }
        }
    }

    @Test
    void manyDistinctTypesNeitherOverflowTheStackNorSlowDown() {
        int types = 20_000;
        var multiset = new LinkedHashMap<Integer, Integer>();
        for (int i = 0; i < types; i++) {
            multiset.put(i, 1);
        }
        var builder = combinationsBuilder.multiset(multiset, 3);

        // choosing 3 of 20,000 distinct items
        assertEquals(calculator.nCr(types, 3), builder.count());

        BigInteger last = builder.count().subtract(BigInteger.ONE);
        var ends = builder.byRanks(List.of(BigInteger.ZERO, last)).stream().toList();
        assertEquals(Map.of(0, 1, 1, 1, 2, 1), ends.get(0));
        assertEquals(Map.of(types - 3, 1, types - 2, 1, types - 1, 1), ends.get(1));
    }

    @Test
    void largeMultisetCountsMatchTheClosedForm() {
        // 3 types, each up to 400 copies, choose 400 in total: coefficient of x^400 in ((1 - x^401) / (1 - x))^3
        var multiset = new LinkedHashMap<String, Integer>();
        multiset.put("A", 400);
        multiset.put("B", 400);
        multiset.put("C", 400);
        // no type can exceed 400 when choosing 400 in total, so this is C(402, 2)
        assertEquals(calculator.nCr(402, 2), combinationsBuilder.multiset(multiset, 400).count());
        // symmetric around half of the 1,200 items
        assertEquals(combinationsBuilder.multiset(multiset, 300).count(), combinationsBuilder.multiset(multiset, 900).count());
    }
}
