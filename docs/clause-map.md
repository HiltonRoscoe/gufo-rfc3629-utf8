# Clause-to-phase map

RFC 3629, STD 63, November 2003. Obsoletes RFC 2279. No technical corrigendum is incorporated. The pinned copy is `references/rfc3629.txt`.

Reference rows, written before the axioms in `ontology/well-formedness.ttl`:

| Construct | Relation | Where it is written |
|---|---|---|
| gUFO | Import | The spine, and the well-formedness module |
| markup foundational | Import | The spine. Publication, formal language, constraint, violation, amends, and alignsWith stay there |
| BCP 14 requirement levels and `markup:IetfRfc` | Same construct. No owner axiom is false of these classes | `https://hiltonroscoe.com/ns/gufo/markup#requirement-levels`, imported by the well-formedness module and not by the spine |
| ISO/IEC 10646-1:2000, 10646-2:2001, Amendment 1:2002 | Citation | `ontology/references.ttl`. No local text and no ontology |
| Unicode 4.0, April 2003 | Citation | `ontology/references.ttl`. Authoritative definition of the encoding form |
| RFC 2279 | Citation | `ontology/references.ttl`. Obsoleted edition |
| RFC 2234 | Citation | `ontology/references.ttl`. ABNF metalanguage. RFC 5234 is a later edition and is not imported |
| RFC 2978 and RFC 2045 | Citation | `ontology/references.ttl`. MIME registration citations |
| UAX #15, Unicode 4.0.0 | Citation | `ontology/references.ttl`. Normalization is not computed |
| CESU-8, UTR 26 | Citation | `ontology/references.ttl`. A supplementary pair is ill-formed UTF-8. The scheme is not axiomatized |
| US-ASCII, ANSI X3.4-1986 | Citation | `ontology/references.ttl`. The one-octet class states the correspondence |

The spine imports gUFO and `https://hiltonroscoe.com/ns/gufo/markup#` only. It declares no domain class. How a class uses gUFO is recorded in `gufo-harness/docs/gufo-use-rules.md`. No class in this repository is a `gufo:Kind` of `gufo:Object`.

| Phase | Module | Leaves |
|---|---|---|
| P1 | `ontology/foundational.ttl` | None. The spine stays class-free |
| P2 | `ontology/well-formedness.ttl` | 1–18, plus `3.conversion` and `6.protocols` |

The leaf enumeration is `ontology/clauses.ttl`. Coverage is `ontology/coverage.ttl`. One entry per leaf. Predicates are the `cov` vocabulary at `https://hiltonroscoe.com/ns/gufo/coverage#`. Individuals stay in this namespace, and coverage local names use `Coverage-`.

Encoded leaves name a class, property, or example in this namespace. Clause 4 is `shacl-encoded` by `utf8:WellFormedOctetShape`. Clause `3.conversion` records the bit-fill procedure. Clause `6.protocols` records advice that quantifies over protocols this memo does not list. Clauses 2 and 12 contain a requirement keyword and are recorded with a rationale that names the imported levels or the clause 3 constraint.

Competency questions live in `cq/foundational-cq.ttl` and `cq/well-formedness-cq.ttl`. A negative is `cq:form` `inconsistency` or `disjoint`. An expected count of 0 does not pass.
