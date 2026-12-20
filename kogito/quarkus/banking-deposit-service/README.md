# <img src="../../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Banking Deposit Service (Kogito on Quarkus)

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> Funds-availability rules for bank deposits, written once in DRL and served over REST that Kogito generates.

| | |
|---|---|
| **Type** | Kogito rules (DRL rule unit) |
| **Runtime** | Kogito on Quarkus 3.27.2, Java 21 |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.banking.deposit` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

For every deposit the rules decide how much money is available now, how much is held, and for how many days. They cover all six deposit types.

| Deposit type | Outcome |
|---|---|
| `Cash`, `PayrollCheck` | Fully available, nothing held |
| `PersonalCheck` up to 500 | Fully held for 3 days |
| `PersonalCheck` over 500 | Fully held for 5 days |
| `WireTransfer` | Held for 1 day; the part above `maxAvailabilityAmount` is held, the rest is available |
| `OfficialCheck`, `DirectDeposit` | No hold days; the part above `maxAvailabilityAmount` is held, the rest is available |

Generated endpoint (see the OpenAPI document at `/docs/openapi.json`):

| Method and path | Purpose |
|---|---|
| `POST /processed-deposits` | Posts `{"deposits": [...]}`, fires the rules, returns every deposit with its outputs |
| `POST /processed-deposits/first` | Same, returning only the first deposit |

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test                # the REST tests (they start the service on a test port)
mvn quarkus:dev            # dev mode on port 8081: live reload, Dev UI at http://localhost:8081/q/dev
```

Open the Swagger UI at `http://localhost:8081/q/swagger-ui`, or call the endpoint from the [REST samples](src/test/resources/rest/rest-endpoint-tests.http).

```bash
curl -s -X POST http://localhost:8081/processed-deposits -H 'Content-Type: application/json' -d '{
  "deposits": [{ "id": "d1", "type": "WireTransfer", "amount": 650, "maxAvailabilityAmount": 500,
    "customer": { "accountNumber": "ABC123", "lastName": "White", "firstName": "Walter", "age": 61 } }]
}'
```

```json
[{"id":"d1","customer":{"id":null,"accountNumber":"ABC123","lastName":"White","firstName":"Walter","age":61},
  "amount":650.0,"maxAvailabilityAmount":500.0,"type":"WireTransfer",
  "amountAvailable":500.0,"amountOnHold":150.0,"numberOfDaysOnHold":1}]
```

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

The rules live in [DepositRules.drl](src/main/resources/DepositRules.drl). The file starts with `unit DepositUnit;`, so it is a rule unit, and the rules match with OOPath (`/deposits[ ... ]`). The unit data class [DepositUnit](src/main/java/com/rulesninja/rules/demos/banking/deposit/DepositUnit.java) holds a `DataStore<Deposit>`; the `Deposit` class comes from the shared fact model.

> **Note**
> Kogito generates a REST endpoint for each **query** declared in a rule unit, not for the unit itself. The `query ProcessedDeposits` at the end of the DRL is what produces `POST /processed-deposits`: the generated resource builds the unit from the request body, fires all rules, then runs the query. The query name becomes the path in kebab case.

There is no hand-written REST class. The only Java is the unit data class.

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `quarkus.http.port` / `%dev.quarkus.http.port` | `8080` by default, `8081` in dev mode so the five services run side by side |
| 🟡 C2 | `quarkus.index-dependency.facts.*` | Indexes the shared [fact model](../../../common/fact-model) jar so Quarkus and Jackson see its classes |
| 🟡 C3 | `quarkus.smallrye-openapi.path`, `quarkus.swagger-ui.always-include` | OpenAPI document at `/docs/openapi.json`, Swagger UI in every profile |
| 🟡 C4 | `quarkus.log.console.format` | Replaces the pipe-delimited console format that the Kogito extension ships with a readable one |
| 🟡 C5 | `%dev.quarkus.log.category."com.rulesninja".level` | Debug logging for the demo packages in dev mode only; add `org.drools` or `org.kie` categories to see the engines |

> **Tip**
> The [Kogito on Quarkus overview](../README.md) explains the generated endpoints, dev mode and the harmless startup warnings that apply to every service here.
