package vn.rms.api.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import vn.rms.core.identity.SessionTokenRules;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureMockMvc
class ApplicationApiIntegrationTest {
    private static final String CSRF_SECRET = "test_csrf_secret_key_32_bytes_long";
    private static final UUID OWNER = id("10000000-0000-4000-8000-000000000001");
    private static final UUID RECRUITER = id("10000000-0000-4000-8000-000000000002");
    private static final UUID CANDIDATE = id("10000000-0000-4000-8000-000000000003");
    private static final UUID OTHER_CANDIDATE = id("10000000-0000-4000-8000-000000000004");
    private static final UUID COMPANY = id("20000000-0000-4000-8000-000000000001");
    private static final UUID JOB = id("30000000-0000-4000-8000-000000000001");
    private static final UUID CV1 = id("40000000-0000-4000-8000-000000000001");
    private static final UUID CV2 = id("40000000-0000-4000-8000-000000000002");
    private static final UUID CV3 = id("40000000-0000-4000-8000-000000000003");

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.enabled", () -> true);
        registry.add("CSRF_SECRET", () -> CSRF_SECRET);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    private TestSession candidateSession;
    private TestSession recruiterSession;

    @BeforeEach
    void seed() {
        jdbc.execute("TRUNCATE TABLE audit_log");
        jdbc.update("DELETE FROM notification");
        jdbc.update("DELETE FROM email_delivery");
        jdbc.update("DELETE FROM interview_reservation");
        jdbc.update("DELETE FROM evaluation");
        jdbc.update("DELETE FROM interview_participant");
        jdbc.update("DELETE FROM interview");
        jdbc.execute("TRUNCATE TABLE application_history");
        jdbc.update("DELETE FROM cv_change_request");
        jdbc.update("DELETE FROM idempotency_record");
        jdbc.update("DELETE FROM application");
        jdbc.update("DELETE FROM outbox_event");
        jdbc.update("DELETE FROM job_skill");
        jdbc.update("DELETE FROM job_post");
        jdbc.update("DELETE FROM company_membership");
        jdbc.update("DELETE FROM auth_session");
        jdbc.update("DELETE FROM company");
        jdbc.update("DELETE FROM cv_version");
        jdbc.update("DELETE FROM candidate_profile");
        jdbc.update("DELETE FROM user_role");
        jdbc.update("DELETE FROM skill");
        jdbc.update("DELETE FROM user_account");

        insertUser(OWNER, "application-owner@example.test", "RECRUITER");
        insertUser(RECRUITER, "application-recruiter@example.test", "RECRUITER");
        insertUser(CANDIDATE, "application-candidate@example.test", "CANDIDATE");
        insertUser(OTHER_CANDIDATE, "application-other@example.test", "CANDIDATE");
        insertCompany();
        membership(COMPANY, OWNER, "OWNER");
        membership(COMPANY, RECRUITER, "RECRUITER");
        createProfile(CANDIDATE, "Candidate One", "candidate-phone", "Backend engineer");
        createProfile(OTHER_CANDIDATE, "Candidate Two", null, null);
        insertJob();
        insertCv(CV1, CANDIDATE, 1, "one.pdf");
        insertCv(CV2, CANDIDATE, 2, "two.pdf");
        insertCv(CV3, OTHER_CANDIDATE, 1, "other.pdf");
        candidateSession = createSession(CANDIDATE);
        recruiterSession = createSession(RECRUITER);
    }

