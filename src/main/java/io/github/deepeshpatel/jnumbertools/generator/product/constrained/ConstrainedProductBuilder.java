/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.constrained;

import io.github.deepeshpatel.jnumbertools.datastructure.Calculator;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple2;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple3;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple4;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple5;
import io.github.deepeshpatel.jnumbertools.builders.CombinationsBuilder;
import io.github.deepeshpatel.jnumbertools.builders.SubsetsBuilder;
import io.github.deepeshpatel.jnumbertools.generator.base.*;
import io.github.deepeshpatel.jnumbertools.generator.numbers.BigIntegerChoice;
import io.github.deepeshpatel.jnumbertools.generator.numbers.BigIntegerSample;
import io.github.deepeshpatel.jnumbertools.generator.product.CartesianProductByRanks;
import io.github.deepeshpatel.jnumbertools.generator.product.simple.SimpleProductBuilder;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Objects;
import java.util.function.Function;

/**
 * Builder for generating constrained Cartesian products where each dimension can have
 * complex constraints like distinct combinations, multi-select (repetitive) combinations,
 * or subsets within a size range.
 *
 * <h2>Mathematical Rules for Empty Dimensions</h2>
 * <pre>
 * ┌──────────────────────────────────────┬───────────┬──────────────┬───────────┐
 * │ Scenario                             │ count()   │ iterator     │ isEmpty() │
 * ├──────────────────────────────────────┼───────────┼──────────────┼───────────┤
 * │ No dimensions                        │ 1         │ [[]]         │ false     │
 * │ Single dimension with count=0        │ 0         │ []           │ true      │
 * │ Multiple dims, all count>0           │ Π counts  │ products     │ false     │
 * │ Multiple dims, any count=0           │ 0         │ []           │ true      │
 * └──────────────────────────────────────┴───────────┴──────────────┴───────────┘
 * </pre>
 *
 * <p>
 * <strong>Optimization:</strong> Once any dimension becomes empty (count=0),
 * the entire product is known to be empty. Further dimensions are ignored
 * and an empty builder is returned immediately.
 * </p>
 *
 * @see SimpleProductBuilder
 * @see CartesianProductByRanks
 * @author Deepesh Patel
 */
@SuppressWarnings({"unchecked"})
public final class ConstrainedProductBuilder implements Builder<Object> {

    /**
     * Most tuples, over all dimensions together, that lexOrder() keeps in memory for fast restarts. Capped by the
     * heap (a tuple needs roughly 200 bytes; 2048 per budgeted tuple leaves a wide margin), so a small JVM
     * materializes less. Only speed depends on this value, never the results.
     */
    private static final long MATERIALIZE_BUDGET = Math.min(250_000L, Runtime.getRuntime().maxMemory() / 2048);

    private final List<Builder<?>> builders;
    /** Number of dimensions supplied by the caller, including dimensions omitted after the product becomes empty. */
    private final int dimensionCount;
    private final Calculator calculator;
    private final boolean isEmptyProduct;
    private final BigInteger cachedCount;   // pre-computed; count() is called frequently
    private final int[] sortedOrder;        // dimension indices ascending by count; fixed at construction

    /**
     * Creates a constrained-product builder with an initial combination dimension.
     *
     * @param n number of elements selected for the initial dimension
     * @param elements source elements for the initial dimension
     * @param isMultiSelect {@code true} to allow repeated selections; {@code false} for unique selections
     * @param calculator calculator used for combinatorial counts and shared memoization
     */
    public ConstrainedProductBuilder(int n, List<?> elements, boolean isMultiSelect, Calculator calculator) {
        Util.validateInput(elements);
        Util.validateNotNegative(n, "quantity");   // also for an empty element list, which skips Combinations' own check
        this.calculator = calculator;
        this.builders = new ArrayList<>();
        Builder<?> firstBuilder;
        if (elements.isEmpty()) {
            firstBuilder = new EmptyBuilder(n);
        } else {
            firstBuilder = isMultiSelect
                    ? new CombinationsBuilder(calculator).repetitive(n, elements)
                    : new CombinationsBuilder(calculator).unique(n, elements);
        }
        this.builders.add(firstBuilder);
        this.dimensionCount = 1;
        this.isEmptyProduct = firstBuilder.isEmpty();
        this.cachedCount = computeCount(this.builders, this.isEmptyProduct);
        this.sortedOrder = computeSortedOrder(this.builders);
    }

