# Beyond Factoradics: The Permutational Number System

The factorial number system (factoradic) is a mixed-radix representation closely associated with ranking and unranking full permutations. A full permutation of `n` distinct elements has `n!` arrangements.

Many combinatorial problems instead select and order only `k` elements from `n`. These k-permutations have:

`nPk = n! / (n-k)!`

The Permutadic (permutational number system) generalizes the factorial mixed-radix representation to this k-permutation space.

## Factoradic: the full-permutation case

When every element is used exactly once, the number of arrangements is:

`nPn = n!`

Factoradic is a natural representation for ranks in this full-permutation space. It remains mathematically valid and useful for that case. Its scope is the full-permutation case, where the number of arrangements is `n!`.

## Generalizing to k-permutations

For five available elements and a selection length of three:

`5P3 = 5 × 4 × 3 = 60`

There are 60 ordered selections of three distinct elements from five. The degree `k` is explicit in a Permutadic representation:

```java
Permutadic value = Permutadic.of(BigInteger.valueOf(42), 3);
```

## A worked rank example

A rank identifies one object in the zero-based ordering of the selected combinatorial family. For the five-element, three-position space, there are 60 possible k-permutations, so valid ranks range from 0 through 59. Rank 42 can be decoded directly:

```java
int[] result = Unrank.permutation()
    .k(BigInteger.valueOf(42), 5, 3);

BigInteger rank = Rank.permutation().k(5, result);
System.out.println(Arrays.toString(result));
System.out.println(rank); // 42
```

The example demonstrates the application-level round trip: unranking selects the object at rank 42, and ranking that object returns 42. The exact digit representation is available through `Permutadic`; application code will usually use `Rank` and `Unrank`.

## Use the application-level API

Generate k-permutations:

```java
Permutation.nPk(5, 3).lexOrder().stream()
    .forEach(System.out::println);
```

Unrank a particular result:

```java
int[] result = Unrank.permutation()
    .k(BigInteger.valueOf(42), 5, 3);
```

Rank a result:

```java
BigInteger rank = Rank.permutation().k(5, 3, 1, 4, 2);
```

For application code, `Rank` and `Unrank` are usually the preferred interfaces. `Permutadic` exposes the underlying number-system representation.

## Research

The system is described in [Generating the nth Lexicographical Element of a Mathematical k-Permutation using Permutational Number System](https://papers.ssrn.com/sol3/papers.cfm?abstract_id=4174035).

In short: Factoradic addresses full permutations; Permutadic generalizes the representation to `nPk`, including cases where `k < n`. When `k = n`, the partial-permutation space is the full-permutation case.

- [Number Systems guide](../numbersystem/README.md)
- [Ranking and Unranking guide](../ranking/README.md)
- [Permutation guide](../permutations/README.md)
