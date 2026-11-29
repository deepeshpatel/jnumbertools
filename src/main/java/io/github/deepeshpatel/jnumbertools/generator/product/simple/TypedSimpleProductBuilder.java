/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.simple;

import io.github.deepeshpatel.jnumbertools.generator.base.StreamableIterable;

import java.math.BigInteger;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;

/**
 * Strongly typed builders and tuple consumers for simple Cartesian products.
 *
 * <p>The builder stages retain the element type of each dimension. Iteration results for
 * two through five dimensions expose a matching multi-argument {@code forEach}; the
 * underlying generator and its ordering, ranking, counting, and sampling algorithms
 * remain those of {@link SimpleProductBuilder}.</p>
 */
public final class TypedSimpleProductBuilder {
    private TypedSimpleProductBuilder() { }

    @FunctionalInterface public interface Consumer2<A,B> { void accept(A a, B b); }
    @FunctionalInterface public interface Consumer3<A,B,C> { void accept(A a, B b, C c); }
    @FunctionalInterface public interface Consumer4<A,B,C,D> { void accept(A a, B b, C c, D d); }
    @FunctionalInterface public interface Consumer5<A,B,C,D,E> { void accept(A a, B b, C c, D d, E e); }

    private abstract static class Base {
        final SimpleProductBuilder delegate;
        Base(SimpleProductBuilder delegate) { this.delegate = Objects.requireNonNull(delegate); }
        public BigInteger count() { return delegate.count(); }
        public boolean isEmpty() { return delegate.isEmpty(); }
        final StreamableIterable<Object> lexResult() { return delegate.lexOrder(); }
        final StreamableIterable<Object> everyResult(BigInteger m, BigInteger start) { return delegate.lexOrderMth(m, start); }
        final StreamableIterable<Object> ranksResult(Iterable<BigInteger> ranks) { return delegate.byRanks(ranks); }
        final StreamableIterable<Object> rankStrings(List<String> ranks) { return delegate.byRanks(ranks); }
        final StreamableIterable<Object> rankLongs(long... ranks) { return delegate.byRanks(ranks); }
        final StreamableIterable<Object> choiceResult(int size, Random random) { return delegate.choice(size, random); }
        final StreamableIterable<Object> sampleResult(int size, Random random) { return delegate.sample(size, random); }
    }

    public static final class Typed1<A> extends Base {
        public Typed1(List<A> first) { super(new SimpleProductBuilder(first)); }
        private Typed1(SimpleProductBuilder delegate) { super(delegate); }
        public <B> Typed2<A,B> and(List<B> second) { return new Typed2<>(delegate.and(second)); }
        public void forEachValue(Consumer<? super A> action) { lexOrder().forEachValue(action); }
        public BigInteger count() { return delegate.count(); }
        public boolean isEmpty() { return delegate.isEmpty(); }
        public TypedIterable1<A> lexOrder() { return new TypedIterable1<>(lexResult()); }
        public TypedIterable1<A> lexOrderMth(BigInteger m, BigInteger start) { return new TypedIterable1<>(everyResult(m, start)); }
        public TypedIterable1<A> lexOrderMth(long m, long start) { return new TypedIterable1<>(delegate.lexOrderMth(m, start)); }
        public TypedIterable1<A> byRanks(Iterable<BigInteger> ranks) { return new TypedIterable1<>(ranksResult(ranks)); }
        public TypedIterable1<A> byRanks(List<String> ranks) { return new TypedIterable1<>(rankStrings(ranks)); }
        public TypedIterable1<A> byRanks(String... ranks) { return new TypedIterable1<>(delegate.byRanks(ranks)); }
        public TypedIterable1<A> byRanks(long... ranks) { return new TypedIterable1<>(rankLongs(ranks)); }
        public TypedIterable1<A> choice(int size, Random random) { return new TypedIterable1<>(choiceResult(size, random)); }
        public TypedIterable1<A> sample(int size, Random random) { return new TypedIterable1<>(sampleResult(size, random)); }
    }

