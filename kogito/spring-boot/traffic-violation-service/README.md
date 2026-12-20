# <img src="../../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Traffic Violation Service (Kogito on Spring Boot)

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> A DMN decision model for traffic fines and licence suspension, served over REST that Kogito generates.

| | |
|---|---|
| **Type** | Kogito decisions (DMN) |
| **Runtime** | Kogito on Spring Boot 3.5.10, Java 21 |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.traffic` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

Given a traffic violation and the driver, the DMN model decides:

* **Fine**: the amount and licence points for the violation. Speeding 10 to under 30 over costs 500 and 3 points, 30 or more over costs 1,000 and 7 points; parking costs 100 and 1 point; driving under the influence costs 1,000 and 5 points.
* **Should the driver be suspended?**: "Yes" when the driver's points plus the fine's points reach 20.

Generated endpoints (read from the service's OpenAPI document, not guessed):

| Method and path | Purpose |
|---|---|
| `POST /Traffic Violation` | Evaluates the model for the posted `{"Violation": {...}, "Driver": {...}}` and returns the context with the decisions |
| `POST /Traffic Violation/dmnresult` | The full DMN result: decisions, messages and errors |
| `GET /Traffic Violation` | The DMN model itself |

> **Note**
> Kogito uses the model name as the path, and the name "Traffic Violation" has a space, so clients send `Traffic%20Violation`.

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test                                            # REST tests: they start the service on a random port
mvn -q package -DskipTests                             # also builds the executable jar
java -jar target/spring-boot-traffic-violation-service.jar --spring.profiles.active=dev    # dev profile: port 8082, debug logging
```

Open the Swagger UI at `http://localhost:8082/swagger-ui.html`, or use the [REST samples](src/test/resources/rest/rest-endpoint-tests.http) (the samples assume the default port 8080; change `@host` for the dev profile).

```bash
curl -s -X POST http://localhost:8082/Traffic%20Violation -H 'Content-Type: application/json' -d '{
  "Violation": { "type": "speed", "speedLimit": 100, "actualSpeed": 140, "Date": "2022-03-10" },
  "Driver": { "name": "Walter White", "age": 55, "state": "New Mexico", "city": "Albuquerque", "points": 15 }
}'
```

```json
{"Violation":{...},"Driver":{...},"Fine":{"amount":1000,"points":7},"Should the driver be suspended?":"Yes"}
```

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

* [Traffic Violation.dmn](src/main/resources/Traffic%20Violation.dmn): the decision model with its diagram. It is the same model as in [Traffic violation decision model](../../../embedded/traffic-violation-decision-model/README.md), copied unchanged.
* The decision table outputs are named `amount` and `points` to match the `tFine` type, so `Fine.points` resolves in the suspension decision.
* The input names (`Violation`, `Driver`) are the DMN input data names, so they are the top-level keys of the request.

The service contains no hand-written REST code. Kogito's `generateModel` goal (the `kogito-maven-plugin`) turns the assets into Spring MVC controllers at build time, and the Spring Boot starter wires them in. Only one SLF4J binding (logback) is on the classpath; the build fails if another one arrives, see the [logging setup](../README.md#logging-setup).

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `server.port` (`application.properties`) | `8080` by default |
| 🟡 C2 | `server.port` (`application-dev.properties`) | `8082` with `--spring.profiles.active=dev`, so the five services run side by side |
| 🟡 C3 | `logging.level.com.rulesninja`, `logging.level.org.kie` (dev profile) | Debug logging for the demo packages and the Kogito runtime, through Spring Boot's logback. See the [logging setup](../README.md#logging-setup) |
| 🟡 C4 | `@SpringBootApplication(scanBasePackages = ...)` | Kogito generates its REST resources and config beans into packages outside the application package, so they are listed explicitly |
| 🟡 C5 | `springdoc-openapi-starter-webmvc-ui` | OpenAPI document at `/v3/api-docs`, Swagger UI at `/swagger-ui.html` |
| 🟡 C6 | `drools-decisions-spring-boot-starter` | Kogito DMN decisions for Spring Boot |

> **Tip**
> The [Kogito on Spring Boot overview](../README.md) explains the generated endpoints, the scanning rule and the logging setup that apply to every service here. The same service on Quarkus is in [Kogito on Quarkus](../../quarkus/traffic-violation-service/README.md).
