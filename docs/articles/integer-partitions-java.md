# Integer Partitions in Java: Generation, Counting, Ranking and Unranking

An integer partition represents a non-negative integer as a sum of positive integers, where order does not matter. Each partition is represented as a non-increasing list. For example, the partitions of 5 are `[5]`, `[4, 1]`, `[3, 2]`, `[3, 1, 1]`, `[2, 2, 1]`, `[2, 1, 1, 1]` and `[1, 1, 1, 1, 1]`.

JNumberTools provides four traversal orders, inclusive part-count bounds, exact counting, ranking and unranking. All ranks are zero-based and use `BigInteger`.

## Generate and choose an ordering

```java
Partition.of(5).generate().forEach(System.out::println);

Partition.of(8, PartitionOrder.PART_COUNT_ASCENDING, 1, 8)
    .generate().forEach(System.out::println);
```

The four orders are:

- `LEXICOGRAPHICAL`: compare parts from left to right, with the larger part first.
- `REVERSE_LEXICOGRAPHICAL`: the exact reverse of lexicographical order.
- `PART_COUNT_ASCENDING`: group partitions by increasing number of parts; retain lexicographical order within each group.
- `PART_COUNT_DESCENDING`: group partitions by decreasing number of parts; retain lexicographical order within each group.

For `n = 6`, the complete sequences are:

**Lexicographical**

```text
[6]
[5, 1]
[4, 2]
[4, 1, 1]
[3, 3]
[3, 2, 1]
[3, 1, 1, 1]
[2, 2, 2]
[2, 2, 1, 1]
[2, 1, 1, 1, 1]
[1, 1, 1, 1, 1, 1]
```

**Reverse lexicographical**

```text
[1, 1, 1, 1, 1, 1]
[2, 1, 1, 1, 1]
[2, 2, 1, 1]
[2, 2, 2]
[3, 1, 1, 1]
[3, 2, 1]
[3, 3]
[4, 1, 1]
[4, 2]
[5, 1]
[6]
```

**Part-count ascending**

```text
[6]
[5, 1]
[4, 2]
[3, 3]
[4, 1, 1]
[3, 2, 1]
[2, 2, 2]
[3, 1, 1, 1]
[2, 2, 1, 1]
[2, 1, 1, 1, 1]
[1, 1, 1, 1, 1, 1]
```

**Part-count descending**

```text
[1, 1, 1, 1, 1, 1]
[2, 1, 1, 1, 1]
[3, 1, 1, 1]
[2, 2, 1, 1]
[4, 1, 1]
[3, 2, 1]
[2, 2, 2]
[5, 1]
[4, 2]
[3, 3]
[6]
```

The selected order determines the meaning of every rank. For example, rank zero is `[6]` in lexicographical order and `[1, 1, 1, 1, 1, 1]` in reverse lexicographical order.

## Restrict the number of parts

The minimum and maximum part counts are inclusive. Equal bounds select exactly that many parts:

```java
var exactlyThree = Partition.of(
    12, PartitionOrder.LEXICOGRAPHICAL, 3, 3);
```

## Count partitions

`count()` returns the exact number of partitions satisfying the configured part-count bounds. For unrestricted partitions, JNumberTools uses Euler's pentagonal-number recurrence, requiring O(n sqrt(n)) additions and O(n) stored values.

```java
BigInteger total = Partition.of(500).count();
System.out.println(total);
// 2300165032574323995027
```

For bounded part-count calculations and rank resolution, the implementation memoizes states keyed by `(remaining, largestAllowed, partsUsed)`. With `n` as the target sum and `K = min(maximumParts, n)`, the state space is bounded by O(n²K) entries. Each state may examine up to O(n) candidate next parts, giving a loose worst-case bound of O(n³K) counting work; actual reachable states are often fewer. Memory for the memoized counts is bounded by O(n²K), in addition to the stored `BigInteger` values.

## How ranking and unranking work

In lexicographical order, a partition is built from left to right. At each position, candidate next parts are considered from largest to smallest, subject to the remaining sum and the previous part. Every candidate defines a contiguous block of partitions. The number of completions in each block determines where the requested rank falls.

For a state with remaining sum `r`, maximum allowed next part `m` and `k` parts already selected, the completion count is the sum of the completion counts for the possible next parts. This is the state-based recurrence used for bounded counting and rank resolution:

```text
C(r, m, k) =
    sum(C(r - j, j, k + 1), j = 1 .. min(r, m))
```

The recursion terminates when the remaining sum reaches zero or when the configured part-count bounds make completion impossible. Memoization reuses counts for states encountered more than once.

Unranking walks these candidate blocks: subtract a block's count while the target rank lies beyond it; otherwise choose that candidate and continue with the residual rank. Ranking performs the inverse calculation by adding the counts of all earlier candidate blocks before following the partition's actual next part.

For part-count orderings, the algorithm first identifies the part-count bucket using the exact number of partitions in each bucket, then ranks or unranks within that bucket in lexicographical order. Reverse lexicographical order is obtained by reversing the lexicographical rank space.

## Rank and unrank round trip

```java
var partitions = Partition.of(6, PartitionOrder.LEXICOGRAPHICAL);

List<Integer> value = List.of(3, 2, 1);
BigInteger rank = partitions.rank(value);

List<Integer> decoded = partitions.byRanks(rank).stream()
    .findFirst()
    .orElseThrow();

System.out.println(rank);    // 5
System.out.println(decoded); // [3, 2, 1]
```

The round trip returns the original partition because `rank(...)` and `byRanks(...)` use the same selected ordering. To retrieve several positions, pass multiple zero-based ranks to `byRanks(...)`.

## Every m-th partition and random selection

```java
partitions.generateMth(10, 0).forEach(System.out::println);

var random = new Random(42);
var withReplacement = Partition.of(30).choice(5, random);
var withoutReplacement = Partition.of(30).sample(5, random);
```

Both step and start are required by `generateMth(step, start)`. `choice` samples with replacement; `sample` samples without replacement.

The partition API uses `generate()` and `generateMth(...)`, rather than the `lexOrder()` naming used by several other generator families. Large exact counts do not imply that fully enumerating a huge partition space is practical; use count and rank access when the entire sequence is not needed.

- [Integer Partitions guide](../partitions/README.md)
- [JNumberTools repository](https://github.com/deepeshpatel/jnumbertools)