    public static final class Typed2<A,B> extends Base {
        public Typed2(List<A> first, List<B> second) { super(new SimpleProductBuilder(first, second)); }
        private Typed2(SimpleProductBuilder delegate) { super(delegate); }
        public <C> Typed3<A,B,C> and(List<C> dimension) { return new Typed3<>(delegate.and(dimension)); }
        public BigInteger count() { return delegate.count(); }
        public boolean isEmpty() { return delegate.isEmpty(); }
        public TypedIterable2<A,B> lexOrder() { return new TypedIterable2<>(lexResult()); }
        public TypedIterable2<A,B> lexOrderMth(BigInteger m, BigInteger start) { return new TypedIterable2<>(everyResult(m,start)); }
        public TypedIterable2<A,B> byRanks(Iterable<BigInteger> ranks) { return new TypedIterable2<>(ranksResult(ranks)); }
        public TypedIterable2<A,B> lexOrderMth(long m, long start) { return new TypedIterable2<>(delegate.lexOrderMth(m,start)); }
        public TypedIterable2<A,B> byRanks(List<String> ranks) { return new TypedIterable2<>(rankStrings(ranks)); }
        public TypedIterable2<A,B> byRanks(String... ranks) { return new TypedIterable2<>(delegate.byRanks(ranks)); }
        public TypedIterable2<A,B> byRanks(long... ranks) { return new TypedIterable2<>(rankLongs(ranks)); }
        public TypedIterable2<A,B> choice(int size, Random random) { return new TypedIterable2<>(choiceResult(size,random)); }
        public TypedIterable2<A,B> sample(int size, Random random) { return new TypedIterable2<>(sampleResult(size,random)); }
    }

    public static final class Typed3<A,B,C> extends Base {
        public Typed3(List<A> a, List<B> b, List<C> c) { super(new SimpleProductBuilder(a,b,c)); }
        private Typed3(SimpleProductBuilder delegate) { super(delegate); }
        public <D> Typed4<A,B,C,D> and(List<D> dimension) { return new Typed4<>(delegate.and(dimension)); }
        public BigInteger count() { return delegate.count(); }
        public boolean isEmpty() { return delegate.isEmpty(); }
        public TypedIterable3<A,B,C> lexOrder() { return new TypedIterable3<>(lexResult()); }
        public TypedIterable3<A,B,C> lexOrderMth(BigInteger m, BigInteger start) { return new TypedIterable3<>(everyResult(m,start)); }
        public TypedIterable3<A,B,C> byRanks(Iterable<BigInteger> ranks) { return new TypedIterable3<>(ranksResult(ranks)); }
        public TypedIterable3<A,B,C> lexOrderMth(long m, long start) { return new TypedIterable3<>(delegate.lexOrderMth(m,start)); }
        public TypedIterable3<A,B,C> byRanks(List<String> ranks) { return new TypedIterable3<>(rankStrings(ranks)); }
        public TypedIterable3<A,B,C> byRanks(String... ranks) { return new TypedIterable3<>(delegate.byRanks(ranks)); }
        public TypedIterable3<A,B,C> byRanks(long... ranks) { return new TypedIterable3<>(rankLongs(ranks)); }
        public TypedIterable3<A,B,C> choice(int size, Random random) { return new TypedIterable3<>(choiceResult(size,random)); }
        public TypedIterable3<A,B,C> sample(int size, Random random) { return new TypedIterable3<>(sampleResult(size,random)); }
    }

    public static final class Typed4<A,B,C,D> extends Base {
        public Typed4(List<A> a, List<B> b, List<C> c, List<D> d) { super(new SimpleProductBuilder(a,b,c,d)); }
        private Typed4(SimpleProductBuilder delegate) { super(delegate); }
        public <E> Typed5<A,B,C,D,E> and(List<E> dimension) { return new Typed5<>(delegate.and(dimension)); }
        public BigInteger count() { return delegate.count(); }
        public boolean isEmpty() { return delegate.isEmpty(); }
        public TypedIterable4<A,B,C,D> lexOrder() { return new TypedIterable4<>(lexResult()); }
        public TypedIterable4<A,B,C,D> lexOrderMth(BigInteger m, BigInteger start) { return new TypedIterable4<>(everyResult(m,start)); }
        public TypedIterable4<A,B,C,D> byRanks(Iterable<BigInteger> ranks) { return new TypedIterable4<>(ranksResult(ranks)); }
        public TypedIterable4<A,B,C,D> lexOrderMth(long m, long start) { return new TypedIterable4<>(delegate.lexOrderMth(m,start)); }
        public TypedIterable4<A,B,C,D> byRanks(List<String> ranks) { return new TypedIterable4<>(rankStrings(ranks)); }
        public TypedIterable4<A,B,C,D> byRanks(String... ranks) { return new TypedIterable4<>(delegate.byRanks(ranks)); }
        public TypedIterable4<A,B,C,D> byRanks(long... ranks) { return new TypedIterable4<>(rankLongs(ranks)); }
        public TypedIterable4<A,B,C,D> choice(int size, Random random) { return new TypedIterable4<>(choiceResult(size,random)); }
        public TypedIterable4<A,B,C,D> sample(int size, Random random) { return new TypedIterable4<>(sampleResult(size,random)); }
    }