    @Test
    void submissionWritesSnapshotHistoryOutboxAndReplaysIdempotently() throws Exception {
        String body = "{\"cvId\":\"" + CV1 + "\",\"coverLetter\":\"  Xin chào  \"}";
        String created = mockMvc.perform(post("/api/jobs/{id}/applications", JOB)
                        .header("Authorization", "Bearer " + candidateSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", candidateSession.csrfToken())
                        .header("Idempotency-Key", "submit-key-1")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.data.version").value(0))
                .andExpect(jsonPath("$.data.candidateSnapshot.name").value("Candidate One"))
                .andExpect(jsonPath("$.data.candidateSnapshot.phone").value("candidate-phone"))
                .andExpect(jsonPath("$.data.coverLetter").value("Xin chào"))
                .andReturn().getResponse().getContentAsString();
        String appId = created.replaceAll("(?s).*\\\"applicationId\\\":\\\"([^\\\"]+)\\\".*", "$1");

        mockMvc.perform(post("/api/jobs/{id}/applications", JOB)
                        .header("Authorization", "Bearer " + candidateSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", candidateSession.csrfToken())
                        .header("Idempotency-Key", "submit-key-1")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.applicationId").value(appId));

        mockMvc.perform(post("/api/jobs/{id}/applications", JOB)
                        .header("Authorization", "Bearer " + candidateSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", candidateSession.csrfToken())
                        .header("Idempotency-Key", "submit-key-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cvId\":\"" + CV1 + "\",\"coverLetter\":\"different\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("IDEMPOTENCY_CONFLICT"));

        assertThat(jdbc.queryForObject("SELECT count(*) FROM application", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM application_history WHERE event_type = 'SUBMIT'", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM outbox_event WHERE event_type = 'application.submitted'", Integer.class)).isEqualTo(1);
    }

    @Test
    void listAndReadEndpointsEnforceCandidateAndCompanyScope() throws Exception {
        UUID appOne = insertApplication(CANDIDATE, "SUBMITTED", CV1, "Candidate One", "candidate-phone", "Backend engineer");
        UUID appTwo = insertApplication(OTHER_CANDIDATE, "SCREENING", CV3, "Candidate Two", null, null);

        mockMvc.perform(get("/api/applications")
                        .header("Authorization", "Bearer " + candidateSession.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].applicationId").value(appOne.toString()));

        mockMvc.perform(get("/api/applications").param("companyId", COMPANY.toString())
                        .param("status", "SCREENING").param("q", "Candidate Two")
                        .header("Authorization", "Bearer " + recruiterSession.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].applicationId").value(appTwo.toString()))
                .andExpect(jsonPath("$.meta.total").value(1));

        mockMvc.perform(get("/api/applications/{id}", appTwo)
                        .header("Authorization", "Bearer " + candidateSession.token()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/applications/{id}", appTwo).param("companyId", COMPANY.toString())
                        .header("Authorization", "Bearer " + recruiterSession.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.applicationId").value(appTwo.toString()));
    }

    @Test
    void recruiterStatisticsCountDistinctApplicationMilestonesWithinScope() throws Exception {
        UUID applicationId = insertApplication(CANDIDATE, "SUBMITTED", CV1, "Candidate One", "candidate-phone", "Backend engineer");
        jdbc.update("""
                INSERT INTO application_history (id, application_id, candidate_id, actor_id, actor_type, event_type,
                    from_status, to_status, aggregate_version)
                VALUES (?, ?, ?, ?, 'USER', 'STATUS_CHANGE', 'SUBMITTED', 'SCREENING', 1)
                """, UUID.randomUUID(), applicationId, CANDIDATE, RECRUITER);
        mockMvc.perform(get("/api/statistics").param("companyId", COMPANY.toString())
                        .param("from", Instant.now().minusSeconds(3600).truncatedTo(java.time.temporal.ChronoUnit.MILLIS).toString())
                        .param("to", Instant.now().plusSeconds(3600).truncatedTo(java.time.temporal.ChronoUnit.MILLIS).toString())
                        .header("Authorization", "Bearer " + recruiterSession.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.denominator").value(1))
                .andExpect(jsonPath("$.data.stages[0].status").value("SCREENING"))
                .andExpect(jsonPath("$.data.stages[0].count").value(1))
                .andExpect(jsonPath("$.data.stages[0].rate").value(100));
    }

    @Test
    void joinRequiresEligibleParticipantAndOpenConfirmedRoom() throws Exception {
        UUID applicationId = insertApplication(CANDIDATE, "SUBMITTED", CV1, "Candidate One", "candidate-phone", "Backend engineer");
        UUID interviewId = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO interview (id, application_id, created_by, start_at, end_at, status,
                    room_key, expires_at, room_access_state)
                VALUES (?, ?, ?, now() - interval '1 minute', now() + interval '30 minutes', 'CONFIRMED',
                    ?, now() - interval '1 minute', 'ACTIVE')
                """, interviewId, applicationId, RECRUITER, "room-" + interviewId);
        jdbc.update("INSERT INTO interview_participant (interview_id, user_id, participant_role) VALUES (?, ?, 'CANDIDATE')",
                interviewId, CANDIDATE);
        String response = mockMvc.perform(post("/api/interviews/{id}/join", interviewId)
                        .header("Authorization", "Bearer " + candidateSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", candidateSession.csrfToken()))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.data.roomConfig.roomName").value("rms-" + interviewId))
                .andExpect(jsonPath("$.data.ttlSeconds").value(300))
                .andReturn().getResponse().getContentAsString();
        assertThat(response).contains("token");
        String token = com.jayway.jsonpath.JsonPath.read(response, "$.data.token");
        String payload = new String(java.util.Base64.getUrlDecoder().decode(token.split("\\.")[1]),
                java.nio.charset.StandardCharsets.UTF_8);
        assertThat(payload).contains("\"sub\":\"" + CANDIDATE + "\"")
                .contains("\"room\":\"rms-" + interviewId + "\"");
        String[] parts = token.split("\\.");
        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
        mac.init(new javax.crypto.spec.SecretKeySpec(
                "local_jitsi_secret_key_32_bytes_long!".getBytes(java.nio.charset.StandardCharsets.UTF_8), "HmacSHA256"));
        assertThat(parts[2]).isEqualTo(java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(
                mac.doFinal((parts[0] + "." + parts[1]).getBytes(java.nio.charset.StandardCharsets.UTF_8))));
        TestSession other = createSession(OTHER_CANDIDATE);
        mockMvc.perform(post("/api/interviews/{id}/join", interviewId)
                        .header("Authorization", "Bearer " + other.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", other.csrfToken()))
                .andExpect(status().isForbidden());
        jdbc.update("UPDATE interview SET room_access_state = 'REVOKED' WHERE id = ?", interviewId);
        mockMvc.perform(post("/api/interviews/{id}/join", interviewId)
                        .header("Authorization", "Bearer " + candidateSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", candidateSession.csrfToken()))
                .andExpect(status().isForbidden());
        jdbc.update("UPDATE interview SET room_access_state = 'ACTIVE', status = 'CANCELLED', cancelled_at = now(), cancel_reason = 'test' WHERE id = ?", interviewId);
        mockMvc.perform(post("/api/interviews/{id}/join", interviewId)
                        .header("Authorization", "Bearer " + candidateSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", candidateSession.csrfToken()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("STATE_CONFLICT"));
    }

    @Test
    void candidateAndRecruiterCanReadAssignedInterviewWithPrivateFieldsFiltered() throws Exception {
        UUID applicationId = insertApplication(CANDIDATE, "SUBMITTED", CV1, "Candidate One", "candidate-phone", "Backend engineer");
        UUID interviewId = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO interview (id, application_id, created_by, start_at, end_at, status,
                    room_key, expires_at, outcome_reason)
                VALUES (?, ?, ?, now() + interval '1 day', now() + interval '1 day 1 hour', 'PROPOSED',
                    ?, now() + interval '12 hours', 'Internal reason')
                """, interviewId, applicationId, RECRUITER, "room-" + interviewId);
        jdbc.update("""
                INSERT INTO interview_participant (interview_id, user_id, participant_role)
                VALUES (?, ?, 'CANDIDATE'), (?, ?, 'INTERVIEWER')
                """, interviewId, CANDIDATE, interviewId, RECRUITER);
        mockMvc.perform(get("/api/interviews/{id}", interviewId)
                        .header("Authorization", "Bearer " + candidateSession.token()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(interviewId.toString()))
                .andExpect(jsonPath("$.data.outcomeReason").doesNotExist())
                .andExpect(jsonPath("$.data.participants[1].email").doesNotExist());
        mockMvc.perform(get("/api/applications/{id}/interviews", applicationId)
                        .header("Authorization", "Bearer " + recruiterSession.token()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].outcomeReason").value("Internal reason"));
        mockMvc.perform(get("/api/interviews").param("status", "PROPOSED")
                        .header("Authorization", "Bearer " + candidateSession.token()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1));
        TestSession otherSession = createSession(OTHER_CANDIDATE);
        mockMvc.perform(get("/api/interviews/{id}", interviewId)
                        .header("Authorization", "Bearer " + otherSession.token()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/applications/{id}/interviews", applicationId)
                        .header("Authorization", "Bearer " + otherSession.token()))
                .andExpect(status().isNotFound());
    }

    @Test
    void recruiterProposesInterviewAndIdempotentReplayDoesNotDuplicateEvent() throws Exception {
        UUID applicationId = insertApplication(CANDIDATE, "SHORTLISTED", CV1, "Candidate One", "candidate-phone", "Backend engineer");
        jdbc.update("INSERT INTO user_role (user_id, role) VALUES (?, 'INTERVIEWER')", RECRUITER);
        String start = Instant.now().plusSeconds(86_400).truncatedTo(java.time.temporal.ChronoUnit.MILLIS).toString();
        String end = Instant.now().plusSeconds(90_000).truncatedTo(java.time.temporal.ChronoUnit.MILLIS).toString();
        String request = "{\"startAt\":\"" + start + "\",\"endAt\":\"" + end
                + "\",\"interviewerIds\":[\"" + RECRUITER + "\"]}";
        for (int attempt = 0; attempt < 2; attempt++) {
            mockMvc.perform(post("/api/applications/{id}/interviews", applicationId)
                            .header("Authorization", "Bearer " + recruiterSession.token())
                            .header("Origin", "http://127.0.0.1:5173")
                            .header("X-CSRF-Token", recruiterSession.csrfToken())
                            .header("Idempotency-Key", "interview-proposal-key")
                            .contentType(MediaType.APPLICATION_JSON).content(request))
                    .andExpect(status().isCreated()).andExpect(jsonPath("$.data.status").value("PROPOSED"));
        }
        String changedRequest = request.replace(end,
                Instant.now().plusSeconds(93_600).truncatedTo(java.time.temporal.ChronoUnit.MILLIS).toString());
        mockMvc.perform(post("/api/applications/{id}/interviews", applicationId)
                        .header("Authorization", "Bearer " + recruiterSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", recruiterSession.csrfToken())
                        .header("Idempotency-Key", "interview-proposal-key")
                        .contentType(MediaType.APPLICATION_JSON).content(changedRequest))
                .andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM interview WHERE application_id = ?", Integer.class,
                applicationId)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM outbox_event WHERE event_type = 'interview.proposed'",
                Integer.class)).isEqualTo(1);
    }

    @Test
    void simultaneousProposalRequestsWithSameKeyCreateOneInterview() throws Exception {
        UUID applicationId = insertApplication(CANDIDATE, "SHORTLISTED", CV1, "Candidate One", "candidate-phone", "Backend engineer");
        jdbc.update("INSERT INTO user_role (user_id, role) VALUES (?, 'INTERVIEWER')", RECRUITER);
        String start = Instant.now().plusSeconds(86_400).truncatedTo(java.time.temporal.ChronoUnit.MILLIS).toString();
        String end = Instant.now().plusSeconds(90_000).truncatedTo(java.time.temporal.ChronoUnit.MILLIS).toString();
        String body = "{\"startAt\":\"" + start + "\",\"endAt\":\"" + end
                + "\",\"interviewerIds\":[\"" + RECRUITER + "\"]}";
        java.util.concurrent.CountDownLatch ready = new java.util.concurrent.CountDownLatch(2);
        java.util.concurrent.CountDownLatch release = new java.util.concurrent.CountDownLatch(1);
        try (java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            java.util.concurrent.Callable<Integer> request = () -> {
                ready.countDown();
                if (!release.await(10, java.util.concurrent.TimeUnit.SECONDS)) throw new IllegalStateException("test barrier timed out");
                return mockMvc.perform(post("/api/applications/{id}/interviews", applicationId)
                                .header("Authorization", "Bearer " + recruiterSession.token())
                                .header("Origin", "http://127.0.0.1:5173")
                                .header("X-CSRF-Token", recruiterSession.csrfToken())
                                .header("Idempotency-Key", "parallel-interview-key")
                                .contentType(MediaType.APPLICATION_JSON).content(body))
                        .andReturn().getResponse().getStatus();
            };
            var first = executor.submit(request);
            var second = executor.submit(request);
            assertThat(ready.await(10, java.util.concurrent.TimeUnit.SECONDS)).isTrue();
            release.countDown();
            assertThat(java.util.List.of(first.get(20, java.util.concurrent.TimeUnit.SECONDS),
                    second.get(20, java.util.concurrent.TimeUnit.SECONDS))).containsOnly(201);
        }
        assertThat(jdbc.queryForObject("SELECT count(*) FROM interview WHERE application_id = ?", Integer.class,
                applicationId)).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM outbox_event WHERE event_type = 'interview.proposed'",
                Integer.class)).isEqualTo(1);
    }

    @Test
    void candidateCanReplaceCvBeforeScreeningThenRequestAndRecruiterCanApprove() throws Exception {
        UUID appId = insertApplication(CANDIDATE, "SUBMITTED", CV1, "Candidate One", "candidate-phone", "Backend engineer");
        mockMvc.perform(post("/api/applications/{id}/cv-change", appId)
                        .header("Authorization", "Bearer " + candidateSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", candidateSession.csrfToken())
                        .header("Idempotency-Key", "cv-key-direct")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newCvId\":\"" + CV2 + "\",\"version\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.kind").value("direct"))
                .andExpect(jsonPath("$.data.id").value(appId.toString()));
        assertThat(jdbc.queryForObject("SELECT current_cv_version_id FROM application WHERE id = ?", UUID.class, appId)).isEqualTo(CV2);

        jdbc.update("UPDATE application SET status = 'SCREENING' WHERE id = ?", appId);
        mockMvc.perform(post("/api/applications/{id}/cv-change", appId)
                        .header("Authorization", "Bearer " + candidateSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", candidateSession.csrfToken())
                        .header("Idempotency-Key", "cv-key-request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newCvId\":\"" + CV1 + "\",\"version\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.kind").value("request"));
        UUID requestId = jdbc.queryForObject("SELECT id FROM cv_change_request WHERE application_id = ?", UUID.class, appId);

        mockMvc.perform(post("/api/cv-change/{id}/approve", requestId)
                        .header("Authorization", "Bearer " + recruiterSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", recruiterSession.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"applicationVersion\":1,\"requestVersion\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.applicationVersion").value(2))
                .andExpect(jsonPath("$.data.requestVersion").value(1));
        assertThat(jdbc.queryForObject("SELECT current_cv_version_id FROM application WHERE id = ?", UUID.class, appId)).isEqualTo(CV1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM application_history WHERE application_id = ? AND event_type = 'CV_REPLACED'", Integer.class, appId)).isEqualTo(2);
    }

    @Test
    void reviewAndWithdrawAreVersionedAndWithdrawCancelsOpenInterviewInSameTransaction() throws Exception {
        UUID appId = insertApplication(CANDIDATE, "SUBMITTED", CV1, "Candidate One", "candidate-phone", "Backend engineer");
        mockMvc.perform(post("/api/applications/{id}/review", appId)
                        .header("Authorization", "Bearer " + recruiterSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", recruiterSession.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SCREENING\",\"version\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SCREENING"))
                .andExpect(jsonPath("$.data.version").value(1));

        UUID interviewId = id("50000000-0000-4000-8000-000000000001");
        Instant start = Instant.now().plusSeconds(3600);
        jdbc.update("""
                INSERT INTO interview (id, application_id, created_by, start_at, end_at, status, room_key, expires_at,
                    access_generation, room_access_state, version)
                VALUES (?, ?, ?, ?, ?, 'CONFIRMED', ?, ?, 3, 'ACTIVE', 0)
                """, interviewId, appId, RECRUITER, java.sql.Timestamp.from(start),
                java.sql.Timestamp.from(start.plusSeconds(3600)), "room-" + interviewId,
                java.sql.Timestamp.from(start.plusSeconds(7200)));
        jdbc.update("INSERT INTO interview_participant (interview_id, user_id, participant_role, response) VALUES (?, ?, 'CANDIDATE', 'ACCEPTED')",
                interviewId, CANDIDATE);
        jdbc.update("INSERT INTO interview_participant (interview_id, user_id, participant_role, response) VALUES (?, ?, 'INTERVIEWER', 'ACCEPTED')",
                interviewId, RECRUITER);
        jdbc.update("INSERT INTO interview_reservation (interview_id, user_id, start_at, end_at) VALUES (?, ?, ?, ?)",
                interviewId, CANDIDATE, java.sql.Timestamp.from(start), java.sql.Timestamp.from(start.plusSeconds(3600)));

        mockMvc.perform(post("/api/applications/{id}/withdraw", appId)
                        .header("Authorization", "Bearer " + candidateSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", candidateSession.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"version\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("WITHDRAWN"))
                .andExpect(jsonPath("$.data.version").value(2));

        assertThat(jdbc.queryForObject("SELECT status FROM interview WHERE id = ?", String.class, interviewId)).isEqualTo("CANCELLED");
        assertThat(jdbc.queryForObject("SELECT room_access_state FROM interview WHERE id = ?", String.class, interviewId)).isEqualTo("REVOKE_PENDING");
        assertThat(jdbc.queryForObject("SELECT released_at IS NOT NULL FROM interview_reservation WHERE interview_id = ?", Boolean.class, interviewId)).isTrue();
        assertThat(jdbc.queryForList("SELECT event_type FROM outbox_event WHERE aggregate_id IN (?, ?) ORDER BY event_type", String.class, appId, interviewId))
                .contains("application.withdrawn", "interview.cancelled", "interview.room_revoke_requested");
    }

    @Test
    void markInterviewedRequiresRecruiterVersionAndCompletedEvidence() throws Exception {
        UUID app = insertApplication(CANDIDATE, "INTERVIEW_SCHEDULED", CV1, "Candidate One", null, null);
        String path = "/api/applications/" + app + "/mark-interviewed";
        String body = "{\"version\":0}";
        resultRequest(candidateSession, path, body).andExpect(status().isNotFound());
        resultRequest(recruiterSession, path, body).andExpect(status().isConflict());
        UUID interview = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO interview (id, application_id, created_by, start_at, end_at, status,
                    room_key, expires_at, room_access_state, completed_at)
                VALUES (?, ?, ?, now() - interval '1 hour', now() - interval '30 minutes', 'COMPLETED',
                    ?, now() - interval '1 hour', 'REVOKED', now())
                """, interview, app, RECRUITER, "room-" + interview);
        jdbc.update("""
                INSERT INTO interview_participant (interview_id, user_id, participant_role, attendance)
                VALUES (?, ?, 'INTERVIEWER', 'ATTENDED')
                """, interview, OWNER);
        resultRequest(recruiterSession, path, body).andExpect(status().isConflict());
        jdbc.update("""
                INSERT INTO evaluation (id, interview_id, interviewer_id, technical_score,
                    communication_score, fit_score, recommendation, internal_note)
                VALUES (?, ?, ?, 5, 4, 3, 'HIRE', 'private note')
                """, UUID.randomUUID(), interview, OWNER);
        String list = "/api/applications/" + app + "/evaluations";
        mockMvc.perform(get(list).header("Authorization", "Bearer " + candidateSession.token()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get(list).header("Authorization", "Bearer " + recruiterSession.token()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].note").value("private note"));
        resultRequest(recruiterSession, path, "{\"version\":1}").andExpect(status().isConflict());
        resultRequest(recruiterSession, path, body).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("INTERVIEWED"))
                .andExpect(jsonPath("$.data.version").value(1));
        resultRequest(recruiterSession, path, body).andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM application_history WHERE application_id = ? AND to_status = 'INTERVIEWED'
                """, Integer.class, app)).isEqualTo(1);
    }

    @Test
    void resultPreviewIsReadOnlyAndPublicationIsPrivateAndIdempotent() throws Exception {
        UUID id = insertApplication(CANDIDATE, "SCREENING", CV1, "Candidate One", null, null);
        String path = "/api/applications/" + id + "/result";
        String body = """
                {"result":"REJECTED","version":0,"publicMessage":" Thank you ","internalReason":"private-only"}
                """;
        // Company scope is hidden from users without membership.
        resultRequest(candidateSession, path + "/preview", body).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
        resultRequest(candidateSession, path, body).andExpect(status().isNotFound());
        resultRequest(recruiterSession, path + "/preview", body)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.publicMessage").value("Thank you"))
                .andExpect(jsonPath("$.data.internalReason").doesNotExist());
        assertThat(jdbc.queryForObject("SELECT version FROM application WHERE id = ?", Integer.class, id)).isZero();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM outbox_event WHERE aggregate_id = ?", Integer.class, id))
                .isZero();
        for (int attempt = 0; attempt < 2; attempt++) {
            resultRequest(recruiterSession, path, body).andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.version").value(1))
                    .andExpect(jsonPath("$.data.status").value("REJECTED"))
                    .andExpect(jsonPath("$.data.resultPublishedAt").isNotEmpty())
                    .andExpect(jsonPath("$.data.internalReason").doesNotExist());
        }
        resultRequest(recruiterSession, path, body.replace("Thank you", "Changed"))
                .andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("""
                SELECT reason FROM application_history WHERE application_id = ? AND event_type = 'RESULT_PUBLISHED'
                """, String.class, id)).isEqualTo("private-only");
        assertThat(jdbc.queryForObject("""
                SELECT payload::text FROM outbox_event WHERE aggregate_id = ? AND event_type = 'application.result_published'
                """, String.class, id)).doesNotContain("private-only");
    }

    @Test
    void dialogValidatesDecisionAndVersionBeforePublishing() throws Exception {
        UUID id = insertApplication(CANDIDATE, "INTERVIEWED", CV1, "Candidate One", null, null);
        String path = "/api/applications/" + id + "/publish-result";
        String body = """
                {"result":"REJECTED","version":0,"message":"Thank you","reason":"private"}
                """;
        resultRequest(recruiterSession, path, body.replace("private", " ")).andExpect(status().isBadRequest());
        resultRequest(recruiterSession, path, body.replace("Thank you", "a".repeat(3001)))
                .andExpect(status().isBadRequest());
        resultRequest(recruiterSession, path, body.replace("REJECTED", "HIRED")).andExpect(status().isConflict());
        resultRequest(recruiterSession, path, body.replace(":0", ":1")).andExpect(status().isConflict());
        resultRequest(recruiterSession, path, body).andExpect(status().isOk());
    }

    private org.springframework.test.web.servlet.ResultActions resultRequest(
            TestSession session, String path, String body) throws Exception {
        return mockMvc.perform(post(path)
                .header("Authorization", "Bearer " + session.token())
                .header("Origin", "http://127.0.0.1:5173")
                .header("X-CSRF-Token", session.csrfToken())
                .header("Idempotency-Key", "result-retry")
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private UUID insertApplication(UUID candidateId, String status, UUID currentCv, String name,
            String phone, String headline) {
        UUID id = UUID.randomUUID();
        String snapshot = "{\"name\":\"" + name + "\",\"email\":\"" + email(candidateId)
                + "\",\"phone\":" + jsonNullable(phone) + ",\"headline\":" + jsonNullable(headline) + "}";
        jdbc.update("""
                INSERT INTO application (id, job_id, candidate_id, original_cv_version_id, current_cv_version_id,
                    candidate_snapshot, status, version)
                VALUES (?, ?, ?, ?, ?, ?::jsonb, ?, 0)
                """, id, JOB, candidateId, currentCv, currentCv, snapshot, status);
        jdbc.update("""
                INSERT INTO application_history (id, application_id, candidate_id, actor_id, actor_type, event_type,
                    from_status, to_status, old_cv_id, new_cv_id, aggregate_version)
                VALUES (?, ?, ?, ?, 'USER', 'SUBMIT', NULL, 'SUBMITTED', NULL, ?, 0)
                """, UUID.randomUUID(), id, candidateId, candidateId, currentCv);
        return id;
    }

    private void insertUser(UUID id, String email, String role) {
        jdbc.update("INSERT INTO user_account (id, email, password_hash, full_name, status, email_verified_at) "
                + "VALUES (?, ?, 'unused-hash', ?, 'ACTIVE', now())", id, email,
                id.equals(CANDIDATE) ? "Candidate One" : id.equals(OTHER_CANDIDATE) ? "Candidate Two" : "Recruiter");
        jdbc.update("INSERT INTO user_role (user_id, role) VALUES (?, ?)", id, role);
    }

    private void insertCompany() {
        jdbc.update("INSERT INTO company (id, name, tax_code, address, approval_status, created_by) "
                + "VALUES (?, 'Application Test Company', 'APP-001', 'Test address', 'APPROVED', ?)", COMPANY, OWNER);
    }

    private void membership(UUID companyId, UUID userId, String role) {
        jdbc.update("INSERT INTO company_membership (company_id, user_id, role, active) VALUES (?, ?, ?, TRUE)",
                companyId, userId, role);
    }

    private void createProfile(UUID id, String name, String phone, String headline) {
        jdbc.update("UPDATE user_account SET full_name = ? WHERE id = ?", name, id);
        jdbc.update("INSERT INTO candidate_profile (user_id, phone, headline) VALUES (?, ?, ?)", id, phone, headline);
    }

    private void insertJob() {
        Instant deadline = Instant.now().plusSeconds(86_400);
        jdbc.update("""
                INSERT INTO job_post (id, company_id, created_by, title, description, location, headcount,
                    job_type, workplace_mode, deadline, status, published_at, version)
                VALUES (?, ?, ?, 'Backend Engineer', 'A complete job description for application tests.', 'HCMC',
                    1, 'FULL_TIME', 'HYBRID', ?, 'PUBLISHED', now(), 0)
                """, JOB, COMPANY, OWNER, java.sql.Timestamp.from(deadline));
    }

    private void insertCv(UUID id, UUID candidateId, int version, String name) {
        jdbc.update("""
                INSERT INTO cv_version (id, candidate_id, version_no, original_name, object_key, size_bytes,
                    mime_type, checksum_sha256, status, upload_expires_at, ready_at, storage_version_id, version)
                VALUES (?, ?, ?, ?, ?, 20, 'application/pdf', ?, 'READY', ?, now(), 'storage-v1', 0)
                """, id, candidateId, version, name, "candidate/" + candidateId + "/" + name,
                "a".repeat(64), java.sql.Timestamp.from(Instant.now().plusSeconds(86_400)));
    }

    private TestSession createSession(UUID userId) {
        UUID sessionId = UUID.randomUUID();
        String token = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        String csrf = SessionTokenRules.csrfToken(sessionId.toString(), CSRF_SECRET);
        jdbc.update("INSERT INTO auth_session (id, user_id, token_hash, csrf_hash, expires_at, last_seen_at) "
                        + "VALUES (?, ?, ?, ?, ?, now())", sessionId, userId, SessionTokenRules.sha256(token),
                SessionTokenRules.sha256(csrf), java.sql.Timestamp.from(Instant.now().plusSeconds(86_400)));
        return new TestSession(token, csrf);
    }

    private String email(UUID id) {
        if (id.equals(CANDIDATE)) return "application-candidate@example.test";
        if (id.equals(OTHER_CANDIDATE)) return "application-other@example.test";
        return "application-recruiter@example.test";
    }

    private String jsonNullable(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    private static UUID id(String value) {
        return UUID.fromString(value);
    }

    private record TestSession(String token, String csrfToken) {
    }
}
