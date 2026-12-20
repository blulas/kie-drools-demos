# <img src="../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Embedded demos

<p align="center">
  <a href="https://kie.apache.org/"><img src="../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> Drools rules, DMN decisions and stateless BPMN running inside a plain Java process: no server, no framework, just the engine and a small adaptor.

| | |
|---|---|
| **Type** | Embedded rules (DRL), decision models (DMN) and a ruleflow (BPMN) |
| **Runtime** | Embedded (plain Java) |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.embedded` |

---
<sub>**01 · THE EMBEDDED APPROACH**</sub>

## The embedded approach

Each project is a jar with a Java class that extends one of the two Rules Ninja engine adaptors: `RuleEngineAdaptor` for DRL and BPMN, `DecisionModelAdaptor` for DMN. The rules, models and processes sit on the classpath next to a `META-INF/kmodule.xml` and an `application.properties` file, and a call like `execute("banking-deposit-rules", facts)` reads the settings under that name, builds the session, runs it and returns the results.

The facts are plain Java classes from the shared `rules-fact-model` module, so the same objects also drive the Kogito versions of these demos.

---
<sub>**02 · THE PROJECTS**</sub>

## The projects

| Project | Type | What it decides |
|---|---|---|
| [Banking deposit rules](banking-deposit-rules/README.md) | DRL | Funds available and held for a deposit |
| [Traffic violation decision model](traffic-violation-decision-model/README.md) | DMN | Fine, points and licence suspension |
| [Claims management rules](claims-management-rules/README.md) | DRL | Insurance claim denial, review and approval |
| [Core banking decision model](core-banking-decision-model/README.md) | DMN | Customer tier, fee, overdraft and transaction decision |
| [Claims adjudication](claims-adjudication/README.md) | DMN, DRL and BPMN | Claim adjudication with a ruleflow |

---
<sub>**03 · RUN IT**</sub>

## Run it

From the repository root, build and test all five:

```bash
mvn -q -pl embedded -amd install
```

or run one project: `mvn -q -pl embedded/claims-adjudication test`.

---
<sub>**04 · LOGGING AND BUILD NOTES**</sub>

## Logging and build notes

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | Logging | The adaptors depend only on `slf4j-api`. The projects add `slf4j-simple` in **test** scope only, so exactly one binding is on the test classpath and none at runtime: an application that embeds these jars chooses its own binding. Turn on debug output with `-Dorg.slf4j.simpleLogger.log.com.rulesninja=debug`. |
| 🟡 C2 | `META-INF/maven/.../pom.properties` | The [parent POM](pom.xml) generates this file into every jar and `target/classes`. KIE uses it to identify the project on the classpath. Without it the engine parses the project POM and its parent with an embedded Maven, which fails when the parent is not installed. |
| 🟡 C3 | Versions | Every KIE version comes from the Apache KIE bills of materials imported by the parent POM, so the project POMs carry no KIE versions. |
