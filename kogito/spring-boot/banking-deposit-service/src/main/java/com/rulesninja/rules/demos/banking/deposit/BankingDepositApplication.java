package com.rulesninja.rules.demos.banking.deposit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Kogito generates the REST endpoint for the rule unit; this class only starts Spring Boot. */
@SpringBootApplication(scanBasePackages = {
    "com.rulesninja.rules.demos.**",   // this service
    "org.kie.kogito.**"                // Kogito runtime beans (Application, rule unit config and generated REST resources)
})
public class BankingDepositApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingDepositApplication.class, args);
    }
}
