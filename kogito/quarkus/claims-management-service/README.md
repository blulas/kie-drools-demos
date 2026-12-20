# <img src="../../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Claims Management Service (Kogito on Quarkus)

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> A small insurance claims ruleset in DRL: denials, manual review, adjuster requirements and approval amounts, served over REST that Kogito generates.

| | |
|---|---|
| **Type** | Kogito rules (DRL rule unit) |
| **Runtime** | Kogito on Quarkus 3.27.2, Java 21 |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.claims.management` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

Every claim starts `PENDING`; the highest-salience matching rule decides, and a settled claim no longer matches the later rules.

| Rule | Effect |
|---|---|
| Policy not active | Denied |
| Inside the 30 day waiting period | Denied |
| Reported more than 90 days after the incident | Denied |
| Three or more prior claims | `MANUAL_REVIEW`, adjuster required |
| Amount over 25,000 | Adjuster required (the claim is still settled) |
| Flat coverage by claim type | AUTO 80%, HOME 70%, HEALTH 85%, TRAVEL 70% |
| Covered amount not above the deductible | Denied |
| Approve | `APPROVED` for the covered amount, capped at the coverage limit, less the deductible |

Generated endpoints:

| Method and path | Purpose |
|---|---|
| `POST /adjudicated-claims` | Posts `{"claims": [...]}`, fires the rules, returns every claim with its outputs |
| `POST /adjudicated-claims/first` | Same, returning only the first claim |

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test                # the REST tests (they start the service on a test port)
mvn quarkus:dev            # dev mode on port 8084: live reload, Dev UI at http://localhost:8084/q/dev
```

Open the Swagger UI at `http://localhost:8084/q/swagger-ui`, or call the endpoint from the [REST samples](src/test/resources/rest/rest-endpoint-tests.http).

```bash
curl -s -X POST http://localhost:8084/adjudicated-claims -H 'Content-Type: application/json' -d '{
  "claims": [{ "claimId": "C-1", "claimType": "AUTO", "amountClaimed": 5000, "reportingDelayDays": 3, "priorClaims": 0,
    "policy": { "policyNumber": "P-1", "tier": "STANDARD", "active": true, "policyAgeDays": 400, "coverageLimit": 50000, "deductible": 500 } }]
}'
```

```json
[{"claimId":"C-1","claimType":"AUTO",...,"coveragePercentage":80.0,"status":"APPROVED","approvedAmount":3500.0,
  "adjusterRequired":false,"reasons":["Approved at 80.0% less the deductible, capped at the coverage limit"]}]
```

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

The rules live in [ClaimsManagement.drl](src/main/resources/ClaimsManagement.drl) (`unit ClaimsManagementUnit;`, OOPath `/claims[ ... ]`, `modify(...)` blocks). The data class [ClaimsManagementUnit](src/main/java/com/rulesninja/rules/demos/claims/management/ClaimsManagementUnit.java) holds a `DataStore<Claim>`. The `query AdjudicatedClaims` makes Kogito generate `POST /adjudicated-claims`.

> **Note**
> Kogito compiles the right-hand side of a rule at Java 8 source level, so a `switch` expression there fails the build. The flat coverage decision is therefore four small rules, one per claim type. The [claims adjudication service](../claims-adjudication-service/README.md) moves the same decision into DMN.

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `quarkus.http.port` / `%dev.quarkus.http.port` | `8080` by default, `8084` in dev mode so the five services run side by side |
| 🟡 C2 | `quarkus.index-dependency.facts.*` | Indexes the shared [fact model](../../../common/fact-model) jar so Quarkus and Jackson see its classes |
| 🟡 C3 | `quarkus.smallrye-openapi.path`, `quarkus.swagger-ui.always-include` | OpenAPI document at `/docs/openapi.json`, Swagger UI in every profile |
| 🟡 C4 | `quarkus.log.console.format` | Replaces the pipe-delimited console format that the Kogito extension ships with a readable one |
| 🟡 C5 | `%dev.quarkus.log.category."com.rulesninja".level` | Debug logging for the demo packages in dev mode only; add `org.drools` or `org.kie` categories to see the engines |

> **Tip**
> The [Kogito on Quarkus overview](../README.md) explains the generated endpoints, dev mode and the harmless startup warnings that apply to every service here.
