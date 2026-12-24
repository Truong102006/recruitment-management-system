package vn.rms.api.cv;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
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
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.AuthenticatedSession;
import vn.rms.core.identity.SessionAuthContext;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureMockMvc
class CvApiIntegrationTest {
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
    @Autowired private ObjectMapper mapper;
    private SessionAuthContext session;
    private UUID candidateId;

    @BeforeEach
    void seed() {
        candidateId = UUID.randomUUID();
        jdbc.update("INSERT INTO user_account (id, email, password_hash, full_name, status, email_verified_at) "
                + "VALUES (?, ?, 'unused', 'Candidate', 'ACTIVE', now())", candidateId, candidateId + "@example.test");
        jdbc.update("INSERT INTO user_role (user_id, role) VALUES (?, 'CANDIDATE')", candidateId);
        jdbc.update("INSERT INTO candidate_profile (user_id) VALUES (?)", candidateId);
        session = new SessionAuthContext(new AuthenticatedSession(UUID.randomUUID(), candidateId,
                "candidate@example.test", "Candidate", "ACTIVE", List.of("CANDIDATE"),
                Instant.now().plusSeconds(3600), Instant.now(), null), "csrf");
    }

    @Test
    void reserveUploadCompleteAndReadSignedFile() throws Exception {
        String response = mockMvc.perform(post("/api/cv/uploads")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session)
                        .contentType("application/json").content("{\"originalName\":\"resume.pdf\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        JsonNode data = mapper.readTree(response).path("data");
        UUID cvId = UUID.fromString(data.path("cvId").asText());
        UUID attemptId = UUID.fromString(data.path("attemptId").asText());
        byte[] pdf = "%PDF-1.4\n1 0 obj\nendobj\n%%EOF\n".getBytes(StandardCharsets.US_ASCII);
        mockMvc.perform(put("/api/cv/{id}/content", cvId).param("attemptId", attemptId.toString())
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session)
                        .contentType("application/pdf").content(pdf))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/cv/{id}/complete", cvId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT status FROM cv_version WHERE id = ?", String.class, cvId))
                .isEqualTo("READY");
        String download = mockMvc.perform(get("/api/cv/{id}/download", cvId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String url = mapper.readTree(download).path("data").path("url").asText();
        byte[] downloaded = mockMvc.perform(get(url)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(downloaded).isEqualTo(pdf);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM outbox_event WHERE event_type = 'cv.scan_requested' "
                + "AND aggregate_id = ?", Integer.class, cvId)).isEqualTo(1);
    }

    @Test
    void rejectsWrongOwnerAndInvalidPdfWithoutStoringObject() throws Exception {
        String response = mockMvc.perform(post("/api/cv/uploads")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session)
                        .contentType("application/json").content("{\"originalName\":\"resume.pdf\"}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        JsonNode data = mapper.readTree(response).path("data");
        UUID cvId = UUID.fromString(data.path("cvId").asText());
        UUID attemptId = UUID.fromString(data.path("attemptId").asText());
        UUID otherId = UUID.randomUUID();
        jdbc.update("INSERT INTO user_account (id, email, password_hash, full_name, status, email_verified_at) "
                + "VALUES (?, ?, 'unused', 'Other', 'ACTIVE', now())", otherId, otherId + "@example.test");
        jdbc.update("INSERT INTO user_role (user_id, role) VALUES (?, 'CANDIDATE')", otherId);
        jdbc.update("INSERT INTO candidate_profile (user_id) VALUES (?)", otherId);
        SessionAuthContext other = new SessionAuthContext(new AuthenticatedSession(UUID.randomUUID(), otherId,
                "other@example.test", "Other", "ACTIVE", List.of("CANDIDATE"),
                Instant.now().plusSeconds(3600), Instant.now(), null), "csrf");
        mockMvc.perform(put("/api/cv/{id}/content", cvId).param("attemptId", attemptId.toString())
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, other)
                        .contentType("application/pdf").content("%PDF-1.4"))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/cv/{id}/content", cvId).param("attemptId", attemptId.toString())
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session)
                        .contentType("application/pdf").content("not a pdf"))
                .andExpect(status().isUnsupportedMediaType());
        assertThat(jdbc.queryForObject("SELECT status FROM cv_version WHERE id = ?", String.class, cvId))
                .isEqualTo("PENDING_UPLOAD");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM outbox_event WHERE aggregate_id = ?",
                Integer.class, cvId)).isZero();
    }
}
