# <img src="../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Claims Adjudication

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> One embedded project that uses all three KIE models together: a DMN decision, DRL rules and a stateless BPMN ruleflow.

| | |
|---|---|
| **Type** | Embedded ruleflow (DMN, DRL and BPMN) |
| **Runtime** | Embedded (plain Java) |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.embedded` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

`ClaimsAdjudication.adjudicate(claim)` decides a claim in two steps.

1. **DMN** ([Claim Coverage](src/main/resources/ClaimCoverage.dmn)) gives the coverage percentage (claim type by policy tier, 50 to 100) and the fraud risk (`LOW`, `MEDIUM`, `HIGH`).
2. **BPMN ruleflow** ([Claims Adjudication](src/main/resources/processes/ClaimsAdjudication.bpmn)) runs the DRL rules: the `eligibility` group, an exclusive gateway that ends the process when the claim is `DENIED`, and otherwise the `settlement` group.

| Outcome | When |
|---|---|
| Denied | Inactive policy, under 30 days old, reported after 90 days, no coverage for the tier, or covered amount not above the deductible |
| Manual review | Fraud risk `HIGH`, with an adjuster |
| Approved | Otherwise: covered amount capped at the coverage limit, less the deductible (an adjuster is also required over 25,000) |

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test
```

The [tests](src/test/java/com/rulesninja/rules/demos/embedded/ClaimsAdjudicationTest.java) cover approval, each denial, manual review, the adjuster, the deductible and the limit cap, and check which rules fired.

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

- **Why the DMN runs in Java.** A BPMN business rule task can call a DMN model, but only inside a Kogito application, which wires the decision model into the process. In a plain KIE session the task has nothing to call. The adaptors also start a ruleflow without process variables, so the process could not receive the claim anyway. `ClaimsAdjudication` therefore runs the DMN first through the `DecisionModelAdaptor`, copies `coveragePercentage` and `fraudRisk` onto the claim, and then starts the ruleflow. The [Kogito version](../../kogito/quarkus/claims-adjudication-service/README.md) calls the DMN from the process instead.
- **Rules in the process.** The DRL puts each rule in a `ruleflow-group`, and each business rule task in the BPMN names the same group. The ruleflow needs a stateful session, so the adaptor creates one per call and disposes it, and the process drives the rules (no separate `fireAllRules`).
- **The gateway** tests the claim in working memory with a rule constraint, `Claim( status == ClaimStatus.DENIED )`, because the claim is a fact and not a process variable.
- One knowledge base holds the DMN, the DRL and the BPMN, as set in [kmodule.xml](src/main/resources/META-INF/kmodule.xml).

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `claims-adjudication.kie-base.name` | Knowledge base with the DRL and BPMN |
| 🟡 C2 | `claims-adjudication.kie-session.name` / `.type` | The ruleflow requires `STATEFUL` |
| 🟡 C3 | `claims-adjudication.ruleflow.name` | Process id to start, `claims.adjudication.process` |
| 🟡 C4 | `claims-coverage.kie-base.name` | Knowledge base that holds the DMN (the same one) |
| 🟡 C5 | `claims-coverage.dmn-model.name` / `.namespace` | DMN model name `Claim Coverage` and its namespace, which must match the file |
| 🟡 C6 | `*.kie-container.type` | `CLASSPATH` or `RELEASE_ID` for either set of settings |

---
[Back to the embedded projects](../README.md)
