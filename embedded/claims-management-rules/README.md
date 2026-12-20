# <img src="../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Claims Management Rules

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> Insurance claim denial, manual review, adjuster and approval rules in one DRL file, run in a plain Java process.

| | |
|---|---|
| **Type** | Embedded rules (DRL) |
| **Runtime** | Embedded (plain Java) |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.embedded` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

A claim starts `PENDING`. The highest-salience matching rule decides, and once a claim is no longer pending the later rules do not match.

| Salience | Rule | Effect |
|---|---|---|
| 100 | Policy Not Active | Denied |
| 90 | Waiting Period Not Met | Denied when the policy is under 30 days old |
| 80 | Reported Too Late | Denied when reported more than 90 days after the incident |
| 70 | Repeat Claimant Goes To Review | Manual review with an adjuster at 3 or more prior claims |
| 60 | Large Claim Needs An Adjuster | Adjuster required over 25,000 |
| 50 | Flat Coverage By Claim Type | Auto 80%, home 70%, health 85%, travel 70% |
| 20 | Deductible Not Exceeded | Denied when the covered amount is not above the deductible |
| 10 | Approve Claim | Approved for the covered amount, capped at the coverage limit, less the deductible |

Every decision adds a reason to the claim.

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test
```

The [tests](src/test/java/com/rulesninja/rules/demos/embedded/ClaimsManagementRulesTest.java) cover every rule and its boundaries (29 and 30 days, 90 and 91 days, 2 and 3 prior claims, 25,000), each coverage percentage and the limit cap.

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

`ClaimsManagementRules` extends the `RuleEngineAdaptor` and calls `execute("claims-management-rules", facts)` with the claim as the only fact. The claim, its `Policy` and the enums come from the shared `rules-fact-model`, and the claim is updated in place.

- The rules are in the [claims management rules](src/main/resources/rules/ClaimsManagementRules.drl) DRL file.
- A coverage percentage already set on the claim is respected; the flat rule only fills in a missing one. The [claims adjudication](../claims-adjudication/README.md) project takes that percentage from a DMN model instead.

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `claims-management-rules.kie-base.name` | Knowledge base declared in `kmodule.xml` |
| 🟡 C2 | `claims-management-rules.kie-session.name` / `.type` | A stateless session |
| 🟡 C3 | `claims-management-rules.kie-container.type` | `CLASSPATH` or `RELEASE_ID` |
| 🟡 C4 | `claims-management-rules.enable.rule.trace` | Record the names of the rules that fired in the results |

---
[Back to the embedded projects](../README.md)