    public static final class Typed5<A,B,C,D,E> extends Base {
        public Typed5(List<A> a, List<B> b, List<C> c, List<D> d, List<E> e) { super(new SimpleProductBuilder(a,b,c,d,e)); }
        private Typed5(SimpleProductBuilder delegate) { super(delegate); }
        public BigInteger count() { return delegate.count(); }
        public boolean isEmpty() { return delegate.isEmpty(); }
        public TypedIterable5<A,B,C,D,E> lexOrder() { return new TypedIterable5<>(lexResult()); }
        public TypedIterable5<A,B,C,D,E> lexOrderMth(BigInteger m, BigInteger start) { return new TypedIterable5<>(everyResult(m,start)); }
        public TypedIterable5<A,B,C,D,E> byRanks(Iterable<BigInteger> ranks) { return new TypedIterable5<>(ranksResult(ranks)); }
        public TypedIterable5<A,B,C,D,E> lexOrderMth(long m, long start) { return new TypedIterable5<>(delegate.lexOrderMth(m,start)); }
        public TypedIterable5<A,B,C,D,E> byRanks(List<String> ranks) { return new TypedIterable5<>(rankStrings(ranks)); }
        public TypedIterable5<A,B,C,D,E> byRanks(String... ranks) { return new TypedIterable5<>(delegate.byRanks(ranks)); }
        public TypedIterable5<A,B,C,D,E> byRanks(long... ranks) { return new TypedIterable5<>(rankLongs(ranks)); }
        public TypedIterable5<A,B,C,D,E> choice(int size, Random random) { return new TypedIterable5<>(choiceResult(size,random)); }
        public TypedIterable5<A,B,C,D,E> sample(int size, Random random) { return new TypedIterable5<>(sampleResult(size,random)); }
        /** Appends a sixth or later dimension and continues with the general list-based builder. */
        public SimpleProductBuilder and(List<?> dimension) { return delegate.and(dimension); }
    }

    private abstract static class Result implements StreamableIterable<Object> {
        final StreamableIterable<Object> delegate;
        Result(StreamableIterable<Object> delegate) { this.delegate = Objects.requireNonNull(delegate); }
        @Override public java.util.Iterator<List<Object>> iterator() { return delegate.iterator(); }
        @Override public java.util.stream.Stream<List<Object>> stream() { return delegate.stream(); }
    }

    public static final class TypedIterable1<A> extends Result {
        TypedIterable1(StreamableIterable<Object> d) { super(d); }
        @SuppressWarnings("unchecked") public void forEachValue(Consumer<? super A> action) {
            Objects.requireNonNull(action, "action must not be null");
            for (List<Object> tuple : this) action.accept((A) tuple.get(0));
        }
    }
    public static final class TypedIterable2<A,B> extends Result {
        TypedIterable2(StreamableIterable<Object> d) { super(d); }
        @SuppressWarnings("unchecked") public void forEach(Consumer2<? super A,? super B> action) {
            Objects.requireNonNull(action); for (List<Object> t : this) action.accept((A)t.get(0),(B)t.get(1));
        }
    }
    public static final class TypedIterable3<A,B,C> extends Result {
        TypedIterable3(StreamableIterable<Object> d) { super(d); }
        @SuppressWarnings("unchecked") public void forEach(Consumer3<? super A,? super B,? super C> action) {
            Objects.requireNonNull(action); for (List<Object> t : this) action.accept((A)t.get(0),(B)t.get(1),(C)t.get(2));
        }
    }
    public static final class TypedIterable4<A,B,C,D> extends Result {
        TypedIterable4(StreamableIterable<Object> d) { super(d); }
        @SuppressWarnings("unchecked") public void forEach(Consumer4<? super A,? super B,? super C,? super D> action) {
            Objects.requireNonNull(action); for (List<Object> t : this) action.accept((A)t.get(0),(B)t.get(1),(C)t.get(2),(D)t.get(3));
        }
    }
    public static final class TypedIterable5<A,B,C,D,E> extends Result {
        TypedIterable5(StreamableIterable<Object> d) { super(d); }
        @SuppressWarnings("unchecked") public void forEach(Consumer5<? super A,? super B,? super C,? super D,? super E> action) {
            Objects.requireNonNull(action); for (List<Object> t : this) action.accept((A)t.get(0),(B)t.get(1),(C)t.get(2),(D)t.get(3),(E)t.get(4));
        }
    }
}
