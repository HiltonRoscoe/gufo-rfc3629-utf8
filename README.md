# gUFO-RFC 3629 UTF-8

A gUFO specification ontology. Namespace `https://hiltonroscoe.com/ns/gufo/utf8#`. Turtle prefix `utf8`.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the vocabulary. Glossary generation, content-model automata, and infoset lowering are not part of the harness. Add them here only when this specification needs them.


## Edition

RFC 3629, STD 63, November 2003, which obsoletes RFC 2279. No technical corrigendum or erratum is incorporated. The pinned copy is `references/rfc3629.txt`. The gate re-extracts each `.html`, `.htm`, `.xhtml`, `.xml`, and `.txt` file in `references/` and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`. `gufo-harness-html` is already a test dependency. A PDF edition adds `com.hiltonroscoe.gufo:gufo-harness-pdf` and is not part of that comparison.


```powershell
.\ci\gate.ps1
```

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the competency catalog, and a coverage entry for every leaf. `cq/foundational-cq.ttl` and `cq/well-formedness-cq.ttl` are the question list. A negative is an inconsistency probe or an asserted `owl:disjointWith`. A phase passes only when all of them pass. The sibling checkout `../gufo-markup` supplies `ontology/foundational.ttl` and `ontology/requirement-levels.ttl`.

Definitions in the Turtle are original wording. `utf8:specQuote` is declared and unused.

When the gate fails, use `skills/ontology-inconsistency-triage/`. Fix a modeling error. Stop when the specification text does not force the reading.


```
references/rfc3629.txt         pinned RFC 3629 plain text
ontology/foundational.ttl      spine. Imports gUFO and markup only. No domain class
ontology/foundational-abox.ttl spine A-box. No individuals
ontology/well-formedness.ttl   well-formedness classes and constraints
ontology/well-formedness-abox.ttl  examples, including ill-formed sequences
ontology/well-formedness-shapes.ttl  SHACL for the clause 4 syntax
ontology/references.ttl        citation records. Not part of the reasoned gate
ontology/clauses.ttl           leaf manifest
ontology/coverage.ttl          one Coverage- entry per leaf
ontology/extracted-manifest.txt  re-extraction of references/
ontology/provisions.tsv        requirement rows from that extraction
cq/                            competency-question catalogs the gate executes
docs/clause-map.md             clause to phase map
eventb/                        Camille refinements and coverage rows
tests are under src/test/java
skills/ontology-inconsistency-triage/
skills/eventb-spec-reading/
ci/gate.ps1
```

The spine declares no domain class. Do not fill it with a `gufo:Kind` of `gufo:Object`. For each construct that also exists in another ontology, the reference row is in `docs/clause-map.md` and in the well-formedness module comment. Do not add classes to another specification's namespace.

The conversion algorithm is the recorded leaf `3.conversion`. A normative production is encoded, or recorded with a rationale that names an expressivity limit.

## Event-B

Camille text under `eventb/` is the behavioral source. The Rodin job translates it and discharges the proof obligations. A Rodin save is not committed.

`eventb/invalid-sequence/` is the clause 3 law that a sequence is accepted as a character only when it is well-formed. Clauses 10 and 12 restate that law. The concrete machine adds a flag and keeps the same guard. An ill-formed sequence has no event.

`eventb/feoff-reading/` is the determined reading of U+FEFF. A character that is not first, and an initial character whose protocol forbids a signature, are read as zero-width. The closure declares no protocol class, so the second condition is a boolean parameter. Neither event selects the signature reading.

The bit procedures in clauses 3 and 3.conversion are recorded. This family's Event-B fragment has no integer or bit operators, and the rows say so. The character number stays `utf8:encodes`. The clause 4 syntax is a shape, checked by `utf8:WellFormedOctetShape`, and is not a phase. Classifications, the two disjoint readings, and the constraints stay in the well-formedness module. An initial U+FEFF whose reading the memo leaves open, the stripping recommendation, the protocol's choice of whether to forbid a signature, and the reaction when it does not forbid one, are recorded as unresolved. A decode from UTF-16, the repertoire of the cited character standards, and canonical equivalence are recorded because those carriers are not imported. Clauses 11 and 13 through 18 state no behavior.
