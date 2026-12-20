# <img src="images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Environment setup

<p align="center">
  <a href="https://kie.apache.org/"><img src="images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> Everything a machine needs to build and run Apache KIE (Drools and Kogito) projects from open source alone.

---
<sub>**01 · WHAT YOU NEED**</sub>

## What you need

| Tool | Version | Why |
|---|---|---|
| JDK | 21 (17 also works for the libraries) | Drools 10.2, Quarkus 3.27 and Spring Boot 3.5 all run on it |
| Apache Maven | 3.9 or later | Builds every project; dependencies come from Maven Central |
| Git | any recent | Source control and the pre-commit version hook |
| Python 3 | 3.9 or later | Version script and the DMN/BPMN diagram helpers |
| Podman or Docker | optional | Building container images of the Quarkus and Spring Boot services |
| VS Code with the Apache KIE editors extension | optional | Visual editors for DMN and BPMN |

No licence key, entitlement, pull secret or private repository is needed: the open-source artifacts are all on Maven Central.

---
<sub>**02 · MAVEN: CENTRAL ONLY**</sub>

## Maven: Central only

The only repository these projects need is Maven Central, which Maven uses by default. The usual problem is a **leftover repository profile** in `~/.m2/settings.xml` that points at some other repository (an offline folder, a local container or a cluster route). Maven then tries it first, fails on certificates or timeouts, and slows or breaks the build.

Check which profiles are active:

```bash
mvn help:active-profiles
```

Either deactivate them for a build (`mvn -P '!profile-id' ...`), remove them from `<activeProfiles>`, or build with a minimal settings file that holds none of them:

```xml
<settings>
  <!-- Maven Central is the default repository; nothing else is needed -->
</settings>
```

```bash
mvn -s ~/.m2/settings-oss.xml -q test
```

Behind a corporate proxy, add a `<proxies>` entry to the same file.

---
<sub>**03 · ORDER OF BUILDS**</sub>

## Order of builds

| Step | Command | Result |
|---|---|---|
| 1 | `make install` in the engine adaptors repository | `rules-engine-adaptors` in your local repository |
| 2 | `make test` here | Fact model, embedded projects and Kogito services built and tested |

---
<sub>**04 · CHECK THE MACHINE**</sub>

## Check the machine

```bash
java -version        # 21
mvn -v               # 3.9 or later, running on that JDK
make test            # everything green
```

> **Tip**: for Quarkus, `mvn quarkus:dev` starts live-reload development mode and the Dev UI at `/q/dev`. For Spring Boot use `mvn spring-boot:run`.

---
<sub>**05 · KNOWN HARMLESS WARNINGS**</sub>

## Known harmless warnings

| Warning | Where | Meaning |
|---|---|---|
| Split package `org.kie.kogito.decision` | Quarkus build | Two Kogito jars share a package; no effect |
| Hierarchy of `…ModelOutput` not in the Jandex index | Quarkus build | A generated class used only for OpenAPI; no effect |
| No source found for process id | Quarkus start | Process source events are not enabled; no effect |
