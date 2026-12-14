package com.framework.tests.api;

import com.framework.api.requestbuilder.RequestBuilder;
import com.framework.api.services.HealthAPI;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class HealthAPITest {
    private final HealthAPI healthAPI = new HealthAPI();

    @Test(description = "Check API and database health status.")
    public void healthEndpointReportsServiceAndDatabaseStatus() {
        Response response = healthAPI.getHealth();

        Assert.assertEquals(response.statusCode(), 200, "Health endpoint should return HTTP 200.");
        Assert.assertEquals(response.jsonPath().getString("status"), "ok",
                "Health response should report the API as available.");
        Assert.assertEquals(response.jsonPath().getString("dbStatus"), "connected",
                "Health response should report a connected database.");
        Assert.assertNotNull(response.jsonPath().getString("timestamp"),
                "Health response should include a timestamp.");
    }

    @Test(description = "Verify an unmapped health route returns not found instead of a health success response.")
    public void unknownHealthRouteReturnsNotFound() {
        Response response = given()
                .spec(RequestBuilder.spec())
                .when()
                .get("/health/not-a-route");

        Assert.assertEquals(response.statusCode(), 404,
                "An unmapped health route should return HTTP 404.");
    }
}
