# <img src="../docs/images/rules-ninja.svg" alt="Rules Ninja" height="56" align="absmiddle">&nbsp;Kogito projects

<p align="center">
  <a href="https://kie.apache.org/"><img src="../docs/images/kie.png" alt="KIE" height="44"></a>&nbsp;&nbsp;
  <a href="https://kie.apache.org/docs/components/drools/"><img src="../docs/images/drools-logo.svg" alt="Drools" height="44"></a>&nbsp;&nbsp;
  <a href="https://kogito.kie.org/"><img src="../docs/images/kogito-logo.svg" alt="Kogito" height="44"></a>
</p>

---

> The same five scenarios as generated REST services: Kogito turns DMN models, DRL rule units and BPMN processes into endpoints, so there is no hand-written REST code.

| | |
|---|---|
| **Type** | Parent of the Kogito runtimes |
| **Runtimes** | Quarkus, Spring Boot |
| **Apache KIE** | 10.2.0 |
| **Base package** | `com.rulesninja.rules.demos` |

---
<sub>**01 · RUNTIMES**</sub>

## Runtimes

| Runtime | Overview |
|---|---|
| Quarkus | [Kogito on Quarkus](quarkus/README.md): fast start-up, live-reload development mode, Dev UI |
| Spring Boot | [Kogito on Spring Boot](spring-boot/README.md): the same services for Spring teams |

Both runtimes run identical DMN, DRL and BPMN files. Only the build wiring and the logging binding differ. For the embedded alternative see the [embedded projects](../embedded/README.md); for the design see [Architecture](../docs/architecture.md).
