# <img src="../../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Banking Deposit Service (Kogito on Spring Boot)

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> DRL funds availability rules, packaged as a Kogito rule unit and served over REST that Kogito generates.

| | |
|---|---|
| **Type** | Kogito rules (DRL rule unit) |
| **Runtime** | Kogito on Spring Boot 3.5.10, Java 21 |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos.banking.deposit` |

---
<sub>**01 · WHAT IT DOES**</sub>

## What it does

A bank deposit arrives with a type (cash, personal check, payroll check, wire transfer and so on), an amount and the customer's maximum availability amount. The rules decide how much of the deposit the customer can use now, how much is on hold, and for how many days:

* Personal checks are held in full, for 3 days up to 500 and 5 days above.
* Cash and payroll checks are available immediately.
* Wire transfers are held 1 day and split at the maximum availability amount.
* Other deposit types are split at the maximum availability amount with no hold.

Generated endpoints (read from the service's OpenAPI document, not guessed):

| Method and path | Purpose |
|---|---|
| `POST /processed-deposits` | Runs the rules over the posted `{"deposits": [...]}` and returns every processed deposit |
| `POST /processed-deposits/first` | The same, returning only the first deposit |

---
<sub>**02 · RUN IT**</sub>

## Run it

```bash
mvn -q test                                            # REST tests: they start the service on a random port
mvn -q package -DskipTests                             # also builds the executable jar
java -jar target/spring-boot-banking-deposit-service.jar --spring.profiles.active=dev    # dev profile: port 8081, debug logging
```

Open the Swagger UI at `http://localhost:8081/swagger-ui.html`, or use the [REST samples](src/test/resources/rest/rest-endpoint-tests.http) (the samples assume the default port 8080; change `@host` for the dev profile).

```bash
curl -s -X POST http://localhost:8081/processed-deposits -H 'Content-Type: application/json' -d '{
  "deposits": [ { "id": "d1", "type": "PersonalCheck", "amount": 650, "maxAvailabilityAmount": 500,
    "customer": { "accountNumber": "ABC123", "lastName": "White", "firstName": "Walter", "age": 61 } } ]
}'
```

```json
[{"id":"d1","customer":{"id":null,"accountNumber":"ABC123","lastName":"White","firstName":"Walter","age":61},
  "amount":650.0,"maxAvailabilityAmount":500.0,"type":"PersonalCheck",
  "amountAvailable":0.0,"amountOnHold":650.0,"numberOfDaysOnHold":5}]
```

---
<sub>**03 · HOW IT WORKS**</sub>

## How it works

* [DepositRules.drl](src/main/resources/DepositRules.drl): the rules, written for the `DepositUnit` rule unit (`unit DepositUnit;`, patterns such as `/deposits[ type == DepositType.Cash ]`). The same rules run embedded in [Banking deposit rules](../../../embedded/banking-deposit-rules/README.md).
* [DepositUnit.java](src/main/java/com/rulesninja/rules/demos/banking/deposit/DepositUnit.java): the rule unit data, a `DataStore<Deposit>` of the facts from the [shared fact model](../../../common/fact-model).
* The `ProcessedDeposits` query at the end of the DRL is what makes Kogito generate an endpoint: only queries get one, and the query name becomes the kebab-case path.

The service contains no hand-written REST code. Kogito's `generateModel` goal (the `kogito-maven-plugin`) turns the assets into Spring MVC controllers at build time, and the Spring Boot starter wires them in. Only one SLF4J binding (logback) is on the classpath; the build fails if another one arrives, see the [logging setup](../README.md#logging-setup).

---
<sub>**04 · CONFIGURATION**</sub>

## Configuration

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `server.port` (`application.properties`) | `8080` by default |
| 🟡 C2 | `server.port` (`application-dev.properties`) | `8081` with `--spring.profiles.active=dev`, so the five services run side by side |
| 🟡 C3 | `logging.level.com.rulesninja`, `logging.level.org.kie` (dev profile) | Debug logging for the demo packages and the Kogito runtime, through Spring Boot's logback. See the [logging setup](../README.md#logging-setup) |
| 🟡 C4 | `@SpringBootApplication(scanBasePackages = ...)` | Kogito generates its REST resources and config beans into packages outside the application package, so they are listed explicitly |
| 🟡 C5 | `springdoc-openapi-starter-webmvc-ui` | OpenAPI document at `/v3/api-docs`, Swagger UI at `/swagger-ui.html` |
| 🟡 C6 | `drools-rules-spring-boot-starter` | Kogito rule units for Spring Boot |

> **Tip**
> The [Kogito on Spring Boot overview](../README.md) explains the generated endpoints, the scanning rule and the logging setup that apply to every service here. The same service on Quarkus is in [Kogito on Quarkus](../../quarkus/banking-deposit-service/README.md).
