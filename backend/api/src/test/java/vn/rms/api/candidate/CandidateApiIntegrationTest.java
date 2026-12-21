package vn.rms.api.candidate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.AuthenticatedSession;
import vn.rms.core.identity.SessionAuthContext;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
class CandidateApiIntegrationTest {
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

    private UUID candidateId;
    private UUID companyId;
    private UUID jobId;
    private UUID skillId;
    private SessionAuthContext session;

    @BeforeEach
    void seed() {
        candidateId = UUID.randomUUID();
        companyId = UUID.randomUUID();
        jobId = UUID.randomUUID();
        skillId = UUID.randomUUID();
        session = new SessionAuthContext(
                new AuthenticatedSession(UUID.randomUUID(), candidateId, "candidate@example.test", "Ứng viên",
                        "ACTIVE", List.of("CANDIDATE", "RECRUITER"), Instant.now().plusSeconds(3600),
                        Instant.now(), null), "csrf-test");

        jdbc.update("""
                INSERT INTO user_account (id, email, password_hash, full_name, status, email_verified_at)
                VALUES (?, ?, '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', ?, 'ACTIVE', now())
                """, candidateId, "candidate-" + candidateId + "@example.test", "Ứng viên");
        jdbc.update("INSERT INTO user_role (user_id, role) VALUES (?, 'CANDIDATE'), (?, 'RECRUITER')", candidateId, candidateId);
        jdbc.update("INSERT INTO candidate_profile (user_id) VALUES (?)", candidateId);
        jdbc.update("INSERT INTO skill (id, name, category, active) VALUES (?, ?, 'Backend', TRUE)", skillId, "Java-" + skillId);
        jdbc.update("""
                INSERT INTO company (id, name, tax_code, address, approval_status, created_by)
                VALUES (?, 'RMS Example', ?, 'HCMC', 'APPROVED', ?)
                """, companyId, "TAX-" + companyId, candidateId);
        jdbc.update("""
                INSERT INTO company_membership (company_id, user_id, role, active)
                VALUES (?, ?, 'OWNER', TRUE)
                """, companyId, candidateId);
        jdbc.update("""
                INSERT INTO job_post (id, company_id, created_by, title, description, location, headcount,
                    job_type, workplace_mode, deadline, status, published_at)
                VALUES (?, ?, ?, 'Java Engineer', 'Build backend services', 'HCMC', 1,
                    'FULL_TIME', 'HYBRID', now() + interval '7 days', 'PUBLISHED', now())
                """, jobId, companyId, candidateId);
    }

    @Test
    void getsAndPatchesCandidateProfileWithVersionAndOutbox() throws Exception {
        mockMvc.perform(get("/api/candidate/profile").requestAttr(
                        SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString();
                    assertThat(body).contains("\"name\":\"Ứng viên\"", "\"skillIds\":[]", "\"version\":0");
                });

        mockMvc.perform(patch("/api/candidate/profile")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session)
                        .contentType("application/json")
                        .content("""
                                {"version":0,"name":"  Ứng viên mới  ","phone":"+84123456789","skillIds":["%s"]}
                                """.formatted(skillId)))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString();
                    assertThat(body).contains("\"name\":\"Ứng viên mới\"", "\"phone\":\"+84123456789\"",
                            "\"skillIds\":[\"" + skillId + "\"]", "\"version\":1");
                });
        assertThat(jdbc.queryForObject("SELECT full_name FROM user_account WHERE id = ?", String.class, candidateId))
                .isEqualTo("Ứng viên mới");
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM outbox_event
                WHERE event_type = 'candidate.profile_updated' AND aggregate_id = ?
                """, Integer.class, candidateId)).isEqualTo(1);
    }

    @Test
    void savedJobPutAndDeleteAreIdempotentAndReturnPagedAvailability() throws Exception {
        mockMvc.perform(put("/api/saved-jobs/{jobId}", jobId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isNoContent());
        mockMvc.perform(put("/api/saved-jobs/{jobId}", jobId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/saved-jobs?page=1&pageSize=10")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isOk())
                .andExpect(result -> {
                    String body = result.getResponse().getContentAsString();
                    assertThat(body).contains(jobId.toString(), "Java Engineer", "\"available\":true",
                            "\"acceptingApplications\":true", "\"total\":1");
                });
        mockMvc.perform(delete("/api/saved-jobs/{jobId}", jobId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/saved-jobs/{jobId}", jobId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isNoContent());
        assertThat(jdbc.queryForObject("SELECT count(*) FROM saved_job WHERE candidate_id = ?", Integer.class, candidateId))
                .isZero();
        assertThat(jdbc.queryForObject("""
                SELECT count(*) FROM outbox_event
                WHERE event_type IN ('saved_job.created', 'saved_job.deleted') AND aggregate_id = ?
                """, Integer.class, candidateId)).isEqualTo(2);
    }

    @Test
    void rejectsStaleProfileVersionAndUnknownFieldsWithoutChangingRows() throws Exception {
        mockMvc.perform(patch("/api/candidate/profile")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session)
                        .contentType("application/json")
                        .content("{\"version\":1,\"headline\":\"stale\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(patch("/api/candidate/profile")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session)
                        .contentType("application/json")
                        .content("{\"version\":0,\"adminOnly\":true}"))
                .andExpect(status().isBadRequest());
        assertThat(jdbc.queryForObject("SELECT version FROM candidate_profile WHERE user_id = ?", Integer.class, candidateId))
                .isZero();
    }
}
