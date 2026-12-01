/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.entrypoint;

import io.github.deepeshpatel.jnumbertools.datastructure.Calculator;
import io.github.deepeshpatel.jnumbertools.builders.CartesianProductBuilder;
import io.github.deepeshpatel.jnumbertools.generator.product.conditional.ConditionalProductBuilder;
import io.github.deepeshpatel.jnumbertools.generator.product.conditional.TypedConditionalProductBuilder1;
import io.github.deepeshpatel.jnumbertools.generator.product.conditional.TypedConditionalProductBuilder2;
import io.github.deepeshpatel.jnumbertools.generator.product.conditional.TypedConditionalProductBuilder3;
import io.github.deepeshpatel.jnumbertools.generator.product.conditional.TypedConditionalProductBuilder4;
import io.github.deepeshpatel.jnumbertools.generator.product.conditional.TypedConditionalProductBuilder5;
import io.github.deepeshpatel.jnumbertools.generator.product.constrained.ConstrainedProductBuilder;
import io.github.deepeshpatel.jnumbertools.generator.product.constrained.TypedConstrainedProductBuilder1;
import io.github.deepeshpatel.jnumbertools.generator.product.simple.SimpleProductBuilder;
import io.github.deepeshpatel.jnumbertools.generator.product.simple.TypedSimpleProductBuilder1;
import io.github.deepeshpatel.jnumbertools.generator.product.simple.TypedSimpleProductBuilder2;
import io.github.deepeshpatel.jnumbertools.generator.product.simple.TypedSimpleProductBuilder3;
import io.github.deepeshpatel.jnumbertools.generator.product.simple.TypedSimpleProductBuilder4;
import io.github.deepeshpatel.jnumbertools.generator.product.simple.TypedSimpleProductBuilder5;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Static entry point for Cartesian product generation.
 *
 * <h2>Simple products</h2>
 * <p>Up to five dimensions, {@code simple(...)} returns a strongly typed builder whose results are
 * {@code Tuple2}-{@code Tuple5} (or the dimension's own value type, for one dimension):</p>
 * <pre>{@code
 * Product.simple(os, browsers, networks)
 *     .lexOrder()
 *     .forEach((system, browser, network) -> { ... }); // each parameter is its own dimension's type
 * }</pre>
 * <p>More than five dimensions, or a mix of unrelated lists, falls back to the untyped,
 * varargs {@link SimpleProductBuilder}.</p>
 *
 * <h2>Constrained products</h2>
 * <p>{@code constrained()}'s first dimension is also strongly typed; each dimension's result is
 * {@code List<T>} (the chosen combination or subset), since a constrained dimension is itself a
 * combination, not a single value:</p>
 * <pre>{@code
 * Product.constrained()
 *     .ofDistinct(2, colors)
 *     .andMultiSelect(3, sizes)
 *     .lexOrder();
 * }</pre>
 *
 * <h2>Conditional products</h2>
 * <p>Up to five dimensions, {@code conditional(...)} returns a strongly typed builder; both the pairwise
 * rule DSL and the typed Lambda Engine are available, and the final result is the matching
 * {@code Tuple2}-{@code Tuple5}:</p>
 * <pre>{@code
 * Product.conditional(os, browsers, networks)
 *     .when(os).is("Linux").then(browsers).isOneOf("Firefox", "Safari")
 *     .lexOrder();
 *
 * Product.conditional(os, browsers, networks)
 *     .withLambda()
 *     .when((system, browser, network) ->
 *         !system.equals("Linux") || browser.equals("Firefox") || browser.equals("Safari"))
 *     .lexOrder();
 * }</pre>
 * <p>More than five dimensions falls back to the untyped, varargs {@link ConditionalProductBuilder}.</p>
 *
 * @see CartesianProductBuilder
 * @author Deepesh Patel
 */
public final class Product {

    private Product() {
        // Static factory class.
    }

    /**
     * Creates a simple Cartesian product over the supplied dimensions.
     *
     * @param dimensions product dimensions, in tuple order
     * @return a simple product builder
     * @throws NullPointerException if the array or any dimension is null
     * @throws IllegalArgumentException if no dimensions are supplied
     */
    public static SimpleProductBuilder simple(List<?>... dimensions) {
        Objects.requireNonNull(dimensions, "dimensions must not be null");
        if (dimensions.length == 0) {
            throw new IllegalArgumentException("At least one product dimension is required");
        }
        CartesianProductBuilder products = new CartesianProductBuilder();
        if (dimensions.length == 1) {
            return products.simpleProductOf(dimensions[0]);
        }
        return products.simpleProductOf(dimensions[0], dimensions[1],
                Arrays.copyOfRange(dimensions, 2, dimensions.length));
    }

    /**
     * Creates a strongly typed simple Cartesian product over one dimension.
     *
     * @return a typed simple-product builder whose results are the dimension's own values
     * @throws NullPointerException if {@code dimension} is null or contains a null element
     */
    public static <A> TypedSimpleProductBuilder1<A> simple(List<A> dimension) {
        return new TypedSimpleProductBuilder1<>(dimension);
    }

    /**
     * Creates a strongly typed simple Cartesian product over two dimensions.
     *
     * @return a typed simple-product builder whose results are {@code Tuple2<A, B>}
     */
    public static <A, B> TypedSimpleProductBuilder2<A, B> simple(List<A> first, List<B> second) {
        return new TypedSimpleProductBuilder1<>(first).and(second);
    }

    /**
     * Creates a strongly typed simple Cartesian product over three dimensions.
     *
     * @return a typed simple-product builder whose results are {@code Tuple3<A, B, C>}
     */
    public static <A, B, C> TypedSimpleProductBuilder3<A, B, C> simple(
            List<A> first, List<B> second, List<C> third) {
        return new TypedSimpleProductBuilder1<>(first).and(second).and(third);
    }

    /**
     * Creates a strongly typed simple Cartesian product over four dimensions.
     *
     * @return a typed simple-product builder whose results are {@code Tuple4<A, B, C, D>}
     */
    public static <A, B, C, D> TypedSimpleProductBuilder4<A, B, C, D> simple(
            List<A> first, List<B> second, List<C> third, List<D> fourth) {
        return new TypedSimpleProductBuilder1<>(first).and(second).and(third).and(fourth);
    }

    /**
     * Creates a strongly typed simple Cartesian product over five dimensions.
     *
     * <p>Five is the arity cap for the typed entry points; use {@code Product.simple(List<?>...)} for more
     * dimensions, or {@link TypedSimpleProductBuilder5#and(List)} to drop to the untyped chain.</p>
     *
     * @return a typed simple-product builder whose results are {@code Tuple5<A, B, C, D, E>}
     */
    public static <A, B, C, D, E> TypedSimpleProductBuilder5<A, B, C, D, E> simple(
            List<A> first, List<B> second, List<C> third, List<D> fourth, List<E> fifth) {
        return new TypedSimpleProductBuilder1<>(first).and(second).and(third).and(fourth).and(fifth);
    }

    /**
     * Starts a constrained-product factory using a fresh calculator.
     *
     * @return a constrained-product factory
     */
    public static Constrained constrained() {
        return constrained(new Calculator());
    }

    /**
     * Starts a constrained-product factory using the supplied calculator.
     * Reusing the same calculator across factories allows its combinatorial caches to be shared.
     *
     * @param calculator calculator shared by the constrained product dimensions
     * @return a constrained-product factory
     * @throws NullPointerException if calculator is null
     */
    public static Constrained constrained(Calculator calculator) {
        return new Constrained(calculator);
    }

    /**
     * Creates a conditional-product builder over the supplied dimensions.
     * Pairwise rules and multi-dimension predicates can be added to the builder.
     *
     * @param dimensions product dimensions, in tuple order
     * @return a conditional-product builder
     * @throws NullPointerException if the array or any dimension is null
     * @throws IllegalArgumentException if no dimensions are supplied
     */
    public static ConditionalProductBuilder conditional(List<?>... dimensions) {
        Objects.requireNonNull(dimensions, "dimensions must not be null");
        if (dimensions.length == 0) {
            throw new IllegalArgumentException("At least one product dimension is required");
        }
        CartesianProductBuilder products = new CartesianProductBuilder();
        if (dimensions.length == 1) {
            return products.conditionalProductOf(dimensions[0]);
        }
        return products.conditionalProductOf(dimensions[0], dimensions[1],
                Arrays.copyOfRange(dimensions, 2, dimensions.length));
    }

    /**
     * Creates a strongly typed conditional-product builder over one dimension.
     *
     * @return a typed conditional-product builder whose results are the dimension's own values
     * @throws NullPointerException if {@code dimension} is null or contains a null element
     */
    public static <A> TypedConditionalProductBuilder1<A> conditional(List<A> dimension) {
        return new TypedConditionalProductBuilder1<>(dimension);
    }

    /**
     * Creates a strongly typed conditional-product builder over two dimensions.
     *
     * @return a typed conditional-product builder whose results are {@code Tuple2<A, B>}
     */
    public static <A, B> TypedConditionalProductBuilder2<A, B> conditional(List<A> first, List<B> second) {
        return new TypedConditionalProductBuilder1<>(first).and(second);
    }

    /**
     * Creates a strongly typed conditional-product builder over three dimensions.
     *
     * @return a typed conditional-product builder whose results are {@code Tuple3<A, B, C>}
     */
    public static <A, B, C> TypedConditionalProductBuilder3<A, B, C> conditional(
            List<A> first, List<B> second, List<C> third) {
        return new TypedConditionalProductBuilder1<>(first).and(second).and(third);
    }

    /**
     * Creates a strongly typed conditional-product builder over four dimensions.
     *
     * @return a typed conditional-product builder whose results are {@code Tuple4<A, B, C, D>}
     */
    public static <A, B, C, D> TypedConditionalProductBuilder4<A, B, C, D> conditional(
            List<A> first, List<B> second, List<C> third, List<D> fourth) {
        return new TypedConditionalProductBuilder1<>(first).and(second).and(third).and(fourth);
    }

    /**
     * Creates a strongly typed conditional-product builder over five dimensions.
     *
     * <p>Five is the arity cap for the typed entry points; use {@code Product.conditional(List<?>...)} for
     * more dimensions, or {@link TypedConditionalProductBuilder5#and(List)} to drop to the untyped chain.</p>
     *
     * @return a typed conditional-product builder whose results are {@code Tuple5<A, B, C, D, E>}
     */
    public static <A, B, C, D, E> TypedConditionalProductBuilder5<A, B, C, D, E> conditional(
            List<A> first, List<B> second, List<C> third, List<D> fourth, List<E> fifth) {
        return new TypedConditionalProductBuilder1<>(first).and(second).and(third).and(fourth).and(fifth);
    }

    /**
     * Factory for constrained Cartesian products.
     *
     * <p>The calculator is retained and passed to every dimension created by the resulting
     * {@link ConstrainedProductBuilder}.</p>
     */
    public static final class Constrained {
        private final Calculator calculator;

        private Constrained(Calculator calculator) {
            this.calculator = Objects.requireNonNull(calculator, "calculator must not be null");
        }

        /**
         * Starts a strongly typed product whose first dimension consists of distinct combinations.
         *
         * @param quantity number of elements in each combination
         * @param elements source elements
         * @return a typed constrained-product builder, whose first dimension's typed result is
         *         {@code List<T>} (the chosen combination), not {@code T} itself
         */
        public <T> TypedConstrainedProductBuilder1<T> ofDistinct(int quantity, List<T> elements) {
            return new TypedConstrainedProductBuilder1<>(
                    new CartesianProductBuilder(calculator).constrainedProductOfDistinct(quantity, elements));
        }

        /**
         * Starts a strongly typed product whose first dimension consists of distinct combinations.
         *
         * @param quantity number of elements in each combination
         * @param elements source elements
         * @return a typed constrained-product builder
         */
        @SafeVarargs
        public final <T> TypedConstrainedProductBuilder1<T> ofDistinct(int quantity, T... elements) {
            Objects.requireNonNull(elements, "elements must not be null");
            return ofDistinct(quantity, Arrays.asList(elements));
        }

        /**
         * Starts a strongly typed product whose first dimension consists of combinations with repetition.
         *
         * @param quantity number of elements in each combination
         * @param elements source elements
         * @return a typed constrained-product builder, whose first dimension's typed result is
         *         {@code List<T>} (the chosen combination), not {@code T} itself
         */
        public <T> TypedConstrainedProductBuilder1<T> ofMultiSelect(int quantity, List<T> elements) {
            return new TypedConstrainedProductBuilder1<>(
                    new CartesianProductBuilder(calculator).constrainedProductOfMultiSelect(quantity, elements));
        }

        /**
         * Starts a strongly typed product whose first dimension consists of combinations with repetition.
         *
         * @param quantity number of elements in each combination
         * @param elements source elements
         * @return a typed constrained-product builder
         */
        @SafeVarargs
        public final <T> TypedConstrainedProductBuilder1<T> ofMultiSelect(int quantity, T... elements) {
            Objects.requireNonNull(elements, "elements must not be null");
            return ofMultiSelect(quantity, Arrays.asList(elements));
        }

        /**
         * Starts a strongly typed product whose first dimension contains subsets in the inclusive size range.
         *
         * @param from minimum subset size
         * @param to maximum subset size
         * @param elements source elements
         * @return a typed constrained-product builder, whose first dimension's typed result is
         *         {@code List<T>} (the chosen subset), not {@code T} itself
         */
        public <T> TypedConstrainedProductBuilder1<T> ofInRange(int from, int to, List<T> elements) {
            return new TypedConstrainedProductBuilder1<>(
                    new CartesianProductBuilder(calculator).constrainedProductOfInRange(from, to, elements));
        }

        /**
         * Starts a strongly typed product whose first dimension contains subsets in the inclusive size range.
         *
         * @param from minimum subset size
         * @param to maximum subset size
         * @param elements source elements
         * @return a typed constrained-product builder
         */
        @SafeVarargs
        public final <T> TypedConstrainedProductBuilder1<T> ofInRange(int from, int to, T... elements) {
            Objects.requireNonNull(elements, "elements must not be null");
            return ofInRange(from, to, Arrays.asList(elements));
        }
    }
}
