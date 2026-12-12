# Integer Partitions in Java: Generation, Counting, Ranking and Unranking

An integer partition represents a non-negative integer as a sum of positive integers, where order does not matter. For example, the partitions of 5 are `[5]`, `[4, 1]`, `[3, 2]`, `[3, 1, 1]`, `[2, 2, 1]`, `[2, 1, 1, 1]` and `[1, 1, 1, 1, 1]`.

JNumberTools provides multiple traversal orders, inclusive part-count bounds, exact counting and rank-based access.

## Generate and order partitions

```java
Partition.of(5).generate().forEach(System.out::println);

Partition.of(8, PartitionOrder.PART_COUNT_ASCENDING, 1, 8)
    .generate().forEach(System.out::println);
```

Supported orders are `LEXICOGRAPHICAL`, `REVERSE_LEXICOGRAPHICAL`, `PART_COUNT_ASCENDING` and `PART_COUNT_DESCENDING`. Part-count orders group by number of parts and use lexicographical order within each group.

## Restrict the number of parts

The minimum and maximum part counts are inclusive. Equal bounds select exactly that many parts:

```java
var exactlyThree = Partition.of(
    12, PartitionOrder.LEXICOGRAPHICAL, 3, 3);
```

## Count and access by rank

```java
BigInteger total = Partition.of(500).count();

var partitions = Partition.of(20, PartitionOrder.LEXICOGRAPHICAL);
var selected = partitions.byRanks(
    BigInteger.ZERO, BigInteger.TEN, BigInteger.valueOf(100));
```

Counts and ranks use BigInteger. The selected ordering defines rank order.

## Every m-th partition and random selection

```java
partitions.generateMth(10, 0).forEach(System.out::println);

var random = new Random(42);
var withReplacement = Partition.of(30).choice(5, random);
var withoutReplacement = Partition.of(30).sample(5, random);
```

Both step and start are required by `generateMth(step, start)`. `choice` samples with replacement; `sample` samples without replacement.

The partition API uses `generate()` and `generateMth(...)`, not `lexOrder()` and `lexOrderMth(...)`. Large exact counts do not imply that fully enumerating a huge partition space is practical; use count and rank access when the entire sequence is not needed.

- [Integer Partitions guide](../partitions/README.md)
- [JNumberTools repository](https://github.com/deepeshpatel/jnumbertools)
