package vn.rms.api.skills;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureMockMvc
class SkillsApiIntegrationTest {
    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17.6-alpine");

    private static final UUID JAVA_ID = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final UUID FRONTEND_ID = UUID.fromString("00000000-0000-4000-8000-000000000002");
    private static final UUID INACTIVE_ID = UUID.fromString("00000000-0000-4000-8000-000000000003");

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

    @BeforeEach
    void seedSkills() {
        jdbcTemplate.update("DELETE FROM skill");
        jdbcTemplate.update(
                "INSERT INTO skill (id, name, category, active) VALUES (?, ?, ?, ?)",
                JAVA_ID, "Java", "Backend", true);
        jdbcTemplate.update(
                "INSERT INTO skill (id, name, category, active) VALUES (?, ?, ?, ?)",
                FRONTEND_ID, "Frontend", null, true);
        jdbcTemplate.update(
                "INSERT INTO skill (id, name, category, active) VALUES (?, ?, ?, ?)",
                INACTIVE_ID, "Inactive", "Other", false);
    }

    @Test
    void returnsActiveSkillsSortedByNameInTheExistingEnvelope() throws Exception {
        MvcResult response = mockMvc.perform(get("/api/skills"))
                .andExpect(status().isOk())
                .andReturn();

        String body = response.getResponse().getContentAsString();
        assertThat(body).startsWith("{\"data\":[");
        assertThat(body).contains(
                "\"id\":\"" + FRONTEND_ID + "\"",
                "\"name\":\"Frontend\"",
                "\"category\":null",
                "\"id\":\"" + JAVA_ID + "\"",
                "\"name\":\"Java\"",
                "\"active\":true");
        assertThat(body).doesNotContain(INACTIVE_ID.toString(), "Inactive");
        assertThat(body.indexOf("\"name\":\"Frontend\""))
                .isLessThan(body.indexOf("\"name\":\"Java\""));
    }
}
