/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.benchmarks.product;

import io.github.deepeshpatel.jnumbertools.entrypoint.Product;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Compares full traversal of the typed four-dimensional Simple Product
 * with the untyped list-based varargs builder over identical dimensions.
 *
 * <p>Run with {@code -prof gc} to compare allocation rates as well as
 * average traversal time. Input and builder preparation are outside
 * the measured methods.</p>
 */
@BenchmarkMode(org.openjdk.jmh.annotations.Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@Warmup(iterations = 5)
@Measurement(iterations = 8)
@Fork(2)
@State(Scope.Thread)
public class JMHTypedVsUntypedSimpleProductBenchmark {

    @Param({"5", "10", "20"})
    public int size;

    private Supplier<Stream<?>> typed;
    private Supplier<Stream<?>> untyped;

    @Setup(Level.Trial)
    public void setup() {
        List<Integer> a = range(size, 0);
        List<Integer> b = range(size, size);
        List<Integer> c = range(size, size * 2);
        List<Integer> d = range(size, size * 3);

        var typedBuilder = Product.simple(a, b, c, d).lexOrder();
        var untypedBuilder = Product.simple(new List<?>[]{a, b, c, d}).lexOrder();
        typed = typedBuilder::stream;
        untyped = untypedBuilder::stream;
    }

    @Benchmark
    public long typed(Blackhole blackhole) {
        return consume(typed.get(), blackhole);
    }

    @Benchmark
    public long untyped(Blackhole blackhole) {
        return consume(untyped.get(), blackhole);
    }

    private static long consume(Stream<?> stream, Blackhole blackhole) {
        long count = 0;
        try (stream) {
            var iterator = stream.iterator();
            while (iterator.hasNext()) {
                blackhole.consume(iterator.next());
                count++;
            }
        }
        return count;
    }

    private static List<Integer> range(int size, int offset) {
        List<Integer> values = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            values.add(offset + i);
        }
        return List.copyOf(values);
    }
}
