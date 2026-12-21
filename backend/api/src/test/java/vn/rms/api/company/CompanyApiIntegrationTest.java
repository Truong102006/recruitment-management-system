package vn.rms.api.company;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.servlet.http.Cookie;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureMockMvc
class CompanyApiIntegrationTest {
    private static final String ORIGIN = "http://127.0.0.1:5173";
    private static final String PASSWORD = "company-test-password";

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
    @Autowired private JdbcTemplate jdbcTemplate;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private ObjectMapper objectMapper;

    private UUID ownerId;
    private UUID targetId;
    private UUID outsiderId;
    private String ownerEmail;
    private String targetEmail;
    private AuthSession ownerSession;
    private AuthSession targetSession;
    private AuthSession outsiderSession;

    @BeforeEach
    void seedUsers() throws Exception {
        jdbcTemplate.update("DELETE FROM email_delivery");
        jdbcTemplate.update("DELETE FROM notification");
        jdbcTemplate.update("DELETE FROM outbox_event");
        jdbcTemplate.execute("TRUNCATE TABLE user_account CASCADE");
        ownerId = UUID.randomUUID();
        targetId = UUID.randomUUID();
        outsiderId = UUID.randomUUID();
        ownerEmail = "owner-" + ownerId + "@example.test";
        targetEmail = "target-" + targetId + "@example.test";
        insertUser(ownerId, ownerEmail, "Company Owner", "RECRUITER");
        insertUser(targetId, targetEmail, "Company Target", "CANDIDATE");
        insertUser(outsiderId, "outsider-" + outsiderId + "@example.test", "Company Outsider", "CANDIDATE");
        ownerSession = login(ownerEmail);
        targetSession = login(targetEmail);
        outsiderSession = login("outsider-" + outsiderId + "@example.test");
    }

