package com.framework.tests.api;

import com.framework.api.services.AuthAPI;
import com.framework.dataprovider.LoginDataProvider;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.util.UUID;

public class AuthAPITest {
    private final AuthAPI authAPI = new AuthAPI();

    @Test(
            dataProvider = "validUserData",
            dataProviderClass = LoginDataProvider.class,
            description = "Log in with ValidUser worksheet credentials and verify the bearer-token profile flow.")
    public void validCredentialsAuthenticateAndLoadProfile(String sheetName, int rowIndex) throws IOException {
        String[] credentials = LoginDataProvider.credentialsAt(sheetName, rowIndex);
        Response loginResponse = authAPI.login(credentials[0], credentials[1]);

        Assert.assertEquals(loginResponse.statusCode(), 200, "Valid login should return HTTP 200.");
        Assert.assertTrue(loginResponse.jsonPath().getBoolean("success"),
                "Valid login response should indicate success.");
        String token = loginResponse.jsonPath().getString("token");
        Assert.assertNotNull(token, "Successful login should return a bearer token.");
        Assert.assertFalse(token.isBlank(), "Successful login should return a non-empty bearer token.");

        Response profileResponse = authAPI.currentUser(token);
        Assert.assertEquals(profileResponse.statusCode(), 200,
                "A valid bearer token should allow access to the current-user endpoint.");
        Assert.assertTrue(profileResponse.jsonPath().getBoolean("success"),
                "Current-user response should indicate success.");
        Assert.assertTrue(profileResponse.jsonPath().getInt("user.userId") > 0,
                "Current-user response should include a valid user ID.");
    }

    @Test(
            dataProvider = "invalidUserData",
            dataProviderClass = LoginDataProvider.class,
            description = "Verify credentials from the InvalidUser worksheet are rejected.")
    public void invalidCredentialsAreRejected(String sheetName, int rowIndex) throws IOException {
        String[] credentials = LoginDataProvider.credentialsAt(sheetName, rowIndex);
        Response response = authAPI.login(credentials[0], credentials[1]);
        int statusCode = response.statusCode();

        Assert.assertTrue(statusCode >= 400 && statusCode < 500,
                "Invalid login should return a client-error HTTP status.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Invalid login response should indicate failure.");
    }

    @Test(description = "Verify protected profile access rejects requests without a bearer token.")
    public void profileRequiresAuthentication() {
        Response response = authAPI.currentUserWithoutToken();

        Assert.assertEquals(response.statusCode(), 401,
                "The current-user endpoint should reject requests without a bearer token.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Unauthenticated profile response should indicate failure.");
    }

    @Test(description = "Verify malformed registration input returns a validation error without creating an account.")
    public void invalidRegistrationInputIsRejected() {
        Response response = authAPI.register("not-an-email", "123");

        Assert.assertEquals(response.statusCode(), 400,
                "Invalid registration input should return HTTP 400.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Invalid registration response should indicate failure.");
    }

    @Test(description = "Register a unique user on an explicitly enabled local API and verify the returned token.")
    public void validRegistrationCreatesAccountOnLocalApi() {
        ApiTestGuard.requireLocalMutationTarget();
        String email = "api-test-" + UUID.randomUUID() + "@example.test";
        Response response = authAPI.register(email, "StrongTest@123");

        Assert.assertEquals(response.statusCode(), 201, "Valid registration should return HTTP 201.");
        Assert.assertTrue(response.jsonPath().getBoolean("success"),
                "Registration response should indicate success.");
        String token = response.jsonPath().getString("token");
        Assert.assertNotNull(token, "Registration response should include a bearer token.");
        Assert.assertFalse(token.isBlank(),
                "Registration response should return a bearer token.");
    }

    @Test(description = "Verify the current-user endpoint rejects an invalid bearer token.")
    public void profileRejectsInvalidToken() {
        Response response = authAPI.currentUser("invalid-token");

        Assert.assertEquals(response.statusCode(), 401,
                "The current-user endpoint should reject an invalid bearer token.");
        Assert.assertFalse(response.jsonPath().getBoolean("success"),
                "Invalid-token profile response should indicate failure.");
    }
}
