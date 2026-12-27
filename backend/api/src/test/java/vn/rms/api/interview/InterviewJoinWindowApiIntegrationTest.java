package vn.rms.api.interview;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import vn.rms.core.identity.SessionTokenRules;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureMockMvc
class InterviewJoinWindowApiIntegrationTest {
    private static final String CSRF_SECRET = "test_csrf_secret_key_32_bytes_long";
    private static final UUID OWNER = id("10000000-0000-4000-8000-000000000001");
    private static final UUID CANDIDATE = id("10000000-0000-4000-8000-000000000003");
    private static final UUID COMPANY = id("20000000-0000-4000-8000-000000000001");
    private static final UUID JOB = id("30000000-0000-4000-8000-000000000001");
    private static final UUID CV = id("40000000-0000-4000-8000-000000000001");
    private static final Instant NOW = Instant.parse("2026-12-21T12:00:00Z");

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

    @MockitoSpyBean
    private JdbcTemplate jdbc;

    private String sessionToken;
    private String csrfToken;
    private UUID applicationId;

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

        jdbc.update("INSERT INTO user_account (id, email, password_hash, full_name, status, email_verified_at) "
                + "VALUES (?, 'join-owner@example.test', 'unused-hash', 'Join Owner', 'ACTIVE', now())", OWNER);
        jdbc.update("INSERT INTO user_role (user_id, role) VALUES (?, 'RECRUITER')", OWNER);
        jdbc.update("INSERT INTO user_account (id, email, password_hash, full_name, status, email_verified_at) "
                + "VALUES (?, 'join-candidate@example.test', 'unused-hash', 'Join Candidate', 'ACTIVE', now())", CANDIDATE);
        jdbc.update("INSERT INTO user_role (user_id, role) VALUES (?, 'CANDIDATE')", CANDIDATE);
        jdbc.update("INSERT INTO company (id, name, tax_code, address, approval_status, created_by) "
                + "VALUES (?, 'Join Window Test Company', 'JOIN-001', 'Test address', 'APPROVED', ?)", COMPANY, OWNER);
        jdbc.update("INSERT INTO company_membership (company_id, user_id, role, active) VALUES (?, ?, 'OWNER', TRUE)",
                COMPANY, OWNER);
        jdbc.update("INSERT INTO candidate_profile (user_id, phone, headline) VALUES (?, 'candidate-phone', 'Backend engineer')",
                CANDIDATE);
        jdbc.update("""
                INSERT INTO job_post (id, company_id, created_by, title, description, location, headcount,
                    job_type, workplace_mode, deadline, status, published_at, version)
                VALUES (?, ?, ?, 'Backend Engineer', 'A complete job description for join window tests.', 'HCMC',
                    1, 'FULL_TIME', 'HYBRID', ?, 'PUBLISHED', now(), 0)
                """, JOB, COMPANY, OWNER, Timestamp.from(Instant.now().plusSeconds(86_400)));
        jdbc.update("""
                INSERT INTO cv_version (id, candidate_id, version_no, original_name, object_key, size_bytes,
                    mime_type, checksum_sha256, status, upload_expires_at, ready_at, storage_version_id, version)
                VALUES (?, ?, 1, 'join.pdf', ?, 20, 'application/pdf', ?, 'READY', ?, now(), 'storage-v1', 0)
                """, CV, CANDIDATE, "candidate/" + CANDIDATE + "/join.pdf", "a".repeat(64),
                Timestamp.from(Instant.now().plusSeconds(86_400)));

        applicationId = UUID.randomUUID();
        String snapshot = "{\"name\":\"Join Candidate\",\"email\":\"join-candidate@example.test\",\"phone\":\"candidate-phone\",\"headline\":\"Backend engineer\"}";
        jdbc.update("""
                INSERT INTO application (id, job_id, candidate_id, original_cv_version_id, current_cv_version_id,
                    candidate_snapshot, status, version)
                VALUES (?, ?, ?, ?, ?, ?::jsonb, 'SHORTLISTED', 0)
                """, applicationId, JOB, CANDIDATE, CV, CV, snapshot);
        jdbc.update("""
                INSERT INTO application_history (id, application_id, candidate_id, actor_id, actor_type, event_type,
                    from_status, to_status, old_cv_id, new_cv_id, aggregate_version)
                VALUES (?, ?, ?, ?, 'USER', 'SUBMIT', NULL, 'SUBMITTED', NULL, ?, 0)
                """, UUID.randomUUID(), applicationId, CANDIDATE, CANDIDATE, CV);

