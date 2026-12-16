package com.eduflow;

import io.restassured.RestAssured;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/** Points RestAssured to the port of the embedded server started for the current test context. */
public class RestAssuredPortExtension implements BeforeEachCallback {
    @Override
    public void beforeEach(ExtensionContext context) {
        RestAssured.port = Integer.parseInt(SpringExtension.getApplicationContext(context).getEnvironment()
                .getRequiredProperty("local.server.port"));
    }
}
