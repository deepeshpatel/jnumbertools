# Efficient Conditional Cartesian Product Generation in Java

A Cartesian product is easy to generate when every combination is valid. The problem changes when combinations must satisfy rules across dimensions. A naive generate-then-filter pipeline constructs complete tuples before rejecting invalid ones. Manually pruned nested Streams can avoid some work, but the developer must place each predicate at the correct nesting level.

JNumberTools Conditional Product provides declarative rules and traversal over the valid tuple space. It is a combinatorial product generator, not a general SAT or constraint-programming solver.

## A configuration example

Consider dimensions for operating system, browser, network, database, deployment and region. Rules include Safari requiring macOS, 4G excluding Linux and Chrome, Oracle requiring Cloud, and EU excluding On-Prem.

```java
var configs = Product.conditional(os, browser, network, database, deployment, region)
    .when(browser).is("Safari").then(os).isOneOf("macOS")
    .when(network).is("4G").then(os).isNoneOf("Linux")
    .when(network).is("4G").then(browser).isNoneOf("Chrome")
    .when(database).is("Oracle").then(deployment).isOneOf("Cloud")
    .when(region).is("EU").then(deployment).isNoneOf("On-Prem");
```

The rule builder expresses the relationships directly. Pairwise rules are appropriate when a condition relates two dimensions. For genuinely joint logic, use the Lambda Engine:

```java
var feasible = Product.conditional(cores, memoryGb, budget)
    .withLambda(cores, memoryGb, budget)
    .when((c, m, b) -> c * m <= b)
    .andWhen(memoryGb, budget)
    .when((m, b) -> m * 2 <= b);
```

Typed whole-product predicate overloads are available for one through five dimensions. The no-argument `withLambda()` form provides an array-based predicate for arbitrary dimension counts. Scoped predicates inspect only the dimensions selected for that rule.

## Operations on valid tuples

When all Lambda rules are compiled, the builder supports exact counting, traversal, rank access and random selection over valid tuples:

```java
BigInteger total = configs.count();
configs.lexOrder().stream().forEach(System.out::println);
var selected = configs.byRanks(BigInteger.ZERO, BigInteger.valueOf(100));
var choices = configs.choice(10, new Random());
var sample = configs.sample(10, new Random());
```

Ranks are zero-based. The count and rank operations concern the valid tuple space, not the unrestricted Cartesian product.

## Compilation limit and interpreted fallback

Lambda predicates are compiled when the scope requires at most 1,000,000 predicate probes. The probe count is based on the dimensions selected by the predicate, not necessarily all dimensions in the product.

Above the limit, the default `ProbeLimitFallback.INTERPRETED` retains the predicate as a guard and evaluates it lazily during traversal. This fallback is correctness-oriented; it does not preserve the compiled engine's prefix pruning or parallel partitioning.

With an interpreted guard, `lexOrder()`, `anyOrder()` and `isEmpty()` work. `count()`, `byRanks(...)`, `lexOrderMth(...)`, `choice(...)` and `sample(...)` throw `UnsupportedOperationException`. Traversal is sequential and uses a full-width odometer. Predicates must be deterministic and side-effect-free. Use `ProbeLimitFallback.THROW` to reject over-limit rules instead.

## Performance evidence

The project compares Conditional Product with an incrementally pruned Stream, not only a naive full-product filter. Current project benchmark summaries report approximately 2× faster execution in measured workloads where more than 50% of tuples are valid, and many-times-faster results when fewer than 5% are valid. Full traversal has also been measured on workloads with approximately 756.9 million valid configurations.

These are workload-specific observations, not guarantees. Dimension sizes, validity ratio, rule structure, predicate cost, JVM and tuple-consumption work all matter. The uploaded v5.0.0 comparison document contains a separate JMH experiment; its figures belong to that historical workload and should not be presented as universal v6.0.0 results.

## Choosing an approach

- Every tuple is valid: `Product.simple(...)`.
- Small, straightforward product: Java Streams may be sufficient.
- Rules can be placed clearly in nested traversal: manually pruned Streams are viable.
- Declarative pairwise rules and operations over valid tuples: Conditional Product.
- General CNF, SAT solving, optimization or unsatisfiable-core workflows: use a dedicated solver.

- [Product API guide](../products/README.md)
- [Full API examples](https://deepeshpatel.github.io/jnumbertools/llms-full.txt)