    /**
     * Creates a constrained-product builder with an initial subset dimension.
     *
     * @param from minimum subset size, inclusive
     * @param to maximum subset size, inclusive
     * @param elements source elements from which subsets are formed
     * @param calculator calculator used for combinatorial counts and shared memoization
     */
    public ConstrainedProductBuilder(int from, int to, List<?> elements, Calculator calculator) {
        this.calculator = calculator;
        this.builders = new ArrayList<>();
        Builder<?> firstBuilder = new SubsetsBuilder(calculator).of(elements).inRange(from, to);
        this.builders.add(firstBuilder);
        this.dimensionCount = 1;
        this.isEmptyProduct = firstBuilder.isEmpty();
        this.cachedCount = computeCount(this.builders, this.isEmptyProduct);
        this.sortedOrder = computeSortedOrder(this.builders);
    }

    /**
     * Private constructor for creating new instances with existing data. Both the count and the sorted
     * dimension order are supplied by the caller so that {@link #append(Builder)} does not redo the work
     * already done by the previous builder; only the new dimension's contribution is computed there.
     */
    private ConstrainedProductBuilder(List<Builder<?>> builders, Calculator calculator,
                                      boolean isEmptyProduct, BigInteger cachedCount, int[] sortedOrder,
                                      int dimensionCount) {
        this.builders = builders;
        this.dimensionCount = dimensionCount;
        this.calculator = calculator;
        this.isEmptyProduct = isEmptyProduct;
        this.cachedCount = cachedCount;
        this.sortedOrder = sortedOrder;
    }

    // ── count helper ────────────────────────────────────────────────────────

    private static BigInteger computeCount(List<Builder<?>> builders, boolean isEmptyProduct) {
        if (isEmptyProduct)      return BigInteger.ZERO;
        if (builders.isEmpty())  return BigInteger.ONE;
        return builders.stream()
                .map(Builder::count)
                .reduce(BigInteger.ONE, BigInteger::multiply);
    }

    /**
     * Dimension indices ordered by dimension size (smallest first), used by
     * {@link ConstrainedProductGenerator#iterator()} to decide which dimensions to keep in memory.
     * Computed once per builder; the underlying dimension counts never change after construction.
     */
    private static int[] computeSortedOrder(List<Builder<?>> builders) {
        int n = builders.size();
        if (n == 0) return new int[0];
        Integer[] boxed = new Integer[n];
        for (int i = 0; i < n; i++) boxed[i] = i;
        Arrays.sort(boxed, Comparator.comparing(i -> builders.get(i).count()));
        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = boxed[i];
        return order;
    }

    /**
     * Inserts {@code newIndex} into {@code order} at the first position where the existing dimension's
     * count exceeds {@code newCount}. Stable: dimensions of equal count stay in insertion order.
     */
    private static int[] insertSorted(int[] order, int newIndex, BigInteger newCount,
                                      List<Builder<?>> existingBuilders) {
        int insertAt = order.length;
        for (int i = 0; i < order.length; i++) {
            if (existingBuilders.get(order[i]).count().compareTo(newCount) > 0) {
                insertAt = i;
                break;
            }
        }
        int[] result = new int[order.length + 1];
        System.arraycopy(order, 0, result, 0, insertAt);
        result[insertAt] = newIndex;
        System.arraycopy(order, insertAt, result, insertAt + 1, order.length - insertAt);
        return result;
    }

    // ── Dimension chaining ───────────────────────────────────────────────────

    /**
     * Adds a dimension containing unique combinations of the supplied elements.
     * <p>The arguments are validated even when the product is already empty. If the
     * existing product is empty, it remains empty and the dimension is not retained.</p>
     *
     * @param quantity number of elements in each combination
     * @param elements source elements for the new dimension
     * @return a new builder with the dimension appended
     */
    public ConstrainedProductBuilder distinct(int quantity, List<?> elements) {
        Util.validateInput(elements);
        Util.validateNotNegative(quantity, "quantity");
        // Building the dimension validates it (null elements, sizes) and snapshots the list.
        Builder<?> newBuilder = elements.isEmpty()
                ? new EmptyBuilder(quantity)
                : new CombinationsBuilder(calculator).unique(quantity, elements);
        return append(newBuilder);
    }

    /**
     * Adds a dimension containing combinations with repetition of the supplied elements.
     * <p>The arguments are validated even when the product is already empty. If the
     * existing product is empty, it remains empty and the dimension is not retained.</p>
     *
     * @param quantity number of elements in each combination
     * @param elements source elements for the new dimension
     * @return a new builder with the dimension appended
     */
    public ConstrainedProductBuilder multiSelect(int quantity, List<?> elements) {
        Util.validateInput(elements);
        Util.validateNotNegative(quantity, "quantity");
        Builder<?> newBuilder = elements.isEmpty()
                ? new EmptyBuilder(quantity)
                : new CombinationsBuilder(calculator).repetitive(quantity, elements);
        return append(newBuilder);
    }

