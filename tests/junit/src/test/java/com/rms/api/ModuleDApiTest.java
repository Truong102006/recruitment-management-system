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
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Phân hệ D — HTTP API trên PostgreSQL")
class ModuleDApiTest {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String BASE = System.getProperty("rms.api.baseUrl", "http://127.0.0.1:3000/api").replaceAll("/$", "");
    private static final HttpClient MUTATIONS = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private static Session recruiter;
    private static Session interviewer;
    private static Session candidate;
    private static Session outsider;
    private static Session admin;

    @BeforeAll
    static void connect() throws Exception {
        Assumptions.assumeTrue(RmsApiClient.isLiveApiEnabled());
        recruiter = login("recruiter");
        interviewer = login("interviewer");
        candidate = login("candidate");
        outsider = login("outsider");
        admin = login("admin");
    }

    @Test
    @DisplayName("UC13 — lý do ABSENT và cửa sổ NO_SHOW")
    void noShowChecksAttendanceAndTime() throws Exception {
        for (String key : new String[]{"EARLY_NO_SHOW_ID", "NO_SHOW_ID"}) {
            String path = "/interviews/" + fixture(key);
            var context = recruiter.get(path + "/evaluation-context", 200);
            for (JsonNode participant : context.path("participants")) {
                if (!"CANDIDATE".equals(participant.path("participantRole").asText())) continue;
                String userId = participant.path("userId").asText();
                int version = participant.path("version").asInt();
                recruiter.write("PATCH", path + "/attendance",
                        Map.of("participantId", userId, "attendance", "ABSENT", "version", version), null, 400);
                recruiter.write("PATCH", path + "/attendance",
                        Map.of("participantId", userId, "attendance", "ABSENT", "version", version,
                                "reason", "Ứng viên vắng mặt"), null, 200);
            }
            int expected = key.equals("NO_SHOW_ID") ? 200 : 409;
            var result = recruiter.write("POST", path + "/no-show",
                    Map.of("version", context.path("version").asInt(), "reason", "Ứng viên vắng mặt"), null, expected);
            if (expected == 200) {
                assertEquals("NO_SHOW", result.path("status").asText());
                assertEquals("INTERVIEW_SCHEDULED", result.path("applicationStatus").asText());
            }
        }
    }

    @Test
    @DisplayName("UC13/09 — chấm phiếu, COMPLETED, HIRED, retry và bảo mật DTO")
    void completesAndPublishesHired() throws Exception {
        String interview = "/interviews/" + fixture("INTERVIEW_ID");
        String application = "/applications/" + fixture("APPLICATION_ID");
        var details = recruiter.get(interview + "/evaluation-context", 200);
        assertEquals(404, candidate.api().get(interview + "/evaluation-context").statusCode());
        assertEquals(404, outsider.api().get(interview + "/evaluation-context").statusCode());
        for (JsonNode participant : details.path("participants")) {
            Map<String, Object> attendance = Map.of("participantId", participant.path("userId").asText(),
                    "attendance", "ATTENDED", "version", participant.path("version").asInt());
            recruiter.write("PATCH", interview + "/attendance", attendance, null, 200);
        }
        int version = details.path("version").asInt();
        recruiter.write("POST", interview + "/complete", Map.of("version", version), null, 409);
        var invalidScore = Map.of("technicalScore", 6, "communicationScore", 1, "fitScore", 5,
                "recommendation", "HIRE", "note", "secret-scorecard-fixture");
        interviewer.write("PUT", interview + "/evaluation", invalidScore, null, 400);
        var scores = Map.of("technicalScore", 5, "communicationScore", 1, "fitScore", 5,
                "recommendation", "HIRE", "note", "secret-scorecard-fixture");
        interviewer.write("PUT", interview + "/evaluation", scores, null, 200);
        assertEquals(1, recruiter.get(application + "/evaluations", 200).size());
        assertEquals(404, candidate.api().get(application + "/evaluations").statusCode());
        var complete = recruiter.write("POST", interview + "/complete", Map.of("version", version), null, 200);
        assertEquals("COMPLETED", complete.path("status").asText());
        assertEquals("INTERVIEWED", complete.path("applicationStatus").asText());
        interviewer.write("PUT", interview + "/evaluation", scores, null, 409);
        recruiter.write("PUT", interview + "/evaluation", scores, null, 403);

        var before = recruiter.get(application + "?companyId=" + fixture("COMPANY_ID"), 200);
        var input = Map.of("result", "HIRED", "publicMessage", "Kết quả tuyển dụng API D",
                "version", before.path("version").asInt());
        var preview = recruiter.write("POST", application + "/result/preview", input, null, 200);
        assertEquals(input.get("publicMessage"), preview.path("publicMessage").asText());
        assertEquals("INTERVIEWED", candidate.get(application, 200).path("status").asText());
        String key = UUID.randomUUID().toString();
        var result = recruiter.write("POST", application + "/result", input, key, 200);
        assertEquals("HIRED", result.path("status").asText());
        assertEquals(result, recruiter.write("POST", application + "/result", input, key, 200));
        var publicApplication = candidate.get(application, 200);
        assertEquals(input.get("publicMessage"), publicApplication.path("resultMessage").asText());
        assertCandidateSafe(publicApplication);
        assertCandidateSafe(candidate.get(application + "/history", 200));
    }

