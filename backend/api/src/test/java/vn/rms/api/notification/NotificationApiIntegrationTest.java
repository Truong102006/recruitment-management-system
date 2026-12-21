package vn.rms.api.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.AuthenticatedSession;
import vn.rms.core.identity.SessionAuthContext;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureMockMvc
class NotificationApiIntegrationTest {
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
    private SessionAuthContext session;
    private UUID notificationId;
    private UUID foreignNotificationId;
    private UUID eventId;

    @BeforeEach
    void seed() {
        UUID userId = UUID.randomUUID();
        UUID otherUserId = UUID.randomUUID();
        eventId = UUID.randomUUID();
        notificationId = UUID.randomUUID();
        foreignNotificationId = UUID.randomUUID();
        jdbc.update("INSERT INTO user_account (id, email, password_hash, full_name, status) VALUES "
                + "(?, ?, 'unused', 'Candidate', 'ACTIVE'), (?, ?, 'unused', 'Other', 'ACTIVE')",
                userId, userId + "@example.test", otherUserId, otherUserId + "@example.test");
        jdbc.update("""
                INSERT INTO outbox_event (id, aggregate_type, aggregate_id, event_type, payload,
                    schema_version, aggregate_version) VALUES (?, 'TEST', ?, 'test.event', '{}'::jsonb, 1, 0)
                """, eventId, UUID.randomUUID());
        jdbc.update("""
                INSERT INTO notification (id, user_id, event_id, title, content, target_type, target_id)
                VALUES (?, ?, ?, 'Title', 'Content', 'JOB', ?), (?, ?, ?, 'Other', 'Content', 'JOB', ?)
                """, notificationId, userId, eventId, UUID.randomUUID(), foreignNotificationId, otherUserId,
                eventId, UUID.randomUUID());
        session = new SessionAuthContext(new AuthenticatedSession(UUID.randomUUID(), userId,
                "candidate@example.test", "Candidate", "ACTIVE", List.of("CANDIDATE"),
                Instant.now().plusSeconds(3600), Instant.now(), null), "csrf");
    }

    @Test
    void onlyOwnerCanListAndMarkReadAndRepeatedReadPreservesTimestamp() throws Exception {
        mockMvc.perform(get("/api/notifications")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isOk()).andExpect(jsonPath("$.meta.total").value(1))
                .andExpect(jsonPath("$.meta.unreadCount").value(1))
                .andExpect(jsonPath("$.data[0].id").value(notificationId.toString()));
        mockMvc.perform(patch("/api/notifications/{id}/read", foreignNotificationId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/notifications/{id}/read", notificationId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.success").value(true));
        var readAt = jdbc.queryForObject("SELECT read_at FROM notification WHERE id = ?",
                java.sql.Timestamp.class, notificationId);
        mockMvc.perform(patch("/api/notifications/{id}/read", notificationId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isOk());
        assertThat(jdbc.queryForObject("SELECT read_at FROM notification WHERE id = ?",
                java.sql.Timestamp.class, notificationId)).isEqualTo(readAt);
        mockMvc.perform(get("/api/notifications").param("pageSize", "51")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isBadRequest());
    }

    @Test
    void auditRequiresAdminAndFiltersByEntity() throws Exception {
        UUID entityId = UUID.randomUUID();
        UUID traceId = UUID.randomUUID();
        jdbc.update("""
                INSERT INTO audit_log (id, actor_id, action, entity_type, entity_id, trace_id)
                VALUES (?, ?, 'test.action', 'COMPANY', ?, ?)
                """, UUID.randomUUID(), session.session().userId(), entityId, traceId);
        mockMvc.perform(get("/api/admin/audit")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isForbidden());
        SessionAuthContext administrator = new SessionAuthContext(new AuthenticatedSession(UUID.randomUUID(),
                session.session().userId(), "admin@example.test", "Admin", "ACTIVE", List.of("ADMIN"),
                Instant.now().plusSeconds(3600), Instant.now(), null), "csrf");
        mockMvc.perform(get("/api/admin/audit").param("entityId", entityId.toString())
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, administrator))
                .andExpect(status().isOk()).andExpect(jsonPath("$.meta.total").value(1))
                .andExpect(jsonPath("$.data[0].traceId").value(traceId.toString()));
    }

    @Test
    void eventRetryRequiresAdminAndRecordsAuditAtomically() throws Exception {
        SessionAuthContext administrator = new SessionAuthContext(new AuthenticatedSession(UUID.randomUUID(),
                session.session().userId(), "admin@example.test", "Admin", "ACTIVE", List.of("ADMIN"),
                Instant.now().plusSeconds(3600), Instant.now(), null), "csrf");
        mockMvc.perform(get("/api/admin/events/{id}", eventId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isForbidden());
        jdbc.update("UPDATE outbox_event SET status = 'FAILED', attempt_count = 3 WHERE id = ?", eventId);
        mockMvc.perform(post("/api/admin/events/{id}/retry", eventId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, administrator)
                        .contentType("application/json").content("{\"reason\":\"operator review\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.success").value(true));
        assertThat(jdbc.queryForObject("SELECT status FROM outbox_event WHERE id = ?", String.class, eventId))
                .isEqualTo("PENDING");
        assertThat(jdbc.queryForObject("SELECT count(*) FROM audit_log WHERE action = 'OUTBOX_EVENT_RETRY' "
                + "AND entity_id = ?", Integer.class, eventId)).isEqualTo(1);
        mockMvc.perform(post("/api/admin/events/{id}/retry", eventId)
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, administrator)
                        .contentType("application/json").content("{\"reason\":\"operator review\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void statisticsEnforcesRoleAndRejectsRangesBeyond366Days() throws Exception {
        mockMvc.perform(get("/api/statistics").param("from", "2026-01-01T00:00:00Z")
                        .param("to", "2026-02-01T00:00:00Z")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, session))
                .andExpect(status().isForbidden());
        SessionAuthContext administrator = new SessionAuthContext(new AuthenticatedSession(UUID.randomUUID(),
                session.session().userId(), "admin@example.test", "Admin", "ACTIVE", List.of("ADMIN"),
                Instant.now().plusSeconds(3600), Instant.now(), null), "csrf");
        mockMvc.perform(get("/api/statistics").param("from", "2026-01-01T00:00:00Z")
                        .param("to", "2028-01-01T00:00:00Z")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, administrator))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/statistics").param("from", "2026-01-01T00:00:00Z")
                        .param("to", "2026-02-01T00:00:00Z")
                        .requestAttr(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE, administrator))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.denominator").value(0))
                .andExpect(jsonPath("$.data.stages.length()").value(7))
                .andExpect(jsonPath("$.data.stages[0].rate").doesNotExist());
    }
}
