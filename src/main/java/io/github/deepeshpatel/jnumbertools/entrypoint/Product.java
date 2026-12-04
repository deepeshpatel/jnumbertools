/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.entrypoint;

import io.github.deepeshpatel.jnumbertools.datastructure.Calculator;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple2;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple3;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple4;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple5;
import io.github.deepeshpatel.jnumbertools.builders.CartesianProductBuilder;
import io.github.deepeshpatel.jnumbertools.generator.product.conditional.ConditionalProductBuilder;
import io.github.deepeshpatel.jnumbertools.generator.product.constrained.ConstrainedProductBuilder;
import io.github.deepeshpatel.jnumbertools.generator.product.simple.SimpleProductBuilder;
import io.github.deepeshpatel.jnumbertools.generator.product.simple.TypedSimpleProductBuilder;
import io.github.deepeshpatel.jnumbertools.generator.product.conditional.TypedConditionalProductBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Static entry point for Cartesian product generation.
 *
 * <h2>Simple products</h2>
 * <p>One through five dimensions use typed overloads. A one-dimensional product yields its element;
 * products with two through five dimensions yield {@link Tuple2}, {@link Tuple3}, {@link Tuple4}, or
 * {@link Tuple5}. Six or more dimensions use the list-based varargs builder.</p>
 * <pre>{@code
 * Product.simple(os, browsers).lexOrder()
 *     .forEach(tuple -> System.out.println(tuple.first() + " / " + tuple.second()));
 * }</pre>
 *
 * <h2>Constrained products</h2>
 * <p>Each dimension contributes a selection, so typed results contain a {@code List} for each dimension.
 * One through five dimensions yield a {@link List} or a {@link Tuple2}, {@link Tuple3}, {@link Tuple4},
 * or {@link Tuple5} whose components are lists. Six or more dimensions use the untyped builder.</p>
 * <pre>{@code
 * Product.constrained()
 *     .distinct(2, colors)
 *     .multiSelect(3, sizes)
 *     .lexOrder()
 *     .forEach(result -> System.out.println(result.first() + " / " + result.second()));
 * }</pre>
 *
 * <h2>Conditional products</h2>
 * <p>One through five dimensions have the same typed result shapes as simple products. The varargs
 * overload remains available for arbitrary dimension counts.</p>
 * <pre>{@code
 * Product.conditional(os, browsers, networks)
 *     .when(os).is("Linux").then(browsers).isOneOf("Firefox", "Safari")
 *     .lexOrder();
 *
 * Product.conditional(os, browsers, networks)
 *     .withLambda(os, browsers, networks)
 *     .when((system, browser, network) ->
 *         !system.equals("Linux") || browser.equals("Firefox") || browser.equals("Safari"))
 *     .lexOrder();
 * }</pre>
 *
 * @see CartesianProductBuilder
 * @author Deepesh Patel
 */
public final class Product {

    private Product() {
        // Static factory class.
    }

    /**
     * Creates a typed one-dimensional product. Results are the elements themselves.
     *
     * @param <A> element type
     * @param dimension the single product dimension
     * @return typed builder yielding elements from the dimension
     */
    @SuppressWarnings("unchecked")
    public static <A> TypedSimpleProductBuilder<A> simple(List<A> dimension) {
        Objects.requireNonNull(dimension, "dimension must not be null");
        return new TypedSimpleProductBuilder<>(
                new CartesianProductBuilder().simpleProductOf(dimension),
                values -> (A) values.get(0));
    }

    /**
     * Creates a typed two-dimensional product.
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param first first product dimension
     * @param second second product dimension
     * @return typed builder yielding {@link Tuple2} values
     */
    @SuppressWarnings("unchecked")
    public static <A, B> TypedSimpleProductBuilder<Tuple2<A, B>> simple(List<A> first, List<B> second) {
        return new TypedSimpleProductBuilder<>(
                new CartesianProductBuilder().simpleProductOf(first, second),
                values -> new Tuple2<>((A) values.get(0), (B) values.get(1)));
    }

