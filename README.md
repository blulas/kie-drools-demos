# <img src="docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Rules Ninja Drools Demos

<p align="center">
  <a href="https://kie.apache.org/"><img src="docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> Business rules and decisions on open-source Apache KIE: DRL, DMN and stateless BPMN, running embedded in plain Java or as generated Kogito services on Quarkus and Spring Boot.

| | |
|---|---|
| **Type** | Multi-module demonstration repository |
| **Runtimes** | Embedded (plain Java), Kogito on Quarkus, Kogito on Spring Boot |
| **Apache KIE** | 10.2.0 (Drools, DMN, Kogito) |
| **Version** | <!-- version -->0.1.1<!-- /version --> |
| **Base package** | `com.rulesninja.rules.demos` |

---
<sub>**01 · THE DEMOS**</sub>

## The demos

Five business scenarios, each built as an embedded project and as a Kogito service:

| Scenario | Asset | Embedded | Kogito |
|---|---|---|---|
| Banking deposits: availability and holds | DRL | [Banking deposit rules](embedded/banking-deposit-rules) | [Quarkus](kogito/quarkus/banking-deposit-service) · [Spring Boot](kogito/spring-boot/banking-deposit-service) |
| Traffic violations: fines and suspension | DMN | [Traffic violation decision model](embedded/traffic-violation-decision-model) | [Quarkus](kogito/quarkus/traffic-violation-service) · [Spring Boot](kogito/spring-boot/traffic-violation-service) |
| Claims management: eligibility and settlement | DRL | [Claims management rules](embedded/claims-management-rules) | [Quarkus](kogito/quarkus/claims-management-service) · [Spring Boot](kogito/spring-boot/claims-management-service) |
| Core banking: tier, fees, overdraft, transactions | DMN | [Core banking decision model](embedded/core-banking-decision-model) | [Quarkus](kogito/quarkus/core-banking-service) · [Spring Boot](kogito/spring-boot/core-banking-service) |
| Claims adjudication: **DRL + DMN + stateless BPMN** | all three | [Claims adjudication](embedded/claims-adjudication) | [Quarkus](kogito/quarkus/claims-adjudication-service) · [Spring Boot](kogito/spring-boot/claims-adjudication-service) |

The combined demo is the one to read first. A stateless BPMN ruleflow orchestrates the service: a DMN decision table sets the coverage percentage and fraud risk, DRL rules check eligibility, a gateway stops denied claims, and DRL rules settle the rest.

---
<sub>**02 · REPOSITORY LAYOUT**</sub>

## Repository layout

| Folder | Contents |
|---|---|
| [common/fact-model](common/fact-model) | The shared fact model: plain Java classes used by DRL, DMN and BPMN in every project |
| [embedded](embedded/README.md) | Projects that run the engine inside your Java process through the [engine adaptors](../kie-drools-engine-adaptors/README.md) |
| [kogito/quarkus](kogito/quarkus/README.md) | Kogito services on Quarkus: the REST API is generated from the DMN, rule units and BPMN |
| [kogito/spring-boot](kogito/spring-boot/README.md) | The same services on Spring Boot |
| [docs](docs/README.md) | Environment setup, architecture and the documentation style |

---
<sub>**03 · GET STARTED**</sub>

## Get started

1. Prepare the machine: [Environment setup](docs/environment-setup.md) (JDK 21, Maven 3.9, Maven Central only). Read [Things to know](docs/things-to-know.md) before you change a rule unit, a ruleflow or a decision model.
2. Install the engine adaptors once: `make install` in the adaptors repository.
3. Build and test everything here:

```bash
make test
```

4. Run one service in development mode:

```bash
cd kogito/quarkus/claims-adjudication-service && mvn quarkus:dev
```

> **Tip**: the original repositories this work grew from are kept unchanged for archiving. These repositories contain no process or workflow projects: only DRL, DMN and stateless BPMN.

---
<sub>**04 · VERSIONING**</sub>

## Versioning

`0.MINOR.COMMIT` until the first production release, with `VERSION` as the single source. Run `make hooks` once per clone; see [Architecture](docs/architecture.md#versioning).
