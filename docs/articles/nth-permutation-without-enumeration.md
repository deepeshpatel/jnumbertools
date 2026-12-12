# Finding the N-th Permutation Without Generating All Permutations

The number of permutations grows factorially. If an application needs a result at a particular position, generating every preceding permutation is unnecessary. Ranking and unranking map between a combinatorial object and its zero-based position.

## Unrank a full permutation

```java
int[] permutation = Unrank.permutation()
    .unique(BigInteger.valueOf(5), 3);
```

This obtains the permutation at rank five without first constructing a list of earlier permutations.

## Unrank a k-permutation

The same idea applies when selecting and ordering only `k` elements from `n`:

```java
int[] partial = Unrank.permutation()
    .k(BigInteger.valueOf(42), 5, 3);
```

The result belongs to the `nPk` space, whose size is `n! / (n-k)!`, not the `n!` full-permutation space.

## Rank a permutation

```java
BigInteger rank = Rank.permutation().unique(2, 0, 1);
BigInteger partialRank = Rank.permutation().k(5, 3, 1, 4, 2);
```

Ranking and unranking must use the same combinatorial family and ordering contract. Ranks are zero-based and represented by `BigInteger`.

## Retrieve several selected positions

A rank must be smaller than the number of objects in the selected permutation space. For ten elements, there are only `10! = 3,628,800` full permutations, so a rank of `10^21` would be invalid. The following example uses 22 elements, for which `22! > 10^21`:

```java
var selected = Permutation.unique(22).byRanks(List.of(
    BigInteger.ZERO,
    BigInteger.valueOf(100),
    new BigInteger("1000000000000000000000")
));
```

The requested ranks determine the output sequence. Choose the relevant builder family for unique, k-, repetitive, multiset or derangement permutations.

The underlying number-system representation depends on the family. Factoradic is associated with full permutations; Permutadic generalizes to k-permutations. See [Beyond Factoradics: The Permutational Number System](permutational-number-system.md).

- [Ranking and Unranking guide](../ranking/README.md)
- [Permutation guide](../permutations/README.md)
