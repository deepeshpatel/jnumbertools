/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import io.github.deepeshpatel.jnumbertools.datastructure.Tuple2;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple3;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple4;
import io.github.deepeshpatel.jnumbertools.datastructure.Tuple5;
import io.github.deepeshpatel.jnumbertools.generator.base.TypedStreamableIterable;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Namespace for the strongly typed lambda predicates and builders used by
 * {@link ConditionalProductBuilder#withLambda()}.
 *
 * <p>One dimension uses {@link Predicate}; two use {@link BiPredicate}; three through five use
 * {@link Predicate3} through {@link Predicate5}. Products with more than five dimensions use
 * {@link ArrayBased}, whose predicate receives an {@code Object[]}.</p>
 *
 * <p>{@code when(predicate)} applies to <em>all</em> dimensions registered at that point, so it is compiled
 * over the complete Cartesian product of those dimensions. To compile against only selected dimensions, use
 * {@code when(dim1, dim2, ...).matches(predicate)}: a scoped predicate receives only the selected values, in
 * the supplied order, and costs only as much as the product of the selected dimensions. Two through five
 * selected dimensions have typed predicates; any other scope uses {@code Predicate<Object[]>}.</p>
 *
 * <p>Typed and scoped rules can be mixed in any order. A scoped rule returns the same builder type it was
 * started from, so a {@code Typed3} stays a {@code Typed3} and can still take another typed {@code when(predicate)}
 * or scoped {@code matches(predicate)} rule. Rules are combined with AND.
 * For predicates involving at least two dimensions, the one-million-probe limit applies to each
 * rule's selected scope; the probe count is the product of the sizes
 * of those dimensions. A unary predicate on a one-dimension product is different: it filters that dimension
 * directly, evaluates the predicate once per input value, and is not subject to the one-million-probe limit.</p>
 *
 * <p>Every predicate must be deterministic and free of side effects. A rule within the probe limit is
 * evaluated while the rule is being added and compiled into constraints. When the limit is exceeded, the
 * default {@link ProbeLimitFallback#INTERPRETED} policy retains the rule for lazy evaluation during traversal.
 * Interpreted predicates may therefore be invoked more than once, and their invocation count and timing are
 * not guaranteed. Predicates that receive an {@code Object[]} must not keep a reference to the array.</p>
 */
@SuppressWarnings("unchecked")
public final class LambdaConditionalProductBuilder {
    private LambdaConditionalProductBuilder() { }

    /**
     * A predicate over three values.
     * @param <A> the type of argument 1
     * @param <B> the type of argument 2
     * @param <C> the type of argument 3
     */
    @FunctionalInterface
    public interface Predicate3<A, B, C> {
        /** Evaluates the predicate for three values.
         * @param a first value
         * @param b second value
         * @param c third value
         * @return {@code true} when the values satisfy the predicate
         */
        boolean test(A a, B b, C c);
    }
    /**
     * A predicate over four values.
     * @param <A> the type of argument 1
     * @param <B> the type of argument 2
     * @param <C> the type of argument 3
     * @param <D> the type of argument 4
     */
    @FunctionalInterface
    public interface Predicate4<A, B, C, D> {
        /** Evaluates the predicate for four values.
         * @param a first value
         * @param b second value
         * @param c third value
         * @param d fourth value
         * @return {@code true} when the values satisfy the predicate
         */
        boolean test(A a, B b, C c, D d);
    }
    /**
     * A predicate over five values.
     * @param <A> the type of argument 1
     * @param <B> the type of argument 2
     * @param <C> the type of argument 3
     * @param <D> the type of argument 4
     * @param <E> the type of argument 5
     */
    @FunctionalInterface
    public interface Predicate5<A, B, C, D, E> {
        /** Evaluates the predicate for five values.
         * @param a first value
         * @param b second value
         * @param c third value
         * @param d fourth value
         * @param e fifth value
         * @return {@code true} when the values satisfy the predicate
         */
        boolean test(A a, B b, C c, D d, E e);
    }

    /** Checks that {@code delegate} holds exactly {@code expected} dimensions, as the typed builder named requires. */
    private static ConditionalProductBuilder requireDimensions(
            ConditionalProductBuilder delegate, int expected, String builder) {
        Objects.requireNonNull(delegate, "delegate must not be null");
        if (delegate.dimensionCount() != expected) {
            throw new IllegalArgumentException(builder + " requires a product with exactly " + expected
                    + (expected == 1 ? " dimension" : " dimensions") + ", but it has " + delegate.dimensionCount());
        }
        return delegate;
    }

    /**
     * Shared rule methods. {@code S} is the concrete builder type, so a rule returns the type it started from.
     */
    private abstract static class Base<S extends Base<S, T>, T> {
        final ConditionalProductBuilder delegate;
        final Function<List<Object>, T> mapper;

        Base(ConditionalProductBuilder delegate, Function<List<Object>, T> mapper) {
            this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
            this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
        }

        /** A builder of the same concrete type over {@code next}. */
        abstract S with(ConditionalProductBuilder next);

        final int[] allDimensions() {
            int[] indexes = new int[delegate.dimensionCount()];
            for (int i = 0; i < indexes.length; i++) indexes[i] = i;
            return indexes;
        }

        final int[] scopeIndexes(List<?>... scope) {
            Objects.requireNonNull(scope, "scope must not be null");
            if (scope.length < 2) {
                throw new IllegalArgumentException("A scoped lambda rule must name at least two dimensions");
            }
            int[] indexes = new int[scope.length];
            for (int i = 0; i < scope.length; i++) {
                Objects.requireNonNull(scope[i], "scope dimension must not be null");
                indexes[i] = delegate.indexOfDimension(scope[i]);
            }
            return indexes;
        }

        /**
         * Starts a scoped predicate over any number of dimensions; its arguments arrive as an {@code Object[]}.
         *
         * @param scope the dimensions the predicate depends on, as the list instances given to this builder
         * @return the scoped rule, completed with {@code matches(predicate)}
         */
        public Scoped<S> when(List<?>... scope) {
            return new Scoped<>(delegate, scopeIndexes(scope), this::with);
        }

        /**
         * Starts a typed scoped predicate over two dimensions.
         * @param <A> element type of the first scoped dimension
         * @param <B> element type of the second scoped dimension
         * @param a first scoped dimension
         * @param b second scoped dimension
         * @return scoped rule builder
         */
        public <A,B> Scoped2<A,B,S> when(List<A> a, List<B> b) {
            return new Scoped2<>(delegate, scopeIndexes(a, b), this::with);
        }

        /**
         * Starts a typed scoped predicate over three dimensions.
         * @param <A> element type of the first scoped dimension
         * @param <B> element type of the second scoped dimension
         * @param <C> element type of the third scoped dimension
         * @param a first scoped dimension
         * @param b second scoped dimension
         * @param c third scoped dimension
         * @return scoped rule builder
         */
        public <A,B,C> Scoped3<A,B,C,S> when(List<A> a, List<B> b, List<C> c) {
            return new Scoped3<>(delegate, scopeIndexes(a, b, c), this::with);
        }

        /**
         * Starts a typed scoped predicate over four dimensions.
         * @param <A> element type of the first scoped dimension
         * @param <B> element type of the second scoped dimension
         * @param <C> element type of the third scoped dimension
         * @param <D> element type of the fourth scoped dimension
         * @param a first scoped dimension
         * @param b second scoped dimension
         * @param c third scoped dimension
         * @param d fourth scoped dimension
         * @return scoped rule builder
         */
        public <A,B,C,D> Scoped4<A,B,C,D,S> when(List<A> a, List<B> b, List<C> c, List<D> d) {
            return new Scoped4<>(delegate, scopeIndexes(a, b, c, d), this::with);
        }

        /**
         * Starts a typed scoped predicate over five dimensions.
         * @param <A> element type of the first scoped dimension
         * @param <B> element type of the second scoped dimension
         * @param <C> element type of the third scoped dimension
         * @param <D> element type of the fourth scoped dimension
         * @param <E> element type of the fifth scoped dimension
         * @param a first scoped dimension
         * @param b second scoped dimension
         * @param c third scoped dimension
         * @param d fourth scoped dimension
         * @param e fifth scoped dimension
         * @return scoped rule builder
         */
        public <A,B,C,D,E> Scoped5<A,B,C,D,E,S> when(List<A> a, List<B> b, List<C> c, List<D> d, List<E> e) {
            return new Scoped5<>(delegate, scopeIndexes(a, b, c, d, e), this::with);
        }

        /**
         * Generates valid tuples without guaranteeing their iteration order.
         * @return valid tuples in an unspecified order
         */
        public TypedStreamableIterable<T> anyOrder() { return TypedStreamableIterable.map(delegate.anyOrder(), mapper); }

        /**
         * Returns the exact number of tuples satisfying all registered rules.
         * @return exact number of valid tuples
         */
        public BigInteger count() { return delegate.count(); }

        /**
         * Generates valid tuples in lexicographic order. Multi-trigger Lambda rules use the dynamic-programming strategy.
         * @return valid tuples in lexicographic order
         */
        public TypedStreamableIterable<T> lexOrder() { return TypedStreamableIterable.map(delegate.lexOrder(), mapper); }

        /**
         * Returns valid tuples in lexicographic order using the requested strategy.
         * @param strategy lexicographic generation strategy
         * @return valid tuples in lexicographic order
         */
        public TypedStreamableIterable<T> lexOrder(LexOrderStrategy strategy) {
            return TypedStreamableIterable.map(delegate.lexOrder(strategy), mapper);
        }

        /**
         * Returns valid tuples in lexicographic order using the adaptive strategy policy.
         * @param strategy preferred lexicographic generation strategy
         * @param estimatedLimit maximum estimated work used by the adaptive policy
         * @return valid tuples in lexicographic order
         */
        public TypedStreamableIterable<T> lexOrder(LexOrderStrategy strategy, long estimatedLimit) {
            return TypedStreamableIterable.map(delegate.lexOrder(strategy, estimatedLimit), mapper);
        }

        /**
         * Returns every {@code m}-th valid tuple in lexicographic rank order.
         * @param m positive interval between selected valid-tuple ranks
         * @param start zero-based starting valid-tuple rank
         * @return valid tuples at the selected ranks
         */
        public TypedStreamableIterable<T> lexOrderMth(BigInteger m, BigInteger start) {
            return TypedStreamableIterable.map(delegate.lexOrderMth(m, start), mapper);
        }

        /**
         * Convenience overload accepting {@code long} values.
         * @param m positive interval between selected valid-tuple ranks
         * @param start zero-based starting valid-tuple rank
         * @return valid tuples at the selected ranks
         */
        public TypedStreamableIterable<T> lexOrderMth(long m, long start) {
            return TypedStreamableIterable.map(delegate.lexOrderMth(m, start), mapper);
        }

        /**
         * Resolves the supplied valid-tuple ranks lazily.
         * @param ranks zero-based valid-tuple ranks
         * @return valid tuples at those ranks
         */
        public TypedStreamableIterable<T> byRanks(Iterable<BigInteger> ranks) {
            return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
        }

        /**
         * Convenience overload accepting {@code long} rank values.
         * @param ranks zero-based valid-tuple ranks
         * @return valid tuples at those ranks
         */
        public TypedStreamableIterable<T> byRanks(long... ranks) {
            return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
        }

        /**
         * Convenience overload accepting decimal rank strings.
         * @param ranks zero-based valid-tuple ranks as decimal strings
         * @return valid tuples at those ranks
         */
        public TypedStreamableIterable<T> byRanks(List<String> ranks) {
            return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
        }

        /**
         * Generates tuples at the supplied zero-based ranks, expressed as decimal strings.
         * @param ranks decimal representations of the requested ranks
         * @return tuples at the requested ranks
         */
        public TypedStreamableIterable<T> byRanks(String... ranks) {
            return TypedStreamableIterable.map(delegate.byRanks(ranks), mapper);
        }

        /**
         * Uniform random choice with replacement.
         * @param sampleSize number of selections
         * @param random source of randomness
         * @return randomly selected valid tuples
         */
        public TypedStreamableIterable<T> choice(int sampleSize, Random random) {
            return TypedStreamableIterable.map(delegate.choice(sampleSize, random), mapper);
        }

        /**
         * Uniform random sampling without replacement.
         * @param sampleSize number of distinct selections
         * @param random source of randomness
         * @return randomly selected valid tuples
         */
        public TypedStreamableIterable<T> sample(int sampleSize, Random random) {
            return TypedStreamableIterable.map(delegate.sample(sampleSize, random), mapper);
        }

        /**
         * Checks whether no tuple satisfies the registered rules.
         * @return {@code true} if no tuple is valid
         */
        public boolean isEmpty() { return delegate.isEmpty(); }
    }

    /** Strongly typed builder for one dimension; {@code when} filters that dimension.
     * @param <A> the type of dimension 1
     */
    public static final class Typed1<A> extends Base<Typed1<A>, A> {
        /**
         * @param delegate a product with exactly one dimension
         * @throws IllegalArgumentException if {@code delegate} does not have exactly one dimension
         */
        Typed1(ConditionalProductBuilder delegate) { super(requireDimensions(delegate, 1, "Typed1"), values -> (A) values.get(0)); }
        @Override Typed1<A> with(ConditionalProductBuilder next) { return new Typed1<>(next); }

        /**
         * Keeps only the values of the sole dimension that satisfy {@code predicate}.
         *
         * <p>The predicate is evaluated once per input value. This direct unary filter is not subject to the
         * one-million-probe limit used when compiling predicates over two or more dimensions.</p>
         *
         * @param predicate condition each value must satisfy
         * @return a builder containing only the values accepted by {@code predicate}
         * @throws NullPointerException if {@code predicate} is null
         */
        public Typed1<A> when(Predicate<? super A> predicate) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return new Typed1<>(delegate.withUnaryLambdaRule(value -> predicate.test((A) value)));
        }

    }

    /** Strongly typed builder for two dimensions.
     * @param <A> the type of dimension 1
     * @param <B> the type of dimension 2
     */
    public static final class Typed2<A,B> extends Base<Typed2<A,B>, Tuple2<A,B>> {
        /**
         * @param delegate a product with exactly two dimensions
         * @throws IllegalArgumentException if {@code delegate} does not have exactly two dimensions
         */
        Typed2(ConditionalProductBuilder delegate) { super(requireDimensions(delegate, 2, "Typed2"), values -> new Tuple2<>((A) values.get(0), (B) values.get(1))); }
        @Override Typed2<A,B> with(ConditionalProductBuilder next) { return new Typed2<>(next); }

        /**
         * Adds a predicate rule over both dimensions.
         * @param predicate returns {@code true} for tuples retained by this rule
         * @return a typed builder containing the added rule
         */
        @SuppressWarnings("unchecked")
        public Typed2<A,B> when(BiPredicate<? super A,? super B> predicate) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return new Typed2<>(delegate.withLambdaRule(allDimensions(),
                    v -> predicate.test((A) v[0], (B) v[1])));
        }

        /**
         * Adds a predicate rule over both dimensions, with an explicit probe-limit fallback.
         *
         * <p>When the scope exceeds the compilation limit, {@link ProbeLimitFallback#INTERPRETED}
         * evaluates the predicate lazily during traversal; {@link ProbeLimitFallback#THROW} rejects
         * the rule.</p>
         *
         * @param predicate returns {@code true} for tuples retained by this rule
         * @param fallback action to take when compilation exceeds the probe limit
         * @return a typed builder containing the added rule
         */
        @SuppressWarnings("unchecked")
        public Typed2<A,B> when(BiPredicate<? super A,? super B> predicate, ProbeLimitFallback fallback) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return new Typed2<>(delegate.withLambdaRule(allDimensions(),
                    v -> predicate.test((A) v[0], (B) v[1]), fallback));
        }

    }

    /** Strongly typed builder for three dimensions.
     * @param <A> the type of dimension 1
     * @param <B> the type of dimension 2
     * @param <C> the type of dimension 3
     */
    public static final class Typed3<A,B,C> extends Base<Typed3<A,B,C>, Tuple3<A,B,C>> {
        /**
         * @param delegate a product with exactly three dimensions
         * @throws IllegalArgumentException if {@code delegate} does not have exactly three dimensions
         */
        Typed3(ConditionalProductBuilder delegate) { super(requireDimensions(delegate, 3, "Typed3"), values -> new Tuple3<>((A) values.get(0), (B) values.get(1), (C) values.get(2))); }
        @Override Typed3<A,B,C> with(ConditionalProductBuilder next) { return new Typed3<>(next); }

        /**
         * Adds a predicate rule over all three dimensions.
         * @param predicate returns {@code true} for tuples retained by this rule
         * @return a typed builder containing the added rule
         */
        @SuppressWarnings("unchecked")
        public Typed3<A,B,C> when(Predicate3<? super A,? super B,? super C> predicate) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return new Typed3<>(delegate.withLambdaRule(allDimensions(),
                    v -> predicate.test((A) v[0], (B) v[1], (C) v[2])));
        }

        /**
         * Adds a predicate rule over all three dimensions, with an explicit probe-limit fallback.
         *
         * <p>When the scope exceeds the compilation limit, {@link ProbeLimitFallback#INTERPRETED}
         * evaluates the predicate lazily during traversal; {@link ProbeLimitFallback#THROW} rejects
         * the rule.</p>
         *
         * @param predicate returns {@code true} for tuples retained by this rule
         * @param fallback action to take when compilation exceeds the probe limit
         * @return a typed builder containing the added rule
         */
        @SuppressWarnings("unchecked")
        public Typed3<A,B,C> when(Predicate3<? super A,? super B,? super C> predicate, ProbeLimitFallback fallback) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return new Typed3<>(delegate.withLambdaRule(allDimensions(),
                    v -> predicate.test((A) v[0], (B) v[1], (C) v[2]), fallback));
        }

    }

    /** Strongly typed builder for four dimensions.
     * @param <A> the type of dimension 1
     * @param <B> the type of dimension 2
     * @param <C> the type of dimension 3
     * @param <D> the type of dimension 4
     */
    public static final class Typed4<A,B,C,D> extends Base<Typed4<A,B,C,D>, Tuple4<A,B,C,D>> {
        /**
         * @param delegate a product with exactly four dimensions
         * @throws IllegalArgumentException if {@code delegate} does not have exactly four dimensions
         */
        Typed4(ConditionalProductBuilder delegate) { super(requireDimensions(delegate, 4, "Typed4"), values -> new Tuple4<>((A) values.get(0), (B) values.get(1), (C) values.get(2), (D) values.get(3))); }
        @Override Typed4<A,B,C,D> with(ConditionalProductBuilder next) { return new Typed4<>(next); }

        /**
         * Adds a predicate rule over all four dimensions.
         * @param predicate returns {@code true} for tuples retained by this rule
         * @return a typed builder containing the added rule
         */
        @SuppressWarnings("unchecked")
        public Typed4<A,B,C,D> when(Predicate4<? super A,? super B,? super C,? super D> predicate) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return new Typed4<>(delegate.withLambdaRule(allDimensions(),
                    v -> predicate.test((A) v[0], (B) v[1], (C) v[2], (D) v[3])));
        }

        /**
         * Adds a predicate rule over all four dimensions, with an explicit probe-limit fallback.
         *
         * <p>When the scope exceeds the compilation limit, {@link ProbeLimitFallback#INTERPRETED}
         * evaluates the predicate lazily during traversal; {@link ProbeLimitFallback#THROW} rejects
         * the rule.</p>
         *
         * @param predicate returns {@code true} for tuples retained by this rule
         * @param fallback action to take when compilation exceeds the probe limit
         * @return a typed builder containing the added rule
         */
        @SuppressWarnings("unchecked")
        public Typed4<A,B,C,D> when(
                Predicate4<? super A,? super B,? super C,? super D> predicate, ProbeLimitFallback fallback) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return new Typed4<>(delegate.withLambdaRule(allDimensions(),
                    v -> predicate.test((A) v[0], (B) v[1], (C) v[2], (D) v[3]), fallback));
        }

    }

    /** Strongly typed builder for five dimensions.
     * @param <A> the type of dimension 1
     * @param <B> the type of dimension 2
     * @param <C> the type of dimension 3
     * @param <D> the type of dimension 4
     * @param <E> the type of dimension 5
     */
    public static final class Typed5<A,B,C,D,E> extends Base<Typed5<A,B,C,D,E>, Tuple5<A,B,C,D,E>> {
        /**
         * @param delegate a product with exactly five dimensions
         * @throws IllegalArgumentException if {@code delegate} does not have exactly five dimensions
         */
        Typed5(ConditionalProductBuilder delegate) { super(requireDimensions(delegate, 5, "Typed5"), values -> new Tuple5<>((A) values.get(0), (B) values.get(1), (C) values.get(2), (D) values.get(3), (E) values.get(4))); }
        @Override Typed5<A,B,C,D,E> with(ConditionalProductBuilder next) { return new Typed5<>(next); }

        /**
         * Adds a predicate rule over all five dimensions.
         * @param predicate returns {@code true} for tuples retained by this rule
         * @return a typed builder containing the added rule
         */
        @SuppressWarnings("unchecked")
        public Typed5<A,B,C,D,E> when(Predicate5<? super A,? super B,? super C,? super D,? super E> predicate) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return new Typed5<>(delegate.withLambdaRule(allDimensions(),
                    v -> predicate.test((A) v[0], (B) v[1], (C) v[2], (D) v[3], (E) v[4])));
        }

        /**
         * Adds a predicate rule over all five dimensions, with an explicit probe-limit fallback.
         *
         * <p>When the scope exceeds the compilation limit, {@link ProbeLimitFallback#INTERPRETED}
         * evaluates the predicate lazily during traversal; {@link ProbeLimitFallback#THROW} rejects
         * the rule.</p>
         *
         * @param predicate returns {@code true} for tuples retained by this rule
         * @param fallback action to take when compilation exceeds the probe limit
         * @return a typed builder containing the added rule
         */
        @SuppressWarnings("unchecked")
        public Typed5<A,B,C,D,E> when(
                Predicate5<? super A,? super B,? super C,? super D,? super E> predicate,
                ProbeLimitFallback fallback) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return new Typed5<>(delegate.withLambdaRule(allDimensions(),
                    v -> predicate.test((A) v[0], (B) v[1], (C) v[2], (D) v[3], (E) v[4]), fallback));
        }

    }

    /** Scoped predicate over any number of selected dimensions; the values arrive as an {@code Object[]}.
     * @param <S> the builder type returned after adding the rule
     */
    public static final class Scoped<S> {
        private final ConditionalProductBuilder delegate;
        private final int[] indexes;
        private final Function<ConditionalProductBuilder, S> next;

        private Scoped(ConditionalProductBuilder delegate, int[] indexes, Function<ConditionalProductBuilder, S> next) {
            this.delegate = delegate;
            this.indexes = indexes;
            this.next = next;
        }

        /**
         * Adds the rule. The predicate must not keep a reference to its argument array, which is reused.
         *
         * @param predicate predicate evaluated against the selected values; it must not retain the supplied array
         * @return the builder this rule was started from, with the rule added
         */
        public S matches(Predicate<Object[]> predicate) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return next.apply(delegate.withLambdaRule(indexes, predicate));
        }

        /**
         * Adds the rule with an explicit action for scopes exceeding the predicate compilation limit.
         * In interpreted mode, the predicate should be deterministic and side-effect-free; its invocation
         * count and timing are not guaranteed.
         *
         * @param predicate predicate evaluated against selected values; it must not retain the supplied array
         * @param fallback action to take when compilation exceeds the probe limit
         * @return the builder this rule was started from, with the rule added
         */
        public S matches(Predicate<Object[]> predicate, ProbeLimitFallback fallback) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return next.apply(delegate.withLambdaRule(indexes, predicate, fallback));
        }
    }

    /** Typed scoped predicate over exactly two selected dimensions.
     * @param <A> the type of selected dimension 1
     * @param <B> the type of selected dimension 2
     * @param <S> the builder type returned after adding the rule
     */
    public static final class Scoped2<A,B,S> {
        private final ConditionalProductBuilder delegate;
        private final int[] indexes;
        private final Function<ConditionalProductBuilder, S> next;

        private Scoped2(ConditionalProductBuilder delegate, int[] indexes, Function<ConditionalProductBuilder, S> next) {
            this.delegate = delegate;
            this.indexes = indexes;
            this.next = next;
        }

        /**
         * Adds the predicate rule and returns the builder it was started from.
         * @param predicate predicate evaluated against the selected two values
         * @return the builder this rule was started from, with the rule added
         */
        @SuppressWarnings("unchecked")
        public S matches(BiPredicate<? super A, ? super B> predicate) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            Predicate<Object[]> untyped = values -> predicate.test((A) values[0], (B) values[1]);
            return next.apply(delegate.withLambdaRule(indexes, untyped));
        }

        /**
         * Adds the scoped predicate rule with an explicit probe-limit fallback.
         *
         * <p>In interpreted mode, the predicate must be deterministic and side-effect-free.</p>
         *
         * @param predicate predicate evaluated against the selected two values
         * @param fallback action to take when compilation exceeds the probe limit
         * @return the builder this rule was started from, with the rule added
         */
        @SuppressWarnings("unchecked")
        public S matches(BiPredicate<? super A, ? super B> predicate, ProbeLimitFallback fallback) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            Predicate<Object[]> untyped = values -> predicate.test((A) values[0], (B) values[1]);
            return next.apply(delegate.withLambdaRule(indexes, untyped, fallback));
        }
    }

    /** Typed scoped predicate over exactly three selected dimensions.
     * @param <A> the type of selected dimension 1
     * @param <B> the type of selected dimension 2
     * @param <C> the type of selected dimension 3
     * @param <S> the builder type returned after adding the rule
     */
    public static final class Scoped3<A,B,C,S> {
        private final ConditionalProductBuilder delegate;
        private final int[] indexes;
        private final Function<ConditionalProductBuilder, S> next;

        private Scoped3(ConditionalProductBuilder delegate, int[] indexes, Function<ConditionalProductBuilder, S> next) {
            this.delegate = delegate;
            this.indexes = indexes;
            this.next = next;
        }

        /**
         * Adds the predicate rule and returns the builder it was started from.
         * @param predicate predicate evaluated against the selected three values
         * @return the builder this rule was started from, with the rule added
         */
        @SuppressWarnings("unchecked")
        public S matches(Predicate3<? super A, ? super B, ? super C> predicate) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            Predicate<Object[]> untyped = values -> predicate.test((A) values[0], (B) values[1], (C) values[2]);
            return next.apply(delegate.withLambdaRule(indexes, untyped));
        }

        /**
         * Adds the scoped predicate rule with an explicit probe-limit fallback.
         *
         * <p>In interpreted mode, the predicate must be deterministic and side-effect-free.</p>
         *
         * @param predicate predicate evaluated against the selected three values
         * @param fallback action to take when compilation exceeds the probe limit
         * @return the builder this rule was started from, with the rule added
         */
        @SuppressWarnings("unchecked")
        public S matches(Predicate3<? super A, ? super B, ? super C> predicate, ProbeLimitFallback fallback) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            Predicate<Object[]> untyped = values -> predicate.test((A) values[0], (B) values[1], (C) values[2]);
            return next.apply(delegate.withLambdaRule(indexes, untyped, fallback));
        }
    }

    /** Typed scoped predicate over exactly four selected dimensions.
     * @param <A> the type of selected dimension 1
     * @param <B> the type of selected dimension 2
     * @param <C> the type of selected dimension 3
     * @param <D> the type of selected dimension 4
     * @param <S> the builder type returned after adding the rule
     */
    public static final class Scoped4<A,B,C,D,S> {
        private final ConditionalProductBuilder delegate;
        private final int[] indexes;
        private final Function<ConditionalProductBuilder, S> next;

        private Scoped4(ConditionalProductBuilder delegate, int[] indexes, Function<ConditionalProductBuilder, S> next) {
            this.delegate = delegate;
            this.indexes = indexes;
            this.next = next;
        }

        /**
         * Adds the predicate rule and returns the builder it was started from.
         * @param predicate predicate evaluated against the selected four values
         * @return the builder this rule was started from, with the rule added
         */
        @SuppressWarnings("unchecked")
        public S matches(Predicate4<? super A, ? super B, ? super C, ? super D> predicate) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            Predicate<Object[]> untyped = values ->
                    predicate.test((A) values[0], (B) values[1], (C) values[2], (D) values[3]);
            return next.apply(delegate.withLambdaRule(indexes, untyped));
        }

        /**
         * Adds the scoped predicate rule with an explicit probe-limit fallback.
         *
         * <p>In interpreted mode, the predicate must be deterministic and side-effect-free.</p>
         *
         * @param predicate predicate evaluated against the selected four values
         * @param fallback action to take when compilation exceeds the probe limit
         * @return the builder this rule was started from, with the rule added
         */
        @SuppressWarnings("unchecked")
        public S matches(Predicate4<? super A, ? super B, ? super C, ? super D> predicate, ProbeLimitFallback fallback) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            Predicate<Object[]> untyped = values -> predicate.test((A) values[0], (B) values[1], (C) values[2], (D) values[3]);
            return next.apply(delegate.withLambdaRule(indexes, untyped, fallback));
        }
    }

    /** Typed scoped predicate over exactly five selected dimensions.
     * @param <A> the type of selected dimension 1
     * @param <B> the type of selected dimension 2
     * @param <C> the type of selected dimension 3
     * @param <D> the type of selected dimension 4
     * @param <E> the type of selected dimension 5
     * @param <S> the builder type returned after adding the rule
     */
    public static final class Scoped5<A,B,C,D,E,S> {
        private final ConditionalProductBuilder delegate;
        private final int[] indexes;
        private final Function<ConditionalProductBuilder, S> next;

        private Scoped5(ConditionalProductBuilder delegate, int[] indexes, Function<ConditionalProductBuilder, S> next) {
            this.delegate = delegate;
            this.indexes = indexes;
            this.next = next;
        }

        /**
         * Adds the predicate rule and returns the builder it was started from.
         * @param predicate predicate evaluated against the selected five values
         * @return the builder this rule was started from, with the rule added
         */
        @SuppressWarnings("unchecked")
        public S matches(Predicate5<? super A, ? super B, ? super C, ? super D, ? super E> predicate) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            Predicate<Object[]> untyped = values ->
                    predicate.test((A) values[0], (B) values[1], (C) values[2], (D) values[3], (E) values[4]);
            return next.apply(delegate.withLambdaRule(indexes, untyped));
        }

        /**
         * Adds the scoped predicate rule with an explicit probe-limit fallback.
         *
         * <p>In interpreted mode, the predicate must be deterministic and side-effect-free.</p>
         *
         * @param predicate predicate evaluated against the selected five values
         * @param fallback action to take when compilation exceeds the probe limit
         * @return the builder this rule was started from, with the rule added
         */
        @SuppressWarnings("unchecked")
        public S matches(Predicate5<? super A, ? super B, ? super C, ? super D, ? super E> predicate, ProbeLimitFallback fallback) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            Predicate<Object[]> untyped = values -> predicate.test((A) values[0], (B) values[1], (C) values[2], (D) values[3], (E) values[4]);
            return next.apply(delegate.withLambdaRule(indexes, untyped, fallback));
        }
    }

    /**
     * Builder for products with more than five dimensions, whose predicates receive an {@code Object[]}.
     * A rule added with {@code when(predicate)} covers the dimensions registered at that point.
     */
    public static final class ArrayBased extends Base<ArrayBased, List<Object>> {
        /** @param delegate the product to build rules on */
        ArrayBased(ConditionalProductBuilder delegate) { super(delegate, values -> values); }
        @Override ArrayBased with(ConditionalProductBuilder next) { return new ArrayBased(next); }

        /**
         * Adds a rule over all dimensions registered so far. The predicate must not keep a reference to its
         * argument array, which is reused.
         */
        /**
         * Adds a predicate over all dimensions registered so far.
         * @param predicate predicate that receives the tuple as an {@code Object[]} array
         * @return builder containing the added rule
         */
        public ArrayBased when(Predicate<Object[]> predicate) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return new ArrayBased(delegate.withLambdaRule(allDimensions(), predicate));
        }

        /**
         * Adds a predicate over all registered dimensions, with an explicit probe-limit fallback.
         * In interpreted mode, the predicate should be deterministic and side-effect-free.
         *
         * @param predicate predicate receiving the tuple as an {@code Object[]} array
         * @param fallback action to take when compilation exceeds the probe limit
         * @return builder containing the added rule
         */
        public ArrayBased when(Predicate<Object[]> predicate, ProbeLimitFallback fallback) {
            Objects.requireNonNull(predicate, "predicate must not be null");
            return new ArrayBased(delegate.withLambdaRule(allDimensions(), predicate, fallback));
        }
    }
}
