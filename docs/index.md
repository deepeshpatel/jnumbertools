# JNumberTools

**JNumberTools** is a lightweight Java library for combinatorics and number theory. It provides lazy generation, exact counting, arbitrary-precision ranking and unranking, and simple, constrained and conditional Cartesian products.

- **Current release:** 6.0.0
- **Maven Central:** `io.github.deepeshpatel:jnumbertools:6.0.0`
- **Runtime dependencies:** none
- **Source code:** [GitHub repository](https://github.com/deepeshpatel/jnumbertools)
- **Javadoc:** [Browse the API documentation](https://javadoc.io/doc/io.github.deepeshpatel/jnumbertools/6.0.0/index.html)

## Get started

Add JNumberTools to a Maven project:

```xml
<dependency>
    <groupId>io.github.deepeshpatel</groupId>
    <artifactId>jnumbertools</artifactId>
    <version>6.0.0</version>
</dependency>
```

A simple example:

```java
import io.github.deepeshpatel.jnumbertools.entrypoint.Permutation;

var permutations = Permutation.unique("A", "B", "C").lexOrder();
permutations.forEach(System.out::println);
```

## Explore the guides

- [Cartesian products](products/README.md) — simple, constrained and conditional products.
- [Permutations](permutations/README.md) — unique, k-, repetitive and multiset permutations.
- [Combinations](combinations/README.md) — unique, repetitive and multiset combinations.
- [Sets and subsets](sets/README.md) — power sets and size-constrained subsets.
- [Derangements](derangements/README.md) — fixed-point-free permutations.
- [Integer partitions](partitions/README.md) — partition generation, ordering, counting and ranking.
- [Ranking and unranking](ranking/README.md) — map combinatorial objects to and from zero-based ranks.
- [Number systems](numbersystem/README.md) — factoradic, permutadic, combinadic and derangadic representations.
- [Math functions](calculator/README.md) — combinatorial arithmetic using `BigInteger`.

## Project resources

- [GitHub repository](https://github.com/deepeshpatel/jnumbertools)
- [Maven Central artifact](https://central.sonatype.com/artifact/io.github.deepeshpatel/jnumbertools)
- [Full API examples for AI-assisted tools](https://deepeshpatel.github.io/jnumbertools/llms-full.txt)
- [Machine-readable project overview](https://deepeshpatel.github.io/jnumbertools/llms.txt)
- [Changelog](https://github.com/deepeshpatel/jnumbertools/blob/main/CHANGELOG.md)

JNumberTools is open source under the [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0).
