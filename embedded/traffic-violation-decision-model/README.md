# <img src="../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Traffic Violation Decision Model

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> The fine and licence points for a traffic violation, and whether the driver is suspended, decided by a DMN model in a plain Java process.

| | |
|---|---|
| **Type** | Embedded decision model (DMN) |
| **Runtime** | Embedded (plain Java) |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.embedded` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

Two inputs, `Violation` and `Driver`, feed two decisions.

| Decision | Result |
|---|---|
| Fine | A structure with `amount` and `points`: speeding 10 to under 30 over is 500 and 3 points, 30 or more over is 1000 and 7 points, parking is 100 and 1 point, driving under the influence is 1000 and 5 points |
| Should the driver be suspended? | `Yes` when the driver's points plus the fine's points reach 20, otherwise `No` |

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test
```

The [tests](src/test/java/com/rulesninja/rules/demos/embedded/TrafficViolationDecisionModelTest.java) cover each violation type, both speeding bands, and the suspension threshold at 19 and 20 points.

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

`TrafficViolationDecisionModel` extends the `DecisionModelAdaptor`. It puts the `Violation` and `Driver` fact-model objects in the DMN context under the input names and calls `execute("traffic-violation-decision-model", facts)`. The adaptor evaluates every decision and returns one result per decision, plus any evaluation messages.

- The model is the [Traffic Violation](src/main/resources/Traffic%20Violation.dmn) DMN file; the model name and namespace in the settings must match it.
- Java beans work as DMN inputs here because every field the model reads is a string or a number.

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `traffic-violation-decision-model.kie-base.name` | Knowledge base declared in `kmodule.xml` |
| 🟡 C2 | `traffic-violation-decision-model.dmn-model.name` | DMN model name, `Traffic Violation` |
| 🟡 C3 | `traffic-violation-decision-model.dmn-model.namespace` | DMN model namespace, which must match the file |
| 🟡 C4 | `traffic-violation-decision-model.kie-container.type` | `CLASSPATH` or `RELEASE_ID` |
| 🟡 C5 | `traffic-violation-decision-model.enable.listener` | Log each decision as it is evaluated (debug logging) |

---
[Back to the embedded projects](../README.md)
