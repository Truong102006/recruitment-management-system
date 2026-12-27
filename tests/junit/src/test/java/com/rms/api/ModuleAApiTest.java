package com.rms.api;

import com.rms.support.RmsApiClient;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Module A: live HTTP API")
class ModuleAApiTest {
    @BeforeAll
    static void requireLiveApi() {
        Assumptions.assumeTrue(RmsApiClient.isLiveApiEnabled(), "Enable with -Drms.api.enabled=true");
    }

    @Test
    @DisplayName("Login session returns CSRF token through session envelope")
    void loginAndReadSession() throws Exception {
        String password = System.getenv("SEED_DEMO_PASSWORD");
        assertNotNull(password, "Set SEED_DEMO_PASSWORD for the isolated local fixture");
        RmsApiClient client = new RmsApiClient();
        var login = client.postJson("/auth/login", Map.of("email", "candidate.demo@example.test", "password", password));
        assertEquals(200, login.statusCode(), login.body());
        var loginData = client.parseJson(login.body()).path("data");
        assertEquals("candidate.demo@example.test", loginData.path("email").asText());
        var session = client.get("/auth/session");
        assertEquals(200, session.statusCode(), session.body());
        var data = client.parseJson(session.body()).path("data");
        assertEquals("candidate.demo@example.test", data.path("email").asText());
        assertFalse(data.path("csrfToken").asText().isBlank(), "session.data.csrfToken is required");
    }

    @Test
    @DisplayName("Wrong credentials are rejected")
    void wrongPassword() throws Exception {
        var response = new RmsApiClient().postJson("/auth/login", Map.of("email", "candidate.demo@example.test", "password", "wrong-password"));
        assertEquals(401, response.statusCode(), response.body());
    }

    @Test
    @DisplayName("Registration accepts 8 characters and rejects 7 characters or 73 UTF-8 bytes")
    void registrationPasswordBoundaries() throws Exception {
        RmsApiClient client = new RmsApiClient();
        String prefix = "module-a-junit-" + UUID.randomUUID();
        var tooShort = client.postJson("/auth/register", Map.of(
                "email", prefix + "-short@example.test", "fullName", "QA User", "role", "CANDIDATE", "password", "Abc1234"));
        assertEquals(400, tooShort.statusCode(), tooShort.body());
        var tooLong = client.postJson("/auth/register", Map.of(
                "email", prefix + "-long@example.test", "fullName", "QA User", "role", "CANDIDATE", "password", "a".repeat(73)));
        assertEquals(400, tooLong.statusCode(), tooLong.body());
        var valid = client.postJson("/auth/register", Map.of(
                "email", prefix + "-valid@example.test", "fullName", "QA User", "role", "CANDIDATE", "password", "Abc12345"));
        assertEquals(201, valid.statusCode(), valid.body());
        var duplicate = client.postJson("/auth/register", Map.of(
                "email", prefix + "-valid@example.test", "fullName", "QA User", "role", "CANDIDATE", "password", "Abc12345"));
        assertEquals(202, duplicate.statusCode(), duplicate.body());
        assertFalse(client.parseJson(duplicate.body()).path("data").has("id"));
    }

    @Test
    @DisplayName("Guest cannot access company membership")
    void guestCannotReadMemberships() throws Exception {
        var response = new RmsApiClient().get("/companies");
        assertEquals(401, response.statusCode(), response.body());
    }

    @Test
    @DisplayName("Public job search returns data envelope")
    void publicSearch() throws Exception {
        var response = new RmsApiClient().get("/jobs");
        assertEquals(200, response.statusCode(), response.body());
        assertTrue(new RmsApiClient().parseJson(response.body()).path("data").isArray());
    }
}
