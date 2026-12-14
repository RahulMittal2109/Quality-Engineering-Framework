package com.framework.tests.api;

import com.framework.api.requestbuilder.RequestBuilder;
import com.framework.api.services.ConfigAPI;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class ConfigAPITest {
    private final ConfigAPI configAPI = new ConfigAPI();

    @Test(description = "Verify public feature-flag configuration is available and correctly typed.")
    public void publicConfigReturnsFeatureFlags() {
        Response response = configAPI.getPublicConfig();

        Assert.assertEquals(response.statusCode(), 200, "Config endpoint should return HTTP 200.");
        Object showExploreLinks = response.jsonPath().get("showExploreLinks");
        Assert.assertTrue(showExploreLinks instanceof Boolean,
                "showExploreLinks should be returned as a boolean feature flag.");
    }

    @Test(description = "Verify an unmapped config route returns not found instead of a config success response.")
    public void unknownConfigRouteReturnsNotFound() {
        Response response = given()
                .spec(RequestBuilder.spec())
                .when()
                .get("/config/not-a-route");

        Assert.assertEquals(response.statusCode(), 404,
                "An unmapped config route should return HTTP 404.");
    }
}
