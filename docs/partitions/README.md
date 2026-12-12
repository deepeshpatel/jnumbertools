[Home](../../README.md)
</br>[Permutation Generators](../permutations/README.md)
</br>[Derangement Generators](../derangements/README.md)
</br>[Combination Generators](../combinations/README.md)
</br>[Set/Subset Generators](../sets/README.md)
</br>[Cartesian Product Generators](../products/README.md)
</br>[Integer Partitions](../partitions/README.md)
</br>[Math Functions](../calculator/README.md)
</br>[Ranking Algorithms](../ranking/README.md)
</br>[Number System Algorithms](../numbersystem/README.md)

# Integer Partitions

An integer partition expresses a non-negative integer as a sum of positive integers. Each result is an immutable list of positive parts in non-increasing order. The empty list is the single partition of zero.

## Getting started

`Partition.of(n)` creates a builder in non-increasing lexicographical order:

```java
import io.github.deepeshpatel.jnumbertools.entrypoint.Partition;

Partition.of(5).generate().forEach(System.out::println);
```

## Ordering

Choose the order at construction:

| Factory | Ordering |
|---|---|
| `Partition.of(n)` | `LEXICOGRAPHICAL` |
| `Partition.of(n, order)` | The supplied `PartitionOrder` |
| `Partition.of(n, order, minPartCount, maxPartCount)` | The supplied order and inclusive part-count bounds |

Supported orders are `LEXICOGRAPHICAL`, `REVERSE_LEXICOGRAPHICAL`, `PART_COUNT_ASCENDING` and `PART_COUNT_DESCENDING`. Reverse lexicographical order is the exact reverse of lexicographical order. Part-count orders group by number of parts and retain lexicographical order within each group.

All traversal and rank-based operations use the selected order: `generate()`, `generateMth(step, start)`, `byRanks(...)`, `rank(...)`, `choice(...)` and `sample(...)`.

```java
import io.github.deepeshpatel.jnumbertools.entrypoint.PartitionOrder;

var ascending = Partition.of(7, PartitionOrder.PART_COUNT_ASCENDING);
var bounded = Partition.of(7, PartitionOrder.PART_COUNT_DESCENDING, 3, 5);
```

## Part-count bounds

The optional factory bounds `minPartCount` and `maxPartCount` constrain the inclusive number of parts. Pass equal bounds to select exactly `k` parts. A minimum part count greater than the maximum produces no partitions.

## Counting and ranking

`count()` returns the exact number of valid partitions as a `BigInteger`, respecting the part-count bounds supplied to the factory. Counting is independent of enumeration order. To count partitions with exactly `k` parts, use equal factory bounds (`k, k`); to count a range, pass the desired inclusive minimum and maximum bounds.

`rank(partition)` returns the zero-based rank in the selected order. `byRanks(ranks)` resolves supplied zero-based ranks in that same order.

## Rank-based generation and random selection

`generateMth(step, start)` generates every `step`-th partition starting at the supplied zero-based rank, using the selected order. Both arguments are required.

- `choice(count, random)` samples with replacement.
- `sample(count, random)` samples without replacement.

Both random-selection operations use the selected order's rank space.

## Edge cases

- `Partition.of(0)` has one partition: the empty list `[]`.
- Negative targets and negative part-count bounds are rejected.
- Parts are positive and non-increasing.
- Counts and ranks use `BigInteger`.
- Generators are lazy and re-iterable.

[Home](../../README.md)
</br>[Permutation Generators](../permutations/README.md)
</br>[Derangement Generators](../derangements/README.md)
</br>[Combination Generators](../combinations/README.md)
</br>[Set/Subset Generators](../sets/README.md)
</br>[Cartesian Product Generators](../products/README.md)
</br>[Integer Partitions](../partitions/README.md)
</br>[Math Functions](../calculator/README.md)
</br>[Ranking Algorithms](../ranking/README.md)
</br>[Number System Algorithms](../numbersystem/README.md)