    /**
     * Adds a dimension containing subsets whose sizes fall within the specified inclusive range.
     * <p>The arguments are validated even when the product is already empty. If the
     * existing product is empty, it remains empty and the dimension is not retained.</p>
     *
     * @param from minimum subset size, inclusive
     * @param to maximum subset size, inclusive
     * @param elements source elements for the new dimension
     * @return a new builder with the dimension appended
     */
    public ConstrainedProductBuilder inRange(int from, int to, List<?> elements) {
        Util.validateInput(elements);
        // Building the dimension validates the range and the elements and snapshots the list.
        return append(new SubsetsBuilder(calculator).of(elements).inRange(from, to));
    }

    /**
     * Adds an already validated dimension. An already-empty product stays empty, so nothing is added to it.
     * The new count and sorted order are computed incrementally from the previous builder's values, so
     * chaining n dimensions is O(n) multiplications total rather than O(n²).
     */
    private ConstrainedProductBuilder append(Builder<?> newDimension) {
        if (isEmptyProduct) {
            // An empty product stays empty; the existing arrays are still valid.
            return new ConstrainedProductBuilder(builders, calculator, true, BigInteger.ZERO, sortedOrder, dimensionCount + 1);
        }
        List<Builder<?>> newBuilders = new ArrayList<>(this.builders);
        newBuilders.add(newDimension);
        int newIndex = this.builders.size();          // position of the new dimension in newBuilders
        BigInteger newDimCount = newDimension.count();
        BigInteger newCount = newDimension.isEmpty()
                ? BigInteger.ZERO
                : cachedCount.multiply(newDimCount);
        int[] newOrder = insertSorted(sortedOrder, newIndex, newDimCount, this.builders);
        return new ConstrainedProductBuilder(newBuilders, calculator, newDimension.isEmpty(), newCount, newOrder, dimensionCount + 1);
    }

    /**
     * Generates results while preserving the selection made by each dimension.
     * This view is used by the typed constrained-product API; the existing {@link #lexOrder()}
     * continues to return the historical flattened list representation.
     */
    StreamableIterable<List<Object>> lexOrderDimensions() {
        return new AbstractGenerator<>(Collections.emptyList()) {
            @Override
            public Iterator<List<List<Object>>> iterator() {
                if (isEmptyProduct) {
                    return Collections.emptyIterator();
                }
                return new ConstrainedProductGenerator().dimensionIterator();
            }
        };
    }

    /** Returns every m-th rank with each dimension's selection kept separate. */
    StreamableIterable<List<Object>> lexOrderMthDimensions(BigInteger m, BigInteger start) {
        Util.validateLexOrderMthParams(m, start, cachedCount);
        return byRanksDimensions(new EveryMthIterable(start, m, cachedCount));
    }

    /** Returns the supplied ranks with each dimension's selection kept separate. */
    StreamableIterable<List<Object>> byRanksDimensions(Iterable<BigInteger> ranks) {
        Util.validateByRanksParams(ranks);
        return new AbstractGenerator<>(Collections.emptyList()) {
            @Override
            public Iterator<List<List<Object>>> iterator() {
                return dimensionRankIterator(ranks);
            }
        };
    }

    /** Generates a random sample with replacement, preserving dimension boundaries. */
    StreamableIterable<List<Object>> choiceDimensions(int sampleSize, Random random) {
        return byRanksDimensions(new BigIntegerChoice(cachedCount, sampleSize, random));
    }

    /** Generates a random sample without replacement, preserving dimension boundaries. */
    StreamableIterable<List<Object>> sampleDimensions(int sampleSize, Random random) {
        return byRanksDimensions(new BigIntegerSample(cachedCount, sampleSize, random));
    }

