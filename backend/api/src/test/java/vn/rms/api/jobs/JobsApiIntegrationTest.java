package vn.rms.api.jobs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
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
class JobsApiIntegrationTest {
    private static final String CSRF_SECRET = "test_csrf_secret_key_32_bytes_long";
    private static final UUID OWNER = UUID.fromString("10000000-0000-4000-8000-000000000001");
    private static final UUID RECRUITER = UUID.fromString("10000000-0000-4000-8000-000000000002");
    private static final UUID INTERVIEWER = UUID.fromString("10000000-0000-4000-8000-000000000003");
    private static final UUID OTHER_OWNER = UUID.fromString("10000000-0000-4000-8000-000000000004");
    private static final UUID COMPANY = UUID.fromString("20000000-0000-4000-8000-000000000001");
    private static final UUID OTHER_COMPANY = UUID.fromString("20000000-0000-4000-8000-000000000002");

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
    private JdbcTemplate jdbcTemplate;

    private TestSession ownerSession;
    private TestSession interviewerSession;

    @BeforeEach
    void seed() {
        jdbcTemplate.update("DELETE FROM job_skill");
        jdbcTemplate.update("DELETE FROM job_post");
        jdbcTemplate.update("DELETE FROM company_membership");
        jdbcTemplate.update("DELETE FROM auth_session");
        jdbcTemplate.update("DELETE FROM outbox_event");
        jdbcTemplate.update("DELETE FROM company");
        jdbcTemplate.update("DELETE FROM user_role");
        jdbcTemplate.update("DELETE FROM skill");
        jdbcTemplate.update("DELETE FROM user_account");
        insertUser(OWNER, "jobs-owner@example.test");
        insertUser(RECRUITER, "jobs-recruiter@example.test");
        insertUser(INTERVIEWER, "jobs-interviewer@example.test");
        insertUser(OTHER_OWNER, "jobs-other-owner@example.test");
        insertCompany(COMPANY, OWNER, "RMS Company");
        insertCompany(OTHER_COMPANY, OTHER_OWNER, "Other Company");
        membership(COMPANY, OWNER, "OWNER");
        membership(COMPANY, RECRUITER, "RECRUITER");
        membership(COMPANY, INTERVIEWER, "INTERVIEWER");
        membership(OTHER_COMPANY, OTHER_OWNER, "OWNER");
        ownerSession = createSession(OWNER);
        interviewerSession = createSession(INTERVIEWER);
    }

    @Test
    void publicSearchHidesDraftExpiredAndCompanyWithoutApprovedStatusAndDetailAllowsClosedPublished() throws Exception {
        UUID publicJob = UUID.fromString("30000000-0000-4000-8000-000000000001");
        UUID draftJob = UUID.fromString("30000000-0000-4000-8000-000000000002");
        UUID closedJob = UUID.fromString("30000000-0000-4000-8000-000000000003");
        UUID expiredJob = UUID.fromString("30000000-0000-4000-8000-000000000004");
        insertJob(publicJob, COMPANY, OWNER, "PUBLISHED", Instant.now().plusSeconds(86_400), Instant.now(), null);
        insertJob(draftJob, COMPANY, OWNER, "DRAFT", Instant.now().plusSeconds(86_400), null, null);
        insertJob(closedJob, COMPANY, OWNER, "CLOSED", Instant.now().plusSeconds(86_400), Instant.now(), Instant.now());
        insertJob(expiredJob, COMPANY, OWNER, "PUBLISHED", Instant.now().minusSeconds(60), Instant.now(), null);
        jdbcTemplate.update("UPDATE company SET approval_status = 'PENDING' WHERE id = ?", OTHER_COMPANY);
        insertJob(UUID.fromString("30000000-0000-4000-8000-000000000005"), OTHER_COMPANY, OTHER_OWNER,
                "PUBLISHED", Instant.now().plusSeconds(86_400), Instant.now(), null);

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(publicJob.toString()))
                .andExpect(jsonPath("$.data[0].acceptingApplications").value(true));

