package com.rulesninja.rules.demos.corebanking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Kogito generates the REST endpoint for the DMN model; this class only starts Spring Boot. */
@SpringBootApplication(scanBasePackages = {
    "com.rulesninja.rules.demos.**",   // this service
    "org.kie.kogito.**",               // Kogito runtime beans (Application, config, DMN glue)
    "org.kie.dmn.kogito.**",           // generated DMN support
    "http*.**"                         // Kogito names the generated DMN package after the model namespace (http..., https...)
})
public class CoreBankingApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoreBankingApplication.class, args);
    }
}
