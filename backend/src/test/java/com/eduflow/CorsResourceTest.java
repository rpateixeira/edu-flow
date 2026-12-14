package com.eduflow;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.QuarkusTestProfile;
import io.quarkus.test.junit.TestProfile;
import io.restassured.http.ContentType;
import java.util.Map;
import org.junit.jupiter.api.Test;

@QuarkusTest
@TestProfile(CorsResourceTest.LanProfile.class)
class CorsResourceTest {
    private static final String LAN_ORIGIN = "http://192.168.15.4:4200";

    public static class LanProfile implements QuarkusTestProfile {
        @Override
        public Map<String, String> getConfigOverrides() {
            return Map.of("EDUFLOW_LAN_ORIGIN", LAN_ORIGIN);
        }
    }

    @Test
    void allowsLanPreflightForDailyRecords() {
        given().header("Origin", LAN_ORIGIN)
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "content-type")
                .options("/api/v1/daily-class-records")
                .then().statusCode(200)
                .header("Access-Control-Allow-Origin", equalTo(LAN_ORIGIN))
                .header("Access-Control-Allow-Methods", containsString("POST"))
                .header("Access-Control-Allow-Headers", containsString("content-type"));
    }

    @Test
    void allowsLanPostToReachRequestValidationInsteadOfRejectingCors() {
        given().header("Origin", LAN_ORIGIN)
                .contentType(ContentType.JSON).body(Map.of())
                .post("/api/v1/daily-class-records")
                .then().statusCode(400)
                .header("Access-Control-Allow-Origin", equalTo(LAN_ORIGIN))
                .body("code", equalTo("validation_error"));
    }

    @Test
    void preservesLocalhostAccessAndRejectsUnconfiguredOrigins() {
        for (String origin : new String[] { "http://localhost:4200", "http://127.0.0.1:4200" }) {
            given().header("Origin", origin).get("/api/v1/school-units")
                    .then().statusCode(200).header("Access-Control-Allow-Origin", equalTo(origin));
        }
        given().header("Origin", "http://untrusted.example:4200")
                .contentType(ContentType.JSON).body(Map.of())
                .post("/api/v1/daily-class-records")
                .then().statusCode(403);
    }
}
