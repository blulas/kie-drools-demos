# <img src="../../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Core Banking Service (Kogito on Spring Boot)

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> A DMN decision model for customer tier, fees, overdraft and transaction approval, served over REST that Kogito generates.

| | |
|---|---|
| **Type** | Kogito decisions (DMN) |
| **Runtime** | Kogito on Spring Boot 3.5.10, Java 21 |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.corebanking` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

Given an account, a customer profile and a transaction, the DMN model chains five decisions:

* **Customer Tier**: GOLD (balance of 50,000 or more, or 10 years with the bank and a credit score of 750), SILVER (3 years, a balance of 5,000 and a credit score of 600 or more) or STANDARD.
* **Monthly Fee** by account type and tier.
* **Overdraft Limit**: checking accounts only. Gold gets 5,000 (credit 700 or more) or 2,000; silver gets 1,000 (credit 650 or more) or 500.
* **Available Funds**: the balance plus the overdraft limit.
* **Transaction Decision**: DECLINE above the available funds, REVIEW at 10,000 or more (and large transfers by standard customers), otherwise APPROVE.

Generated endpoints (read from the service's OpenAPI document, not guessed):

| Method and path | Purpose |
|---|---|
| `POST /Core Banking` | Evaluates the model for the posted `{"Account": {...}, "Customer": {...}, "Transaction": {...}}` |
| `POST /Core Banking/dmnresult` | The full DMN result: decisions, messages and errors |
| `GET /Core Banking` | The DMN model itself |

> **Note**
> Kogito uses the model name as the path, and the name "Core Banking" has a space, so clients send `Core%20Banking`.

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test                                            # REST tests: they start the service on a random port
mvn -q package -DskipTests                             # also builds the executable jar
java -jar target/spring-boot-core-banking-service.jar --spring.profiles.active=dev    # dev profile: port 8085, debug logging
```

Open the Swagger UI at `http://localhost:8085/swagger-ui.html`, or use the [REST samples](src/test/resources/rest/rest-endpoint-tests.http) (the samples assume the default port 8080; change `@host` for the dev profile).

```bash
curl -s -X POST http://localhost:8085/Core%20Banking -H 'Content-Type: application/json' -d '{
  "Account": { "accountType": "CHECKING", "balance": 5000 },
  "Customer": { "creditScore": 620, "yearsWithBank": 3, "monthlyIncome": 6000 },
  "Transaction": { "transactionType": "PAYMENT", "amount": 100 }
}'
```

```json
{"Customer Tier":"SILVER","Monthly Fee":5,"Overdraft Limit":500,"Available Funds":5500,"Transaction Decision":"APPROVE",...}
```

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

* [CoreBanking.dmn](src/main/resources/CoreBanking.dmn): the decision model with its diagram. It is the same model as in [Core banking decision model](../../../embedded/core-banking-decision-model/README.md), copied unchanged.
* The input names (`Account`, `Customer`, `Transaction`) are the DMN input data names, so they are the top-level keys of the request.

The service contains no hand-written REST code. Kogito's `generateModel` goal (the `kogito-maven-plugin`) turns the assets into Spring MVC controllers at build time, and the Spring Boot starter wires them in. Only one SLF4J binding (logback) is on the classpath; the build fails if another one arrives, see the [logging setup](../README.md#logging-setup).

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `server.port` (`application.properties`) | `8080` by default |
| 🟡 C2 | `server.port` (`application-dev.properties`) | `8085` with `--spring.profiles.active=dev`, so the five services run side by side |
| 🟡 C3 | `logging.level.com.rulesninja`, `logging.level.org.kie` (dev profile) | Debug logging for the demo packages and the Kogito runtime, through Spring Boot's logback. See the [logging setup](../README.md#logging-setup) |
| 🟡 C4 | `@SpringBootApplication(scanBasePackages = ...)` | Kogito generates its REST resources and config beans into packages outside the application package, so they are listed explicitly |
| 🟡 C5 | `springdoc-openapi-starter-webmvc-ui` | OpenAPI document at `/v3/api-docs`, Swagger UI at `/swagger-ui.html` |
| 🟡 C6 | `drools-decisions-spring-boot-starter` | Kogito DMN decisions for Spring Boot |

> **Tip**
> The [Kogito on Spring Boot overview](../README.md) explains the generated endpoints, the scanning rule and the logging setup that apply to every service here. The same service on Quarkus is in [Kogito on Quarkus](../../quarkus/core-banking-service/README.md).