    private Iterator<List<List<Object>>> dimensionRankIterator(Iterable<BigInteger> ranks) {
        return new Iterator<>() {
            private final Iterator<BigInteger> rankIterator = ranks.iterator();
            private final BigInteger[] counts = builders.stream().map(Builder::count).toArray(BigInteger[]::new);
            private Iterator<List<Object>>[] dimensions;
            private RankSlot[] slots;

            @Override
            public boolean hasNext() {
                return rankIterator.hasNext();
            }

            @Override
            public List<List<Object>> next() {
                if (!hasNext()) {
                    throw new java.util.NoSuchElementException();
                }
                BigInteger rank = rankIterator.next();
                if (isEmptyProduct) {
                    throw new IllegalArgumentException("Product is empty - no ranks available");
                }
                if (rank.signum() < 0 || rank.compareTo(cachedCount) >= 0) {
                    throw new IllegalArgumentException(
                            "Rank " + rank + " out of bounds [0, " + cachedCount + ")");
                }
                if (dimensions == null) {
                    openDimensions();
                }

                @SuppressWarnings("unchecked")
                List<Object>[] parts = (List<Object>[]) new List<?>[builders.size()];
                BigInteger remaining = rank;
                for (int i = builders.size() - 1; i >= 0; i--) {
                    BigInteger[] qr = remaining.divideAndRemainder(counts[i]);
                    slots[i].value = qr[1];
                    parts[i] = dimensions[i].next();
                    remaining = qr[0];
                }
                List<List<Object>> result = new ArrayList<>(parts.length);
                for (List<Object> part : parts) {
                    result.add(List.copyOf(part));
                }
                return Collections.unmodifiableList(result);
            }

            @SuppressWarnings("unchecked")
            private void openDimensions() {
                int size = builders.size();
                dimensions = (Iterator<List<Object>>[]) new Iterator<?>[size];
                slots = new RankSlot[size];
                for (int i = 0; i < size; i++) {
                    slots[i] = new RankSlot();
                    dimensions[i] = (Iterator<List<Object>>) (Iterator<?>)
                            builders.get(i).byRanks(slots[i]).iterator();
                }
            }
        };
    }

    private static final class RankSlot implements Iterable<BigInteger>, Iterator<BigInteger> {
        private BigInteger value;

        @Override public Iterator<BigInteger> iterator() { return this; }
        @Override public boolean hasNext() { return true; }
        @Override public BigInteger next() { return value; }
    }

    // ── Builder interface ────────────────────────────────────────────────────

    @Override
    public StreamableIterable<Object> lexOrder() {
        if (isEmptyProduct) {
            return new StreamableIteratorImpl<>(Collections.emptyIterator());
        }
        return new ConstrainedProductGenerator();
    }

    @Override
    public CartesianProductByRanks<Object> lexOrderMth(BigInteger m, BigInteger start) {
        Util.validateLexOrderMthParams(m, start, cachedCount);
        if (isEmptyProduct) {
            return new CartesianProductByRanks<>(
                    (List<Builder<Object>>) (List) builders,
                    Collections.emptyList()
            );
        }
        return new CartesianProductByRanks<>(
                (List<Builder<Object>>) (List) builders,
                new EveryMthIterable(start, m, cachedCount)
        );
    }

    @Override
    public CartesianProductByRanks<Object> byRanks(Iterable<BigInteger> ranks) {
        Util.validateByRanksParams(ranks);
        return new CartesianProductByRanks<>((List<Builder<Object>>) (List<?>) builders, ranks);
    }

    @Override
    public BigInteger count() {
        return cachedCount;
    }

    @Override
    public boolean isEmpty() {
        return isEmptyProduct;
    }

    /**
     * Generates a random sample of products with replacement using custom random generator.
     *
     * @param sampleSize the number of products to generate
     * @param random     the random generator to use
     * @return a StreamableIterable for the sampled products
     * @throws IllegalArgumentException if sampleSize is negative or a positive choice is requested from an empty product
     * @throws NullPointerException     if random is null
     */
    @Override
    public CartesianProductByRanks<Object> choice(int sampleSize, Random random) {
        // BigIntegerChoice rejects negative sizes, positive requests from an empty domain, and null random sources.
        return new CartesianProductByRanks(
                (List<Builder<Object>>) (List) builders,
                new BigIntegerChoice(cachedCount, sampleSize, random)
        );
    }

    /**
     * Generates a random sample of unique products without replacement using custom random generator.
     *
     * @param sampleSize the number of unique products to generate
     * @param random     the random generator to use
     * @return a StreamableIterable for the sampled products
     * @throws IllegalArgumentException if sampleSize is negative, exceeds the total number of products,
     *                                  or a positive sample is requested from an empty product
     * @throws NullPointerException     if random is null
     */
    @Override
    public CartesianProductByRanks<Object> sample(int sampleSize, Random random) {
        // BigIntegerSample rejects negative sizes, sampleSize > count and null random sources.
        return new CartesianProductByRanks(
                (List<Builder<Object>>) (List) builders,
                new BigIntegerSample(cachedCount, sampleSize, random)
        );
    }

