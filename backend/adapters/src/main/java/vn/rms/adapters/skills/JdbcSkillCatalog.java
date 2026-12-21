package vn.rms.adapters.skills;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.rms.core.skills.Skill;
import vn.rms.core.skills.SkillCatalog;

@Repository
public class JdbcSkillCatalog implements SkillCatalog {
    private static final String FIND_ACTIVE_SKILLS = """
            SELECT id, name, category, active
            FROM skill
            WHERE active = TRUE
            ORDER BY name ASC
            """;

    private final JdbcTemplate jdbcTemplate;

    public JdbcSkillCatalog(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Skill> findActiveSkills() {
        return jdbcTemplate.query(FIND_ACTIVE_SKILLS, this::mapSkill);
    }

    private Skill mapSkill(ResultSet resultSet, int rowNumber) throws SQLException {
        return new Skill(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("name"),
                resultSet.getString("category"),
                resultSet.getBoolean("active"));
    }
}
