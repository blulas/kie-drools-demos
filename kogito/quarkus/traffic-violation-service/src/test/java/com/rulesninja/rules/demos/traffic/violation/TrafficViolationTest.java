package com.rulesninja.rules.demos.traffic.violation;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.path.json.JsonPath;

/** Calls the REST endpoint Kogito generates from the "Traffic Violation" DMN model: POST /Traffic Violation. */
@QuarkusTest
class TrafficViolationTest {

    private static JsonPath decide(String type, int speedLimit, int actualSpeed, int driverPoints) {
        String body = """
            { "Violation": { "code": "V-1", "Date": "2022-03-10", "type": "%s", "speedLimit": %d, "actualSpeed": %d },
              "Driver": { "name": "Walter White", "age": 55, "state": "New Mexico", "city": "Albuquerque", "points": %d } }
            """.formatted(type, speedLimit, actualSpeed, driverPoints);
        return given().contentType(ContentType.JSON).body(body)
            .when().post("/Traffic Violation")
            .then().statusCode(200)
            .extract().jsonPath();
    }

    @Test
    void speedingBetweenTenAndThirtyOverIsAFiveHundredFine() {
        JsonPath result = decide("speed", 45, 65, 2);
        org.junit.jupiter.api.Assertions.assertEquals(500, result.getInt("Fine.amount"));
        org.junit.jupiter.api.Assertions.assertEquals(3, result.getInt("Fine.points"));
    }

    @Test
    void speedingThirtyOrMoreOverIsAThousandDollarFine() {
        JsonPath result = decide("speed", 45, 120, 2);
        org.junit.jupiter.api.Assertions.assertEquals(1000, result.getInt("Fine.amount"));
        org.junit.jupiter.api.Assertions.assertEquals(7, result.getInt("Fine.points"));
        org.junit.jupiter.api.Assertions.assertEquals("No", result.getString("'Should the driver be suspended?'"));
    }

    @Test
    void parkingIsAHundredDollarFine() {
        JsonPath result = decide("parking", 0, 0, 0);
        org.junit.jupiter.api.Assertions.assertEquals(100, result.getInt("Fine.amount"));
        org.junit.jupiter.api.Assertions.assertEquals(1, result.getInt("Fine.points"));
    }

    @Test
    void drivingUnderTheInfluenceIsAThousandDollarFine() {
        JsonPath result = decide("driving under the influence", 0, 0, 0);
        org.junit.jupiter.api.Assertions.assertEquals(1000, result.getInt("Fine.amount"));
        org.junit.jupiter.api.Assertions.assertEquals(5, result.getInt("Fine.points"));
    }

    @Test
    void aDriverReachingTwentyPointsIsSuspended() {
        JsonPath result = decide("speed", 45, 120, 15);
        org.junit.jupiter.api.Assertions.assertEquals("Yes", result.getString("'Should the driver be suspended?'"));
    }

    @Test
    void aDriverReachingExactlyTwentyPointsIsSuspendedAndOneBelowIsNot() {
        org.junit.jupiter.api.Assertions.assertEquals("Yes", decide("speed", 45, 120, 13).getString("'Should the driver be suspended?'"));
        org.junit.jupiter.api.Assertions.assertEquals("No", decide("speed", 45, 120, 12).getString("'Should the driver be suspended?'"));
    }

    @Test
    void theModelIsAlsoPublishedInTheOpenApiDocument() {
        given().when().get("/docs/openapi.json").then().statusCode(200).body("paths.keySet()", hasItem("/Traffic Violation"));
    }
}
