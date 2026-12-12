# Beyond Factoradics: The Permutational Number System

The factorial number system (factoradic) is a mixed-radix representation closely associated with ranking and unranking full permutations. A full permutation of (n) distinct elements has (n!) arrangements.

Many combinatorial problems instead select and order only (k) elements from (n). These k-permutations have:

[
{}^nP_k = \frac{n!}{(n-k)!}
]

The Permutadic (permutational number system) generalizes the factorial mixed-radix representation to this k-permutation space.

## Factoradic: the full-permutation case

When every element is used exactly once, the number of arrangements is:

[
{}^nP_n = n!
]

Factoradic is a natural representation for ranks in this full-permutation space. It remains mathematically valid and useful for that case. The limitation is scope: the classical factorial representation is tied to the (n!) full-permutation count.

## Generalizing to k-permutations

For (n=5) and (k=3):

[
{}^5P_3 = 5 \times 4 \times 3 = 60
]

There are 60 ordered selections of three distinct elements from five. The degree (k) is explicit in a Permutadic representation:

```java
Permutadic value = Permutadic.of(BigInteger.valueOf(42), 3);
```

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

In short: Factoradic addresses the full-permutation case; Permutadic generalizes the representation to (nPk), including (k<n). When (k=n), the partial-permutation space is the full-permutation case.

- [Number Systems guide](../numbersystem/README.md)
- [Ranking and Unranking guide](../ranking/README.md)
- [Permutation guide](../permutations/README.md)
