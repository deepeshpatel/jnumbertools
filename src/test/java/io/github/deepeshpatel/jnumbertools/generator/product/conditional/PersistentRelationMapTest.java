/*
 * Copyright (c) 2021-2026 Deepesh Patel
 * SPDX-License-Identifier: Apache-2.0
 */
package io.github.deepeshpatel.jnumbertools.generator.product.conditional;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class PersistentRelationMapTest {

    @Test
    void persistentUpdatesRemainOrderedAndDoNotChangeEarlierVersions() {
        PersistentRelationMap empty = PersistentRelationMap.empty();
        Relation relation = Relation.full(2, 2);
        PersistentRelationMap first = empty.with(20L, relation);
        PersistentRelationMap second = first.with(10L, relation).with(30L, relation);
        PersistentRelationMap many = second;

        for (long key = 40; key < 140; key++) {
            many = many.with(key, relation);
        }

        assertEquals(0, empty.size());
        assertEquals(1, first.size());
        assertEquals(3, second.size());
        assertEquals(103, many.size());
        assertSame(relation, many.get(20L));
        assertNull(many.get("20"));
        assertFalse(many.containsKey("20"));
        assertFalse(many.containsKey(999L));

        List<Long> keys = new ArrayList<>();
        for (Map.Entry<Long, Relation> entry : many.entrySet()) {
            keys.add(entry.getKey());
            assertSame(relation, entry.getValue());
        }
        assertEquals(keys.stream().sorted().toList(), keys);
        assertEquals(10L, keys.get(0));
        assertEquals(139L, keys.get(keys.size() - 1));
    }

    @Test
    void replacingAnExistingKeyKeepsMapSizeAndIterationOrder() {
        Relation firstValue = Relation.full(2, 2);
        Relation replacement = Relation.full(3, 3);
        PersistentRelationMap map = PersistentRelationMap.empty()
                .with(2L, firstValue)
                .with(1L, firstValue)
                .with(3L, firstValue)
                .with(2L, replacement);

        assertEquals(3, map.size());
        assertSame(replacement, map.get(2L));
        assertEquals(List.of(1L, 2L, 3L),
                map.entrySet().stream().map(Map.Entry::getKey).toList());
    }

    @Test
    void exhaustedEntryIteratorThrowsNoSuchElementException() {
        var iterator = PersistentRelationMap.empty().entrySet().iterator();
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
    }
}
