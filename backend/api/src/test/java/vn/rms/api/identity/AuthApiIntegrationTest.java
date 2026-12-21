package vn.rms.api.identity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;
import vn.rms.core.identity.SessionTokenRules;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureMockMvc
class AuthApiIntegrationTest {
    private static final String ORIGIN = "http://127.0.0.1:5173";
    private static final String PASSWORD = "candidate-test-password";
    @Container
    private static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:17.6-alpine");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.flyway.enabled", () -> true);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenEncryptionService tokenEncryptionService;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID userId;
    private String email;

    @BeforeEach
    void createLoginUser() {
        jdbcTemplate.update("DELETE FROM email_delivery");
        jdbcTemplate.update("DELETE FROM notification");
        jdbcTemplate.update("DELETE FROM outbox_event");
        jdbcTemplate.update("DELETE FROM auth_session");
        jdbcTemplate.update("DELETE FROM auth_token");
        jdbcTemplate.update("DELETE FROM candidate_skill");
        jdbcTemplate.update("DELETE FROM candidate_profile");
        jdbcTemplate.update("DELETE FROM user_role");
        jdbcTemplate.update("DELETE FROM user_account");
        userId = UUID.randomUUID();
        email = "candidate-" + userId + "@example.test";
        jdbcTemplate.update(
                "INSERT INTO user_account (id, email, password_hash, full_name) VALUES (?, ?, ?, ?)",
                userId, email, passwordEncoder.encode(PASSWORD), "Test Candidate");
        jdbcTemplate.update("INSERT INTO user_role (user_id, role) VALUES (?, 'CANDIDATE')", userId);
    }

    @Test
    void loginSetsHttpOnlySessionCookieAndSessionEndpointReturnsCsrfToken() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();

        var cookie = login.getResponse().getCookie("recruitment_session");
        assertThat(cookie).isNotNull();
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(login.getResponse().getHeader("Set-Cookie"))
                .contains("Path=/", "HttpOnly", "SameSite=Lax", "Max-Age=86400");
        assertThat(login.getResponse().getContentAsString())
                .contains("\"email\":\"" + email + "\"", "\"roles\":[\"CANDIDATE\"]")
                .doesNotContain("csrfToken", PASSWORD);

        MvcResult session = mockMvc.perform(get("/api/auth/session").cookie(cookie))
                .andExpect(status().isOk())
                .andReturn();
        assertThat(session.getResponse().getContentAsString())
                .contains("\"csrfToken\":", "\"fullName\":\"Test Candidate\"");
    }

    @Test
    void bearerTokenCanReadSessionAndLogoutRequiresCsrfThenRevokesSession() throws Exception {
        var login = mockMvc.perform(post("/api/auth/login")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD)))
                .andExpect(status().isOk())
                .andReturn();
        String rawToken = login.getResponse().getCookie("recruitment_session").getValue();

        MvcResult session = mockMvc.perform(get("/api/auth/session").header("Authorization", "Bearer " + rawToken))
                .andExpect(status().isOk())
                .andReturn();
        String csrfToken = session.getResponse().getContentAsString()
                .replaceAll("(?s).*\\\"csrfToken\\\":\\\"([^\\\"]+)\\\".*", "$1");
        assertThat(csrfToken).matches("[0-9a-f]{64}");

        mockMvc.perform(post("/api/auth/logout")
                        .header("Origin", ORIGIN)
                        .cookie(login.getResponse().getCookie("recruitment_session")))
                .andExpect(status().isForbidden());

        MvcResult logout = mockMvc.perform(post("/api/auth/logout")
                        .header("Origin", ORIGIN)
                        .header("X-CSRF-Token", csrfToken)
                        .cookie(login.getResponse().getCookie("recruitment_session")))
                .andExpect(status().isNoContent())
                .andReturn();
        assertThat(logout.getResponse().getHeader("Set-Cookie"))
                .contains("recruitment_session=", "Max-Age=0", "HttpOnly", "SameSite=Lax");
        mockMvc.perform(get("/api/auth/session").header("Authorization", "Bearer " + rawToken))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidCredentialsReturnUnauthorizedAndUntrustedOriginIsBlocked() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"email\":\"%s\",\"password\":\"wrong-password\"}".formatted(email)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/login")
                        .header("Origin", "https://attacker.example")
                        .contentType("application/json")
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void registrationCreatesCandidateProfileHashedTokenAndEncryptedOutboxEvent() throws Exception {
        String registrationEmail = " New." + userId + "@Example.test ";
        MvcResult registration = mockMvc.perform(post("/api/auth/register")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"email\":\"%s\",\"password\":\"%s\",\"fullName\":\"  New Candidate  \",\"role\":\"RECRUITER\"}"
                                .formatted(registrationEmail, PASSWORD)))
                .andExpect(status().isCreated())
                .andReturn();

        assertThat(registration.getResponse().getContentAsString())
                .contains("new." + userId + "@example.test", "New Candidate", "RECRUITER", "requiresVerification")
                .doesNotContain("passwordHash");
        UUID createdUserId = jdbcTemplate.queryForObject(
                "SELECT id FROM user_account WHERE email = ?", UUID.class,
                "new." + userId + "@example.test");
        assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM candidate_profile WHERE user_id = ?",
                Integer.class, createdUserId)).isEqualTo(1);
        assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM user_role WHERE user_id = ?",
                Integer.class, createdUserId)).isEqualTo(2);

        OutboxToken token = latestOutboxToken("auth.verification_requested");
        String rawToken = tokenEncryptionService.decrypt(token.envelope(), token.tokenId().toString(),
                token.userId().toString(), "VERIFY_EMAIL", token.eventId().toString());
        assertThat(jdbcTemplate.queryForObject("SELECT token_hash FROM auth_token WHERE id = ?",
                String.class, token.tokenId())).isEqualTo(SessionTokenRules.sha256(rawToken));

        mockMvc.perform(post("/api/auth/register")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content(("{\"email\":\"new.%s@example.test\",\"password\":\"%s\","
                                + "\"fullName\":\"Duplicate Candidate\"}").formatted(userId, PASSWORD)))
                .andExpect(status().isAccepted());
        assertThat(jdbcTemplate.queryForObject("SELECT count(*) FROM user_account WHERE email = ?",
                Integer.class, "new." + userId + "@example.test")).isEqualTo(1);
    }

    @Test
    void verifyEmailConsumesTokenAndRejectsReplay() throws Exception {
        String rawToken = registrationToken();
        UUID registeredUserId = jdbcTemplate.queryForObject("SELECT id FROM user_account WHERE email = ?",
                UUID.class, "registered-" + userId + "@example.test");
        mockMvc.perform(post("/api/auth/verify-email")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"token\":\"%s\"}".formatted(rawToken)))
                .andExpect(status().isOk());
        assertThat(jdbcTemplate.queryForObject("SELECT email_verified_at FROM user_account WHERE id = ?",
                java.sql.Timestamp.class, registeredUserId)).isNotNull();
        mockMvc.perform(post("/api/auth/verify-email")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"token\":\"%s\"}".formatted(rawToken)))
                .andExpect(status().isConflict());
    }

    @Test
    void forgotAndResetPasswordUseOneTimeTokenAndKeepResponsesGeneric() throws Exception {
        mockMvc.perform(post("/api/auth/forgot-password")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"email\":\"%s\"}".formatted(email)))
                .andExpect(status().isAccepted());
        OutboxToken token = latestOutboxToken("auth.password_reset_requested");
        String rawToken = tokenEncryptionService.decrypt(token.envelope(), token.tokenId().toString(),
                token.userId().toString(), "RESET_PASSWORD", token.eventId().toString());

        mockMvc.perform(post("/api/auth/reset-password")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"token\":\"%s\",\"newPassword\":\"%s\"}"
                                .formatted(rawToken, "candidate-new-password")))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/login")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}"
                                .formatted(email, "candidate-new-password")))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/auth/login")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, PASSWORD)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/forgot-password")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"email\":\"unknown-%s@example.test\"}".formatted(userId)))
                .andExpect(status().isAccepted());
    }

    @Test
    void resendVerificationInvalidatesOlderToken() throws Exception {
        String oldToken = registrationToken();
        String registrationEmail = "registered-" + userId + "@example.test";
        mockMvc.perform(post("/api/auth/resend-verification")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"email\":\"%s\"}".formatted(registrationEmail)))
                .andExpect(status().isAccepted());
        mockMvc.perform(post("/api/auth/verify-email")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"token\":\"%s\"}".formatted(oldToken)))
                .andExpect(status().isConflict());
        OutboxToken latest = latestOutboxToken("auth.verification_requested");
        String newToken = tokenEncryptionService.decrypt(latest.envelope(), latest.tokenId().toString(),
                latest.userId().toString(), "VERIFY_EMAIL", latest.eventId().toString());
        mockMvc.perform(post("/api/auth/verify-email")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"token\":\"%s\"}".formatted(newToken)))
                .andExpect(status().isOk());
    }

    private UUID registrationUserId() throws Exception {
        String registrationEmail = "registered-" + userId + "@example.test";
        mockMvc.perform(post("/api/auth/register")
                        .header("Origin", ORIGIN)
                        .contentType("application/json")
                        .content("{\"email\":\"%s\",\"password\":\"%s\",\"fullName\":\"Registered\"}"
                                .formatted(registrationEmail, PASSWORD)))
                .andExpect(status().isCreated());
        return jdbcTemplate.queryForObject("SELECT id FROM user_account WHERE email = ?",
                UUID.class, registrationEmail);
    }

    private String registrationToken() throws Exception {
        registrationUserId();
        OutboxToken token = latestOutboxToken("auth.verification_requested");
        return tokenEncryptionService.decrypt(token.envelope(), token.tokenId().toString(),
                token.userId().toString(), "VERIFY_EMAIL", token.eventId().toString());
    }

    private OutboxToken latestOutboxToken(String eventType) throws Exception {
        return jdbcTemplate.queryForObject("SELECT id, payload->>'tokenId' AS token_id, "
                        + "payload->>'userId' AS user_id, payload->>'encryptedEnvelope' AS envelope "
                        + "FROM outbox_event WHERE event_type = ? ORDER BY created_at DESC LIMIT 1",
                (rs, row) -> new OutboxToken(rs.getObject("id", UUID.class),
                        UUID.fromString(rs.getString("token_id")), UUID.fromString(rs.getString("user_id")),
                        objectMapper.readValue(rs.getString("envelope"), EncryptedTokenEnvelope.class)), eventType);
    }

    private record OutboxToken(UUID eventId, UUID tokenId, UUID userId, EncryptedTokenEnvelope envelope) {
    }
}
