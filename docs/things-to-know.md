# <img src="images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Things to know

<p align="center">
  <a href="https://kie.apache.org/"><img src="images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> The behaviour that is easy to trip over when you run, change or extend these demos and the projects the Rules Ninja skills generate. Each entry says what happens, why, and what to do about it.

| | |
|---|---|
| **Applies to** | Apache KIE 10.2.0 (Drools, DMN and Kogito), Java 21, Maven 3.9 |
| **Covers** | Environment, embedded engine, Kogito services, logging, the skills, and what changed from the projects these demos came from |

---
<sub>**01 · ENVIRONMENT**</sub>

## Environment

| Point | What to know | What to do |
|---|---|---|
| 🟡 E1 | A personal `~/.m2/settings.xml` that activates vendor-specific repository profiles slows every build with failed lookups. It does not break the build. | Use a clean settings file with `mvn -s`, or deactivate the profiles. [Environment setup](environment-setup.md) shows how. |
| 🟡 E2 | The embedded demos use the Rules Ninja engine adaptors, which are not on Maven Central. | Run `mvn install` in the engine adaptors repository first, once per machine and after every change to it. |
| 🟡 E3 | Renaming or deleting a resource leaves the old copy in `target/classes`. After a `.bpmn2` to `.bpmn` rename the engine saw both and reported *Process with same id already exists*. | Run `mvn clean` after renaming or deleting a DRL, DMN or BPMN file. |
| 🟡 E4 | The KIE classpath container needs `META-INF/maven/<group>/<artifact>/pom.properties` inside `target/classes`. Without it the embedded Maven resolver can fail with `NoSuchMethodError`. | The embedded parent POM already generates that file. Keep its `build-resources` folder when you copy a module. |
| 🟡 E5 | The Maven resolver connector that the KIE container pulls in is older than the resolver itself. | The adaptors pin the resolver version. Do not remove that pin. |
| 🟡 E6 | Port 8081 may already be taken on a developer machine. | Start a service with `-Dquarkus.http.port=…` or `--server.port=…` when you try it by hand. |

---
<sub>**02 · THE EMBEDDED ENGINE**</sub>

## The embedded engine

| Point | What to know | What to do |
|---|---|---|
| 🟡 B1 | **A BPMN task cannot call DMN when the engine is embedded.** Only the Kogito runtime can run a business rule task against a decision model. | The embedded claims adjudication demo runs the DMN first through `DecisionModelAdaptor`, copies the results onto the claim, then starts the ruleflow. Use Kogito when the process itself must call the decision. |
| 🟡 B2 | **A ruleflow needs a stateful session.** A stateless session always fires all rules after the batch, which fails once the process has ended the session. | Configure the session as `STATEFUL` and set `ruleflow.name`. The adaptor rejects a ruleflow on a stateless session with a clear message. |
| 🟡 B3 | **Do not call `fireAllRules` for a ruleflow.** The process drives the rules, and it disposes the session when it ends. | The adaptor starts the process instead of firing rules. Do the same in your own code. |
| 🟡 B4 | Drools 10 cannot read `kmodule.xml` without `drools-xml-support` on the classpath. | The adaptors depend on it, so embedded projects get it for free. A project that builds its own KIE container must add it. |
| 🟡 B5 | A DMN input that is a Java bean containing an enum does not work: FEEL compares the enum with a string and never matches. | Pass a `Map` of the declared fields, with enums as their `name()`. The mapping helpers in the claims adjudication and core banking demos do exactly this. |
| 🟡 B6 | **A DMN input of the wrong type gives a `null` result with no error.** FEEL turns a type mismatch such as `"Hello " + 5` into `null`. `hasErrors()` is false and there are no messages. | Check for `null` results where a value is required. A *missing* input is different: it is reported as `REQ_NOT_FOUND`. |
| 🟡 B7 | A fact class with a getter and a setter of different types (for example `double` getter and `int` setter) is read-only for some tools. `Deposit.numberOfDaysOnHold` had this and showed `3.0` on the wire. | The fact model tests check every property for matching types. Keep that test when you add a fact. |
| 🟡 B8 | A configuration error names the missing key (`<ruleset>.kie-base.name`), and an unknown KIE base, session, model or release id is an `IllegalArgumentException` that names what was asked for. | Read the message first: it says which property or name to fix. |

> **Note**: the adaptors keep one KIE container per release id in memory and reuse it, so a call is cheap. A classpath container is the default and needs nothing.

---
<sub>**03 · KOGITO SERVICES**</sub>

## Kogito services

