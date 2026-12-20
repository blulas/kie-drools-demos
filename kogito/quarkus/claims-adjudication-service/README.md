# <img src="../../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Claims Adjudication Service (Kogito on Quarkus)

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
| **Runtime** | Kogito on Quarkus 3.27.2, Java 21 |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.claims.adjudication` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

A claim goes through one stateless ruleflow with no wait states and no persistence:

1. **Check Eligibility**: the `ClaimsEligibilityUnit` rule unit denies inactive policies, claims inside the 30 day waiting period, claims reported after 90 days and claims the tier does not cover.
2. **Determine Coverage and Fraud Risk**: the `Claim Coverage` DMN model returns the fraud risk and the coverage percentage by claim type and policy tier.
3. **Settle Claim**: the `ClaimsSettlementUnit` rule unit sends high fraud risk to manual review, flags claims over 25,000 for an adjuster, rejects claims that do not exceed the deductible, and approves the rest.

Generated endpoints:

| Method and path | Purpose |
|---|---|
| `POST /claims_adjudication` | Runs the ruleflow on a posted `{"claim": {...}}` and returns the result |
| `POST /Claim Coverage` | The DMN model on its own (the path has a space, send `%20`) |
| `GET /claims_adjudication/schema` and `/Claim Coverage` | Input and output schemas |

The process endpoint also exposes `GET`, `PUT`, `PATCH` and `DELETE /claims_adjudication/{id}`; they have nothing to return because the process completes within the request and nothing is persisted.

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test                # the REST tests (they start the service on a test port)
mvn quarkus:dev            # dev mode on port 8083: live reload, Dev UI at http://localhost:8083/q/dev
```

Open the Swagger UI at `http://localhost:8083/q/swagger-ui`, or call the endpoint from the [REST samples](src/test/resources/rest/rest-endpoint-tests.http).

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

The `jbpm-with-drools-quarkus` extension brings processes, rules and decisions into one build, so one service can combine all three. The rule units are called from business rule tasks (the task's rule flow group is the unit class name), so they need no queries here.

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `quarkus.http.port` / `%dev.quarkus.http.port` | `8080` by default, `8083` in dev mode so the five services run side by side |
| 🟡 C2 | `quarkus.index-dependency.facts.*` | Indexes the shared [fact model](../../../common/fact-model) jar so Quarkus and Jackson see its classes |
| 🟡 C3 | `quarkus.smallrye-openapi.path`, `quarkus.swagger-ui.always-include` | OpenAPI document at `/docs/openapi.json`, Swagger UI in every profile |
| 🟡 C4 | `quarkus.log.console.format` | Replaces the pipe-delimited console format that the Kogito extension ships with a readable one |
| 🟡 C5 | `%dev.quarkus.log.category."com.rulesninja".level` | Debug logging for the demo packages in dev mode only; add `org.drools` or `org.kie` categories to see the engines |

> **Tip**
> The [Kogito on Quarkus overview](../README.md) explains the generated endpoints, dev mode and the harmless startup warnings that apply to every service here.
