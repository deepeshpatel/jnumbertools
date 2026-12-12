# JNumberTools and PySAT: Different Tools for Different Problems

JNumberTools and PySAT both help developers work with constrained combinations, but they address different abstractions. JNumberTools is a Java library for Cartesian products, combinatorial generation, exact counting and rank-based access. PySAT is a Python toolkit that provides interfaces to SAT solvers and related Boolean reasoning workflows.

The right choice depends on whether the primary task is navigating a structured combinatorial product space or solving a general Boolean satisfiability problem.

## Where JNumberTools fits

| Requirement | JNumberTools capability |
|---|---|
| Work with non-Boolean dimensions | Native product dimensions can contain application values such as strings, enums or domain objects. |
| Express relationships between dimensions | Conditional Product provides declarative pairwise rules and a Lambda Engine for application predicates. |
| Generate valid tuples | Traversal yields application-level tuple values directly. |
| Count valid tuples | Compiled Conditional Product supports exact `count()`. |
| Retrieve selected zero-based positions | Compiled Conditional Product supports `byRanks(...)` without requiring callers to enumerate all preceding results. |
| Use the same abstraction across product families | Simple, constrained and conditional products expose operations appropriate to their respective result spaces. |

These capabilities make JNumberTools useful when the application naturally describes a product of dimensions and needs to generate, count or navigate its valid tuples.

## Where PySAT fits

PySAT is designed for general Boolean satisfiability workflows. It integrates established SAT solvers and supports operations such as solving, model extraction, assumptions, model enumeration and unsatisfiable-core workflows. Its ecosystem also includes cardinality and pseudo-Boolean encodings, as well as integrations for related tools.

JNumberTools is not a general SAT solver. Its pairwise rules and Lambda predicates are product-generation constraints, not a replacement for arbitrary CNF solving, conflict learning, proof logging, MaxSAT or unsatisfiable-core extraction.

| Requirement | Better fit | Reason |
|---|---|---|
| General CNF satisfiability | PySAT | Provides interfaces to dedicated SAT solvers. |
| Incremental SAT solving with assumptions | PySAT | A SAT-oracle workflow is part of its intended use. |
| Unsatisfiable cores and SAT proof workflows | PySAT | These are SAT-specific capabilities. |
| Application-valued Cartesian product generation | JNumberTools | Dimensions contain the actual application values. |
| Exact counting and rank-based access in a supported product space | JNumberTools | These operations are integrated into the compiled product API. |

## Counting and rank-based access are different from model enumeration

A SAT solver can enumerate satisfying models, and exact model counting can be performed with dedicated model-counting tools or by exhaustive enumeration. It would therefore be inaccurate to say that PySAT cannot count models.

The distinction is at the API and abstraction level. In a supported JNumberTools compiled product, exact counting and zero-based rank-based retrieval are integrated operations on the valid tuple space:

```java
BigInteger count = builder.count();

var selected = builder.byRanks(List.of(
        BigInteger.TEN,
        BigInteger.valueOf(1_000),
        BigInteger.valueOf(1_000_000)
));
```

Model enumeration in a SAT workflow returns satisfying assignments; it does not, by itself, provide the same rank-indexed product API. A separate counting and selection strategy would be needed to support rank-oriented access.

## Choosing between them

Choose JNumberTools when the problem is naturally expressed as a Cartesian product of application values and the required operations include generation, exact counting or rank-based access.

Choose PySAT when the problem is general Boolean satisfiability and needs SAT solver capabilities such as arbitrary CNF formulas, incremental solving, unsatisfiable cores or proof-related workflows.

The tools are complementary rather than direct substitutes. JNumberTools should be positioned as a library for **constrained combinatorial generation, counting and rank-based access**, not as an alternative SAT solver.
