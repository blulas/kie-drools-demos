package com.rulesninja.rules.demos.traffic;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

/** Calls the REST endpoint that Kogito generates from TrafficViolation.dmn. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TrafficViolationTest {

    @Autowired
    TestRestTemplate rest;

    @SuppressWarnings("unchecked")
    private Map<String, Object> evaluate(String type, int speedLimit, int actualSpeed, int driverPoints) {
        Map<String, Object> request = Map.of(
            "Violation", Map.of("type", type, "speedLimit", speedLimit, "actualSpeed", actualSpeed, "Date", "2022-03-10"),
            "Driver", Map.of("name", "Walter White", "age", 55, "state", "New Mexico", "city", "Albuquerque", "points", driverPoints));
        ResponseEntity<Map> response = rest.postForEntity("/Traffic Violation", request, Map.class);
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        return response.getBody();
    }

    @Test
    @SuppressWarnings("unchecked")
    void ticketsAModerateSpeedingViolation() {
        Map<String, Object> result = evaluate("speed", 100, 120, 2);
        Map<String, Object> fine = (Map<String, Object>) result.get("Fine");
        assertThat(((Number) fine.get("amount")).intValue()).isEqualTo(500);
        assertThat(((Number) fine.get("points")).intValue()).isEqualTo(3);
        assertThat(result.get("Should the driver be suspended?")).isEqualTo("No");
    }

    @Test
    @SuppressWarnings("unchecked")
    void suspendsTheDriverWhenPointsReachTwenty() {
        Map<String, Object> result = evaluate("speed", 100, 140, 15);
        Map<String, Object> fine = (Map<String, Object>) result.get("Fine");
        assertThat(((Number) fine.get("amount")).intValue()).isEqualTo(1000);
        assertThat(((Number) fine.get("points")).intValue()).isEqualTo(7);
        assertThat(result.get("Should the driver be suspended?")).isEqualTo("Yes");
    }

    @Test
    void suspendsTheDriverExactlyAtTwentyPoints() {
        // a 40 over speeding fine adds 7 points; the driver already has 13
        assertThat(evaluate("speed", 100, 140, 13).get("Should the driver be suspended?")).isEqualTo("Yes");
        assertThat(evaluate("speed", 100, 140, 12).get("Should the driver be suspended?")).isEqualTo("No");
    }

    @Test
    void servesTheDecisionModelDefinition() {
        ResponseEntity<String> response = rest.getForEntity("/Traffic Violation", String.class);
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
    }

    @SuppressWarnings("unchecked")
    private static void assertFine(Map<String, Object> result, int amount, int points) {
        Map<String, Object> fine = (Map<String, Object>) result.get("Fine");
        assertThat(((Number) fine.get("amount")).intValue()).as("fine amount").isEqualTo(amount);
        assertThat(((Number) fine.get("points")).intValue()).as("fine points").isEqualTo(points);
    }

    @Test
    void severeSpeedingCostsOneThousandAndSevenPoints() {
        Map<String, Object> result = evaluate("speed", 55, 90, 2);
        assertFine(result, 1000, 7);
        assertThat(result.get("Should the driver be suspended?")).isEqualTo("No");
    }

    @Test
    void parkingCostsOneHundredAndOnePoint() {
        assertFine(evaluate("parking", 0, 0, 0), 100, 1);
    }

    @Test
    void drivingUnderTheInfluenceCostsOneThousandAndFivePoints() {
        assertFine(evaluate("driving under the influence", 0, 0, 0), 1000, 5);
    }

    @Test
    void fineNamesAreLowerCaseSoTheSuspensionDecisionCanReadThem() {
        // A capitalised "Amount" or "Points" once made the suspension decision always answer "No"
        @SuppressWarnings("unchecked")
        Map<String, Object> fine = (Map<String, Object>) evaluate("speed", 55, 90, 13).get("Fine");
        assertThat(fine).containsKeys("amount", "points").doesNotContainKeys("Amount", "Points");
        assertThat(evaluate("speed", 55, 90, 13).get("Should the driver be suspended?")).isEqualTo("Yes");
    }

    @Test
    void repeatedRequestsGiveTheSameAnswer() {
        for (int i = 0; i < 3; i++) {
            assertFine(evaluate("parking", 0, 0, i), 100, 1);
        }
    }
}
