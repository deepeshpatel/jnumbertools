package io.github.deepeshpatel.jnumbertools.generator.product.simple;

import io.github.deepeshpatel.jnumbertools.entrypoint.Product;

import io.github.deepeshpatel.jnumbertools.TestBase;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.Collections;
import java.util.List;

import static io.github.deepeshpatel.jnumbertools.TestBase.errMsgNullInput;
import static org.junit.jupiter.api.Assertions.*;

class SimpleProductBuilderTest {

    private final List<String> setA = List.of("A", "B");
    private final List<Integer> setB = List.of(1, 2, 3);

    @Test
    void allDimensionsAreSuppliedAtConstruction() {
        var builder = Product.simple(new List<?>[]{setA, setB});
        assertEquals(BigInteger.valueOf(6), builder.count());
        assertThrows(NullPointerException.class, () -> Product.simple(new List<?>[]{setA, (List<?>) null}));
        assertEquals(BigInteger.ZERO, Product.simple(new List<?>[]{setA, Collections.emptyList()}).count());
    }

    @Test
    void lexOrder() {
        var builder = Product.simple(new List<?>[]{setA});

        // Test returns generator (not null)
        assertNotNull(builder.lexOrder());

        // Test can be called multiple times
        var gen1 = builder.lexOrder();
        var gen2 = builder.lexOrder();
        assertNotSame(gen1, gen2);
    }

    @Test
    void lexOrderMth() {
        var builder = Product.simple(new List<?>[]{setA, setB});

        // Test returns generator for valid params
        assertNotNull(builder.lexOrderMth(2, 1));

        // Test fail fast for invalid params
        assertThrows(IllegalArgumentException.class, () -> builder.lexOrderMth(0, 1));
        assertThrows(IllegalArgumentException.class, () -> builder.lexOrderMth(-1, 1));
        assertThrows(IllegalArgumentException.class, () -> builder.lexOrderMth(1, -1));

        BigInteger total = builder.count();
        assertThrows(IllegalArgumentException.class, () -> builder.lexOrderMth(1, total.intValue() + 1));
    }

    @Test
    void byRanks() {
        var builder = Product.simple(new List<?>[]{setA, setB});

        // Test returns generator for valid ranks
        var ranks = List.of(BigInteger.ZERO, BigInteger.ONE);
        assertNotNull(builder.byRanks(ranks));
    }

    @Test
    void choice() {
        var builder = Product.simple(new List<?>[]{setA, setB});

        // Test returns generator for valid sample size
        assertNotNull(builder.choice(5, TestBase.random));

        // Test negative sample size throws
        assertThrows(IllegalArgumentException.class, () -> builder.choice(-1, TestBase.random));

        // Zero sample size is valid and yields no results.
        assertTrue(builder.choice(0, TestBase.random).stream().toList().isEmpty());
    }

    @Test
    void sample() {
        var builder = Product.simple(new List<?>[]{setA, setB});

        // Test returns generator for valid sample size
        assertNotNull(builder.sample(4, TestBase.random));

        // Test negative sample size throws
        assertThrows(IllegalArgumentException.class, () -> builder.sample(-1, TestBase.random));

        // Test sample size > count throws
        BigInteger total = builder.count();
        assertThrows(IllegalArgumentException.class, () -> builder.sample(total.intValue() + 1, TestBase.random));
    }

    @Test
    void count() {
        var builder = Product.simple(new List<?>[]{setA, setB});
        assertEquals(BigInteger.valueOf(6), builder.count());

        // A × ∅ = ∅, so count should be 0
        var builderWithEmpty = Product.simple(new List<?>[]{setA, Collections.emptyList()});
        assertEquals(BigInteger.ZERO, builderWithEmpty.count());  // Changed from ONE to ZERO

        // ValidationRules.md: ANY dimension that is empty makes the product empty, a single one included
        var emptyBuilder = Product.simple(new List<?>[]{Collections.emptyList()});
        assertEquals(BigInteger.ZERO, emptyBuilder.count());
        assertTrue(emptyBuilder.isEmpty());
    }
}
