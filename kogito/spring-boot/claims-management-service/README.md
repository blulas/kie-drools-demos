# <img src="../../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Claims Management Service (Kogito on Spring Boot)

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> DRL claims eligibility and settlement rules, packaged as a Kogito rule unit and served over REST that Kogito generates.

| | |
|---|---|
| **Type** | Kogito rules (DRL rule unit) |
| **Runtime** | Kogito on Spring Boot 3.5.10, Java 21 |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.claims.management` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

A claim starts PENDING and the highest-salience matching rule decides what happens to it:

* **Denied**: inactive policy, policy inside its 30 day waiting period, reported more than 90 days late, or a covered amount that does not exceed the deductible.
* **Manual review**: three or more prior claims.
* **Adjuster required**: claims over 25,000.
* **Approved**: coverage is a flat percentage by claim type (auto 80, home 70, health 85, travel 70), less the deductible, capped at the coverage limit. The reasons are returned with the claim.

Generated endpoints (read from the service's OpenAPI document, not guessed):

| Method and path | Purpose |
|---|---|
| `POST /adjudicated-claims` | Runs the rules over the posted `{"claims": [...]}` and returns every adjudicated claim |
| `POST /adjudicated-claims/first` | The same, returning only the first claim |

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test                                            # REST tests: they start the service on a random port
mvn -q package -DskipTests                             # also builds the executable jar
java -jar target/spring-boot-claims-management-service.jar --spring.profiles.active=dev    # dev profile: port 8084, debug logging
```

Open the Swagger UI at `http://localhost:8084/swagger-ui.html`, or use the [REST samples](src/test/resources/rest/rest-endpoint-tests.http) (the samples assume the default port 8080; change `@host` for the dev profile).

```bash
curl -s -X POST http://localhost:8084/adjudicated-claims -H 'Content-Type: application/json' -d '{
  "claims": [ { "claimId": "C-1", "claimType": "AUTO", "amountClaimed": 5000, "reportingDelayDays": 3, "priorClaims": 0,
    "policy": { "policyNumber": "P-1", "tier": "STANDARD", "active": true, "policyAgeDays": 400, "coverageLimit": 50000, "deductible": 500 } } ]
}'
```

```json
[{"claimId":"C-1","claimType":"AUTO",...,"coveragePercentage":80.0,"status":"APPROVED","approvedAmount":3500.0,
  "adjusterRequired":false,"reasons":["Approved at 80.0% less the deductible, capped at the coverage limit"]}]
```

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

* [ClaimsManagementRules.drl](src/main/resources/ClaimsManagementRules.drl): the rules for the `ClaimsUnit` rule unit. The same rules run embedded in [Claims management rules](../../../embedded/claims-management-rules/README.md).
* [ClaimsUnit.java](src/main/java/com/rulesninja/rules/demos/claims/management/ClaimsUnit.java): the rule unit data, a `DataStore<Claim>` of the facts from the [shared fact model](../../../common/fact-model).
* The `AdjudicatedClaims` query at the end of the DRL is what makes Kogito generate an endpoint: only queries get one, and the query name becomes the kebab-case path.

The service contains no hand-written REST code. Kogito's `generateModel` goal (the `kogito-maven-plugin`) turns the assets into Spring MVC controllers at build time, and the Spring Boot starter wires them in. Only one SLF4J binding (logback) is on the classpath; the build fails if another one arrives, see the [logging setup](../README.md#logging-setup).

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `server.port` (`application.properties`) | `8080` by default |
| 🟡 C2 | `server.port` (`application-dev.properties`) | `8084` with `--spring.profiles.active=dev`, so the five services run side by side |
| 🟡 C3 | `logging.level.com.rulesninja`, `logging.level.org.kie` (dev profile) | Debug logging for the demo packages and the Kogito runtime, through Spring Boot's logback. See the [logging setup](../README.md#logging-setup) |
| 🟡 C4 | `@SpringBootApplication(scanBasePackages = ...)` | Kogito generates its REST resources and config beans into packages outside the application package, so they are listed explicitly |
| 🟡 C5 | `springdoc-openapi-starter-webmvc-ui` | OpenAPI document at `/v3/api-docs`, Swagger UI at `/swagger-ui.html` |
| 🟡 C6 | `drools-rules-spring-boot-starter` | Kogito rule units for Spring Boot |

> **Tip**
> The [Kogito on Spring Boot overview](../README.md) explains the generated endpoints, the scanning rule and the logging setup that apply to every service here. The same service on Quarkus is in [Kogito on Quarkus](../../quarkus/claims-management-service/README.md).
