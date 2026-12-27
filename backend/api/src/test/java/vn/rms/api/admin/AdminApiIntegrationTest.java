package vn.rms.api.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.AuthenticatedSession;
import vn.rms.core.identity.SessionAuthContext;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureMockMvc
class AdminApiIntegrationTest {
    private static final UUID ADMIN_ID = UUID.fromString("10000000-0000-4000-8000-000000000001");
    private static final UUID CANDIDATE_ID = UUID.fromString("10000000-0000-4000-8000-000000000002");
    private static final UUID SESSION_ID = UUID.fromString("10000000-0000-4000-8000-000000000003");

    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.enabled", () -> true);
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private JdbcTemplate jdbc;

    @BeforeEach
    void seedAccounts() {
        jdbc.execute("TRUNCATE TABLE audit_log");
        jdbc.update("DELETE FROM outbox_event");
        jdbc.update("DELETE FROM auth_session");
        jdbc.update("DELETE FROM auth_token");
        jdbc.update("DELETE FROM user_role");
        jdbc.update("DELETE FROM user_account");
        insertAccount(ADMIN_ID, "admin@example.test", "Admin", "ADMIN");
        insertAccount(CANDIDATE_ID, "candidate@example.test", "Candidate", "CANDIDATE");
        jdbc.update("""
                INSERT INTO auth_session (id, user_id, token_hash, csrf_hash, expires_at)
                VALUES (?, ?, ?, ?, ?)
                """, SESSION_ID, CANDIDATE_ID, "session-hash", "csrf-hash", java.sql.Timestamp.from(Instant.now().plusSeconds(3600)));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"PROPOSED", "CONFIRMED"})
    @org.springframework.transaction.annotation.Transactional
    void securityCancelReleasesReservationsAndFencesStaleUpdates(String state) throws Exception {
        UUID company = UUID.randomUUID(), job = UUID.randomUUID(), cv = UUID.randomUUID();
        UUID application = UUID.randomUUID(), interview = UUID.randomUUID();
        jdbc.update("INSERT INTO company (id,name,tax_code,address,approval_status,created_by) "
                + "VALUES (?, 'R10 Company', 'R10', 'HCMC', 'APPROVED', ?)", company, ADMIN_ID);
        jdbc.update("INSERT INTO job_post (id,company_id,created_by,status) VALUES (?,?,?,'DRAFT')",
                job, company, ADMIN_ID);
        jdbc.update("INSERT INTO candidate_profile (user_id) VALUES (?)", CANDIDATE_ID);
        jdbc.update("""
                INSERT INTO cv_version (id,candidate_id,version_no,original_name,object_key,size_bytes,
                    mime_type,checksum_sha256,status,upload_expires_at,ready_at,storage_version_id,version)
                VALUES (?,?,1,'r10.pdf','r10',20,'application/pdf',?,'READY',now()+interval '1 day',now(),'v1',0)
                """, cv, CANDIDATE_ID, "a".repeat(64));
        jdbc.update("""
                INSERT INTO application (id,job_id,candidate_id,original_cv_version_id,current_cv_version_id,
                    candidate_snapshot,status,version) VALUES (?,?,?,?,?,jsonb_build_object('name','Candidate','email','candidate@example.test','phone',NULL,'headline',NULL),'SUBMITTED',0)
                """, application, job, CANDIDATE_ID, cv, cv);
        jdbc.update("""
                INSERT INTO interview (id,application_id,created_by,start_at,end_at,status,room_key,expires_at)
                VALUES (?,?,?,now()+interval '1 day',now()+interval '25 hours',?,'r10',now()+interval '12 hours')
                """, interview, application, ADMIN_ID, state);
        jdbc.update("INSERT INTO interview_participant (interview_id,user_id,participant_role) VALUES (?,?,'CANDIDATE')",
                interview, CANDIDATE_ID);
        jdbc.update("INSERT INTO interview_reservation (interview_id,user_id,start_at,end_at) "
                + "SELECT id,?,start_at,end_at FROM interview WHERE id=?", CANDIDATE_ID, interview);
        boolean confirmed = "CONFIRMED".equals(state);
        for (int attempt = 0; attempt < 2; attempt++) {
            var result = mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                            .post("/api/admin/interviews/{id}/security-cancel", interview)
                            .header("Origin", "http://127.0.0.1:5173")
                            .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, adminContext())
                            .contentType("application/json")
                            .content("{\"version\":0,\"reason\":\"security review\"}"))
                    .andExpect(attempt == 0 ? status().isOk() : status().isConflict()).andReturn();
            if (attempt == 0) assertThat(result.getResponse().getContentAsString())
                    .contains(confirmed ? "PENDING" : "REVOKED");
        }
        assertThat(jdbc.queryForObject("SELECT room_access_state FROM interview WHERE id=? AND status='CANCELLED' AND version=1",
                String.class, interview)).isEqualTo(confirmed ? "REVOKE_PENDING" : "REVOKED");
        assertThat(jdbc.queryForObject("SELECT released_at IS NOT NULL FROM interview_reservation WHERE interview_id=?",
                Boolean.class, interview)).isTrue();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_log WHERE action='interviews.security-cancel'",
                Integer.class)).isOne();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM outbox_event WHERE aggregate_id=?",
                Integer.class, interview)).isEqualTo(confirmed ? 2 : 1);
    }

    @Test
    void adminCanLockUserAndTheSameTransactionWritesAuditAndOutbox() throws Exception {
        MvcResult response = mockMvc.perform(patch("/api/admin/users/{id}", CANDIDATE_ID)
                        .header("Origin", "http://127.0.0.1:5173")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, adminContext())
                        .contentType("application/json")
                        .content("{\"version\":0,\"reason\":\"security review\",\"status\":\"LOCKED\"}"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(response.getResponse().getContentAsString())
                .contains("\"version\":1", "\"revocationStatus\":\"PENDING\"");
        assertThat(jdbc.queryForObject("SELECT status FROM user_account WHERE id = ?", String.class, CANDIDATE_ID))
                .isEqualTo("LOCKED");
        assertThat(jdbc.queryForObject("SELECT revoked_at IS NOT NULL FROM auth_session WHERE id = ?", Boolean.class, SESSION_ID))
                .isTrue();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_log WHERE action = 'users.lock'", Integer.class))
                .isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM outbox_event WHERE event_type = 'user.locked'", Integer.class))
                .isEqualTo(1);
    }

    @Test
    void listUsersRequiresActiveVerifiedAdminAndReturnsPagedRoles() throws Exception {
        MvcResult response = mockMvc.perform(get("/api/admin/users")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, adminContext())
                        .param("page", "1")
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(response.getResponse().getContentAsString())
                .contains("\"total\":2", "\"limit\":10", "\"roles\":[\"ADMIN\"]", ADMIN_ID.toString());
    }

    @Test
    void lockingTheLastVerifiedAdminIsRejected() throws Exception {
        mockMvc.perform(patch("/api/admin/users/{id}", ADMIN_ID)
                        .header("Origin", "http://127.0.0.1:5173")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, adminContext())
                        .contentType("application/json")
                        .content("{\"version\":0,\"reason\":\"security review\",\"status\":\"LOCKED\"}"))
                .andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("SELECT status FROM user_account WHERE id = ?", String.class, ADMIN_ID))
                .isEqualTo("ACTIVE");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_log", Integer.class)).isZero();
    }

    @Test
    void nonAdminCannotReadModerationData() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, candidateContext()))
                .andExpect(status().isForbidden());
    }

    private void insertAccount(UUID id, String email, String name, String role) {
        jdbc.update("""
                INSERT INTO user_account (id, email, password_hash, full_name, status, email_verified_at)
                VALUES (?, ?, '$2a$10$test', ?, 'ACTIVE', clock_timestamp())
                """, id, email, name);
        jdbc.update("INSERT INTO user_role (user_id, role) VALUES (?, ?)", id, role);
    }

    private SessionAuthContext adminContext() {
        AuthenticatedSession session = new AuthenticatedSession(
                SESSION_ID, ADMIN_ID, "admin@example.test", "Admin", "ACTIVE", List.of("ADMIN"),
                Instant.now().plusSeconds(3600), Instant.now(), null);
        return new SessionAuthContext(session, "csrf-test");
    }

    private SessionAuthContext candidateContext() {
        AuthenticatedSession session = new AuthenticatedSession(
                SESSION_ID, CANDIDATE_ID, "candidate@example.test", "Candidate", "ACTIVE", List.of("CANDIDATE"),
                Instant.now().plusSeconds(3600), Instant.now(), null);
        return new SessionAuthContext(session, "csrf-test");
    }
}