    /**
     * Creates a typed three-dimensional product.
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     * @param first first product dimension
     * @param second second product dimension
     * @param third third product dimension
     * @return typed builder yielding {@link Tuple3} values
     */
    @SuppressWarnings("unchecked")
    public static <A, B, C> TypedSimpleProductBuilder<Tuple3<A, B, C>> simple(
            List<A> first, List<B> second, List<C> third) {
        return new TypedSimpleProductBuilder<>(
                new CartesianProductBuilder().simpleProductOf(first, second, third),
                values -> new Tuple3<>((A) values.get(0), (B) values.get(1), (C) values.get(2)));
    }

    /**
     * Creates a typed four-dimensional product.
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     * @param <D> element type of the fourth dimension
     * @param first first product dimension
     * @param second second product dimension
     * @param third third product dimension
     * @param fourth fourth product dimension
     * @return typed builder yielding {@link Tuple4} values
     */
    @SuppressWarnings("unchecked")
    public static <A, B, C, D> TypedSimpleProductBuilder<Tuple4<A, B, C, D>> simple(
            List<A> first, List<B> second, List<C> third, List<D> fourth) {
        return new TypedSimpleProductBuilder<>(
                new CartesianProductBuilder().simpleProductOf(first, second, third, fourth),
                values -> new Tuple4<>((A) values.get(0), (B) values.get(1), (C) values.get(2), (D) values.get(3)));
    }

