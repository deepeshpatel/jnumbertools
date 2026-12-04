# Integer Partitions

An integer partition expresses a non-negative integer as a sum of positive integers. JNumberTools represents each partition as an immutable `List<Integer>` whose parts are in non-increasing order.

For example, the partitions of 5 in lexicographical order are:

```text
[5]
[4, 1]
[3, 2]
[3, 1, 1]
[2, 2, 1]
[2, 1, 1, 1]
[1, 1, 1, 1, 1]
```

## Getting started

Use the `Partition` entry point:

```java
import io.github.deepeshpatel.jnumbertools.entrypoint.Partition;

Partition.of(5).lexOrder().forEach(System.out::println);
```

## Ordering

The default order is non-increasing lexicographical order. Use `orderedBy(...)` to select another order:

| Order | Definition |
|---|---|
| `LEXICOGRAPHICAL` | Compare parts from left to right, larger parts first |
| `REVERSE_LEXICOGRAPHICAL` | Exact reverse of lexicographical order |
| `PART_COUNT_ASCENDING` | Fewer parts first; lexicographical order within each group |
| `PART_COUNT_DESCENDING` | More parts first; lexicographical order within each group |

```java
import io.github.deepeshpatel.jnumbertools.generator.partition.PartitionOrder;

var reverse = Partition.of(6)
        .orderedBy(PartitionOrder.REVERSE_LEXICOGRAPHICAL);

var groupedByLength = Partition.of(6)
        .orderedBy(PartitionOrder.PART_COUNT_ASCENDING)
        .generate();
```

`generate()` uses the selected order. `lexOrder()` always generates lexicographical order, regardless of the selected order. Likewise, `everyMth(step, start)` follows the selected order, while `lexOrderMth(step, start)` always follows lexicographical order.

## Constraints

The builder is immutable. Each constraint method returns a new builder, and constraints can be combined.

| Requirement | API |
|---|---|
| Exactly `k` parts | `.withParts(k)` |
| At most `k` parts | `.atMostParts(k)` |
| At least `k` parts | `.atLeastParts(k)` |
| Every part is at least `k` | `.minPart(k)` |
| Every part is at most `k` | `.maxPart(k)` |
| All parts are different | `.distinctParts()` |

Example:

```java
var exactlyThree = Partition.of(5).withParts(3);
exactlyThree.lexOrder().forEach(System.out::println);
// [3, 1, 1]
// [2, 2, 1]

var boundedDistinct = Partition.of(12)
        .minPart(2)
        .maxPart(6)
        .distinctParts();
```

## Counting and ranking

`count()` returns the exact number of partitions as a `BigInteger`. The overload `count(k)` counts partitions with exactly `k` parts. `countAtMostParts(k)` and `countAtLeastParts(k)` count partitions with at most or at least `k` parts. These count methods respect all other configured constraints and are independent of ordering. `rank(partition)` returns the zero-based rank in the builder's selected ordering.

```java
var partitions = Partition.of(5);
System.out.println(partitions.count()); // 7

var partition = List.of(3, 1, 1);
BigInteger rank = partitions.rank(partition); // 3
```

The supplied partition must sum to the builder's target, use positive parts in non-increasing order, and satisfy all configured constraints.

## Rank-based generation

Use `byRanks(...)` to generate partitions at selected zero-based ranks in the selected ordering. Use `everyMth(m, start)` to generate every `m`-th partition in that ordering. `lexOrderMth(m, start)` remains available and always uses lexicographical order.

```java
var partitions = Partition.of(5);

Iterable<BigInteger> selectedRanks = List.of(
        BigInteger.ZERO,
        BigInteger.valueOf(2),
        BigInteger.valueOf(4)
);
partitions.byRanks(selectedRanks).forEach(System.out::println);

partitions.lexOrderMth(BigInteger.TWO, BigInteger.ZERO)
        .forEach(System.out::println);
```

Rank resolution is lazy. An iterator over an empty rank source does not initialize the rank resolver.

## Random selection

```java
var partitions = Partition.of(20);
partitions.choice(3, new Random()).forEach(System.out::println);
partitions.sample(3, new Random()).forEach(System.out::println);
```

- `choice(n, random)` samples with replacement, so a partition may appear more than once.
- `sample(n, random)` samples without replacement, so all selected partitions are distinct.

## Edge cases

- `lexOrder()` uses non-increasing lexicographical order, comparing parts from left to right.
- Rank zero identifies the first partition in the selected ordering.
- `Partition.of(0)` has one partition: the empty list `[]`.
- Negative target values are rejected.
- Parts are positive integers; zero is not a valid part.
- Counts and ranks use `BigInteger`, including values larger than `Long.MAX_VALUE`.
- Generators are lazy and re-iterable.
