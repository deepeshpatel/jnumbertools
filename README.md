![JNumberTools](resources/JNumberTools_logo_banner_transparent.png)

# JNumberTools

**JNumberTools** is a lightweight, zero-runtime-dependency Java library for combinatorics and number theory, requiring Java 21 or later.

It provides an intuitive, fluent, builder-based API for everyday combinatorial operations such as permutations, combinations, subsets, derangements, integer partitions and Cartesian products. You can get started with just a few lines of code, without needing to understand the underlying algorithms or mathematical details.

JNumberTools is designed to be equally useful for simple, everyday tasks and more advanced requirements. As your needs grow, the same consistent API gives you access to exact counting, ranking and unranking, random selection, lazy generation, constrained and conditional products, and arbitrary-precision (`BigInteger`) support.

**Lightweight does not mean limited, and powerful does not mean complicated.**

```java
import io.github.deepeshpatel.jnumbertools.entrypoint.Permutation;

var permutations = Permutation.unique("A", "B", "C").lexOrder();
permutations.forEach(System.out::println);
```

**Key Features:**

1. **Lightweight:** Zero runtime dependencies and a small integration footprint.
2. **Easy to use:** Fluent, builder-based APIs with a consistent programming style.
3. **Flexible:** Generate, count, rank, unrank, sample or select combinatorial objects.
4. **Powerful:** Advanced constraints, conditional generation, and typed Cartesian product results.
5. **Precise:** Arbitrary-precision arithmetic using `BigInteger` for large counts and ranks.
6. **Lazy:** Iterator- and stream-based generation without requiring all results to be stored in memory.

Whether you need a simple permutation generator or are building a more sophisticated combinatorial application, JNumberTools aims to make the task straightforward.

## Latest Version

The next release target is **5.1.0**.

Add the following dependency to your project.

```xml
<dependency>
    <groupId>io.github.deepeshpatel</groupId>
    <artifactId>jnumbertools</artifactId>
    <version>5.1.0</version>
</dependency>
```

**Gradle**
```gradle
implementation 'io.github.deepeshpatel:jnumbertools:5.1.0'
```
**SBT**
```sbt
libraryDependencies += "io.github.deepeshpatel" % "jnumbertools" % "5.1.0"
```

## Performance

Benchmarks comparing JNumberTools Cartesian Product generators with Java Stream implementations demonstrate:

- **Simple Cartesian Product:** Approximately **2.1×–2.4× faster** than nested Java Streams in JMH full-traversal benchmarks, tested with products containing up to **2.56 million tuples**.
- **Conditional Cartesian Product:** In measured workloads, approximately **2× faster** when more than 50% of tuples are valid, and many times faster when fewer than 5% are valid, than an incrementally pruned Java Stream.
- **Compiled and Lambda engines:** The Conditional Product pairwise-rule and Lambda implementations have nearly identical traversal performance.
- **Large conditional result spaces:** The Conditional Product benchmark completed full traversal of up to approximately **756.9 million valid configurations** in a five-dimensional workload.

These are benchmark observations, not performance guarantees. Results depend on dimension sizes, validity ratios, constraint structure, and tuple-consumption costs. See the [Products guide](docs/products/README.md) for the product APIs.


## Public API entry points

The library uses dedicated static entry points for generator creation:

| Entry point | Purpose |
|---|---|
| `Permutation` | Unique, k-, repetitive and multiset permutations |
| `Combination` | Unique, repetitive and multiset combinations |
| `Subset` | All subsets or subsets within a size range |
| `Derangement` | Fixed-point-free permutations |
| `Partition` | Integer partitions with selectable lexicographical/part-count ordering and part-value constraints |
| `Product` | Simple, constrained and conditional Cartesian products |
| `Rank` / `Unrank` | Ranking and unranking permutations, derangements and combinations |

The public entry points are in `io.github.deepeshpatel.jnumbertools.entrypoint`. Builders are in `io.github.deepeshpatel.jnumbertools.builders`, and the reusable mathematical `Calculator` is in `io.github.deepeshpatel.jnumbertools.datastructure`.