    /**
     * Creates a typed five-dimensional product.
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     * @param <D> element type of the fourth dimension
     * @param <E> element type of the fifth dimension
     * @param first first product dimension
     * @param second second product dimension
     * @param third third product dimension
     * @param fourth fourth product dimension
     * @param fifth fifth product dimension
     * @return typed builder yielding {@link Tuple5} values
     */
    @SuppressWarnings("unchecked")
    public static <A, B, C, D, E> TypedSimpleProductBuilder<Tuple5<A, B, C, D, E>> simple(
            List<A> first, List<B> second, List<C> third, List<D> fourth, List<E> fifth) {
        return new TypedSimpleProductBuilder<>(
                new CartesianProductBuilder().simpleProductOf(first, second, third, fourth, fifth),
                values -> new Tuple5<>((A) values.get(0), (B) values.get(1), (C) values.get(2),
                        (D) values.get(3), (E) values.get(4)));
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
     * Creates a typed one-dimensional conditional product. Results are the elements themselves.
     *
     * @param <A> element type
     * @param dimension the single product dimension
     * @return typed builder yielding elements from the dimension
     */
    @SuppressWarnings("unchecked")
    public static <A> TypedConditionalProductBuilder<A> conditional(List<A> dimension) {
        Objects.requireNonNull(dimension, "dimension must not be null");
        return new TypedConditionalProductBuilder<>(
                new CartesianProductBuilder().conditionalProductOf(dimension),
                values -> (A) values.get(0));
    }

    /**
     * Creates a typed two-dimensional conditional product.
     *
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param first first product dimension
     * @param second second product dimension
     * @return typed builder yielding {@link Tuple2} values
     */
    @SuppressWarnings("unchecked")
    public static <A, B> TypedConditionalProductBuilder<Tuple2<A, B>> conditional(List<A> first, List<B> second) {
        return new TypedConditionalProductBuilder<>(
                new CartesianProductBuilder().conditionalProductOf(first, second),
                values -> new Tuple2<>((A) values.get(0), (B) values.get(1)));
    }

    /**
     * Creates a typed three-dimensional conditional product.
     *
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     * @param first first product dimension
     * @param second second product dimension
     * @param third third product dimension
     * @return typed builder yielding {@link Tuple3} values
     */
    @SuppressWarnings("unchecked")
    public static <A, B, C> TypedConditionalProductBuilder<Tuple3<A, B, C>> conditional(
            List<A> first, List<B> second, List<C> third) {
        return new TypedConditionalProductBuilder<>(
                new CartesianProductBuilder().conditionalProductOf(first, second, third),
                values -> new Tuple3<>((A) values.get(0), (B) values.get(1), (C) values.get(2)));
    }

    /**
     * Creates a typed four-dimensional conditional product.
     *
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     * @param <D> element type of the fourth dimension
     * @param first first product dimension
     * @param second second product dimension
     * @param third third product dimension
     * @param fourth fourth product dimension
     * @return typed builder yielding {@link Tuple4} values
     */
    @SuppressWarnings("unchecked")
    public static <A, B, C, D> TypedConditionalProductBuilder<Tuple4<A, B, C, D>> conditional(
            List<A> first, List<B> second, List<C> third, List<D> fourth) {
        return new TypedConditionalProductBuilder<>(
                new CartesianProductBuilder().conditionalProductOf(first, second, third, fourth),
                values -> new Tuple4<>((A) values.get(0), (B) values.get(1), (C) values.get(2), (D) values.get(3)));
    }

    /**
     * Creates a typed five-dimensional conditional product.
     *
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     * @param <D> element type of the fourth dimension
     * @param <E> element type of the fifth dimension
     * @param first first product dimension
     * @param second second product dimension
     * @param third third product dimension
     * @param fourth fourth product dimension
     * @param fifth fifth product dimension
     * @return typed builder yielding {@link Tuple5} values
     */
    @SuppressWarnings("unchecked")
    public static <A, B, C, D, E> TypedConditionalProductBuilder<Tuple5<A, B, C, D, E>> conditional(
            List<A> first, List<B> second, List<C> third, List<D> fourth, List<E> fifth) {
        return new TypedConditionalProductBuilder<>(
                new CartesianProductBuilder().conditionalProductOf(first, second, third, fourth, fifth),
                values -> new Tuple5<>((A) values.get(0), (B) values.get(1), (C) values.get(2),
                        (D) values.get(3), (E) values.get(4)));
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
         * Starts a typed product whose first dimension consists of distinct combinations.
         *
         * @param quantity number of elements in each combination
         * @param elements source elements
         * @param <A> element type of this dimension
         * @return a typed constrained-product builder
         */
        public <A> ConstrainedProductBuilder.Typed1<A> distinct(int quantity, List<A> elements) {
            return new ConstrainedProductBuilder.Typed1<>(
                    new CartesianProductBuilder(calculator).constrainedProductOfDistinct(quantity, elements));
        }

        /**
         * Starts a typed distinct-combination dimension from the supplied elements.
         *
         * @param <A> element type of the dimension
         * @param quantity number of elements in each combination
         * @param elements source elements
         * @return a typed constrained-product builder
         */
        @SafeVarargs
        public final <A> ConstrainedProductBuilder.Typed1<A> distinct(int quantity, A... elements) {
            Objects.requireNonNull(elements, "elements must not be null");
            return distinct(quantity, Arrays.asList(elements));
        }

        /**
         * Starts a typed product whose first dimension consists of combinations with repetition.
         *
         * @param quantity number of elements in each combination
         * @param elements source elements
         * @param <A> element type of this dimension
         * @return a typed constrained-product builder
         */
        public <A> ConstrainedProductBuilder.Typed1<A> multiSelect(int quantity, List<A> elements) {
            return new ConstrainedProductBuilder.Typed1<>(
                    new CartesianProductBuilder(calculator).constrainedProductOfMultiSelect(quantity, elements));
        }

        /**
         * Starts a typed multi-select dimension from the supplied elements.
         *
         * @param <A> element type of the dimension
         * @param quantity number of elements in each combination
         * @param elements source elements
         * @return a typed constrained-product builder
         */
        @SafeVarargs
        public final <A> ConstrainedProductBuilder.Typed1<A> multiSelect(int quantity, A... elements) {
            Objects.requireNonNull(elements, "elements must not be null");
            return multiSelect(quantity, Arrays.asList(elements));
        }

        /**
         * Starts a typed product whose first dimension contains subsets in the inclusive size range.
         *
         * @param from minimum subset size
         * @param to maximum subset size
         * @param elements source elements
         * @param <A> element type of this dimension
         * @return a typed constrained-product builder
         */
        public <A> ConstrainedProductBuilder.Typed1<A> inRange(int from, int to, List<A> elements) {
            return new ConstrainedProductBuilder.Typed1<>(
                    new CartesianProductBuilder(calculator).constrainedProductOfInRange(from, to, elements));
        }

        /**
         * Starts a typed subset-range dimension from the supplied elements.
         *
         * @param <A> element type of the dimension
         * @param from minimum subset size
         * @param to maximum subset size
         * @param elements source elements
         * @return a typed constrained-product builder
         */
        @SafeVarargs
        public final <A> ConstrainedProductBuilder.Typed1<A> inRange(int from, int to, A... elements) {
            Objects.requireNonNull(elements, "elements must not be null");
            return inRange(from, to, Arrays.asList(elements));
        }
    }
}
