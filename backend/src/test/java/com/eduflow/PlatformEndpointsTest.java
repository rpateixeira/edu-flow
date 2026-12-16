package com.eduflow;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

@ApiTest
class PlatformEndpointsTest {
    @Test
    void openApiDocumentAndSwaggerUiAreAvailable() {
        given().get("/q/openapi")
                .then().statusCode(200)
                .body("paths.'/api/v1/children'", notNullValue());
        given().get("/q/swagger-ui")
                .then().statusCode(200)
                .body(containsString("swagger-ui"));
    }

    @Test
    void recordsCreatedAfterTheSeedReceiveNewIdentifiers() {
        int id = given().contentType(ContentType.JSON)
                .body(Map.of("name", "Unidade " + System.nanoTime(), "address", "Rua Nova, 10", "status", "ACTIVE"))
                .post("/api/v1/school-units")
                .then().statusCode(201)
                .header("Location", containsString("/api/v1/school-units/"))
                .extract().path("id");
        given().get("/api/v1/school-units").then().statusCode(200).body("findAll { it.id == " + id + " }.size()", equalTo(1));
    }

    @Test
    void malformedJsonIsReportedAsHttpError() {
        given().contentType(ContentType.JSON).body("{")
                .post("/api/v1/school-units")
                .then().statusCode(400)
                .body("code", equalTo("http_error"));
        given().get("/api/v1/does-not-exist")
                .then().statusCode(404)
                .body("code", equalTo("http_error"));
    }

    @Test
    void startWebSocketAcceptsConnections() throws Exception {
        WebSocket socket = HttpClient.newHttpClient().newWebSocketBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .buildAsync(URI.create("ws://localhost:" + RestAssured.port + "/start-websocket/eduflow"),
                        new WebSocket.Listener() { })
                .get(5, TimeUnit.SECONDS);
        socket.sendText("ping", true).get(5, TimeUnit.SECONDS);
        socket.sendClose(WebSocket.NORMAL_CLOSURE, "bye").get(5, TimeUnit.SECONDS);
        assertTrue(socket.isOutputClosed());
    }
}
