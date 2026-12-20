# <img src="../../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Traffic Violation Service (Kogito on Quarkus)

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> A DMN decision model that turns a traffic violation into a fine and a licence suspension decision, served over REST that Kogito generates.

| | |
|---|---|
| **Type** | Kogito decisions (DMN) |
| **Runtime** | Kogito on Quarkus 3.27.2, Java 21 |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.traffic.violation` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

Given a violation and a driver, the model decides the **Fine** (amount and points) and whether the driver should be suspended.

| Violation | Fine | Points |
|---|---|---|
| `speed`, 10 to under 30 over the limit | 500 | 3 |
| `speed`, 30 or more over | 1000 | 7 |
| `parking` | 100 | 1 |
| `driving under the influence` | 1000 | 5 |

The driver is suspended (`Yes`) when the driver's existing points plus the fine's points reach 20.

Generated endpoints for the model named `Traffic Violation`:

| Method and path | Purpose |
|---|---|
| `POST /Traffic Violation` | Evaluates all decisions, returns the inputs plus every decision |
| `POST /Traffic Violation/dmnresult` | Same, wrapped with decision status and messages |
| `GET /Traffic Violation` | The model's input and output schema |

The path contains a space, so a client sends `/Traffic%20Violation`.

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test                # the REST tests (they start the service on a test port)
mvn quarkus:dev            # dev mode on port 8082: live reload, Dev UI at http://localhost:8082/q/dev
```

Open the Swagger UI at `http://localhost:8082/q/swagger-ui`, or call the endpoint from the [REST samples](src/test/resources/rest/rest-endpoint-tests.http).

```bash
curl -s -X POST "http://localhost:8082/Traffic%20Violation" -H 'Content-Type: application/json' -d '{
  "Violation": { "code": "V-1", "Date": "2022-03-10", "type": "speed", "speedLimit": 45, "actualSpeed": 120 },
  "Driver": { "name": "Walter White", "age": 55, "state": "New Mexico", "city": "Albuquerque", "points": 15 }
}'
```

```json
{"Violation":{...},"Driver":{...},"Fine":{"amount":1000,"points":7},"Should the driver be suspended?":"Yes"}
```

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

The model is [Traffic Violation.dmn](src/main/resources/Traffic%20Violation.dmn), with its decision requirements diagram (DMNDI). The service has no Java sources at all: the `drools-quarkus-decisions` extension compiles the DMN at build time and generates the REST resource. Input names (`Violation`, `Driver`) are the top-level JSON properties.

> **Warning**
> DMN is case sensitive. The `Fine` decision table outputs are named `amount` and `points`, matching the `tFine` type and the expression `Driver.points + Fine.points`; a mismatch makes the suspension decision silently read `null`.

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `quarkus.http.port` / `%dev.quarkus.http.port` | `8080` by default, `8082` in dev mode so the five services run side by side |
| 🟡 C2 | `quarkus.smallrye-openapi.path`, `quarkus.swagger-ui.always-include` | OpenAPI document at `/docs/openapi.json`, Swagger UI in every profile |
| 🟡 C3 | `quarkus.log.console.format` | Replaces the pipe-delimited console format that the Kogito extension ships with a readable one |
| 🟡 C4 | `%dev.quarkus.log.category."com.rulesninja".level` | Debug logging for the demo packages in dev mode only; add `org.drools` or `org.kie` categories to see the engines |

> **Tip**
> The [Kogito on Quarkus overview](../README.md) explains the generated endpoints, dev mode and the harmless startup warnings that apply to every service here.
