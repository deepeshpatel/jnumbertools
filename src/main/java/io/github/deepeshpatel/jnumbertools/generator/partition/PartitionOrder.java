/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.partition;

/**
 * Enumeration orders for integer partitions.
 *
 * <p>Lexicographical order compares parts from left to right, with larger
 * parts preceding smaller parts. Part-count orders group partitions by their
 * number of parts and retain lexicographical order within each group.</p>
 */
public enum PartitionOrder {

    /** Non-increasing lexicographical order. */
    LEXICOGRAPHICAL,

    /** Exact reverse of non-increasing lexicographical order. */
    REVERSE_LEXICOGRAPHICAL,

    /** Increasing number of parts, with lexicographical order within each group. */
    PART_COUNT_ASCENDING,

    /** Decreasing number of parts, with lexicographical order within each group. */
    PART_COUNT_DESCENDING
}
