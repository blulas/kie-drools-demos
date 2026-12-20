# <img src="../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Core Banking Decision Model

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> Customer tier, monthly fee, overdraft limit, available funds and the decision on a transaction, decided by one DMN model in a plain Java process.

| | |
|---|---|
| **Type** | Embedded decision model (DMN) |
| **Runtime** | Embedded (plain Java) |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.embedded` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

Three inputs (`Account`, `Customer`, `Transaction`) feed five linked decisions.

| Decision | Depends on | Result |
|---|---|---|
| Customer Tier | account, customer | `GOLD` (balance 50,000, or 10 years and credit 750), `SILVER` (3 years, 5,000 and credit 600), else `STANDARD` |
| Monthly Fee | account, tier | 0 to 20 by account type and tier |
| Overdraft Limit | account, customer, tier | Checking only: gold 5,000 (credit 700) or 2,000, silver 1,000 |
| Available Funds | account, overdraft | Balance plus overdraft limit |
| Transaction Decision | transaction, funds, tier | `DECLINE` over the available funds, `REVIEW` at 10,000 or more or a transfer over 5,000 for a standard customer, else `APPROVE` |

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test
```

The [tests](src/test/java/com/rulesninja/rules/demos/embedded/CoreBankingDecisionModelTest.java) cover every tier, every fee, every overdraft row and every transaction outcome.

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

`CoreBankingDecisionModel` extends the `DecisionModelAdaptor` and offers `processTransaction(Account, CustomerProfile, BankTransaction)`.

- The model is the [Core Banking](src/main/resources/CoreBanking.dmn) DMN file, with its diagram.
- The fact-model objects are converted to maps of the fields the DMN declares before they are handed to the engine. Passing the beans directly does not work here: `accountType` is a Java enum, FEEL compares it with a string, no row matches, and the fee comes back `null`. So enums are passed by name.
- Silver customers with a credit score from 600 to 649 get an overdraft limit of 500; from 650 it is 1,000.

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `core-banking-decision-model.kie-base.name` | Knowledge base declared in `kmodule.xml` |
| 🟡 C2 | `core-banking-decision-model.dmn-model.name` | DMN model name, `Core Banking` |
| 🟡 C3 | `core-banking-decision-model.dmn-model.namespace` | DMN model namespace, which must match the file |
| 🟡 C4 | `core-banking-decision-model.kie-container.type` | `CLASSPATH` or `RELEASE_ID` |
| 🟡 C5 | `core-banking-decision-model.enable.listener` | Log each decision as it is evaluated (debug logging) |

---
[Back to the embedded projects](../README.md)