    // ── ConstrainedProductGenerator ─────────────────────────────────────────

    private class ConstrainedProductGenerator extends AbstractGenerator<Object> {

        ConstrainedProductGenerator() {
            super(Collections.emptyList());
        }

        Iterator<List<List<Object>>> dimensionIterator() {
            int n = builders.size();
            Iterable<List<Object>>[] dimensions = new Iterable[n];
            long remaining = MATERIALIZE_BUDGET;
            for (int i : sortedOrder) {
                Builder<?> dimension = builders.get(i);
                BigInteger count = dimension.count();
                if (i > 0 && count.compareTo(BigInteger.valueOf(remaining)) <= 0) {
                    remaining -= count.longValue();
                    dimensions[i] = (List<List<Object>>) (List<?>) dimension.lexOrder().stream().toList();
                } else {
                    dimensions[i] = () -> (Iterator<List<Object>>) (Iterator<?>) dimension.lexOrder().iterator();
                }
            }
            return new ConstrainedProduct(Arrays.asList(dimensions)).dimensionIterator();
        }

        @Override
        @SuppressWarnings("unchecked")
        public Iterator<List<Object>> iterator() {
            // A dimension is restarted every time a dimension to its left moves. Restarting a dimension that is
            // held in memory is a plain list iteration; restarting a lazy one regenerates its tuples, which costs
            // about twice as much per product tuple. So the smallest dimensions are kept in memory, as long as
            // all of them together stay within MATERIALIZE_BUDGET tuples, and every other dimension (for example
            // C(34,17), which can never fit) is generated lazily and never materialized.
            // The first dimension is never restarted - it is traversed once - so keeping it in memory would only
            // cost time up front, and it is always lazy.
            //
            // sortedOrder was computed once at builder construction (and updated incrementally on each and*()),
            // so this method performs no per-call sort or count() comparisons.
            int n = builders.size();

            Iterable<List<Object>>[] dimensions = new Iterable[n];
            long remaining = MATERIALIZE_BUDGET;
            for (int i : sortedOrder) {
                Builder<?> dimension = builders.get(i);
                BigInteger count = dimension.count();
                if (i > 0 && count.compareTo(BigInteger.valueOf(remaining)) <= 0) {
                    remaining -= count.longValue();
                    dimensions[i] = (List<List<Object>>) (List<?>) dimension.lexOrder().stream().toList();
                } else {
                    dimensions[i] = () -> (Iterator<List<Object>>) (Iterator<?>) dimension.lexOrder().iterator();
                }
            }
            return new ConstrainedProduct(Arrays.asList(dimensions)).iterator();
        }
    }


    // ── Typed result views ───────────────────────────────────────────────────

    /**
     * Common typed view over a constrained-product builder.
     *
     * @param <T> result type produced by one constrained product
     */
    public abstract static class TypedBuilder<T> {
        /** Builder that supplies the dimensions and product operations for this typed view. */
        protected final ConstrainedProductBuilder delegate;
        private final Function<List<List<Object>>, T> mapper;

        /**
         * Creates a typed view over a constrained-product builder.
         * @param delegate underlying builder
         * @param expectedDimensions number of dimensions required by this typed view
         * @param mapper converts the dimension selections into the typed result
         */
        protected TypedBuilder(
                ConstrainedProductBuilder delegate,
                int expectedDimensions,
                Function<List<List<Object>>, T> mapper) {
            this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
            if (delegate.dimensionCount != expectedDimensions) {
                throw new IllegalArgumentException(
                        "Expected " + expectedDimensions + " dimensions but got " + delegate.dimensionCount);
            }
            this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
        }

        /**
         * Generates every product in lexicographic order.
         * @return all products in lexicographic order
         */
        public TypedStreamableIterable<T> lexOrder() {
            return TypedStreamableIterable.map(delegate.lexOrderDimensions(), mapper);
        }

        /**
         * Returns every {@code m}-th product in lexicographic rank order.
         * @param m rank interval; must be positive
         * @param start zero-based starting rank
         * @return products at the selected ranks
         */
        public TypedStreamableIterable<T> lexOrderMth(long m, long start) {
            return lexOrderMth(BigInteger.valueOf(m), BigInteger.valueOf(start));
        }

        /**
         * Returns every {@code m}-th product in lexicographic rank order.
         * @param m rank interval; must be positive
         * @param start zero-based starting rank
         * @return products at the selected ranks
         */
        public TypedStreamableIterable<T> lexOrderMth(BigInteger m, BigInteger start) {
            return TypedStreamableIterable.map(delegate.lexOrderMthDimensions(m, start), mapper);
        }