    @Test
    @DisplayName("UC09 — HIRED sớm, REJECTED bắt buộc lý do riêng tư")
    void rejectsWithInternalReason() throws Exception {
        String application = "/applications/" + fixture("REJECTION_ID");
        int version = recruiter.get(application + "?companyId=" + fixture("COMPANY_ID"), 200).path("version").asInt();
        String message = "Kết quả ứng tuyển đã được công bố.";
        recruiter.write("POST", application + "/result",
                Map.of("version", version, "result", "HIRED", "publicMessage", message), UUID.randomUUID().toString(), 409);
        recruiter.write("POST", application + "/result",
                Map.of("version", version, "result", "REJECTED", "publicMessage", message), UUID.randomUUID().toString(), 400);
        var result = recruiter.write("POST", application + "/result",
                Map.of("version", version, "result", "REJECTED", "publicMessage", message,
                        "internalReason", "secret-rejection-fixture"), UUID.randomUUID().toString(), 200);
        assertEquals("REJECTED", result.path("status").asText());
        assertEquals(message, candidate.get(application, 200).path("resultMessage").asText());
        assertCandidateSafe(candidate.get(application + "/history", 200));
    }

    @Test
    @DisplayName("UC15 — quyền sở hữu, unreadCount và readAt idempotent")
    void readsOnlyOwnedNotification() throws Exception {
        String id = fixture("NOTIFICATION_ID");
        String path = "/notifications/" + id + "/read";
        outsider.write("PATCH", path, null, null, 404);
        var before = candidate.get("/notifications", 200);
        int unreadBefore = before.path("meta").path("unreadCount").asInt();
        assertTrue(unreadBefore > 0);
        assertTrue(notification(before, id).path("readAt").isNull());
        candidate.write("PATCH", path, null, null, 200);
        var after = candidate.get("/notifications", 200);
        String readAt = notification(after, id).path("readAt").asText();
        assertFalse(readAt.isBlank());
        assertEquals(unreadBefore - 1, after.path("meta").path("unreadCount").asInt());
        candidate.write("PATCH", path, null, null, 200);
        assertEquals(readAt, notification(candidate.get("/notifications", 200), id).path("readAt").asText());
    }

