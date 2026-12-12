/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.entrypoint;

import io.github.deepeshpatel.jnumbertools.generator.partition.PartitionBuilder;
import io.github.deepeshpatel.jnumbertools.generator.partition.PartitionOrder;

/**
 * Static entry point for integer partition generation.
 *
 * <p>An integer partition expresses a non-negative integer as a sum of positive
 * integers. Parts are returned in non-increasing order. For example, the
 * partitions of {@code 5} are {@code [5]}, {@code [4, 1]}, {@code [3, 2]},
 * {@code [3, 1, 1]}, {@code [2, 2, 1]}, {@code [2, 1, 1, 1]}, and
 * {@code [1, 1, 1, 1, 1]}.</p>
 *
 * <pre>{@code
 * import io.github.deepeshpatel.jnumbertools.generator.partition.PartitionOrder;
 *
 * Partition.of(5).generate().forEach(System.out::println);
 * Partition.of(8, PartitionOrder.LEXICOGRAPHICAL, 3, 3)
 *         .generate().forEach(System.out::println);
 * }</pre>
 *
 * @see PartitionBuilder
 * @author Deepesh Patel
 */
public final class Partition {

    private Partition() {
        // Static factory class.
    }

    /**
     * Creates a builder for the integer partitions of {@code n} using the selected order.
     *
     * @param n the non-negative integer to partition
     * @param order enumeration order
     * @return a builder for the partitions of {@code n}
     * @throws IllegalArgumentException if {@code n} is negative
     * @throws NullPointerException if {@code order} is null
     */
    public static PartitionBuilder of(int n, PartitionOrder order) {
        return new PartitionBuilder(n, order, 0, Math.max(0, n));
    }

    /**
     * Creates a builder using the selected order and inclusive part-count bounds.
     *
     * @param n the non-negative integer to partition
     * @param order enumeration order
     * @param minPartCount minimum number of parts
     * @param maxPartCount maximum number of parts
     * @return a configured builder
     * @throws IllegalArgumentException if {@code n}, {@code minPartCount} or {@code maxPartCount} is negative
     * @throws NullPointerException if {@code order} is null
     */
    public static PartitionBuilder of(int n, PartitionOrder order, int minPartCount, int maxPartCount) {
        return new PartitionBuilder(n, order, minPartCount, maxPartCount);
    }

    /**
     * Creates a builder for the integer partitions of {@code n} in lexicographical order.
     *
     * @param n the non-negative integer to partition
     * @return a builder for the partitions of {@code n}
     * @throws IllegalArgumentException if {@code n} is negative
     */
    public static PartitionBuilder of(int n) {
        return new PartitionBuilder(n);
    }
}
