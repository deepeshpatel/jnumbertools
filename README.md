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

The next release target is **6.0.0**.

Add the following dependency to your project.

```xml
<dependency>
    <groupId>io.github.deepeshpatel</groupId>
    <artifactId>jnumbertools</artifactId>
    <version>6.0.0</version>
</dependency>
```

**Gradle**
```gradle
implementation 'io.github.deepeshpatel:jnumbertools:6.0.0'
```
**SBT**
```sbt
libraryDependencies += "io.github.deepeshpatel" % "jnumbertools" % "6.0.0"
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
| `Partition` | Integer partitions with selectable lexicographical/part-count ordering |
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
var partitions = Partition.of(5).generate();
var products = Product.simple(List.of("Linux", "Windows"), List.of("Firefox", "Chrome"));

BigInteger rank = Rank.permutation().unique(2, 0, 1);
int[] permutation = Unrank.permutation().unique(rank, 3);
```

JNumberTools provides three Cartesian product builder families: Simple Product, Constrained Product, and Conditional Product. The Conditional Product offers two approaches to expressing rules: Pairwise Rules and the Lambda Engine. The available operations depend on the builder type; consult the [Products guide](docs/products/README.md).

## Integer partitions

Create a builder with `Partition.of(n)`; its default order is non-increasing lexicographical order. Select an order at construction with `Partition.of(n, order)`, or also provide inclusive part-count bounds with `Partition.of(n, order, minPartCount, maxPartCount)`.

Supported orders are `LEXICOGRAPHICAL`, `REVERSE_LEXICOGRAPHICAL`, `PART_COUNT_ASCENDING` and `PART_COUNT_DESCENDING`. Part-count orders retain lexicographical order within each part-count group.

```java
import io.github.deepeshpatel.jnumbertools.entrypoint.Partition;
import io.github.deepeshpatel.jnumbertools.generator.partition.PartitionOrder;

var partitions = Partition.of(7, PartitionOrder.PART_COUNT_ASCENDING, 2, 4);
partitions.generate().forEach(System.out::println);
```

The selected order is used consistently by `generate()`, `generateMth(step, start)`, `byRanks(...)`, `rank(...)`, `choice(...)` and `sample(...)`. Unlike the other generator builders, `PartitionBuilder` uses `generate()` rather than `lexOrder()`; `generateMth(step, start)` likewise follows the selected `PartitionOrder`. Counting is independent of order. `count()` returns the exact number of partitions satisfying the factory's part-count bounds.

See the [Integer Partitions guide](docs/partitions/README.md) for ranking, random selection and edge cases.

The argument checks and exceptions for public operations are specified in [Validation rules](.agents/skills/jnumbertools-engineering/references/ValidationRules.md).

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