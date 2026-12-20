# <img src="../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Kogito on Quarkus

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> Five Rules Ninja services where Kogito generates the REST endpoints from DRL, DMN and BPMN, so there is no hand-written REST code.

| | |
|---|---|
| **Type** | Kogito rules, decisions and ruleflow |
| **Runtime** | Kogito on Quarkus 3.27.2, Java 21 |
| **Apache KIE** | 10.2.0 (Drools, Kogito) |
| **Base package** | `com.rulesninja.rules.demos...` |

---
<sub>**01 · THE SERVICES**</sub>

## The services

| Service | Type | Generated endpoint | Dev port |
|---|---|---|---|
| [Banking Deposit](banking-deposit-service/README.md) | DRL rule unit | `POST /processed-deposits` | 8081 |
| [Traffic Violation](traffic-violation-service/README.md) | DMN | `POST /Traffic Violation` | 8082 |
| [Claims Adjudication](claims-adjudication-service/README.md) | BPMN ruleflow with DRL and DMN | `POST /claims_adjudication` | 8083 |
| [Claims Management](claims-management-service/README.md) | DRL rule unit | `POST /adjudicated-claims` | 8084 |
| [Core Banking](core-banking-service/README.md) | DMN | `POST /Core Banking` | 8085 |

All five use the shared [fact model](../../common/fact-model) where they need Java classes, and every service has a `src/test/resources/rest/rest-endpoint-tests.http` file with sample calls.

---
<sub>**02 · WHAT KOGITO GENERATES**</sub>

## What Kogito generates

You add an extension and model files; the Quarkus build does the rest.

| You write | Extension | Kogito generates |
|---|---|---|
| A DMN model named `X` | `drools-quarkus-decisions` | `POST /X`, `POST /X/dmnresult`, `GET /X` (schema). A name with spaces becomes a path with a space, so clients send `%20` |
| A DRL rule unit (`unit U;`) with `query Q` | `drools-quarkus-rules` | `POST /q` and `POST /q/first`: the body is the rule unit data, the rules fire, the query result is returned. **Only queries get endpoints** |
| A stateless BPMN process with id `p` | `jbpm-with-drools-quarkus` | `POST /p` and the usual process resource paths |

> **Tip**
> Query names must be valid Java identifiers (`ProcessedDeposits`) and become kebab case in the path (`/processed-deposits`). Inspect the real paths at `/docs/openapi.json` rather than guessing.

---
<sub>**03 · RUN IT**</sub>

## Run it

```bash
mvn -q install                  # build and test all five services (from this directory)
cd banking-deposit-service
mvn quarkus:dev                 # dev mode: live reload of DRL, DMN and BPMN
```

Dev mode gives the Dev UI at `http://localhost:<dev port>/q/dev`, the Swagger UI at `/q/swagger-ui`, the OpenAPI document at `/docs/openapi.json` and health at `/q/health`. Each service has its own dev port so all five can run together.

> **Note**
> Always build against Maven Central only. Versions come from the BOMs: the parent POM imports `kogito-quarkus-bom` (which imports the matching Quarkus BOM) and `drools-bom`, so Quarkus, Kogito and Drools cannot drift apart. A leaf POM names its dependencies without versions.

---
<sub>**04 · LOGGING**</sub>

## Logging

Quarkus logs through JBoss Log Manager. The KIE libraries log with slf4j, and the only slf4j binding on each service's runtime classpath is `slf4j-jboss-logmanager`, which forwards into Quarkus logging. There is no logback, log4j or slf4j-simple. Each service has a `LoggingBindingTest` that fails if another binding appears.

Because everything flows into one logger, one set of category levels controls both the demo code and the engines:

```properties
quarkus.log.level=INFO
%dev.quarkus.log.category."com.rulesninja".level=DEBUG
# switch on engine detail when needed
quarkus.log.category."org.kie".level=DEBUG
quarkus.log.category."org.drools".level=DEBUG
```

With `org.kie` at `DEBUG` a service logs lines such as `org.kie.kogito.dmn.DMNKogitoCallbacks createGenericDMNRuntime with 1 model(s)` in the normal Quarkus format.

---
<sub>**05 · KNOWN HARMLESS WARNINGS**</sub>

## Known harmless warnings

| Message | Why it appears |
|---|---|
| `Unrecognized configuration key "quarkus.log.console.json"` and `"quarkus.log.file.json.enabled"` | The Kogito extension ships logging defaults for the optional JSON logging extension. The key is ignored unless `quarkus-logging-json` is on the classpath |
| `Unrecognized configuration key "kogito.faultToleranceEnabled"` | A Kogito default for a fault tolerance add-on these services do not use |
| Console lines like `2026-12-20 06:14:39.588\|INFO\|\|io.quarkus\|...` | The Kogito extension also ships a pipe-delimited `quarkus.log.console.format`. Each service overrides it in `application.properties` |

---
<sub>**06 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `quarkus.version` in the parent POM | Must match the Quarkus version managed by the Kogito BOM for `kie.version` (3.27.2 for 10.2.0) |
| 🟡 C2 | `quarkus.index-dependency.facts.*` | Lets Quarkus index the shared fact model jar |
| 🟡 C3 | `quarkus.smallrye-openapi.path` | OpenAPI document at `/docs/openapi.json` |
| 🟡 C4 | `quarkus.log.console.format` | Readable console format instead of the Kogito default |
