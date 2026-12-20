# <img src="../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Banking Deposit Rules

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> How much of a deposit a customer can use today, how much is held, and for how many days, decided by Drools rules in a plain Java process.

| | |
|---|---|
| **Type** | Embedded rules (DRL) |
| **Runtime** | Embedded (plain Java) |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.embedded` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

A deposit has a type (cash, personal check, payroll check, official check, direct deposit, wire transfer), an amount and a maximum availability amount. The rules fill in three outputs: the amount available now, the amount on hold and the number of days on hold.

| Deposit type | Available now | Hold |
|---|---|---|
| Personal check, 500 or less | 0 | everything, 3 days |
| Personal check, over 500 | 0 | everything, 5 days |
| Cash, payroll check | everything | none |
| Wire transfer | up to the maximum availability amount | the excess, 1 day |
| Official check, direct deposit | up to the maximum availability amount | the excess, no delay |

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test
```

The [tests](src/test/java/com/rulesninja/rules/demos/embedded/BankingDepositRulesTest.java) cover every deposit type, the 500 boundary, a wire transfer over the maximum, and several deposits in one call.

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

`BankingDepositRules` extends the `RuleEngineAdaptor` from the Rules Ninja engine adaptors and calls `execute("banking-deposit-rules", facts)`. The adaptor reads the settings below, builds a KIE container from the classpath, inserts the deposits into a stateless session, fires the rules and returns the rules that fired.

- The rules are in the [deposit rules](src/main/resources/rules/DepositRules.drl) DRL file, using the shared `Deposit` fact from `rules-fact-model`.
- [kmodule.xml](src/main/resources/META-INF/kmodule.xml) defines the knowledge base `banking-deposit-rules` with a stateless and a stateful session.
- Each deposit gets a unique transaction id, which is also its key in the facts map.

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `banking-deposit-rules.kie-base.name` | Knowledge base declared in `kmodule.xml` |
| 🟡 C2 | `banking-deposit-rules.kie-session.name` / `.type` | Session to create and whether it is `STATELESS` or `STATEFUL` |
| 🟡 C3 | `banking-deposit-rules.kie-container.type` | `CLASSPATH` (rules on the classpath) or `RELEASE_ID` (a kjar from a Maven repository) |
| 🟡 C4 | `banking-deposit-rules.release.id` | `groupId:artifactId:version`, used only with `RELEASE_ID` |
| 🟡 C5 | `banking-deposit-rules.enable.*` | Rule trace, agenda, working-memory and process listeners (debug logging) |

---
[Back to the embedded projects](../README.md)