        /**
         * Returns products at the supplied zero-based ranks.
         * @param ranks ranks to resolve, in requested output order
         * @return products at those ranks
         */
        public TypedStreamableIterable<T> byRanks(Iterable<BigInteger> ranks) {
            return TypedStreamableIterable.map(delegate.byRanksDimensions(ranks), mapper);
        }

        /**
         * Generates products at the specified ranks, expressed as decimal strings.
         *
         * @param ranks decimal representations of the requested ranks
         * @return an iterable over the products at those ranks
         */
        public TypedStreamableIterable<T> byRanks(List<String> ranks) {
            Objects.requireNonNull(ranks, "ranks must not be null");
            List<BigInteger> converted = new ArrayList<>(ranks.size());
            for (String rank : ranks) {
                converted.add(new BigInteger(Objects.requireNonNull(rank, "rank must not be null")));
            }
            return byRanks(converted);
        }

        /**
         * Generates products at the specified ranks, expressed as decimal strings.
         *
         * @param ranks decimal representations of the requested ranks
         * @return an iterable over the products at those ranks
         */
        public TypedStreamableIterable<T> byRanks(String... ranks) {
            Objects.requireNonNull(ranks, "ranks must not be null");
            return byRanks(Arrays.asList(ranks));
        }

        /**
         * Generates products at the specified ranks, expressed as {@code long} values.
         *
         * @param ranks requested zero-based ranks
         * @return an iterable over the products at those ranks
         */
        public TypedStreamableIterable<T> byRanks(long... ranks) {
            Objects.requireNonNull(ranks, "ranks must not be null");
            List<BigInteger> converted = new ArrayList<>(ranks.length);
            for (long rank : ranks) {
                converted.add(BigInteger.valueOf(rank));
            }
            return byRanks(converted);
        }

        /**
         * Selects products uniformly at random with replacement.
         * @param sampleSize number of selections
         * @param random source of randomness
         * @return randomly selected products
         */
        public TypedStreamableIterable<T> choice(int sampleSize, Random random) {
            return TypedStreamableIterable.map(delegate.choiceDimensions(sampleSize, random), mapper);
        }

        /**
         * Selects products uniformly at random without replacement.
         * @param sampleSize number of distinct selections
         * @param random source of randomness
         * @return randomly selected products
         */
        public TypedStreamableIterable<T> sample(int sampleSize, Random random) {
            return TypedStreamableIterable.map(delegate.sampleDimensions(sampleSize, random), mapper);
        }

        /**
         * Returns the exact number of products represented by this builder.
         * @return exact product count
         */
        public BigInteger count() {
            return delegate.count();
        }

        /**
         * Checks whether this product contains no tuples.
         * @return {@code true} if the product is empty
         */
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        /**
         * Returns the underlying list-based builder for adding a sixth or later dimension.
         *
         * @return the untyped constrained-product builder
         */
        public ConstrainedProductBuilder toUntyped() {
            return delegate;
        }

        /**
         * Returns one dimension with its element type restored.
         * @param dimensions product dimensions
         * @param index zero-based dimension index
         * @param <A> element type in the selected dimension
         * @return selected dimension
         */
        @SuppressWarnings("unchecked")
        protected static <A> List<A> dimension(List<List<Object>> dimensions, int index) {
            return (List<A>) (List<?>) dimensions.get(index);
        }
    }

    /**
     * Typed constrained-product builder over one dimension.
     * @param <A> element type of the first dimension
     */
    public static final class Typed1<A> extends TypedBuilder<List<A>> {
        /**
         * Creates a typed view over a one-dimension constrained-product builder.
         *
         * @param delegate underlying builder containing exactly one dimension
         */
        public Typed1(ConstrainedProductBuilder delegate) {
            super(delegate, 1, dimensions -> dimension(dimensions, 0));
        }

