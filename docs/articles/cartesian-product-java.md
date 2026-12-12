# Cartesian Product Generation in Java: Why Use JNumberTools Instead of Java Streams?

A Cartesian product combines one value from each input dimension. It appears in configuration generation, test-data construction and deployment matrices. Java Streams can express it with nested `flatMap` calls; JNumberTools provides a dedicated `Product` API.

## Example

```java
var sizes = List.of("Small", "Medium", "Large");
var colours = List.of("Red", "Blue");
var delivery = List.of("Standard", "Express");

var products = Product.simple(sizes, colours, delivery);
products.lexOrder().stream().forEach(System.out::println);
```

The equivalent nested Stream pipeline is explicit but becomes increasingly nested as dimensions are added:

```java
var streamProducts = sizes.stream()
    .flatMap(size -> colours.stream()
        .flatMap(colour -> delivery.stream()
            .map(option -> List.of(size, colour, option))));

streamProducts.forEach(System.out::println);
```

Both approaches lazily traverse the same Cartesian product. For a small one-off traversal, Streams may be all that is needed.

## What the Product API adds

| Requirement | Nested Streams | Simple Product |
|---|---|---|
| Lazy traversal | Yes | Yes |
| Explicit lexicographical traversal | Depends on pipeline | `lexOrder()` |
| Exact count | Calculate separately or traverse | `count()` |
| Selected zero-based ranks | Custom indexing | `byRanks(...)` |
| Every m-th result | Custom skip logic | `lexOrderMth(step, start)` |
| Random choice / sample | Implement separately | `choice(...)` / `sample(...)` |

```java
BigInteger total = products.count();
var selected = products.byRanks(List.of(
    BigInteger.ZERO, BigInteger.valueOf(10), BigInteger.valueOf(1000)));
var everyHundredth = products.lexOrderMth(100, 0);
var choices = products.choice(5, new Random());
var sample = products.sample(5, new Random());
```

Fixed-arity Product overloads preserve result types for up to five dimensions: two dimensions produce Tuple2, three produce Tuple3, and so on. Six or more dimensions use the untyped list-based builder. Ranks are zero-based and use `BigInteger` where required.

## Performance

Project JMH full-traversal measurements report Simple Product at approximately 2.1×–2.4× the speed of nested Java Streams for tested cases with four dimensions of equal size, from 5 through 40 (up to `40^4 = 2,560,000` tuples). These are workload-specific observations, not guarantees. Tuple representation, allocation, dimension sizes and downstream work affect results; benchmark your own workload.

These Simple Product measurements must not be confused with Conditional Product benchmarks, which use different workloads and solve a different problem.

## When to choose each

Use Streams for small, straightforward, one-off pipelines. Use Simple Product when Cartesian product is a recurring domain operation or when exact counting, rank access, regular lexicographical traversal, choice or sampling are useful. If some tuples are invalid, consider [Efficient Conditional Cartesian Product Generation in Java](conditional-cartesian-product-java.md).

## Getting started

```xml
<dependency>
  <groupId>io.github.deepeshpatel</groupId>
  <artifactId>jnumbertools</artifactId>
  <version>6.0.0</version>
</dependency>
```

Import `io.github.deepeshpatel.jnumbertools.entrypoint.Product`. JNumberTools requires Java 17+ and has no runtime dependencies.

- [Product API guide](../products/README.md)
- [GitHub](https://github.com/deepeshpatel/jnumbertools)
- [Maven Central](https://central.sonatype.com/artifact/io.github.deepeshpatel/jnumbertools)
