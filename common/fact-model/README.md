# <img src="../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Fact Model

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> The plain Java classes that DRL rules, DMN decisions and BPMN processes in every demo read and write.

| | |
|---|---|
| **Type** | Fact model (jar) |
| **Runtime** | None: no engine dependency, so it works embedded, on Quarkus and on Spring Boot |
| **Apache KIE** | Not needed |
| **Coordinates** | `com.rulesninja.rules:rules-fact-model` |
| **Base package** | `com.rulesninja.rules.demos.model` |

---
<sub>**01 · WHAT IT HOLDS**</sub>

## What it holds

| Scenario | Classes |
|---|---|
| Banking deposits | `Deposit`, `DepositType`, `BankingCustomer` |
| Traffic violations | `Driver`, `Violation`, `Fine` |
| Claims | `Claim`, `Policy`, `ClaimType`, `ClaimStatus` |
| Core banking | `Account`, `AccountType`, `CustomerProfile`, `BankTransaction`, `TransactionType` |

Claims carry both inputs (claim type, amount, reporting delay, policy) and outputs (status, approved amount, adjuster flag, reasons), so a rule that fires can be seen on the object afterwards.

---
<sub>**02 · USING IT**</sub>

## Using it

Add the dependency; the version is managed by the demos parent.

```xml
<dependency>
  <groupId>com.rulesninja.rules</groupId>
  <artifactId>rules-fact-model</artifactId>
</dependency>
```

> **Tip**: in a Quarkus service, tell Quarkus to index this jar so rule units and generated endpoints see the classes: set `quarkus.index-dependency.facts.group-id=com.rulesninja.rules` and `quarkus.index-dependency.facts.artifact-id=rules-fact-model` in `application.properties`.

> **Warning**: in embedded DMN, pass a `Map` built from the fields the DMN declares rather than the bean itself, with enum values as their names. FEEL compares an enum with a string and finds no match.
