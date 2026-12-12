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
    .andWhen(memoryGb, budget).matches((m, b) -> m * 2 <= b);
```

Typed whole-product predicate overloads are available for one through five dimensions. The no-argument `withLambda()` form provides an array-based predicate for arbitrary dimension counts. Scoped predicates inspect only the dimensions selected for that rule.

## Operations on valid tuples

When Lambda rules are compiled, the builder supports exact counting, traversal, rank access and random selection over valid tuples:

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

Above the limit, the default `ProbeLimitFallback.INTERPRETED` retains the predicate as a guard and evaluates it lazily during traversal. The interpreted path does not use the compiled engine's prefix pruning or parallel partitioning. It uses sequential full-width odometer traversal.

With an interpreted guard, `lexOrder()`, `anyOrder()` and `isEmpty()` work. `count()`, `byRanks(...)`, `lexOrderMth(...)`, `choice(...)` and `sample(...)` throw `UnsupportedOperationException`. Use `ProbeLimitFallback.THROW` to reject over-limit rules instead. Predicates must be deterministic and side-effect-free.

The project has also benchmarked interpreted traversal against an equivalent Stream implementation and observed the interpreted fallback performing better in the tested workloads. That is a separate comparison from the compiled-engine benchmark below; no universal speedup is implied. Workload, predicate cost, dimension sizes and tuple-consumption logic affect the result.

## Performance evidence

The published Conditional Product comparison uses five dimensions (Operating System, Browser, Network, Database and Region) and compares compiled pairwise rules and the Lambda Engine with an incrementally pruned Java Stream. At dimension size 150, the measured speedups over the pruned Stream range from approximately 1.49× to 1.98× across validity ratios from about 2% to 75%. The compiled and Lambda timings are close in this workload.

These figures describe that particular full-traversal benchmark; they are not measurements of the interpreted fallback and are not performance guarantees. The benchmark summary and its workload details are documented in the project's [full technical reference](https://deepeshpatel.github.io/jnumbertools/llms-full.txt).

## Choosing an approach

- Every tuple is valid: `Product.simple(...)`.
- Small, straightforward product: Java Streams may be sufficient.
- Rules can be placed clearly in nested traversal: manually pruned Streams are viable.
- Declarative pairwise rules and operations over valid tuples: Conditional Product.
- General CNF, SAT solving, optimization or unsatisfiable-core workflows: use a dedicated solver.

- [Product API guide](../products/README.md)
- [Full API examples and benchmark details](https://deepeshpatel.github.io/jnumbertools/llms-full.txt)
