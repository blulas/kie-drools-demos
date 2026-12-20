# <img src="../../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Claims Adjudication Service (Kogito on Spring Boot)

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> A stateless BPMN ruleflow that orchestrates DRL rule units and a DMN decision, served over REST that Kogito generates.

| | |
|---|---|
| **Type** | Kogito ruleflow (BPMN) with rules and decisions |
| **Runtime** | Kogito on Spring Boot 3.5.10, Java 21 |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.claims.adjudication` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

A claim goes through one stateless ruleflow with no wait states and no persistence:

1. **Determine Coverage and Fraud Risk**: the `Claim Coverage` DMN model returns the fraud risk and the coverage percentage by claim type and policy tier.
2. **Apply Decision Results**: a script task copies both onto the claim.
3. **Check Eligibility**: the `ClaimsEligibilityUnit` rule unit denies inactive policies, claims inside the 30 day waiting period, claims reported after 90 days and claims the tier does not cover.
4. **Denied?**: an exclusive gateway ends the process for denied claims.
5. **Settle Claim**: the `ClaimsSettlementUnit` rule unit sends high fraud risk to manual review, flags claims over 25,000 for an adjuster, rejects claims that do not exceed the deductible, and approves the rest.

Generated endpoints (read from the service's OpenAPI document, not guessed):

| Method and path | Purpose |
|---|---|
| `POST /claims_adjudication` | Runs the ruleflow on a posted `{"claim": {...}}` and returns the result (HTTP 201) |
| `POST /Claim Coverage` | The DMN model on its own; also `/Claim Coverage/dmnresult` and `GET /Claim Coverage` |
| `GET /claims_adjudication/schema` | The process input and output schema |

The process resource also exposes `GET /claims_adjudication`, `GET`, `PUT`, `PATCH` and `DELETE /claims_adjudication/{id}` and `GET /claims_adjudication/{id}/tasks`; they have nothing to return because the process completes within the request and nothing is persisted. The rule units run inside the process and have no endpoints of their own.

> **Note**
> Kogito uses the model name as the path, and "Claim Coverage" has a space, so clients send `Claim%20Coverage`.

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test                                            # REST tests: they start the service on a random port
mvn -q package -DskipTests                             # also builds the executable jar
java -jar target/spring-boot-claims-adjudication-service.jar --spring.profiles.active=dev    # dev profile: port 8083, debug logging
```

Open the Swagger UI at `http://localhost:8083/swagger-ui.html`, or use the [REST samples](src/test/resources/rest/rest-endpoint-tests.http) (the samples assume the default port 8080; change `@host` for the dev profile).

```bash
curl -s -X POST http://localhost:8083/claims_adjudication -H 'Content-Type: application/json' -d '{
  "claim": { "claimId": "C-1", "claimType": "AUTO", "amountClaimed": 5000, "reportingDelayDays": 3, "priorClaims": 0,
    "policy": { "policyNumber": "P-1", "tier": "STANDARD", "active": true, "policyAgeDays": 400, "coverageLimit": 50000, "deductible": 500 } }
}'
```

```json
{"id":"...","fraudRisk":"LOW","coveragePercentage":80,
 "claim":{"claimId":"C-1",...,"status":"APPROVED","approvedAmount":3500.0,"adjusterRequired":false,
          "reasons":["Approved at 80.0% less the deductible, capped at the coverage limit"]}}
```

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

* [ClaimsAdjudication.bpmn](src/main/resources/ClaimsAdjudication.bpmn): the ruleflow (business rule tasks, a script task and a gateway), with its diagram.
* [ClaimCoverage.dmn](src/main/resources/ClaimCoverage.dmn): the DMN decision called by the ruleflow.
* [ClaimsEligibility.drl](src/main/resources/ClaimsEligibility.drl) and [ClaimsSettlement.drl](src/main/resources/ClaimsSettlement.drl): the rule units; each has a small data class in `src/main/java`.

The `jbpm-with-drools-spring-boot-starter` brings processes, rules and decisions into one build, so one service can combine all three. The rule units are called from business rule tasks (the task's rule flow group is the unit class name), so they need no queries here. The assets are identical to the [Quarkus version](../../quarkus/claims-adjudication-service/README.md); only the runtime differs.

[LoggingCascadeTest](src/test/java/com/rulesninja/rules/demos/claims/adjudication/LoggingCascadeTest.java) lives here because this service has the widest classpath: it checks that logback is the only SLF4J provider, that KIE loggers write through it, and that JUL and Log4j API calls are bridged.

The service contains no hand-written REST code. Kogito's `generateModel` goal (the `kogito-maven-plugin`) turns the assets into Spring MVC controllers at build time, and the Spring Boot starter wires them in. Only one SLF4J binding (logback) is on the classpath; the build fails if another one arrives, see the [logging setup](../README.md#logging-setup).

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `server.port` (`application.properties`) | `8080` by default |
| 🟡 C2 | `server.port` (`application-dev.properties`) | `8083` with `--spring.profiles.active=dev`, so the five services run side by side |
| 🟡 C3 | `logging.level.com.rulesninja`, `logging.level.org.kie` (dev profile) | Debug logging for the demo packages and the Kogito runtime, through Spring Boot's logback. See the [logging setup](../README.md#logging-setup) |
| 🟡 C4 | `@SpringBootApplication(scanBasePackages = ...)` | Kogito generates its REST resources and config beans into packages outside the application package, so they are listed explicitly |
| 🟡 C5 | `springdoc-openapi-starter-webmvc-ui` | OpenAPI document at `/v3/api-docs`, Swagger UI at `/swagger-ui.html` |
| 🟡 C6 | `jbpm-with-drools-spring-boot-starter` | Processes, rules and decisions in one starter |

> **Tip**
> The [Kogito on Spring Boot overview](../README.md) explains the generated endpoints, the scanning rule and the logging setup that apply to every service here. The same service on Quarkus is in [Kogito on Quarkus](../../quarkus/claims-adjudication-service/README.md).