        mockMvc.perform(get("/api/jobs/{id}", closedJob))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLOSED"))
                .andExpect(jsonPath("$.data.isClosed").value(true))
                .andExpect(jsonPath("$.data.acceptingApplications").value(false));
        mockMvc.perform(get("/api/jobs/{id}", draftJob)).andExpect(status().isNotFound());
    }

    @Test
    void internalCompanyReadsDenyOtherTenantAndNonRecruitingMembership() throws Exception {
        mockMvc.perform(get("/api/companies/{id}/jobs", OTHER_COMPANY)
                        .header("Authorization", "Bearer " + ownerSession.token()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/companies/{id}/jobs", COMPANY)
                        .header("Authorization", "Bearer " + interviewerSession.token()))
                .andExpect(status().isForbidden());
    }

    @Test
    void internalCompanyJobDetailAllowsMembershipAndHidesJobsFromOtherCompanies() throws Exception {
        UUID companyJob = UUID.fromString("30000000-0000-4000-8000-000000000021");
        UUID otherCompanyJob = UUID.fromString("30000000-0000-4000-8000-000000000022");
        insertJob(companyJob, COMPANY, OWNER, "DRAFT", Instant.now().plusSeconds(86_400), null, null);
        insertJob(otherCompanyJob, OTHER_COMPANY, OTHER_OWNER, "DRAFT", Instant.now().plusSeconds(86_400), null, null);

        mockMvc.perform(get("/api/companies/{id}/jobs/{jobId}", COMPANY, companyJob)
                        .header("Authorization", "Bearer " + ownerSession.token()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(companyJob.toString()))
                .andExpect(jsonPath("$.data.status").value("DRAFT"));

        mockMvc.perform(get("/api/companies/{id}/jobs/{jobId}", COMPANY, otherCompanyJob)
                        .header("Authorization", "Bearer " + ownerSession.token()))
                .andExpect(status().isNotFound());
    }

    @Test
    void publicSearchAppliesLocationSalaryCurrencyAndAnyAllSkillFilters() throws Exception {
        UUID javaSkill = UUID.fromString("40000000-0000-4000-8000-000000000001");
        UUID sqlSkill = UUID.fromString("40000000-0000-4000-8000-000000000002");
        jdbcTemplate.update("INSERT INTO skill (id, name, category, active) VALUES (?, 'Java', 'Backend', TRUE)", javaSkill);
        jdbcTemplate.update("INSERT INTO skill (id, name, category, active) VALUES (?, 'SQL', 'Data', TRUE)", sqlSkill);
        UUID hcmJob = UUID.fromString("30000000-0000-4000-8000-000000000011");
        UUID hanoiJob = UUID.fromString("30000000-0000-4000-8000-000000000012");
        insertJob(hcmJob, COMPANY, OWNER, "PUBLISHED", Instant.now().plusSeconds(86_400), Instant.now(), null);
        insertJob(hanoiJob, COMPANY, OWNER, "PUBLISHED", Instant.now().plusSeconds(86_400), Instant.now(), null);
        jdbcTemplate.update("UPDATE job_post SET location = 'Ho Chi Minh City', salary_min = 120, salary_max = 180, currency = 'USD' WHERE id = ?", hcmJob);
        jdbcTemplate.update("UPDATE job_post SET location = 'Ha Noi', salary_min = 50, salary_max = 100, currency = 'VND' WHERE id = ?", hanoiJob);
        jdbcTemplate.update("INSERT INTO job_skill (job_id, skill_id) VALUES (?, ?), (?, ?), (?, ?)",
                hcmJob, javaSkill, hcmJob, sqlSkill, hanoiJob, javaSkill);

        mockMvc.perform(get("/api/jobs")
                        .param("q", "Senior Software Engineer")
                        .param("location", "Hồ Chí Minh")
                        .param("jobType", "FULL_TIME")
                        .param("workplaceMode", "HYBRID")
                        .param("salaryMin", "150")
                        .param("salaryMax", "200")
                        .param("currency", "usd")
                        .param("skillIds", javaSkill.toString(), sqlSkill.toString())
                        .param("skillMatchMode", "ALL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.total").value(1))
                .andExpect(jsonPath("$.data[0].id").value(hcmJob.toString()));

        mockMvc.perform(get("/api/jobs")
                        .param("skillIds", javaSkill.toString(), sqlSkill.toString())
                        .param("skillMatchMode", "ANY"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.meta.total").value(2));
    }

    @Test
    void publicSearchRejectsEmptySkillIdsInsteadOfSilentlyRemovingThem() throws Exception {
        mockMvc.perform(get("/api/jobs").param("skillIds", "40000000-0000-4000-8000-000000000001,"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.skillIds").isArray());
    }

    @Test
    void jobMutationRejectsUnknownPublishAndNestedSalaryProperties() throws Exception {
        String description = "A carefully written job description that includes the responsibilities, requirements, and benefits for the successful candidate.";
        String invalidCreate = """
                {"companyId":"%s","title":"Senior Backend Engineer","description":"%s","location":"Ho Chi Minh City","headcount":3,"jobType":"FULL_TIME","workplaceMode":"HYBRID","deadline":"%s","salary":{"min":100,"max":200,"currency":"USD","unexpected":true}}
                """.formatted(COMPANY, description, Instant.now().plusSeconds(172_800));
        mockMvc.perform(post("/api/jobs")
                        .header("Authorization", "Bearer " + ownerSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", ownerSession.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidCreate))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists());
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM job_post", Integer.class)).isZero();

        UUID draftJob = UUID.fromString("30000000-0000-4000-8000-000000000031");
        insertJob(draftJob, COMPANY, OWNER, "DRAFT", Instant.now().plusSeconds(86_400), null, null);
        mockMvc.perform(post("/api/jobs/{id}/publish", draftJob)
                        .header("Authorization", "Bearer " + ownerSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", ownerSession.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\":0,\"unexpected\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.unexpected").isArray());
        assertThat(jdbcTemplate.queryForObject("SELECT status FROM job_post WHERE id = ?", String.class, draftJob))
                .isEqualTo("DRAFT");
        assertThat(jdbcTemplate.queryForObject("SELECT version FROM job_post WHERE id = ?", Integer.class, draftJob))
                .isZero();
    }

    @Test
    void companyCanCreateUpdatePublishAndCloseJobWithVersionAndTransactionalOutbox() throws Exception {
        String deadline = Instant.now().plusSeconds(172_800).toString();
        String description = "A carefully written job description that includes the responsibilities, requirements, and benefits for the successful candidate.";
        String createBody = """
                {"companyId":"%s","title":"Senior Backend Engineer","description":"%s","location":"Ho Chi Minh City","headcount":3,"jobType":"FULL_TIME","workplaceMode":"HYBRID","deadline":"%s"}
                """.formatted(COMPANY, description, deadline);

        String createdBody = mockMvc.perform(post("/api/jobs")
                        .header("Authorization", "Bearer " + ownerSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", ownerSession.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andExpect(jsonPath("$.data.version").value(0))
                .andReturn().getResponse().getContentAsString();
        UUID jobId = UUID.fromString(createdBody.replaceAll("(?s).*\"id\":\"([^\"]+)\".*", "$1"));

        mockMvc.perform(patch("/api/jobs/{id}", jobId)
                        .header("Authorization", "Bearer " + ownerSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", ownerSession.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\":0,\"title\":\"Senior Backend Engineer II\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.version").value(1));

        mockMvc.perform(post("/api/jobs/{id}/publish", jobId)
                        .header("Authorization", "Bearer " + ownerSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", ownerSession.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.data.version").value(2));

        mockMvc.perform(post("/api/jobs/{id}/close", jobId)
                        .header("Authorization", "Bearer " + ownerSession.token())
                        .header("Origin", "http://127.0.0.1:5173")
                        .header("X-CSRF-Token", ownerSession.csrfToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"version\":2,\"reason\":\"Position filled\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLOSED"))
                .andExpect(jsonPath("$.data.version").value(3));

        assertThat(jdbcTemplate.queryForObject("SELECT version FROM job_post WHERE id = ?", Integer.class, jobId)).isEqualTo(3);
        assertThat(jdbcTemplate.queryForList("SELECT event_type FROM outbox_event WHERE aggregate_id = ? ORDER BY created_at", String.class, jobId))
                .containsExactly("job.published", "job.closed");
    }

    private void insertUser(UUID id, String email) {
        jdbcTemplate.update("INSERT INTO user_account (id, email, password_hash, full_name, status, email_verified_at) "
                + "VALUES (?, ?, 'unused-hash', 'Test User', 'ACTIVE', now())", id, email);
        jdbcTemplate.update("INSERT INTO user_role (user_id, role) VALUES (?, 'RECRUITER')", id);
    }

    private void insertCompany(UUID id, UUID ownerId, String name) {
        jdbcTemplate.update("INSERT INTO company (id, name, tax_code, address, approval_status, created_by) "
                + "VALUES (?, ?, ?, 'Test address', 'APPROVED', ?)", id, name, "TAX-" + id, ownerId);
    }

    private void membership(UUID companyId, UUID userId, String role) {
        jdbcTemplate.update("INSERT INTO company_membership (company_id, user_id, role, active) VALUES (?, ?, ?, TRUE)",
                companyId, userId, role);
    }

    private void insertJob(UUID id, UUID companyId, UUID creator, String status, Instant deadline,
            Instant publishedAt, Instant closedAt) {
        String title = "Senior Software Engineer";
        String description = "A published position with enough content for public listing and integration fixture validation.";
        jdbcTemplate.update("INSERT INTO job_post (id, company_id, created_by, title, description, location, headcount, "
                        + "job_type, workplace_mode, deadline, status, published_at, closed_at, close_reason, version) "
                        + "VALUES (?, ?, ?, ?, ?, 'Ha Noi', 2, 'FULL_TIME', 'HYBRID', ?, ?, ?, ?, ?, 0)",
                id, companyId, creator, title, description, java.sql.Timestamp.from(deadline), status,
                publishedAt == null ? null : java.sql.Timestamp.from(publishedAt),
                closedAt == null ? null : java.sql.Timestamp.from(closedAt),
                closedAt == null ? null : "Closed for test");
    }

    private TestSession createSession(UUID userId) {
        UUID sessionId = UUID.randomUUID();
        String token = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
        String csrf = SessionTokenRules.csrfToken(sessionId.toString(), CSRF_SECRET);
        jdbcTemplate.update("INSERT INTO auth_session (id, user_id, token_hash, csrf_hash, expires_at, last_seen_at) "
                        + "VALUES (?, ?, ?, ?, ?, now())", sessionId, userId, SessionTokenRules.sha256(token),
                SessionTokenRules.sha256(csrf), java.sql.Timestamp.from(Instant.now().plusSeconds(86_400)));
        return new TestSession(token, csrf);
    }

    private record TestSession(String token, String csrfToken) {
    }
}
