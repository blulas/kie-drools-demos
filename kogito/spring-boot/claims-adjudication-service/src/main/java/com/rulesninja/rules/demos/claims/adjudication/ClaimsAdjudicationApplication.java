package com.rulesninja.rules.demos.claims.adjudication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Kogito generates the REST endpoints for the process, the decision and the rule units; this class only starts Spring Boot. */
@SpringBootApplication(scanBasePackages = {
    "com.rulesninja.rules.demos.**",   // this service, including the generated process, rule unit and unit REST resources
    "org.kie.kogito.**",               // Kogito runtime beans (Application, process, rule unit and DMN config)
    "org.kie.dmn.kogito.**",           // generated DMN support
    "http*.**"                         // Kogito names the generated DMN package after the model namespace (http..., https...)
})
public class ClaimsAdjudicationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClaimsAdjudicationApplication.class, args);
    }
}