        /**
         * Adds a unique-combination dimension.
         * @param quantity number of selected elements
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed2<A, NEXT> distinct(int quantity, List<NEXT> elements) {
            return new Typed2<>(delegate.distinct(quantity, elements));
        }

        /**
         * Adds a combination-with-repetition dimension.
         * @param quantity number of selected elements
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed2<A, NEXT> multiSelect(int quantity, List<NEXT> elements) {
            return new Typed2<>(delegate.multiSelect(quantity, elements));
        }

        /**
         * Adds a subset-range dimension.
         * @param from minimum subset size, inclusive
         * @param to maximum subset size, inclusive
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed2<A, NEXT> inRange(int from, int to, List<NEXT> elements) {
            return new Typed2<>(delegate.inRange(from, to, elements));
        }
    }

    /**
     * Typed constrained-product builder over two dimensions.
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     */
    public static final class Typed2<A, B> extends TypedBuilder<Tuple2<List<A>, List<B>>> {
        /**
         * Creates a typed view over a d2-dimension constrained product.
         * @param delegate underlying builder with the required number of dimensions
         */
        public Typed2(ConstrainedProductBuilder delegate) {
            super(delegate, 2, dimensions -> new Tuple2<>(
                    dimension(dimensions, 0), dimension(dimensions, 1)));
        }

        /**
         * Adds a unique-combination dimension.
         * @param quantity number of selected elements
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed3<A, B, NEXT> distinct(int quantity, List<NEXT> elements) {
            return new Typed3<>(delegate.distinct(quantity, elements));
        }

        /**
         * Adds a combination-with-repetition dimension.
         * @param quantity number of selected elements
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed3<A, B, NEXT> multiSelect(int quantity, List<NEXT> elements) {
            return new Typed3<>(delegate.multiSelect(quantity, elements));
        }

        /**
         * Adds a subset-range dimension.
         * @param from minimum subset size, inclusive
         * @param to maximum subset size, inclusive
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed3<A, B, NEXT> inRange(int from, int to, List<NEXT> elements) {
            return new Typed3<>(delegate.inRange(from, to, elements));
        }
    }

    /**
     * Typed constrained-product builder over three dimensions.
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     */
    public static final class Typed3<A, B, C> extends TypedBuilder<Tuple3<List<A>, List<B>, List<C>>> {
        /**
         * Creates a typed view over a d3-dimension constrained product.
         * @param delegate underlying builder with the required number of dimensions
         */
        public Typed3(ConstrainedProductBuilder delegate) {
            super(delegate, 3, dimensions -> new Tuple3<>(
                    dimension(dimensions, 0), dimension(dimensions, 1), dimension(dimensions, 2)));
        }

        /**
         * Adds a unique-combination dimension.
         * @param quantity number of selected elements
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed4<A, B, C, NEXT> distinct(int quantity, List<NEXT> elements) {
            return new Typed4<>(delegate.distinct(quantity, elements));
        }

        /**
         * Adds a combination-with-repetition dimension.
         * @param quantity number of selected elements
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed4<A, B, C, NEXT> multiSelect(int quantity, List<NEXT> elements) {
            return new Typed4<>(delegate.multiSelect(quantity, elements));
        }

        /**
         * Adds a subset-range dimension.
         * @param from minimum subset size, inclusive
         * @param to maximum subset size, inclusive
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed4<A, B, C, NEXT> inRange(int from, int to, List<NEXT> elements) {
            return new Typed4<>(delegate.inRange(from, to, elements));
        }
    }

    /**
     * Typed constrained-product builder over four dimensions.
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     * @param <D> element type of the fourth dimension
     */
    public static final class Typed4<A, B, C, D>
            extends TypedBuilder<Tuple4<List<A>, List<B>, List<C>, List<D>>> {
        /**
         * Creates a typed view over a d4-dimension constrained product.
         * @param delegate underlying builder with the required number of dimensions
         */
        public Typed4(ConstrainedProductBuilder delegate) {
            super(delegate, 4, dimensions -> new Tuple4<>(
                    dimension(dimensions, 0), dimension(dimensions, 1),
                    dimension(dimensions, 2), dimension(dimensions, 3)));
        }

        /**
         * Adds a unique-combination dimension.
         * @param quantity number of selected elements
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed5<A, B, C, D, NEXT> distinct(int quantity, List<NEXT> elements) {
            return new Typed5<>(delegate.distinct(quantity, elements));
        }

        /**
         * Adds a combination-with-repetition dimension.
         * @param quantity number of selected elements
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed5<A, B, C, D, NEXT> multiSelect(int quantity, List<NEXT> elements) {
            return new Typed5<>(delegate.multiSelect(quantity, elements));
        }

        /**
         * Adds a subset-range dimension.
         * @param from minimum subset size, inclusive
         * @param to maximum subset size, inclusive
         * @param elements source elements for the new dimension
         * @param <NEXT> element type of the new dimension
         * @return typed builder with the additional dimension
         */
        public <NEXT> Typed5<A, B, C, D, NEXT> inRange(int from, int to, List<NEXT> elements) {
            return new Typed5<>(delegate.inRange(from, to, elements));
        }
    }