    @Test
    void companyAndMembershipRoutesPreserveVersionsOwnershipAndOutboxBehavior() throws Exception {
        MvcResult created = mockMvc.perform(mutation(post("/api/companies"), ownerSession)
                        .contentType("application/json")
                        .content("""
                                {"name":"  Example Company  ","taxCode":" tc-100 ","address":"  100 Main Street  ",
                                 "website":" https://example.test ","description":"  Hiring team  "}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Example Company"))
                .andExpect(jsonPath("$.data.taxCode").value("TC-100"))
                .andExpect(jsonPath("$.data.approvalStatus").value("PENDING"))
                .andExpect(jsonPath("$.data.version").value(0))
                .andReturn();
        UUID companyId = UUID.fromString(json(created).get("data").get("id").asText());

        mockMvc.perform(get("/api/companies").cookie(ownerSession.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].role").value("OWNER"))
                .andExpect(jsonPath("$.data[0].company.id").value(companyId.toString()));
        mockMvc.perform(get("/api/companies/{id}", companyId).cookie(ownerSession.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Example Company"));
        mockMvc.perform(get("/api/companies/{id}/members", companyId).cookie(ownerSession.cookie()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].userId").value(ownerId.toString()))
                .andExpect(jsonPath("$.data[0].role").value("OWNER"));
        mockMvc.perform(get("/api/companies/{id}", companyId).cookie(outsiderSession.cookie()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COMPANY_NOT_FOUND"));

        mockMvc.perform(mutation(patch("/api/companies/{id}", companyId), ownerSession)
                        .contentType("application/json")
                        .content("{\"name\":\"Renamed Company\",\"website\":null,\"version\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Renamed Company"))
                .andExpect(jsonPath("$.data.website").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.data.version").value(1));

        jdbcTemplate.update("UPDATE company SET approval_status = 'REJECTED', rejection_reason = 'Needs changes' "
                + "WHERE id = ?", companyId);
        mockMvc.perform(mutation(post("/api/companies/{id}/resubmit", companyId), ownerSession)
                        .contentType("application/json").content("{\"version\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.approvalStatus").value("PENDING"))
                .andExpect(jsonPath("$.data.rejectionReason").value(org.hamcrest.Matchers.nullValue()))
                .andExpect(jsonPath("$.data.version").value(2));

        MvcResult added = mockMvc.perform(mutation(post("/api/companies/{id}/members", companyId), ownerSession)
                        .contentType("application/json")
                        .content("{\"email\":\" " + targetEmail + " \",\"role\":\"RECRUITER\","
                                + "\"permissions\":[\"INTERVIEWER\"]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.userId").value(targetId.toString()))
                .andExpect(jsonPath("$.data.role").value("RECRUITER"))
                .andExpect(jsonPath("$.data.permissions[0]").value("RECRUITER"))
                .andExpect(jsonPath("$.data.permissions[1]").value("INTERVIEWER"))
                .andExpect(jsonPath("$.data.version").value(0))
                .andReturn();
        assertThat(added.getResponse().getContentAsString()).contains("\"fullName\":\"Company Target\"");

        mockMvc.perform(mutation(post("/api/companies/{id}/members", companyId), ownerSession)
                        .contentType("application/json")
                        .content("{\"email\":\"" + targetEmail + "\",\"role\":\"INTERVIEWER\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MEMBER_ALREADY_EXISTS"));

        mockMvc.perform(mutation(patch("/api/companies/{id}/members/{userId}", companyId, targetId), ownerSession)
                        .contentType("application/json")
                        .content("{\"permissions\":[\"INTERVIEWER\"],\"version\":0,\"companyVersion\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.version").value(1));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM user_role WHERE user_id = ? AND role = 'INTERVIEWER'", Integer.class, targetId))
                .isEqualTo(1);

        mockMvc.perform(mutation(post("/api/companies/{id}/transfer-owner", companyId), ownerSession)
                        .contentType("application/json")
                        .content("{\"targetUserId\":\"" + targetId + "\",\"targetMemberVersion\":1,\"companyVersion\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.success").value(true));
        assertThat(jdbcTemplate.queryForObject("SELECT role FROM company_membership WHERE company_id = ? AND user_id = ?",
                String.class, companyId, ownerId)).isEqualTo("RECRUITER");
        assertThat(jdbcTemplate.queryForObject("SELECT role FROM company_membership WHERE company_id = ? AND user_id = ?",
                String.class, companyId, targetId)).isEqualTo("OWNER");

        mockMvc.perform(mutation(patch("/api/companies/{id}/members/{userId}", companyId, targetId), targetSession)
                        .contentType("application/json")
                        .content("{\"active\":false,\"version\":2,\"companyVersion\":5}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("LAST_OWNER_REQUIRED"));

        assertThat(jdbcTemplate.queryForObject("SELECT version FROM company WHERE id = ?", Integer.class, companyId))
                .isEqualTo(5);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM outbox_event WHERE aggregate_id = ? AND event_type = 'company.membership_changed'",
                Integer.class, companyId)).isEqualTo(4);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT count(*) FROM outbox_event WHERE aggregate_id = ? AND event_type = 'company.created'",
                Integer.class, companyId)).isEqualTo(1);
    }

    @Test
    void duplicateTaxCodeAndNonOwnerMutationAreRejectedWithoutPartialWrites() throws Exception {
        mockMvc.perform(mutation(post("/api/companies"), ownerSession)
                        .contentType("application/json")
                        .content("{\"name\":\"First Company\",\"taxCode\":\"DUP-1\","
                                + "\"address\":\"100 First Street\"}"))
                .andExpect(status().isCreated());
        UUID companyId = jdbcTemplate.queryForObject("SELECT id FROM company WHERE tax_code = 'DUP-1'", UUID.class);

        mockMvc.perform(mutation(post("/api/companies"), ownerSession)
                        .contentType("application/json")
                        .content("{\"name\":\"Second Company\",\"taxCode\":\"dup-1\","
                                + "\"address\":\"200 Second Street\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("TAX_CODE_ALREADY_EXISTS"));
        assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM company", Integer.class)).isEqualTo(1);

        mockMvc.perform(mutation(patch("/api/companies/{id}", companyId), targetSession)
                        .contentType("application/json")
                        .content("{\"name\":\"Forbidden edit\",\"version\":0}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COMPANY_NOT_FOUND"));
        assertThat(jdbcTemplate.queryForObject("SELECT name FROM company WHERE id = ?", String.class, companyId))
                .isEqualTo("First Company");
    }

    private void insertUser(UUID id, String email, String fullName, String role) {
        jdbcTemplate.update("INSERT INTO user_account (id, email, password_hash, full_name, email_verified_at) "
                + "VALUES (?, ?, ?, ?, clock_timestamp())", id, email, passwordEncoder.encode(PASSWORD), fullName);
        jdbcTemplate.update("INSERT INTO user_role (user_id, role) VALUES (?, ?)", id, role);
    }

    private AuthSession login(String email) throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        Cookie cookie = login.getResponse().getCookie("recruitment_session");
        MvcResult session = mockMvc.perform(get("/api/auth/session").cookie(cookie))
                .andExpect(status().isOk()).andReturn();
        String csrf = json(session).get("data").get("csrfToken").asText();
        return new AuthSession(cookie, csrf);
    }

    private MockHttpServletRequestBuilder mutation(MockHttpServletRequestBuilder request, AuthSession session) {
        return request.header("Origin", ORIGIN).header("X-CSRF-Token", session.csrfToken()).cookie(session.cookie());
    }

    private JsonNode json(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private record AuthSession(Cookie cookie, String csrfToken) {
    }
}
