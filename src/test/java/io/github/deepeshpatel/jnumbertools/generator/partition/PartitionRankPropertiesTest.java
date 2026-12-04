/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.partition;

import io.github.deepeshpatel.jnumbertools.entrypoint.Partition;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PartitionRankPropertiesTest {

    @Test
    void everyGeneratedPartitionHasItsExpectedRankAcrossSmallConstrainedDomains() {
        for (int n = 0; n <= 10; n++) {
            List<PartitionBuilder> builders = List.of(
                    Partition.of(n),
                    Partition.of(n).distinctParts(),
                    Partition.of(n).withParts(n / 2),
                    Partition.of(n).atMostParts(3),
                    Partition.of(n).atLeastParts(2),
                    Partition.of(n).minPart(2),
                    Partition.of(n).maxPart(3),
                    Partition.of(n).minPart(2).maxPart(4).distinctParts()
            );

            for (PartitionBuilder builder : builders) {
                List<List<Integer>> partitions = builder.lexOrder().stream().toList();
                assertEquals(BigInteger.valueOf(partitions.size()), builder.count());

                List<BigInteger> ranks = new ArrayList<>(partitions.size());
                for (int i = 0; i < partitions.size(); i++) {
                    BigInteger rank = BigInteger.valueOf(i);
                    ranks.add(rank);
                    assertEquals(rank, builder.rank(partitions.get(i)),
                            "n=" + n + ", partition=" + partitions.get(i));
                }
                assertEquals(partitions, builder.byRanks(ranks).stream().toList());
            }
        }
    }
}
