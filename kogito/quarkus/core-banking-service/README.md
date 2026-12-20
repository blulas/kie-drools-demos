# <img src="../../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Core Banking Service (Kogito on Quarkus)

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> A DMN decision model for customer tier, monthly fee, overdraft limit and transaction approval, served over REST that Kogito generates.

| | |
|---|---|
| **Type** | Kogito decisions (DMN) |
| **Runtime** | Kogito on Quarkus 3.27.2, Java 21 |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.banking.core` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

One model, five connected decisions, from three inputs (`Account`, `Customer`, `Transaction`).

| Decision | Result |
|---|---|
| `Customer Tier` | `GOLD` (balance 50,000 or more, or 10 years and credit score 750), `SILVER` (3 years, balance 5,000, score 600), otherwise `STANDARD` |
| `Monthly Fee` | By account type and tier, from 0 (gold) to 20 (standard money market) |
| `Overdraft Limit` | Checking accounts only: gold 5,000 (score 700 or more) or 2,000, silver 1,000 (score 650 or more) or 500, standard 0 |
| `Available Funds` | Balance plus overdraft limit |
| `Transaction Decision` | `DECLINE` beyond available funds, `REVIEW` for 10,000 or more (or a transfer over 5,000 for a standard customer), otherwise `APPROVE` |

Generated endpoints for the model named `Core Banking` (the path has a space, send `%20`):

| Method and path | Purpose |
|---|---|
| `POST /Core Banking` | Evaluates all decisions, returns the inputs plus every decision |
| `POST /Core Banking/dmnresult` | Same, wrapped with decision status and messages |
| `GET /Core Banking` | The model's input and output schema |

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test                # the REST tests (they start the service on a test port)
mvn quarkus:dev            # dev mode on port 8085: live reload, Dev UI at http://localhost:8085/q/dev
```

Open the Swagger UI at `http://localhost:8085/q/swagger-ui`, or call the endpoint from the [REST samples](src/test/resources/rest/rest-endpoint-tests.http).

```bash
curl -s -X POST "http://localhost:8085/Core%20Banking" -H 'Content-Type: application/json' -d '{
  "Account": { "accountType": "CHECKING", "balance": 60000 },
  "Customer": { "creditScore": 800, "yearsWithBank": 12, "monthlyIncome": 4000 },
  "Transaction": { "transactionType": "WITHDRAWAL", "amount": 12000 }
}'
```

```json
{"Account":{...},"Available Funds":65000,"Overdraft Limit":5000,"Customer Tier":"GOLD","Monthly Fee":0,"Transaction Decision":"REVIEW", ...}
```

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

The model is [CoreBanking.dmn](src/main/resources/CoreBanking.dmn) with its diagram. Customer tier, fee, overdraft and transaction decisions are decision tables; `Available Funds` is a literal expression. There are no Java sources: the `drools-quarkus-decisions` extension generates the REST resource at build time.

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `quarkus.http.port` / `%dev.quarkus.http.port` | `8080` by default, `8085` in dev mode so the five services run side by side |
| 🟡 C2 | `quarkus.smallrye-openapi.path`, `quarkus.swagger-ui.always-include` | OpenAPI document at `/docs/openapi.json`, Swagger UI in every profile |
| 🟡 C3 | `quarkus.log.console.format` | Replaces the pipe-delimited console format that the Kogito extension ships with a readable one |
| 🟡 C4 | `%dev.quarkus.log.category."com.rulesninja".level` | Debug logging for the demo packages in dev mode only; add `org.drools` or `org.kie` categories to see the engines |

> **Tip**
> The [Kogito on Quarkus overview](../README.md) explains the generated endpoints, dev mode and the harmless startup warnings that apply to every service here.