```java
import io.github.deepeshpatel.jnumbertools.entrypoint.*;
import java.util.List;
import java.math.BigInteger;

var permutations = Permutation.unique("A", "B", "C").lexOrder();
var combinations = Combination.unique(3, "A", "B", "C", "D").lexOrder();
var subsets = Subset.of("A", "B", "C").inRange(1, 2).lexOrder();
var partitions = Partition.of(5).lexOrder();
var products = Product.simple(List.of("Linux", "Windows"), List.of("Firefox", "Chrome"));

BigInteger rank = Rank.permutation().unique(2, 0, 1);
int[] permutation = Unrank.permutation().unique(rank, 3);
```

JNumberTools provides three Cartesian product builder families: Simple Product, Constrained Product, and Conditional Product. The Conditional Product offers two approaches to expressing rules: Pairwise Rules and the Lambda Engine. The available operations depend on the builder type; consult the [Products guide](docs/products/README.md).

## Integer partitions

`Partition.of(n)` creates an immutable builder for partitions of `n`. By default, `lexOrder()` generates partitions in non-increasing lexicographical order. `orderedBy(PartitionOrder)` selects the order used by `generate()`, `rank()`, `byRanks()`, `everyMth()`, `choice()` and `sample()`.

Supported orders:

| Order | Meaning |
|---|---|
| `LEXICOGRAPHICAL` | Existing non-increasing lexicographical order |
| `REVERSE_LEXICOGRAPHICAL` | Exact reverse of lexicographical order |
| `PART_COUNT_ASCENDING` | Fewer parts first; lexicographical order within each part-count group |
| `PART_COUNT_DESCENDING` | More parts first; lexicographical order within each part-count group |

`Partition.of(6)` illustrates the difference between lexicographical and part-count ordering:

```java
import io.github.deepeshpatel.jnumbertools.generator.partition.PartitionOrder;

var lex = Partition.of(6).lexOrder();
var byLength = Partition.of(6)
        .orderedBy(PartitionOrder.PART_COUNT_ASCENDING)
        .generate();
```

Counting is independent of ordering. `count()` returns all partitions satisfying the builder constraints; `count(partCount)` counts those with exactly that many parts. `countAtMostParts(partCount)` and `countAtLeastParts(partCount)` count partitions within the corresponding part-count bound. These methods retain all other configured constraints.

```java
var partitions = Partition.of(10).minPart(2).maxPart(6);

BigInteger total = partitions.count();
BigInteger exactlyThreeParts = partitions.count(3);
BigInteger atMostThreeParts = partitions.countAtMostParts(3);
BigInteger atLeastThreeParts = partitions.countAtLeastParts(3);
```

All rank-based operations use the selected ordering. `everyMth(step, start)` uses the selected order; `lexOrderMth(step, start)` always uses lexicographical order. Both every-Mth methods require the step and starting rank. `choice(count, random)` selects with replacement, while `sample(count, random)` selects without replacement.

```java
var reverse = Partition.of(20)
        .orderedBy(PartitionOrder.REVERSE_LEXICOGRAPHICAL);

reverse.everyMth(BigInteger.valueOf(5), BigInteger.ZERO);
reverse.byRanks(List.of(BigInteger.ZERO, BigInteger.TEN));
reverse.choice(3, new Random());
reverse.sample(3, new Random());
```

See the [Integer Partitions guide](docs/partitions/README.md) for constraints, ranking, random selection and edge cases.
The argument checks and exceptions for public operations are specified in [ValidationRules.md](ValidationRules.md).

![License](https://img.shields.io/github/license/deepeshpatel/jnumbertools)
![Stars](https://img.shields.io/github/stars/deepeshpatel/jnumbertools?style=social)

**Currently Available Algorithms**

1. [Permutations: 23 different types of permutations](docs/permutations/README.md)
2. [Derangements: fixed-point-free permutations](docs/derangements/README.md)
3. [Combinations: 15 different types of combinations](docs/combinations/README.md)
4. [Set/subset generations: 7 different types available](docs/sets/README.md)
5. [Cartesian Products: simple, constrained and conditional products (Pairwise Rules and Lambda Engine)](docs/products/README.md)
6. [Ranking of permutations & combinations: 8 different types of rankings](docs/ranking/README.md)
7. [Number system algorithms: 4 different types for combinatorics](docs/numbersystem/README.md)
8. [Integer Partitions](docs/partitions/README.md)
9. [Math Functions](docs/calculator/README.md)