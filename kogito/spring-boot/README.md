# <img src="../../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Kogito on Spring Boot

<p align="center">
  <a href="https://kie.apache.org/"><img src="../../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> Five Rules Ninja services where Kogito generates the REST endpoints from DRL, DMN and BPMN, so there is no hand-written REST code.

| | |
|---|---|
| **Type** | Kogito rules, decisions and ruleflow |
| **Runtime** | Kogito on Spring Boot 3.5.10, Java 21 |
| **Apache KIE** | 10.2.0 (Drools, Kogito) |
| **Base package** | `com.rulesninja.rules.demos...` |

---
<sub>**01 · THE SERVICES**</sub>

## The services

| Service | Type | Generated endpoint | Dev port | Tests |
|---|---|---|---|---|
| [Banking Deposit](banking-deposit-service/README.md) | DRL rule unit | `POST /processed-deposits` | 8081 | 4 |
| [Traffic Violation](traffic-violation-service/README.md) | DMN | `POST /Traffic Violation` | 8082 | 4 |
| [Claims Adjudication](claims-adjudication-service/README.md) | BPMN ruleflow with DRL and DMN | `POST /claims_adjudication` | 8083 | 7 |
| [Claims Management](claims-management-service/README.md) | DRL rule unit | `POST /adjudicated-claims` | 8084 | 4 |
| [Core Banking](core-banking-service/README.md) | DMN | `POST /Core Banking` | 8085 | 6 |

All five use the shared [fact model](../../common/fact-model) where they need Java classes, and every service has a `src/test/resources/rest/rest-endpoint-tests.http` file with sample calls. They are the Spring Boot twins of the [Kogito on Quarkus](../quarkus/README.md) services: the DRL, DMN and BPMN assets are the same.

---
<sub>**02 · WHAT KOGITO GENERATES**</sub>

## What Kogito generates

You add a starter and model files; the `kogito-maven-plugin` (`generateModel`) generates Spring MVC controllers during `compile`.

| You write | Starter | Kogito generates |
|---|---|---|
| A DMN model named `X` | `drools-decisions-spring-boot-starter` | `POST /X`, `POST /X/dmnresult`, `GET /X` (the model). A name with spaces becomes a path with a space, so clients send `%20` |
| A DRL rule unit (`unit U;`) with `query Q` | `drools-rules-spring-boot-starter` | `POST /q` and `POST /q/first`: the body is the rule unit data, the rules fire, the query result is returned. **Only queries get endpoints** |
| A stateless BPMN process with id `p` | `jbpm-with-drools-spring-boot-starter` | `POST /p` and the usual process resource paths |

> **Tip**
> Query names become kebab case in the path (`ProcessedDeposits` becomes `/processed-deposits`). Inspect the real paths at `/v3/api-docs` rather than guessing.

> **Warning**
> Component scanning must include the packages Kogito generates into. The generated controllers live in `org.kie.kogito...`, in the rule unit's own package, and, for DMN, in a package named after the model namespace that starts with `http` or `https`. Each application class therefore lists `scanBasePackages` explicitly; without it the service starts and every generated path returns 404.

---
<sub>**03 · RUN IT**</sub>

## Run it

```bash
mvn -q install                  # build and test all five services (from this directory)
cd banking-deposit-service
mvn -q package -DskipTests
java -jar target/spring-boot-banking-deposit-service.jar --spring.profiles.active=dev
```

---
<sub>**04 · LOGGING SETUP**</sub>

## Logging setup

Spring Boot logs through SLF4J with logback (`spring-boot-starter-logging`). KIE, Drools and Kogito depend only on `slf4j-api` (and `jboss-logging`, which detects SLF4J on its own), so the cascade is: every library logs through `slf4j-api`, and logback is the one binding behind it.

Checked with `mvn dependency:tree` on all five services:

* Exactly one binding: `ch.qos.logback:logback-classic`. No `slf4j-simple`, `log4j-slf4j-impl`, `slf4j-reload4j`, `jboss-logmanager` or `commons-logging` arrives through KIE or Kogito, so **no exclusions were needed**.
* Bridges, not bindings: `log4j-to-slf4j` (Log4j API calls) and `jul-to-slf4j` (`java.util.logging`) send other libraries' logging into logback, and `spring-jcl` covers commons-logging calls.
* At runtime there is no "multiple SLF4J providers" warning, and KIE lines (for example `org.kie.kogito.dmn.DMNKogitoCallbacks`) appear in the same format as Spring's.

Two guards keep it that way:

| Point | Where | What it does |
|---|---|---|
| 🟡 C1 | `maven-enforcer-plugin` in the [parent POM](pom.xml) | `bannedDependencies` fails the build if a second binding or `commons-logging` enters any service. The fix is an exclusion where it enters, with a comment saying why |
| 🟡 C2 | `LoggingCascadeTest` in the [claims adjudication service](claims-adjudication-service/README.md) | Checks at test time that logback is the only SLF4J provider and that KIE loggers write through it |
| 🟡 C3 | `log4j-to-slf4j` as a dependency of the `kogito-maven-plugin` | The plugin ships `log4j-api` without a provider and printed "Log4j API could not find a logging provider" on every build; the bridge routes it to Maven's own logging |
| 🟡 C4 | `application-dev.properties` | `logging.level.com.rulesninja=DEBUG` and `logging.level.org.kie=DEBUG` with `--spring.profiles.active=dev`; the default level is INFO |

> **Note**
> Two harmless startup warnings remain in the claims adjudication service: "Not source found for process id" (the optional source-files add-on is not included) and Netty's note about the macOS DNS resolver. Neither is a logging problem.

---
<sub>**05 · VERSIONS**</sub>

## Versions

| Point | Setting | Meaning |
|---|---|---|
| 🟡 C1 | `kogito-spring-boot-bom` and `drools-bom` | Import all Kogito and Drools versions from `kie.version` (10.2.0); the Kogito BOM also imports `spring-boot-dependencies`, so Spring Boot is 3.5.10 and cannot drift |
| 🟡 C2 | `spring.boot.version` | Version of the `spring-boot-maven-plugin`; keep it equal to the Spring Boot version the BOM manages |
| 🟡 C3 | `kogito-maven-plugin` | Version is `kie.version`; defined once in the parent and used by all services |
