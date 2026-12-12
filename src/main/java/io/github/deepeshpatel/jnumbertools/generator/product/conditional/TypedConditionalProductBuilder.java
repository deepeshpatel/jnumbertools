/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import io.github.deepeshpatel.jnumbertools.generator.base.TypedStreamableIterable;

import java.math.BigInteger;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;

/**
 * Typed facade over a pairwise conditional Cartesian-product builder.
 *
 * @param <T> the generated value: a scalar for one dimension, or a typed tuple for multiple dimensions
 */
public final class TypedConditionalProductBuilder<T> {
    private final ConditionalProductBuilder delegate;
    private final Function<List<Object>, T> mapper;

    /**
     * Creates a typed facade over the supplied conditional-product builder.
     *
     * @param delegate underlying conditional-product builder
     * @param mapper converts each generated tuple to its typed result
     * @throws NullPointerException if delegate or mapper is null
     */
    public TypedConditionalProductBuilder(
            ConditionalProductBuilder delegate, Function<List<Object>, T> mapper) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
    }

    /**
     * Returns the underlying list-based builder, producing {@code List<Object>} values
     * instead of the typed scalar or tuple facade.
     *
     * @return the untyped conditional-product builder
     */
    public ConditionalProductBuilder toUntyped() {
        return delegate;
    }

    /** Starts a pairwise rule using the supplied source dimension.
     * @param dimension source dimension
     * @return the first step of the pairwise rule
     */
    public When<T> when(List<?> dimension) {
        return new When<>(delegate.when(dimension), mapper);
    }

    /**
     * Generates valid tuples in an unspecified order.
     *
     * @return typed valid tuples
     */
    public TypedStreamableIterable<T> anyOrder() {
        return TypedStreamableIterable.map(delegate.anyOrder(), mapper);
    }

    /** Generates valid tuples in lexicographic order.
     * @return typed valid tuples in lexicographic order
     */
    public TypedStreamableIterable<T> lexOrder() {
        return TypedStreamableIterable.map(delegate.lexOrder(), mapper);
    }

    /** Generates valid tuples using the requested lexicographic strategy.
     * @param strategy lexicographic generation strategy
     * @return typed valid tuples in lexicographic order
     */
    public TypedStreamableIterable<T> lexOrder(LexOrderStrategy strategy) {
        return TypedStreamableIterable.map(delegate.lexOrder(strategy), mapper);
    }

    /** Generates valid tuples using the requested strategy and work limit.
     * @param strategy lexicographic generation strategy
     * @param estimatedLimit maximum estimated work permitted by the strategy
     * @return typed valid tuples in lexicographic order
     */
    public TypedStreamableIterable<T> lexOrder(LexOrderStrategy strategy, long estimatedLimit) {
        return TypedStreamableIterable.map(delegate.lexOrder(strategy, estimatedLimit), mapper);
    }

    /** Generates every {@code m}-th valid tuple in lexicographic rank order.
     * @param m positive interval between selected ranks
     * @param start zero-based starting valid-tuple rank
     * @return typed tuples at the selected ranks
     */
    public TypedStreamableIterable<T> lexOrderMth(BigInteger m, BigInteger start) {
        return TypedStreamableIterable.map(delegate.lexOrderMth(m, start), mapper);
    }

    /** Convenience overload accepting {@code long} values.
     * @param m positive interval between selected ranks
     * @param start zero-based starting valid-tuple rank
     * @return typed tuples at the selected ranks
     */
    public TypedStreamableIterable<T> lexOrderMth(long m, long start) {
        return TypedStreamableIterable.map(delegate.lexOrderMth(m, start), mapper);
    }

    /**
     * Generates valid tuples at the supplied zero-based ranks.
     *
     * @param ranks iterable of zero-based valid-tuple ranks
     * @return typed tuples at the requested ranks
     */
    public TypedStreamableIterable<T> byRanks(Iterable<BigInteger> ranks) {
        return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
    }

    /**
     * Generates valid tuples at the supplied zero-based ranks.
     *
     * @param ranks zero-based valid-tuple ranks
     * @return typed tuples at the requested ranks
     */
    public TypedStreamableIterable<T> byRanks(long... ranks) {
        return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
    }

    /**
     * Generates valid tuples at ranks represented by decimal strings.
     *
     * @param ranks decimal representations of zero-based valid-tuple ranks
     * @return typed tuples at the requested ranks
     */
    public TypedStreamableIterable<T> byRanks(List<String> ranks) {
        return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
    }

    /**
     * Generates valid tuples at ranks represented by decimal strings.
     *
     * @param ranks decimal representations of zero-based valid-tuple ranks
     * @return typed tuples at the requested ranks
     */
    public TypedStreamableIterable<T> byRanks(String... ranks) {
        return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
    }

    /** Selects valid tuples uniformly at random, with replacement.
     * @param sampleSize number of selections
     * @param random source of randomness
     * @return randomly selected typed tuples
     */
    public TypedStreamableIterable<T> choice(int sampleSize, Random random) {
        return TypedStreamableIterable.map(delegate.choice(sampleSize, random), mapper);
    }

    /** Selects valid tuples uniformly at random, without replacement.
     * @param sampleSize number of distinct selections
     * @param random source of randomness
     * @return randomly selected typed tuples
     */
    public TypedStreamableIterable<T> sample(int sampleSize, Random random) {
        return TypedStreamableIterable.map(delegate.sample(sampleSize, random), mapper);
    }

    /** Returns the exact number of valid tuples.
     * @return exact valid-tuple count
     */
    public BigInteger count() { return delegate.count(); }

    /** Checks whether the constrained product contains no valid tuples.
     * @return {@code true} if no valid tuple exists
     */
    public boolean isEmpty() { return delegate.isEmpty(); }

    /**
     * Switches to the array-based Lambda API for predicates over any number of dimensions.
     *
     * @return an array-based Lambda builder
     */
    public LambdaConditionalProductBuilder.ArrayBased withLambda() {
        return delegate.withLambda();
    }

    /**
     * Switches to a typed one-dimensional Lambda API.
     *
     * @param <A> element type of the dimension
     * @param dimension the dimension used by the Lambda builder
     * @return a typed one-dimensional Lambda builder
     */ 
    public <A> LambdaConditionalProductBuilder.Typed1<A> withLambda(List<A> dimension) {
        return delegate.withLambda(dimension);
    }

    /**
     * Switches to a typed two-dimensional Lambda API.
     *
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param first first dimension
     * @param second second dimension
     * @return a typed two-dimensional Lambda builder
     */
    public <A, B> LambdaConditionalProductBuilder.Typed2<A, B> withLambda(List<A> first, List<B> second) {
        return delegate.withLambda(first, second);
    }

    /**
     * Switches to a typed three-dimensional Lambda API.
     *
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     * @param first first dimension
     * @param second second dimension
     * @param third third dimension
     * @return a typed three-dimensional Lambda builder
     */
    public <A, B, C> LambdaConditionalProductBuilder.Typed3<A, B, C> withLambda(
            List<A> first, List<B> second, List<C> third) {
        return delegate.withLambda(first, second, third);
    }

    /**
     * Switches to a typed four-dimensional Lambda API.
     *
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     * @param <D> element type of the fourth dimension
     * @param first first dimension
     * @param second second dimension
     * @param third third dimension
     * @param fourth fourth dimension
     * @return a typed four-dimensional Lambda builder
     */
    public <A, B, C, D> LambdaConditionalProductBuilder.Typed4<A, B, C, D> withLambda(
            List<A> first, List<B> second, List<C> third, List<D> fourth) {
        return delegate.withLambda(first, second, third, fourth);
    }

    /**
     * Switches to a typed five-dimensional Lambda API.
     *
     * @param <A> element type of the first dimension
     * @param <B> element type of the second dimension
     * @param <C> element type of the third dimension
     * @param <D> element type of the fourth dimension
     * @param <E> element type of the fifth dimension
     * @param first first dimension
     * @param second second dimension
     * @param third third dimension
     * @param fourth fourth dimension
     * @param fifth fifth dimension
     * @return a typed five-dimensional Lambda builder
     */
    public <A, B, C, D, E> LambdaConditionalProductBuilder.Typed5<A, B, C, D, E> withLambda(
            List<A> first, List<B> second, List<C> third, List<D> fourth, List<E> fifth) {
        return delegate.withLambda(first, second, third, fourth, fifth);
    }

    /** First step of a pairwise trigger expression.
     * @param <T> the type of values produced by the typed product builder
     */
    public static final class When<T> {
        private final ConditionalProductBuilder.WhenDimension delegate;
        private final Function<List<Object>, T> mapper;
        private When(ConditionalProductBuilder.WhenDimension delegate, Function<List<Object>, T> mapper) {
            this.delegate = delegate;
            this.mapper = mapper;
        }

        /** Adds an equality condition for the source dimension.
         * @param value required value
         * @return the completed trigger
         */
        public Trigger<T> is(Object value) { return new Trigger<>(delegate.is(value), mapper); }
        /** Adds a greater-than condition for the source dimension.
         * @param value comparison value
         * @return the completed trigger
         */
        public Trigger<T> isGreaterThan(Object value) { return new Trigger<>(delegate.isGreaterThan(value), mapper); }
        /** Adds a greater-than-or-equal condition for the source dimension.
         * @param value comparison value
         * @return the completed trigger
         */
        public Trigger<T> isGreaterThanOrEqual(Object value) { return new Trigger<>(delegate.isGreaterThanOrEqual(value), mapper); }
        /** Adds a less-than condition for the source dimension.
         * @param value comparison value
         * @return the completed trigger
         */
        public Trigger<T> isLessThan(Object value) { return new Trigger<>(delegate.isLessThan(value), mapper); }
        /** Adds a less-than-or-equal condition for the source dimension.
         * @param value comparison value
         * @return the completed trigger
         */
        public Trigger<T> isLessThanOrEqual(Object value) { return new Trigger<>(delegate.isLessThanOrEqual(value), mapper); }
        /** Adds an inequality condition for the source dimension.
         * @param value excluded value
         * @return the completed trigger
         */
        public Trigger<T> isNot(Object value) { return new Trigger<>(delegate.isNot(value), mapper); }
        /** Adds a membership condition for the source dimension.
         * @param values accepted values
         * @return the completed trigger
         */
        public Trigger<T> isOneOf(Object... values) { return new Trigger<>(delegate.isOneOf(values), mapper); }
        /** Adds a membership condition for the source dimension.
         * @param values accepted values
         * @return the completed trigger
         */
        public Trigger<T> isOneOf(Collection<?> values) { return new Trigger<>(delegate.isOneOf(values), mapper); }
        /** Adds an exclusion condition for the source dimension.
         * @param values excluded values
         * @return the completed trigger
         */
        public Trigger<T> isNoneOf(Object... values) { return new Trigger<>(delegate.isNoneOf(values), mapper); }
        /** Adds an exclusion condition for the source dimension.
         * @param values excluded values
         * @return the completed trigger
         */
        public Trigger<T> isNoneOf(Collection<?> values) { return new Trigger<>(delegate.isNoneOf(values), mapper); }
        /** Adds an exclusion condition for the source dimension.
         * @param values excluded values
         * @return the completed trigger
         */
        public Trigger<T> isNotIn(Object... values) { return new Trigger<>(delegate.isNotIn(values), mapper); }
        /** Adds an exclusion condition for the source dimension.
         * @param values excluded values
         * @return the completed trigger
         */
        public Trigger<T> isNotIn(Collection<?> values) { return new Trigger<>(delegate.isNotIn(values), mapper); }
    }

    /** Completed trigger expression, awaiting its target dimension.
     * @param <T> the type of values produced by the typed product builder
     */
    public static final class Trigger<T> {
        private final ConditionalProductBuilder.Trigger delegate;
        private final Function<List<Object>, T> mapper;
        private Trigger(ConditionalProductBuilder.Trigger delegate, Function<List<Object>, T> mapper) {
            this.delegate = delegate;
            this.mapper = mapper;
        }
        /** Selects the target dimension for this pairwise rule.
         * @param dimension target dimension
         * @return the final rule step
         */
        public Then<T> then(List<?> dimension) { return new Then<>(delegate.then(dimension), mapper); }
    }

    /** Final step of a pairwise rule. Completing a rule returns the typed product builder.
     * @param <T> the type of values produced by the typed product builder
     */
    public static final class Then<T> {
        private final ConditionalProductBuilder.ThenDimension delegate;
        private final Function<List<Object>, T> mapper;
        private Then(ConditionalProductBuilder.ThenDimension delegate, Function<List<Object>, T> mapper) {
            this.delegate = delegate;
            this.mapper = mapper;
        }

        private TypedConditionalProductBuilder<T> apply(ConditionalProductBuilder next) {
            return new TypedConditionalProductBuilder<>(next, mapper);
        }

        /** Completes the rule by requiring the target value to equal the supplied value.
         * @param value required target value
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> is(Object value) { return apply(delegate.is(value)); }
        /** Completes the rule with a greater-than target comparison.
         * @param value comparison value
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> isGreaterThan(Object value) { return apply(delegate.isGreaterThan(value)); }
        /** Completes the rule with a greater-than-or-equal target comparison.
         * @param value comparison value
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> isGreaterThanOrEqual(Object value) { return apply(delegate.isGreaterThanOrEqual(value)); }
        /** Completes the rule with a less-than target comparison.
         * @param value comparison value
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> isLessThan(Object value) { return apply(delegate.isLessThan(value)); }
        /** Completes the rule with a less-than-or-equal target comparison.
         * @param value comparison value
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> isLessThanOrEqual(Object value) { return apply(delegate.isLessThanOrEqual(value)); }
        /** Completes the rule by excluding the target value.
         * @param value excluded target value
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> isNot(Object value) { return apply(delegate.isNot(value)); }
        /** Completes the rule by accepting any listed target value.
         * @param values accepted target values
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> isOneOf(Object... values) { return apply(delegate.isOneOf(values)); }
        /** Completes the rule by accepting any value in the collection.
         * @param values accepted target values
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> isOneOf(Collection<?> values) { return apply(delegate.isOneOf(values)); }
        /** Completes the rule by excluding all listed target values.
         * @param values excluded target values
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> isNoneOf(Object... values) { return apply(delegate.isNoneOf(values)); }
        /** Completes the rule by excluding all values in the collection.
         * @param values excluded target values
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> isNoneOf(Collection<?> values) { return apply(delegate.isNoneOf(values)); }
        /** Completes the rule by excluding all listed target values.
         * @param values excluded target values
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> isNotIn(Object... values) { return apply(delegate.isNotIn(values)); }
        /** Completes the rule by excluding all values in the collection.
         * @param values excluded target values
         * @return the updated typed conditional-product builder
         */
        public TypedConditionalProductBuilder<T> isNotIn(Collection<?> values) { return apply(delegate.isNotIn(values)); }
    }
}