    /**
     * Typed constrained-product builder over five dimensions.
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     * @param <D> element type of the fourth dimension
     * @param <E> element type of the fifth dimension
     */
    public static final class Typed5<A, B, C, D, E>
            extends TypedBuilder<Tuple5<List<A>, List<B>, List<C>, List<D>, List<E>>> {
        /**
         * Creates a typed view over a d5-dimension constrained product.
         * @param delegate underlying builder with the required number of dimensions
         */
        public Typed5(ConstrainedProductBuilder delegate) {
            super(delegate, 5, dimensions -> new Tuple5<>(
                    dimension(dimensions, 0), dimension(dimensions, 1), dimension(dimensions, 2),
                    dimension(dimensions, 3), dimension(dimensions, 4)));
        }

        /** Adds a sixth or later dimension and continues with the untyped builder. */
        /**
         * Adds a unique-combination dimension.
         * @param quantity number of selected elements
         * @param elements source elements for the new dimension
         * @return builder with the dimension appended
         */
        public ConstrainedProductBuilder distinct(int quantity, List<?> elements) {
            return delegate.distinct(quantity, elements);
        }

        /** Adds a sixth or later dimension and continues with the untyped builder. */
        /**
         * Adds a combination-with-repetition dimension.
         * @param quantity number of selected elements
         * @param elements source elements for the new dimension
         * @return builder with the dimension appended
         */
        public ConstrainedProductBuilder multiSelect(int quantity, List<?> elements) {
            return delegate.multiSelect(quantity, elements);
        }

        /** Adds a sixth or later dimension and continues with the untyped builder. */
        /**
         * Adds a subset dimension with sizes in the inclusive range.
         * @param from minimum subset size
         * @param to maximum subset size
         * @param elements source elements for the new dimension
         * @return builder with the dimension appended
         */
        public ConstrainedProductBuilder inRange(int from, int to, List<?> elements) {
            return delegate.inRange(from, to, elements);
        }
    }


    // ── EmptyBuilder ─────────────────────────────────────────────────────────

    /**
     * Empty builder for dimensions with no valid combinations.
     */
    private static class EmptyBuilder implements Builder<Object> {

        private final BigInteger count;
        private final boolean isEmpty;

        EmptyBuilder(int quantity) {
            this.count   = quantity > 0 ? BigInteger.ZERO : BigInteger.ONE;
            this.isEmpty = quantity > 0;
        }

        @Override public BigInteger count()  { return count; }
        @Override public boolean   isEmpty() { return isEmpty; }

        @Override
        public AbstractGenerator<Object> lexOrder() {
            return new AbstractGenerator<>(Collections.emptyList()) {
                @Override
                public Iterator<List<Object>> iterator() {
                    return isEmpty ? Collections.emptyIterator() : Util.emptyListIterator();
                }
            };
        }

        @Override
        public StreamableIterable<Object> lexOrderMth(BigInteger m, BigInteger start) {
            if (isEmpty) {
                return new StreamableIteratorImpl<>(Collections.emptyIterator());
            }
            // quantity=0 case: only rank 0 exists
            if (start.equals(BigInteger.ZERO) && m.equals(BigInteger.ONE)) {
                return new StreamableIteratorImpl<>(Util.emptyListIterator());
            }
            return new StreamableIteratorImpl<>(Collections.emptyIterator());
        }

        @Override
        public StreamableIterable<Object> byRanks(Iterable<BigInteger> ranks) {
            Util.validateByRanksParams(ranks);
            // quantity > 0: no element at all (count 0), so every rank is out of range.
            // quantity = 0: exactly one element, the empty list, at rank 0.
            return new StreamableIteratorImpl<>(new Iterator<>() {
                private final Iterator<BigInteger> rankIterator = ranks.iterator();

                @Override
                public boolean hasNext() {
                    return rankIterator.hasNext();
                }

                @Override
                public List<Object> next() {
                    BigInteger rank = rankIterator.next();
                    if (rank.signum() < 0 || rank.compareTo(count) >= 0) {
                        throw new IllegalArgumentException("Rank " + rank + " out of bounds [0, " + count + ")");
                    }
                    return Collections.emptyList();
                }
            });
        }

        @Override
        public StreamableIterable<Object> choice(int sampleSize, Random random) {
            return byRanks(new BigIntegerChoice(count, sampleSize, random));
        }

        @Override
        public StreamableIterable<Object> sample(int sampleSize, Random random) {
            return byRanks(new BigIntegerSample(count, sampleSize, random));
        }
    }
}
