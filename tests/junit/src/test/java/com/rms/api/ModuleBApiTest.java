package com.rms.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rms.support.RmsApiClient;
import org.junit.jupiter.api.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Live REST API integration suite for Module B (UC02, UC06, UC07, UC12, UC14).
 * Uses RmsApiClient.isLiveApiEnabled() gate and fetches csrfToken from GET /api/auth/session
 * (since POST /api/auth/login does not return csrfToken — CR-B-NEW-05).
 *
 * Run offline (skipped safely):
 *   mvn -f tests/junit/pom.xml test
 * Run against live API:
 *   mvn -f tests/junit/pom.xml test -Drms.api.enabled=true -Drms.api.baseUrl=http://127.0.0.1:3000/api -Drms.api.password=DemoPassword123!
 */
@DisplayName("Lab 3 — Module B Live API Integration Tests (UC02/UC06/UC07/UC12/UC14)")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ModuleBApiTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final String ORIGIN = "http://127.0.0.1:5173";
    private static final byte[] VALID_PDF = (
            "%PDF-1.4\n" +
            "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n" +
            "2 0 obj\n<< /Type /Pages /Kids [] /Count 0 >>\nendobj\n" +
            "trailer\n<< /Root 1 0 R >>\n%%EOF\n"
    ).getBytes(StandardCharsets.ISO_8859_1);
    private static final byte[] ENCRYPTED_PDF = (
            "%PDF-1.7\n1 0 obj\n<< /Encrypt 2 0 R >>\nendobj\n%%EOF\n"
    ).getBytes(StandardCharsets.ISO_8859_1);
    private static final String LONG_DESC =
            "Automated Module B integration verification vacancy for SE113 Group 4. " +
            "Tests CV warehouse, application submission, CV change workflow, review edges, withdraw, and saved jobs.";

    private String baseUrl;
    private String password;
    private LiveSession candidate;
    private LiveSession recruiter;
    private LiveSession owner;
    private LiveSession outsider;

    private String companyId;
    private String outsiderCompanyId;
    private String jobForWorkflowId;
    private int jobForWorkflowVersion;
    private String jobForWithdrawId;
    private int jobForWithdrawVersion;
    private String cv1Id;
    private String cv2Id;
    private String cv3Id;
    private String cvUnusedId;
    private String applicationId;
    private int applicationVersion;
    private String withdrawAppId;
    private int withdrawAppVersion;
    private String pendingRejectRequestId;
    private String originalCandidateName;

    private final List<String> cleanupCvIds = new ArrayList<>();

    static final class LiveSession {
        private final String baseUrl;
        private final HttpClient client;
        private String csrfToken;

        LiveSession(String baseUrl) {
            this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
            this.client = HttpClient.newBuilder()
                    .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
        }

        void login(String email, String password) throws IOException, InterruptedException {
            HttpResponse<String> loginRes = postJson("/auth/login", Map.of("email", email, "password", password), null);
            for (int attempt = 0; loginRes.statusCode() == 429 && attempt < 4; attempt++) {
                RmsApiClient.sleepRetryAfter(loginRes.body());
                loginRes = postJson("/auth/login", Map.of("email", email, "password", password), null);
            }
            assertEquals(200, loginRes.statusCode(), "Login failed for " + email + ": " + loginRes.body());
            HttpResponse<String> sessionRes = get("/auth/session");
            assertEquals(200, sessionRes.statusCode(), "Session check failed: " + sessionRes.body());
            JsonNode data = unwrap(sessionRes.body());
            assertTrue(data.hasNonNull("csrfToken"), "Expected csrfToken in GET /auth/session");
            this.csrfToken = data.get("csrfToken").asText();
        }

        HttpResponse<String> get(String path) throws IOException, InterruptedException {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(path.startsWith("http") ? path : baseUrl + path))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();
            return client.send(req, HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<byte[]> getBytes(String urlOrPath) throws IOException, InterruptedException {
            String target = urlOrPath.startsWith("http")
                    ? urlOrPath
                    : (urlOrPath.startsWith("/api/") ? baseUrl.replaceFirst("/api$", "") + urlOrPath : baseUrl + urlOrPath);
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(target))
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();
            return client.send(req, HttpResponse.BodyHandlers.ofByteArray());
        }

        HttpResponse<String> postJson(String path, Object payload, String idempotencyKey)
                throws IOException, InterruptedException {
            return sendJson("POST", path, payload, idempotencyKey);
        }

        HttpResponse<String> patchJson(String path, Object payload) throws IOException, InterruptedException {
            return sendJson("PATCH", path, payload, null);
        }

        HttpResponse<String> putEmpty(String path) throws IOException, InterruptedException {
            HttpRequest.Builder b = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(15))
                    .header("Origin", ORIGIN);
            if (csrfToken != null) b.header("X-CSRF-Token", csrfToken);
            return client.send(b.PUT(HttpRequest.BodyPublishers.noBody()).build(), HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<String> delete(String path) throws IOException, InterruptedException {
            HttpRequest.Builder b = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(15))
                    .header("Origin", ORIGIN);
            if (csrfToken != null) b.header("X-CSRF-Token", csrfToken);
            return client.send(b.DELETE().build(), HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<String> putBytes(String path, String contentType, byte[] data)
                throws IOException, InterruptedException {
            HttpRequest.Builder b = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(15))
                    .header("Origin", ORIGIN)
                    .header("Content-Type", contentType);
            if (csrfToken != null) b.header("X-CSRF-Token", csrfToken);
            return client.send(b.PUT(HttpRequest.BodyPublishers.ofByteArray(data)).build(),
                    HttpResponse.BodyHandlers.ofString());
        }

        HttpResponse<String> postMultipartFile(String path, String filename, String contentType, byte[] content)
                throws IOException, InterruptedException {
            String boundary = "----RmsJUnitBoundary" + UUID.randomUUID().toString().replace("-", "");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            out.write(("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8));
            out.write(("Content-Disposition: form-data; name=\"file\"; filename=\"" + filename + "\"\r\n")
                    .getBytes(StandardCharsets.UTF_8));
            out.write(("Content-Type: " + contentType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
            out.write(content);
            out.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
            HttpRequest.Builder b = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(20))
                    .header("Origin", ORIGIN)
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary);
            if (csrfToken != null) b.header("X-CSRF-Token", csrfToken);
            return client.send(b.POST(HttpRequest.BodyPublishers.ofByteArray(out.toByteArray())).build(),
                    HttpResponse.BodyHandlers.ofString());
        }

        private HttpResponse<String> sendJson(String method, String path, Object payload, String idempotencyKey)
                throws IOException, InterruptedException {
            String json = MAPPER.writeValueAsString(payload);
            HttpRequest.Builder b = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + path))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .header("Origin", ORIGIN);
            if (csrfToken != null) b.header("X-CSRF-Token", csrfToken);
            if (idempotencyKey != null) b.header("Idempotency-Key", idempotencyKey);
            return client.send(
                    b.method(method, HttpRequest.BodyPublishers.ofString(json)).build(),
                    HttpResponse.BodyHandlers.ofString());
        }
    }

    private static JsonNode unwrap(String body) throws IOException {
        if (body == null || body.isBlank()) return MAPPER.nullNode();
        JsonNode node = MAPPER.readTree(body);
        if (node.isObject() && node.size() == 1 && node.has("data")) {
            return node.get("data");
        }
        return node;
    }

    private String[] createAndPublishJob(LiveSession session, String compId, String title)
            throws IOException, InterruptedException {
        String deadline = Instant.now().plus(45, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS).toString();
        Map<String, Object> draft = new LinkedHashMap<>();
        draft.put("companyId", compId);
        draft.put("title", title);
        draft.put("description", LONG_DESC);
        draft.put("location", "Ho Chi Minh City");
        draft.put("headcount", 2);
        draft.put("jobType", "FULL_TIME");
        draft.put("workplaceMode", "HYBRID");
        draft.put("deadline", deadline);
        HttpResponse<String> created = session.postJson("/jobs", draft, null);
        assertEquals(201, created.statusCode(), "Create job failed: " + created.body());
        JsonNode cNode = unwrap(created.body());
        String id = cNode.get("id").asText();
        int version = cNode.get("version").asInt();
        HttpResponse<String> pub = session.postJson("/jobs/" + id + "/publish", Map.of("version", version), null);
        assertEquals(200, pub.statusCode(), "Publish job failed: " + pub.body());
        JsonNode pNode = unwrap(pub.body());
        return new String[]{id, String.valueOf(pNode.get("version").asInt())};
    }

    private String uploadValidCv(LiveSession session, String filename) throws IOException, InterruptedException {
        HttpResponse<String> res = session.postMultipartFile("/candidate/cvs", filename, "application/pdf", VALID_PDF);
        assertEquals(201, res.statusCode(), "CV upload failed: " + res.body());
        JsonNode node = unwrap(res.body());
        assertEquals("READY", node.get("status").asText());
        return node.get("id").asText();
    }

    @BeforeAll
    void setUp() throws IOException, InterruptedException {
        Assumptions.assumeTrue(
                RmsApiClient.isLiveApiEnabled(),
                "Live API tests disabled. Pass -Drms.api.enabled=true to execute ModuleBApiTest."
        );
        this.baseUrl = System.getProperty("rms.api.baseUrl", "http://127.0.0.1:3000/api");
        this.password = System.getProperty("rms.api.password", "DemoPassword123!");

        this.candidate = new LiveSession(baseUrl);
        this.recruiter = new LiveSession(baseUrl);
        this.owner = new LiveSession(baseUrl);
        this.outsider = new LiveSession(baseUrl);

        candidate.login("candidate.demo@example.test", password);
        recruiter.login("recruiter.demo@example.test", password);
        owner.login("owner.demo@example.test", password);
        outsider.login("outsider.demo@example.test", password);

        JsonNode ownerCompanies = unwrap(owner.get("/companies").body());
        assertTrue(ownerCompanies.isArray() && ownerCompanies.size() > 0, "Owner must have a demo company");
        this.companyId = ownerCompanies.get(0).get("company").get("id").asText();

        JsonNode outsiderCompanies = unwrap(outsider.get("/companies").body());
        this.outsiderCompanyId = outsiderCompanies.get(0).get("company").get("id").asText();

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String[] j1 = createAndPublishJob(owner, companyId, "JUnit ModB Workflow " + suffix);
        this.jobForWorkflowId = j1[0];
        this.jobForWorkflowVersion = Integer.parseInt(j1[1]);

        String[] j2 = createAndPublishJob(owner, companyId, "JUnit ModB Withdraw " + suffix);
        this.jobForWithdrawId = j2[0];
        this.jobForWithdrawVersion = Integer.parseInt(j2[1]);
    }

    @AfterAll
    void tearDown() {
        if (!RmsApiClient.isLiveApiEnabled() || owner == null) return;
        for (String cvId : cleanupCvIds) {
            try {
                candidate.delete("/candidate/cvs/" + cvId);
            } catch (Exception ignored) {
                // Referenced CVs cannot be deleted (expected BR06 behavior)
            }
        }
        try {
            if (jobForWorkflowId != null) {
                owner.postJson("/jobs/" + jobForWorkflowId + "/close",
                        Map.of("version", jobForWorkflowVersion, "reason", "JUnit test cleanup"), null);
            }
            if (jobForWithdrawId != null) {
                owner.postJson("/jobs/" + jobForWithdrawId + "/close",
                        Map.of("version", jobForWithdrawVersion, "reason", "JUnit test cleanup"), null);
            }
            if (originalCandidateName != null) {
                JsonNode current = unwrap(candidate.get("/candidate/profile").body());
                candidate.patchJson("/candidate/profile",
                        Map.of("version", current.get("version").asInt(), "name", originalCandidateName));
            }
        } catch (Exception ignored) {
            // Best-effort cleanup
        }
    }

    @Test
    @Order(1)
    @DisplayName("API-B01 (UC06): Upload valid CV, reject invalid/empty/encrypted PDF, verify 3-step canonical API & download")
    void api01_cvWarehouseLifecycle() throws IOException, InterruptedException {
        // Invalid extension/MIME/0-byte/bad-magic -> 415
        assertEquals(415, candidate.postMultipartFile("/candidate/cvs", "bad.docx",
                "application/pdf", VALID_PDF).statusCode());
        assertEquals(415, candidate.postMultipartFile("/candidate/cvs", "empty.pdf",
                "application/pdf", new byte[0]).statusCode());
        assertEquals(415, candidate.postMultipartFile("/candidate/cvs", "fake.pdf",
                "application/pdf", "not a pdf".getBytes(StandardCharsets.UTF_8)).statusCode());
        // Encrypted PDF -> 422 (and delete rejected record so quota stays clean)
        HttpResponse<String> encRes = candidate.postMultipartFile("/candidate/cvs", "enc.pdf",
                "application/pdf", ENCRYPTED_PDF);
        assertEquals(422, encRes.statusCode(), "Expected 422 for encrypted PDF: " + encRes.body());
        JsonNode listAfterEnc = unwrap(candidate.get("/candidate/cvs").body());
        for (JsonNode item : listAfterEnc) {
            if ("REJECTED".equals(item.get("status").asText()) && "enc.pdf".equals(item.get("fileName").asText())) {
                candidate.delete("/candidate/cvs/" + item.get("id").asText());
            }
        }

        // Valid multipart uploads
        this.cv1Id = uploadValidCv(candidate, "cv_v1.pdf");
        this.cv2Id = uploadValidCv(candidate, "cv_v2.pdf");
        this.cv3Id = uploadValidCv(candidate, "cv_v3.pdf");

        // Canonical 3-step initiate -> content -> complete
        HttpResponse<String> initRes = candidate.postJson("/cv/uploads", Map.of("originalName", "canonical.pdf"), null);
        assertEquals(201, initRes.statusCode(), initRes.body());
        JsonNode init = unwrap(initRes.body());
        this.cvUnusedId = init.get("cvId").asText();
        String attemptId = init.get("attemptId").asText();
        cleanupCvIds.add(cvUnusedId);

        HttpResponse<String> putRes = candidate.putBytes(
                "/cv/" + cvUnusedId + "/content?attemptId=" + attemptId, "application/pdf", VALID_PDF);
        assertEquals(200, putRes.statusCode(), putRes.body());

        HttpResponse<String> compRes = candidate.postJson("/cv/" + cvUnusedId + "/complete", Map.of(), null);
        assertEquals(200, compRes.statusCode(), compRes.body());
        assertEquals("READY", unwrap(compRes.body()).get("status").asText());

        // Signed download for owner returns actual PDF bytes
        HttpResponse<String> dlMeta = candidate.get("/cv/" + cv1Id + "/download");
        assertEquals(200, dlMeta.statusCode(), dlMeta.body());
        String signedUrl = unwrap(dlMeta.body()).get("url").asText();
        HttpResponse<byte[]> dlBytes = candidate.getBytes(signedUrl);
        assertEquals(200, dlBytes.statusCode());
        assertTrue(new String(dlBytes.body(), StandardCharsets.ISO_8859_1).startsWith("%PDF-"));

        // Unreferenced CV can be soft-deleted
        assertEquals(204, candidate.delete("/cv/" + cvUnusedId).statusCode());
    }

    @Test
    @Order(2)
    @DisplayName("API-B02 (UC02/UC12): Apply to job, preserve snapshot on profile edit, block duplicate & self-apply (BR05)")
    void api02_applySnapshotDuplicateAndSelfApply() throws IOException, InterruptedException {
        JsonNode profile = unwrap(candidate.get("/candidate/profile").body());
        this.originalCandidateName = profile.get("name").asText();
        int profileVersion = profile.get("version").asInt();

        String idemKey = "junit-apply-" + UUID.randomUUID();
        HttpResponse<String> applyRes = candidate.postJson(
                "/jobs/" + jobForWorkflowId + "/applications",
                Map.of("cvId", cv1Id, "coverLetter", "Applying from JUnit live test"),
                idemKey);
        assertEquals(201, applyRes.statusCode(), applyRes.body());
        JsonNode app = unwrap(applyRes.body());
        this.applicationId = app.get("applicationId").asText();
        this.applicationVersion = app.get("version").asInt();
        assertEquals("SUBMITTED", app.get("status").asText());
        assertEquals(originalCandidateName, app.get("candidateSnapshot").get("name").asText());

        // Duplicate submit with DIFFERENT idempotency key -> 409
        HttpResponse<String> dupRes = candidate.postJson(
                "/jobs/" + jobForWorkflowId + "/applications",
                Map.of("cvId", cv1Id),
                "junit-apply-dup-" + UUID.randomUUID());
        assertEquals(409, dupRes.statusCode(), dupRes.body());

        // Update profile -> submitted snapshot must stay unchanged (UC12)
        HttpResponse<String> patchRes = candidate.patchJson("/candidate/profile",
                Map.of("version", profileVersion, "name", "Updated Snapshot Check"));
        assertEquals(200, patchRes.statusCode(), patchRes.body());
        JsonNode reloaded = unwrap(candidate.get("/applications/" + applicationId).body());
        assertEquals(originalCandidateName, reloaded.get("candidateSnapshot").get("name").asText());

        // Referenced CV cannot be deleted -> 409
        assertEquals(409, candidate.delete("/candidate/cvs/" + cv1Id).statusCode());

        // Active member (owner) cannot self-apply -> 409/403 (BR05)
        String ownerCvId = uploadValidCv(owner, "owner_self.pdf");
        HttpResponse<String> selfRes = owner.postJson(
                "/jobs/" + jobForWorkflowId + "/applications",
                Map.of("cvId", ownerCvId),
                "junit-self-" + UUID.randomUUID());
        assertTrue(selfRes.statusCode() == 409 || selfRes.statusCode() == 403,
                "Expected 403/409 for self-apply, got " + selfRes.statusCode() + ": " + selfRes.body());
        owner.delete("/candidate/cvs/" + ownerCvId);
    }

    @Test
    @Order(3)
    @DisplayName("API-B03 (UC06/UC07): Direct CV replace in SUBMITTED, block skip-to-SHORTLISTED, cross-company isolation")
    void api03_directCvReplaceAndReviewGuards() throws IOException, InterruptedException {
        // Direct replace CV in SUBMITTED
        HttpResponse<String> replaceRes = candidate.postJson(
                "/applications/" + applicationId + "/cv-change",
                Map.of("newCvId", cv2Id, "version", applicationVersion),
                "junit-cv-direct-" + UUID.randomUUID());
        assertEquals(200, replaceRes.statusCode(), replaceRes.body());
        assertEquals("direct", unwrap(replaceRes.body()).get("kind").asText());

        JsonNode updated = unwrap(candidate.get("/applications/" + applicationId).body());
        assertEquals(cv2Id, updated.get("currentCvVersionId").asText());
        this.applicationVersion = updated.get("version").asInt();

        // Outsider company cannot read application or CV
        HttpResponse<String> crossApp = outsider.get(
                "/applications/" + applicationId + "?companyId=" + outsiderCompanyId);
        assertEquals(404, crossApp.statusCode(), crossApp.body());
        HttpResponse<String> crossCv = outsider.get(
                "/cv/" + cv2Id + "/download?companyId=" + outsiderCompanyId);
        assertEquals(404, crossCv.statusCode(), crossCv.body());

        // Recruiter can list with filters and download candidate CV
        HttpResponse<String> listRes = recruiter.get(
                "/applications?companyId=" + companyId + "&jobId=" + jobForWorkflowId + "&status=SUBMITTED&q=Demo");
        assertEquals(200, listRes.statusCode(), listRes.body());
        assertTrue(MAPPER.readTree(listRes.body()).get("meta").get("total").asInt() >= 1);

        HttpResponse<String> recDl = recruiter.get("/cv/" + cv2Id + "/download?companyId=" + companyId);
        assertEquals(200, recDl.statusCode(), recDl.body());

        // BR09: Forbidden jump SUBMITTED -> SHORTLISTED -> 409
        HttpResponse<String> jumpRes = recruiter.postJson(
                "/applications/" + applicationId + "/review",
                Map.of("status", "SHORTLISTED", "version", applicationVersion),
                null);
        assertEquals(409, jumpRes.statusCode(), jumpRes.body());

        // Valid transition SUBMITTED -> SCREENING
        HttpResponse<String> screenRes = recruiter.postJson(
                "/applications/" + applicationId + "/review",
                Map.of("status", "SCREENING", "version", applicationVersion),
                null);
        assertEquals(200, screenRes.statusCode(), screenRes.body());
        this.applicationVersion = unwrap(screenRes.body()).get("version").asInt();
    }

    @Test
    @Order(4)
    @DisplayName("API-B04 (UC06/BR08): Pending CV change in SCREENING — block duplicate, REJECT, re-request & APPROVE")
    void api04_screeningCvChangeWorkflow() throws IOException, InterruptedException {
        HttpResponse<String> reqRes = candidate.postJson(
                "/applications/" + applicationId + "/cv-change",
                Map.of("newCvId", cv3Id, "version", applicationVersion),
                "junit-cv-req1-" + UUID.randomUUID());
        assertEquals(200, reqRes.statusCode(), reqRes.body());
        JsonNode reqNode = unwrap(reqRes.body());
        assertEquals("request", reqNode.get("kind").asText());
        this.pendingRejectRequestId = reqNode.get("id").asText();

        // Duplicate pending request blocked -> 409
        assertEquals(409, candidate.postJson(
                "/applications/" + applicationId + "/cv-change",
                Map.of("newCvId", cv3Id, "version", applicationVersion),
                "junit-cv-req2-" + UUID.randomUUID()).statusCode());

        // Pending endpoint returns request
        JsonNode pending = unwrap(recruiter.get(
                "/applications/" + applicationId + "/cv-change/pending?companyId=" + companyId).body());
        assertEquals(pendingRejectRequestId, pending.get("requestId").asText());
        int reqVersion = pending.get("requestVersion").asInt();

        // Recruiter REJECTs with reason
        HttpResponse<String> rejRes = recruiter.postJson(
                "/cv-change/" + pendingRejectRequestId + "/reject",
                Map.of("applicationVersion", applicationVersion, "requestVersion", reqVersion,
                        "reason", "Needs updated experience"),
                null);
        assertEquals(200, rejRes.statusCode(), rejRes.body());

        // Re-request & APPROVE
        HttpResponse<String> req2Res = candidate.postJson(
                "/applications/" + applicationId + "/cv-change",
                Map.of("newCvId", cv3Id, "version", applicationVersion),
                "junit-cv-req3-" + UUID.randomUUID());
        assertEquals(200, req2Res.statusCode(), req2Res.body());
        String approveId = unwrap(req2Res.body()).get("id").asText();

        HttpResponse<String> appRes = recruiter.postJson(
                "/cv-change/" + approveId + "/approve",
                Map.of("applicationVersion", applicationVersion, "requestVersion", 0),
                null);
        assertEquals(200, appRes.statusCode(), appRes.body());
        this.applicationVersion = unwrap(appRes.body()).get("applicationVersion").asInt();

        JsonNode afterApprove = unwrap(candidate.get("/applications/" + applicationId).body());
        assertEquals(cv3Id, afterApprove.get("currentCvVersionId").asText());

        // Transition SCREENING -> SHORTLISTED succeeds; CV change then blocked -> 409
        HttpResponse<String> slRes = recruiter.postJson(
                "/applications/" + applicationId + "/review",
                Map.of("status", "SHORTLISTED", "version", applicationVersion),
                null);
        assertEquals(200, slRes.statusCode(), slRes.body());
        this.applicationVersion = unwrap(slRes.body()).get("version").asInt();

        assertEquals(409, candidate.postJson(
                "/applications/" + applicationId + "/cv-change",
                Map.of("newCvId", cv2Id, "version", applicationVersion),
                "junit-cv-sl-" + UUID.randomUUID()).statusCode());
    }

    @Test
    @Order(5)
    @DisplayName("API-B05 (UC07/UC14): Withdraw application & idempotent Saved Jobs PUT/DELETE")
    void api05_withdrawAndSavedJobs() throws IOException, InterruptedException {
        HttpResponse<String> applyRes = candidate.postJson(
                "/jobs/" + jobForWithdrawId + "/applications",
                Map.of("cvId", cv1Id),
                "junit-withdraw-apply-" + UUID.randomUUID());
        assertEquals(201, applyRes.statusCode(), applyRes.body());
        JsonNode app = unwrap(applyRes.body());
        this.withdrawAppId = app.get("applicationId").asText();
        this.withdrawAppVersion = app.get("version").asInt();

        HttpResponse<String> wRes = candidate.postJson(
                "/applications/" + withdrawAppId + "/withdraw",
                Map.of("version", withdrawAppVersion),
                null);
        assertEquals(200, wRes.statusCode(), wRes.body());
        assertEquals("WITHDRAWN", unwrap(wRes.body()).get("status").asText());

        // Saved Jobs idempotent PUT/PUT/GET/DELETE/DELETE
        assertEquals(204, candidate.putEmpty("/saved-jobs/" + jobForWorkflowId).statusCode());
        assertEquals(204, candidate.putEmpty("/saved-jobs/" + jobForWorkflowId).statusCode());
        HttpResponse<String> saved = candidate.get("/saved-jobs?page=1&pageSize=100");
        assertEquals(200, saved.statusCode());
        boolean found = false;
        for (JsonNode item : MAPPER.readTree(saved.body()).get("data")) {
            if (jobForWorkflowId.equals(item.get("jobId").asText())) found = true;
        }
        assertTrue(found, "Expected saved job in GET /saved-jobs");

        assertEquals(204, candidate.delete("/saved-jobs/" + jobForWorkflowId).statusCode());
        assertEquals(204, candidate.delete("/saved-jobs/" + jobForWorkflowId).statusCode());
    }
}
