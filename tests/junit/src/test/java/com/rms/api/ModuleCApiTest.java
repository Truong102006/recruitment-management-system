package com.rms.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rms.support.RmsApiClient;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ModuleCApiTest {
    private static final String API = System.getProperty("rms.api.baseUrl", "http://127.0.0.1:3000/api");
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static String password;

    @BeforeAll
    static void liveOnly() {
        Assumptions.assumeTrue(RmsApiClient.isLiveApiEnabled());
        password = System.getProperty("rms.api.password", System.getenv("SEED_DEMO_PASSWORD"));
        assertTrue(password != null && !password.isBlank(), "Set SEED_DEMO_PASSWORD for the local demo API");
    }

    @Test
    @DisplayName("UC08 / UC03 — Confirm, reject overlapping slot, check join window and cancel")
    void interviewLifecycle() throws Exception {
        var recruiter = new Session("recruiter");
        var candidate = new Session("candidate");
        var interviewer = new Session("interviewer");
        var outsider = new Session("outsider");
        var application = findApplication(candidate);
        String id = application.path("applicationId").asText();
        Instant start = Instant.now().plusSeconds(360);

        for (long minutes : List.of(14L, 121L)) {
            assertEquals("VALIDATION_FAILED", recruiter.expect(
                    proposeResponse(recruiter, id, interviewer.id, start, minutes), 400).path("code").asText());
        }
        assertEquals("VALIDATION_FAILED", recruiter.expect(
                proposeResponse(recruiter, id, interviewer.id, Instant.now().minusSeconds(1), 30), 400)
                .path("code").asText());

        String confirmedId = null;
        String overlappingId = null;
        try {
            JsonNode first = propose(recruiter, id, interviewer.id, start);
            confirmedId = first.path("id").asText();
            assertEquals("PROPOSED", first.path("status").asText());
            assertEquals(409, candidate.write(path(confirmedId) + "/join", Map.of(), null).statusCode());
            JsonNode accepted = respond(candidate, confirmedId, first.path("version").asInt(), 200);
            assertEquals("PROPOSED", accepted.path("status").asText());
            JsonNode confirmed = respond(interviewer, confirmedId, accepted.path("version").asInt(), 200);
            assertEquals("CONFIRMED", confirmed.path("status").asText());

            JsonNode overlap = propose(recruiter, id, interviewer.id, start.plusSeconds(60));
            overlappingId = overlap.path("id").asText();
            JsonNode pending = respond(candidate, overlappingId, overlap.path("version").asInt(), 200);
            JsonNode rejection = respond(interviewer, overlappingId, pending.path("version").asInt(), 409);
            assertEquals("TIME_CONFLICT", rejection.path("code").asText());
            JsonNode unchanged = interviewer.data(path(overlappingId));
            assertEquals("PROPOSED", unchanged.path("status").asText());
            for (JsonNode person : unchanged.path("participants")) {
                if (interviewer.id.equals(person.path("userId").asText())) {
                    assertEquals("PENDING", person.path("response").asText());
                }
            }

            JsonNode grant = candidate.expect(candidate.write(path(confirmedId) + "/join", Map.of(), null), 200);
            assertFalse(grant.path("token").asText().isBlank());
            assertFalse(grant.path("roomConfig").path("roomName").asText().isBlank());
            int ttl = grant.path("ttlSeconds").asInt();
            assertTrue(ttl >= 1 && ttl <= 300);
            assertEquals(403, outsider.write(path(confirmedId) + "/join", Map.of(), null).statusCode());

            cancel(recruiter, overlappingId);
            overlappingId = null;
            cancel(recruiter, confirmedId);
            confirmedId = null;
            assertEquals("SHORTLISTED", candidate.data("/applications/" + id).path("status").asText());
            assertConcurrentConfirmation(recruiter, candidate, interviewer, id, start.plusSeconds(10800));
        } finally {
            if (overlappingId != null) cancel(recruiter, overlappingId);
            if (confirmedId != null) cancel(recruiter, confirmedId);
        }
    }

    private static void assertConcurrentConfirmation(
            Session recruiter, Session candidate, Session interviewer, String app, Instant start) throws Exception {
        var first = propose(recruiter, app, interviewer.id, start);
        String firstId = first.path("id").asText();
        String secondId = null;
        var pool = Executors.newFixedThreadPool(2);
        try {
            var second = propose(recruiter, app, interviewer.id, start);
            secondId = second.path("id").asText();
            String other = secondId;
            int firstVersion = respond(candidate, firstId, first.path("version").asInt(), 200).path("version").asInt();
            int secondVersion = respond(candidate, other, second.path("version").asInt(), 200).path("version").asInt();
            var gate = new CountDownLatch(1);
            var firstWrite = pool.submit(() -> {
                gate.await();
                return interviewer.write(path(firstId) + "/respond",
                        Map.of("interviewVersion", firstVersion, "response", "ACCEPTED"), null);
            });
            var secondWrite = pool.submit(() -> {
                gate.await();
                return interviewer.write(path(other) + "/respond",
                        Map.of("interviewVersion", secondVersion, "response", "ACCEPTED"), null);
            });
            gate.countDown();
            var a = firstWrite.get(15, TimeUnit.SECONDS);
            var b = secondWrite.get(15, TimeUnit.SECONDS);
            var success = a.statusCode() == 200 ? a : b;
            var conflict = a.statusCode() == 200 ? b : a;
            assertEquals("CONFIRMED", interviewer.expect(success, 200).path("status").asText());
            assertEquals("TIME_CONFLICT", interviewer.expect(conflict, 409).path("code").asText());
        } finally {
            pool.shutdownNow();
            if (secondId != null) cancel(recruiter, secondId);
            cancel(recruiter, firstId);
        }
    }

    private static JsonNode findApplication(Session candidate) throws Exception {
        String configured = System.getProperty("rms.moduleC.applicationId", System.getenv("RMS_MODULE_C_APPLICATION_ID"));
        if (configured != null && !configured.isBlank()) return candidate.data("/applications/" + configured);
        for (JsonNode row : candidate.data("/applications?pageSize=100")) {
            if ("SHORTLISTED".equals(row.path("status").asText())) return row;
        }
        return fail("Prepare a SHORTLISTED application for candidate.demo@example.test in the demo company");
    }

    private static JsonNode propose(Session recruiter, String app, String interviewer, Instant start) throws Exception {
        return recruiter.expect(proposeResponse(recruiter, app, interviewer, start, 30), 201);
    }

    private static HttpResponse<String> proposeResponse(
            Session recruiter, String app, String interviewer, Instant start, long minutes) throws Exception {
        return recruiter.write("/applications/" + app + "/interviews", Map.of(
                "startAt", start.toString(), "endAt", start.plusSeconds(minutes * 60).toString(),
                "interviewerIds", List.of(interviewer)), UUID.randomUUID().toString());
    }

    private static JsonNode respond(Session session, String interview, int version, int status) throws Exception {
        return session.expect(session.write(path(interview) + "/respond",
                Map.of("interviewVersion", version, "response", "ACCEPTED"), null), status);
    }

    private static void cancel(Session recruiter, String interview) throws Exception {
        JsonNode state = recruiter.data(path(interview));
        if (List.of("PROPOSED", "CONFIRMED").contains(state.path("status").asText())) {
            recruiter.expect(recruiter.write(path(interview) + "/cancel",
                    Map.of("interviewVersion", state.path("version").asInt(), "reason", "Module C API fixture"), null), 200);
        }
    }

    private static String path(String id) {
        return "/interviews/" + id;
    }

    private static final class Session {
        private final RmsApiClient client = new RmsApiClient(API);
        private final String cookie;
        private final String csrf;
        private final String id;

        private Session(String role) throws Exception {
            var login = client.postJson("/auth/login", Map.of("email", role + ".demo@example.test", "password", password));
            expect(login, 200);
            cookie = login.headers().firstValue("set-cookie").orElseThrow().split(";", 2)[0];
            var session = data("/auth/session");
            csrf = session.path("csrfToken").asText();
            id = session.path("userId").asText();
            assertFalse(csrf.isBlank());
            assertFalse(id.isBlank());
        }

        private JsonNode data(String path) throws Exception {
            return expect(client.get(path), 200);
        }

        // The shared client owns login and session reads. Writes require headers its API does not expose.
        private HttpResponse<String> write(String path, Object body, String key) throws Exception {
            var request = HttpRequest.newBuilder(URI.create(API + path))
                    .timeout(Duration.ofSeconds(10))
                    .header("Origin", "http://127.0.0.1:5173")
                    .header("Cookie", cookie)
                    .header("X-CSRF-Token", csrf)
                    .header("Content-Type", "application/json");
            if (key != null) request.header("Idempotency-Key", key);
            return HTTP.send(request.POST(HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(body))).build(),
                    HttpResponse.BodyHandlers.ofString());
        }

        private JsonNode expect(HttpResponse<String> response, int status) throws Exception {
            assertEquals(status, response.statusCode(), () -> {
                try {
                    return client.parseJson(response.body()).path("code").asText();
                } catch (Exception ignored) {
                    return "Non-JSON response";
                }
            });
            JsonNode body = client.parseJson(response.body());
            return body.has("data") ? body.path("data") : body;
        }
    }
}