| Point | What to know | What to do |
|---|---|---|
| 🟡 K1 | **A rule unit gets a REST endpoint only if its DRL declares a `query`.** Without one the service starts, the DRL compiles, and the endpoint is silently missing. | Declare a query in the DRL (its name must be a valid Java identifier; the path is its kebab-case form). Each unit class has a test that checks this. |
| 🟡 K2 | A rule unit that a BPMN process calls needs **no** query and gets no endpoint. | The claims adjudication units (`ClaimsEligibilityUnit`, `ClaimsSettlementUnit`) are only reachable through the process, by their full class name. |
| 🟡 K3 | A DMN model becomes `POST /<Model Name>`, and a model name with spaces needs `%20` in the URL. `/dmnresult` returns the full result with messages. | Prefer model names without spaces in new work. The Traffic Violation and Core Banking models keep theirs, so the `.http` files use `%20`. |
| 🟡 K4 | A process becomes `POST /<process id>` (for example `/claims_adjudication`). | Name the process id for the URL you want. |
| 🟡 K5 | Under Kogito a DRL right-hand side cannot use a `switch` expression. | Write one rule per case. The embedded copy of the claims rules uses `switch`; the Quarkus copy uses four rules. |
| 🟡 K6 | **Quarkus** does not index the fact-model jar by default, so its classes are not found at build time. | Add `quarkus.index-dependency.facts.group-id` and `.artifact-id` to `application.properties`. A DMN-only service needs neither. |
| 🟡 K7 | **Spring Boot** serves every generated path as a 404 unless the application class scans the generated packages. | Set `scanBasePackages` to `org.kie.kogito.**`, your rule unit package, and `http` and `https` (for DMN). Avoid naming the class `Application`. |
| 🟡 K8 | The REST controllers are generated at build time (by the Kogito extension on Quarkus, by the Kogito Maven plugin on Spring Boot), so a change to a DRL, DMN or BPMN file needs a rebuild, not just a restart. | Use `mvn quarkus:dev` for live reload on Quarkus. On Spring Boot, rebuild. |

---
<sub>**04 · LOGGING**</sub>

## Logging

The rule for every library and template: **depend on `slf4j-api` only, never a binding in compile scope.** The runtime owns the binding.

| Runtime | Binding | How it is guarded |
|---|---|---|
| Embedded tests | `slf4j-simple`, test scope | The adaptors and the embedded templates declare it in test scope only |
| Quarkus | `slf4j-jboss-logmanager` into JBoss Log Manager | A `LoggingBindingTest` in each service |
| Spring Boot | logback, from the starter | A `maven-enforcer-plugin` rule bans every other binding, in the demos' parent POM **and in the Spring Boot templates the skills generate** |

> **Warning**: if the enforcer fails the build with *A second logging implementation or binding is on the classpath*, exclude it where it enters the tree and say why. Do not relax the rule. The logging page of the engine adaptors repository explains the cascade.

---
<sub>**05 · THE SKILLS**</sub>

## The skills

| Point | What to know | What to do |
|---|---|---|
| 🟡 S1 | The skills were checked by generating and building every combination of project kind and runtime, with each project running its own tests. **Whether Claude Code chooses a skill from your wording has not been tested.** | Name the skill or the project kind in the request the first time, for example "create a Kogito Quarkus decision model project". |
| 🟡 S2 | Embedded projects depend on the engine adaptors, so they need E2 before their first build. | Install the adaptors first, or choose a Kogito runtime, which needs nothing local. |
| 🟡 S3 | A generated BPMN or DMN file carries a diagram so the KIE editors open it. A file without one opens as an empty canvas. | Run `add_bpmndi.py` or `add_dmndi.py` from the skills `tools` folder on files you write by hand. |

---
<sub>**06 · WHAT CHANGED FROM THE ORIGINAL DEMOS**</sub>

## What changed from the original demos

| Change | Why it matters |
|---|---|
| The traffic violation decision model's `Fine` output is `amount` and `points` (lower case). The original used capitals, and the suspension decision always answered "No". | A test now pins the names. |
| The core banking silver tier needs a credit score of 600, not 650. | The 500 overdraft row was unreachable at 650. |
| `Deposit.getNumberOfDaysOnHold()` returns `int`, so the JSON shows `3`, not `3.0`. | See B7. |
| Process and workflow content is gone: the hiring service, the web and REST client applications, and the customer rules project. | The demos cover DRL, DMN and stateless BPMN only. |
| Every ruleflow file is `.bpmn`. | One extension for BPMN everywhere. |

---
<sub>**07 · RUNNING THE TESTS**</sub>

## Running the tests

```bash
# once: the engine adaptors
(cd ../kie-drools-engine-adaptors && mvn -q install)

# everything in the demos: fact model, 5 embedded projects, 5 Quarkus services, 5 Spring Boot services
mvn -q test

# one project
mvn -q -pl embedded/claims-adjudication test

# the skills repository: unit tests for the scripts, tools and templates (Python, offline)
(cd ../kie-drools-skills && make test)

# the skills repository: generate and build every project kind and runtime
(cd ../kie-drools-skills && make verify S=<settings.xml>)
```

The suites as of the first release, all passing:

| Project | Tests |
|---|---|
| Engine adaptors | 52 |
| Fact model | 28 |
| Embedded: banking-deposit-rules | 16 |
| Embedded: claims-adjudication | 19 |
| Embedded: claims-management-rules | 18 |
| Embedded: core-banking-decision-model | 29 |
| Embedded: traffic-violation-decision-model | 7 |
| Quarkus: banking-deposit-service | 14 |
| Quarkus: claims-adjudication-service | 14 |
| Quarkus: claims-management-service | 16 |
| Quarkus: core-banking-service | 11 |
| Quarkus: traffic-violation-service | 8 |
| Spring Boot: banking-deposit-service | 12 |
| Spring Boot: claims-adjudication-service | 17 |
| Spring Boot: claims-management-service | 12 |
| Spring Boot: core-banking-service | 18 |
| Spring Boot: traffic-violation-service | 12 |
| **Java total** | **303** |
| Skills: scripts, tools, templates and the skills themselves (Python) | 132 |

Generating and building every kind and runtime of project (`make verify`) adds 10 more builds, each running the tests the generated project ships with.