        UUID sessionId = UUID.randomUUID();
        sessionToken = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        csrfToken = SessionTokenRules.csrfToken(sessionId.toString(), CSRF_SECRET);
        jdbc.update("INSERT INTO auth_session (id, user_id, token_hash, csrf_hash, expires_at, last_seen_at) "
                        + "VALUES (?, ?, ?, ?, ?, now())", sessionId, CANDIDATE,
                SessionTokenRules.sha256(sessionToken), SessionTokenRules.sha256(csrfToken),
                Timestamp.from(Instant.now().plusSeconds(86_400)));

        // Only the join time source is pinned; every other JDBC call reaches the real PostgreSQL container.
        doReturn(Timestamp.from(NOW)).when(jdbc).queryForObject("SELECT clock_timestamp()", Timestamp.class);
    }

    @Test
    void bbC09RejectsJoinTooEarlyBeforeWindowOpens() throws Exception {
        Instant fifteenMinutesBeforeStart = NOW.plus(15, ChronoUnit.MINUTES);
        assertRejected(insertConfirmedInterview(fifteenMinutesBeforeStart,
                fifteenMinutesBeforeStart.plus(30, ChronoUnit.MINUTES)));

        Instant oneMillisecondBeforeWindowStart = NOW.plus(10, ChronoUnit.MINUTES).plusMillis(1);
        assertRejected(insertConfirmedInterview(oneMillisecondBeforeWindowStart,
                oneMillisecondBeforeWindowStart.plus(30, ChronoUnit.MINUTES)));
    }

    @Test
    void bbC09RejectsJoinAtExactEndPlusThirtyMinutesBoundary() throws Exception {
        Instant closingBoundary = NOW.minus(30, ChronoUnit.MINUTES);
        assertRejected(insertConfirmedInterview(closingBoundary.minus(30, ChronoUnit.MINUTES), closingBoundary));

        // Less than one whole second left cannot mint a token with TTL >= 1, so it is rejected as well.
        Instant oneMillisecondBeforeClosing = NOW.minus(30, ChronoUnit.MINUTES).plusMillis(1);
        assertRejected(insertConfirmedInterview(oneMillisecondBeforeClosing.minus(30, ChronoUnit.MINUTES),
                oneMillisecondBeforeClosing));
    }

    @Test
    void bbC08AllowsJoinAtWindowOpenAndWithOneWholeSecondLeft() throws Exception {
        Instant opensAt = NOW.plus(10, ChronoUnit.MINUTES);
        UUID opened = insertConfirmedInterview(opensAt, opensAt.plus(30, ChronoUnit.MINUTES));
        join(opened)
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.data.ttlSeconds").value(300))
                .andExpect(jsonPath("$.data.roomConfig.roomName").value("rms-" + opened))
                .andExpect(jsonPath("$.data.token").exists());

        Instant closesInOneSecond = NOW.minus(30, ChronoUnit.MINUTES).plusSeconds(1);
        UUID lastSecond = insertConfirmedInterview(closesInOneSecond.minus(30, ChronoUnit.MINUTES), closesInOneSecond);
        String body = join(lastSecond)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.ttlSeconds").value(1))
                .andExpect(jsonPath("$.data.roomConfig.roomName").value("rms-" + lastSecond))
                .andExpect(jsonPath("$.data.token").exists())
                .andReturn().getResponse().getContentAsString();
        String expectedExpiry = new java.time.format.DateTimeFormatterBuilder().appendInstant(3)
                .toFormatter().format(NOW.plusSeconds(1));
        assertThat(body).contains("\"expiresAt\":\"" + expectedExpiry + "\"");
    }

    private UUID insertConfirmedInterview(Instant start, Instant end) {
        UUID interviewId = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO interview (id, application_id, created_by, start_at, end_at, status,
                    room_key, expires_at, room_access_state)
                VALUES (?, ?, ?, ?, ?, 'CONFIRMED', ?, ?, 'ACTIVE')
                """, interviewId, applicationId, OWNER, Timestamp.from(start), Timestamp.from(end),
                "room-" + interviewId, Timestamp.from(end.plus(12, ChronoUnit.HOURS)));
        jdbc.update("INSERT INTO interview_participant (interview_id, user_id, participant_role, response) "
                + "VALUES (?, ?, 'CANDIDATE', 'ACCEPTED')", interviewId, CANDIDATE);
        return interviewId;
    }

    private ResultActions join(UUID interviewId) throws Exception {
        return mockMvc.perform(post("/api/interviews/{id}/join", interviewId)
                .header("Authorization", "Bearer " + sessionToken)
                .header("Origin", "http://127.0.0.1:5173")
                .header("X-CSRF-Token", csrfToken));
    }

    private void assertRejected(UUID interviewId) throws Exception {
        String body = join(interviewId)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("TIME_CONFLICT"))
                .andExpect(jsonPath("$.data").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        assertThat(body).doesNotContain("token").doesNotContain("roomConfig");
    }

    private static UUID id(String value) {
        return UUID.fromString(value);
    }
}
