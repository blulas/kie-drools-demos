# <img src="images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Architecture

<p align="center">
  <a href="https://kie.apache.org/"><img src="images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> How the demos are organised, and why.

---
<sub>**01 · TWO WAYS TO RUN KIE**</sub>

## Two ways to run KIE

| | Embedded | Kogito |
|---|---|---|
| Where the engine runs | Inside your Java process | Inside a Quarkus or Spring Boot service |
| How you call it | A Java method (through the engine adaptors) | A REST endpoint that Kogito generates |
| DRL form | Rules over facts, in a `kmodule.xml` KIE base | A **rule unit**: a data class plus a DRL file that starts with `unit` |
| DMN | Evaluated by `DecisionModelAdaptor` | Each model becomes an endpoint |
| BPMN | A stateless ruleflow started by the adaptor | A process endpoint; business rule tasks call DMN and rule units |
| Best when | The rules must live in the same process as the data | The rules are a service other systems call |

Both runtimes use the **same fact model** ([common/fact-model](../common/fact-model)), the same DMN files, and the same business rules, so a scenario can start embedded and become a service without a rewrite.

---
<sub>**02 · THE COMBINED DEMO**</sub>

## The combined demo

```mermaid
flowchart LR
  A([Claim received]) --> B[DMN: coverage % and fraud risk]
  B --> C[DRL: eligibility rules]
  C --> D{Denied?}
  D -- yes --> E([Claim denied])
  D -- no --> F[DRL: settlement rules]
  F --> G([Claim settled])
  style B fill:#378794,color:#fff,stroke:#425F57
  style C fill:#FFD83A,color:#121212,stroke:#425F57
  style F fill:#FFD83A,color:#121212,stroke:#425F57
  style D fill:#FAF7F1,color:#121212,stroke:#425F57
```

The BPMN contains no business logic of its own. It only decides **order**; the decisions live in DMN (tabular, owned by analysts) and DRL (rules, owned by developers).

---
<sub>**03 · DEPENDENCIES**</sub>

## Dependencies: bills of materials everywhere

| Level | Imports | Effect |
|---|---|---|
| Embedded parent | `drools-bom`, `kogito-bom`, `kie-dmn-bom`, `junit-bom` | One KIE version for every Drools, DMN and Kogito artifact |
| Quarkus parent | `kogito-quarkus-bom` (brings the matching `quarkus-bom`), `drools-bom` | Quarkus and Kogito cannot drift apart |
| Spring Boot parent | `kogito-spring-boot-bom` (brings `spring-boot-dependencies`), `drools-bom` | Spring Boot and Kogito cannot drift apart |

To move to a new release, change `kie.version` in the root POM (and the Quarkus or Spring Boot plugin version property named in the runtime parent).

---
<sub>**04 · LOGGING**</sub>

## Logging

Libraries depend on `slf4j-api` only; the application supplies the one binding (slf4j-simple in embedded tests, JBoss Log Manager on Quarkus, Logback on Spring Boot). The rule, with examples, is in the engine adaptors' logging page.

---
<sub>**05 · VERSIONING**</sub>

## Versioning

`0.MINOR.COMMIT` before the first production release: the minor goes up when a change adds a feature (`make minor`), the commit number is added by the pre-commit hook (`make hooks`), and `make release V=1.0.0` makes the first production release. `VERSION` is the single source; `make check` fails if a POM or version marker disagrees.