    @Test
    @DisplayName("UC16 — cohort distinct, tỷ lệ null, biên ngày và quyền")
    void cohortAndScope() throws Exception {
        String range = "from=2020-01-01T00:00:00Z&to=2020-02-01T00:00:00Z";
        String stats = "/statistics?" + range + "&companyId=" + fixture("COMPANY_ID");
        var report = recruiter.get(stats + "&jobId=" + fixture("COHORT_JOB_ID"), 200);
        assertEquals(1, report.path("denominator").asInt());
        for (JsonNode stage : report.path("stages")) {
            if (stage.path("status").asText().equals("INTERVIEW_SCHEDULED")) {
                assertEquals(1, stage.path("count").asInt());
                assertEquals(100.0, stage.path("rate").asDouble());
            }
        }
        assertEquals(404, outsider.api().get(stats).statusCode());
        assertEquals(403, candidate.api().get(stats).statusCode());
        var empty = admin.get("/statistics?from=2019-01-01T00:00:00Z&to=2019-02-01T00:00:00Z", 200);
        assertEquals(0, empty.path("denominator").asInt());
        for (JsonNode stage : empty.path("stages")) assertTrue(stage.path("rate").isNull());
        assertEquals(200, admin.api().get("/statistics?from=2020-01-01T00:00:00Z&to=2021-01-01T00:00:00Z").statusCode());
        assertEquals(400, admin.api().get("/statistics?from=2020-01-01T00:00:00Z&to=2021-01-02T00:00:00Z").statusCode());
    }

    private static JsonNode notification(JsonNode page, String id) {
        for (JsonNode notification : page.path("data")) {
            if (notification.path("id").asText().equals(id)) return notification;
        }
        return fail("Fixture notification is missing from the page");
    }

    private static void assertCandidateSafe(JsonNode response) {
        String json = response.toString();
        for (String privateField : new String[]{"technicalScore", "communicationScore", "fitScore",
                "recommendation", "internalReason", "internalNote", "secret-scorecard-fixture", "secret-rejection-fixture"}) {
            assertFalse(json.contains(privateField), "Candidate received " + privateField);
        }
    }

    private static String fixture(String key) {
        String value = System.getenv("RMS_D_" + key);
        assertNotNull(value, "Set RMS_D_" + key + " from the local Module D fixture");
        return value;
    }

    private static Session login(String role) throws Exception {
        var api = new RmsApiClient(BASE);
        String password = System.getenv("SEED_DEMO_PASSWORD");
        assertNotNull(password, "Set SEED_DEMO_PASSWORD for the seeded local user");
        var response = api.postJson("/auth/login", Map.of("email", role + ".demo@example.test", "password", password));
        assertEquals(200, response.statusCode(), "Login failed for " + role);
        var session = api.get("/auth/session");
        assertEquals(200, session.statusCode(), "Could not read session for " + role);
        String csrf = api.parseJson(session.body()).path("data").path("csrfToken").asText();
        assertFalse(csrf.isBlank(), "Session did not return a CSRF token");
        String cookie = response.headers().allValues("set-cookie").stream()
                .map(header -> header.split(";", 2)[0])
                .filter(header -> header.startsWith("recruitment_session=") || header.startsWith("__Host-recruitment_session="))
                .findFirst().orElseThrow();
        return new Session(api, cookie, csrf);
    }

    private record Session(RmsApiClient api, String cookie, String csrf) {
        JsonNode get(String path, int expected) throws Exception {
            var response = api.get(path);
            assertEquals(expected, response.statusCode(), response.body());
            return unwrap(api.parseJson(response.body()));
        }

        JsonNode write(String method, String path, Object payload, String key, int expected) throws Exception {
            var builder = HttpRequest.newBuilder(URI.create(BASE + path))
                    .timeout(Duration.ofSeconds(10)).header("Origin", "http://127.0.0.1:5173")
                    .header("Cookie", cookie).header("X-CSRF-Token", csrf);
            if (key != null) builder.header("Idempotency-Key", key);
            if (payload != null) builder.header("Content-Type", "application/json");
            var body = payload == null ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(JSON.writeValueAsString(payload));
            var response = MUTATIONS.send(builder.method(method, body).build(), java.net.http.HttpResponse.BodyHandlers.ofString());
            assertEquals(expected, response.statusCode(), response.body());
            return unwrap(api.parseJson(response.body()));
        }

        private JsonNode unwrap(JsonNode response) {
            return response.has("meta") || !response.has("data") ? response : response.path("data");
        }
    }
}
