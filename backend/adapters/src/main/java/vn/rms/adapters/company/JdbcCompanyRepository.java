package vn.rms.adapters.company;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import vn.rms.core.company.CompanyException;
import vn.rms.core.company.CompanyMembershipRecord;
import vn.rms.core.company.CompanyRecord;
import vn.rms.core.company.CompanyRepository;
import vn.rms.core.company.CompanyUserRecord;
import vn.rms.core.company.MyCompanyRecord;

@Repository
public class JdbcCompanyRepository implements CompanyRepository {
    private static final String COMPANY_COLUMNS = "id, name, tax_code AS tax_code, address, website, description, "
            + "approval_status, rejection_reason, created_by, version, created_at, updated_at";
    private static final String MEMBERSHIP_SELECT = "SELECT cm.company_id, cm.user_id, cm.role, cm.permissions, "
            + "cm.active, cm.version, cm.created_at, u.email, u.full_name, u.status AS account_status, "
            + "u.email_verified_at FROM company_membership cm JOIN user_account u ON u.id = cm.user_id ";

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public JdbcCompanyRepository(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<MyCompanyRecord> listMyCompanies(UUID userId) {
        String sql = "SELECT cm.company_id, cm.user_id, cm.role, cm.permissions, cm.active, cm.version, cm.created_at, "
                + "u.email, u.full_name, u.status AS account_status, u.email_verified_at, "
                + "c.id AS c_id, c.name AS c_name, c.tax_code AS c_tax_code, c.address AS c_address, "
                + "c.website AS c_website, c.description AS c_description, c.approval_status AS c_approval_status, "
                + "c.rejection_reason AS c_rejection_reason, c.created_by AS c_created_by, c.version AS c_version, "
                + "c.created_at AS c_created_at, c.updated_at AS c_updated_at "
                + "FROM company_membership cm JOIN user_account u ON u.id = cm.user_id "
                + "JOIN company c ON c.id = cm.company_id "
                + "WHERE cm.user_id = ? AND cm.active = TRUE AND u.status = 'ACTIVE' "
                + "AND u.email_verified_at IS NOT NULL ORDER BY cm.created_at ASC, cm.company_id ASC";
        return jdbcTemplate.query(sql,
                (rs, row) -> new MyCompanyRecord(mapCompany(rs, "c_"), rs.getString("role")), userId);
    }

    @Override
    public Optional<CompanyRecord> findCompany(UUID companyId, boolean lock) {
        String sql = "SELECT " + COMPANY_COLUMNS + " FROM company WHERE id = ?" + (lock ? " FOR UPDATE" : "");
        return queryOne(sql, this::mapCompany, companyId);
    }

    @Override
    public Optional<CompanyMembershipRecord> findMembership(UUID companyId, UUID userId, boolean lock) {
        return queryOne(MEMBERSHIP_SELECT + "WHERE cm.company_id = ? AND cm.user_id = ?"
                        + (lock ? " FOR UPDATE OF cm" : ""), this::mapMembership, companyId, userId);
    }

    @Override
    public List<CompanyMembershipRecord> listMembers(UUID companyId) {
        return jdbcTemplate.query(MEMBERSHIP_SELECT + "WHERE cm.company_id = ? ORDER BY cm.created_at ASC",
                this::mapMembership, companyId);
    }

    @Override
    public Optional<UUID> findUserIdByEmail(String email) {
        return queryOne("SELECT id FROM user_account WHERE email = ?", (rs, row) -> rs.getObject("id", UUID.class), email);
    }

    @Override
    public Optional<CompanyUserRecord> findUser(UUID userId, boolean lock) {
        return queryOne("SELECT id, email, full_name, status, email_verified_at FROM user_account WHERE id = ?"
                        + (lock ? " FOR UPDATE" : ""), this::mapUser, userId);
    }

    @Override
    public boolean hasRole(UUID userId, String role) {
        Boolean found = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM user_role WHERE user_id = ? AND role = ?)",
                Boolean.class, userId, role);
        return Boolean.TRUE.equals(found);
    }

    @Override
    public void addGlobalInterviewerRole(UUID userId) {
        jdbcTemplate.update("INSERT INTO user_role (user_id, role) VALUES (?, 'INTERVIEWER') ON CONFLICT DO NOTHING",
                userId);
    }

    @Override
    public Optional<CompanyRecord> createCompany(String name, String taxCode, String address, String website,
            String description, UUID createdBy) {
        return queryOne("INSERT INTO company (name, tax_code, address, website, description, created_by) "
                        + "VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT (tax_code) DO NOTHING RETURNING " + COMPANY_COLUMNS,
                this::mapCompany, name, taxCode, address, website, description, createdBy);
    }

    @Override
    public CompanyRecord updateCompany(UUID companyId, int expectedVersion, String name, String address,
            String website, boolean websiteSpecified, String description, boolean descriptionSpecified) {
        List<String> assignments = new ArrayList<>();
        List<Object> values = new ArrayList<>();
        if (name != null) {
            assignments.add("name = ?");
            values.add(name);
        }
        if (address != null) {
            assignments.add("address = ?");
            values.add(address);
        }
        if (websiteSpecified) {
            assignments.add("website = ?");
            values.add(website);
        }
        if (descriptionSpecified) {
            assignments.add("description = ?");
            values.add(description);
        }
        return updateCompanyVersioned(companyId, expectedVersion, assignments, values, false);
    }

    @Override
    public CompanyRecord resubmitCompany(UUID companyId, int expectedVersion, String name, String address,
            String website, boolean websiteSpecified, String description, boolean descriptionSpecified) {
        List<String> assignments = new ArrayList<>(List.of(
                "approval_status = 'PENDING'", "rejection_reason = NULL"));
        List<Object> values = new ArrayList<>();
        if (name != null) {
            assignments.add("name = ?");
            values.add(name);
        }
        if (address != null) {
            assignments.add("address = ?");
            values.add(address);
        }
        if (websiteSpecified) {
            assignments.add("website = ?");
            values.add(website);
        }
        if (descriptionSpecified) {
            assignments.add("description = ?");
            values.add(description);
        }
        return updateCompanyVersioned(companyId, expectedVersion, assignments, values, true);
    }

    private CompanyRecord updateCompanyVersioned(UUID companyId, int expectedVersion,
            List<String> assignments, List<Object> values, boolean rejectedOnly) {
        assignments.add("version = version + 1");
        assignments.add("updated_at = clock_timestamp()");
        values.add(companyId);
        values.add(expectedVersion);
        String sql = "UPDATE company SET " + String.join(", ", assignments)
                + " WHERE id = ? AND version = ?" + (rejectedOnly ? " AND approval_status = 'REJECTED'" : "")
                + " RETURNING " + COMPANY_COLUMNS;
        Optional<CompanyRecord> result = queryOne(sql, this::mapCompany, values.toArray());
        if (result.isEmpty()) {
            throw new CompanyException(409, "STALE_VERSION",
                    rejectedOnly
                            ? "Company was concurrently modified, status changed, or version mismatch"
                            : "Company was concurrently modified or version mismatch");
        }
        return result.get();
    }

    @Override
    public CompanyMembershipRecord createOwnerMembership(UUID companyId, UUID userId) {
        jdbcTemplate.update("INSERT INTO company_membership "
                        + "(company_id, user_id, role, permissions, active, version) "
                        + "VALUES (?, ?, 'OWNER', ARRAY['RECRUITER','INTERVIEWER'], TRUE, 0)",
                companyId, userId);
        return findMembership(companyId, userId, false).orElseThrow();
    }

    @Override
    public boolean hasOpenApplication(UUID candidateId, UUID companyId) {
        Boolean found = jdbcTemplate.queryForObject("""
                SELECT EXISTS (
                  SELECT 1 FROM application a JOIN job_post j ON j.id = a.job_id
                  WHERE a.candidate_id = ? AND j.company_id = ?
                    AND a.status NOT IN ('HIRED', 'REJECTED', 'WITHDRAWN')
                )
                """, Boolean.class, candidateId, companyId);
        return Boolean.TRUE.equals(found);
    }

    @Override
    public boolean hasUnresolvedInterview(UUID userId, UUID companyId) {
        Boolean found = jdbcTemplate.queryForObject("""
                SELECT EXISTS (
                  SELECT 1 FROM interview i
                  JOIN interview_participant ip ON ip.interview_id = i.id
                  JOIN application a ON a.id = i.application_id
                  JOIN job_post j ON j.id = a.job_id
                  WHERE ip.user_id = ? AND j.company_id = ? AND i.status IN ('PROPOSED', 'CONFIRMED')
                )
                """, Boolean.class, userId, companyId);
        return Boolean.TRUE.equals(found);
    }

    @Override
    public CompanyMembershipRecord addOrReactivateMember(UUID companyId, UUID userId, int expectedVersion,
            String role, List<String> permissions, boolean existing) {
        if (existing) {
            int changed = updateBound("UPDATE company_membership SET role = ?, permissions = ?, active = TRUE, "
                            + "version = version + 1, updated_at = clock_timestamp() "
                            + "WHERE company_id = ? AND user_id = ? AND version = ? AND active = FALSE",
                role, permissions.toArray(String[]::new), companyId, userId, expectedVersion);
            if (changed != 1) {
                throw new CompanyException(409, "STALE_VERSION",
                        "Company member was concurrently modified or version mismatch");
            }
        } else {
            updateBound("INSERT INTO company_membership "
                            + "(company_id, user_id, role, permissions, active, version) VALUES (?, ?, ?, ?, TRUE, 0)",
                    companyId, userId, role, permissions.toArray(String[]::new));
        }
        return findMembership(companyId, userId, false).orElseThrow();
    }

    @Override
    public CompanyMembershipRecord updateMember(UUID companyId, UUID userId, int expectedVersion, String role,
            boolean roleSpecified, List<String> permissions, boolean permissionsSpecified,
            Boolean active, boolean activeSpecified) {
        List<String> assignments = new ArrayList<>();
        List<Object> values = new ArrayList<>();
        if (roleSpecified) {
            assignments.add("role = ?");
            values.add(role);
        }
        if (permissionsSpecified) {
            assignments.add("permissions = ?");
            values.add(permissions.toArray(String[]::new));
        }
        if (activeSpecified) {
            assignments.add("active = ?");
            values.add(active);
        }
        assignments.add("version = version + 1");
        assignments.add("updated_at = clock_timestamp()");
        values.add(companyId);
        values.add(userId);
        values.add(expectedVersion);
        Optional<CompanyMembershipRecord> updated = queryOneBound("UPDATE company_membership SET "
                        + String.join(", ", assignments)
                        + " WHERE company_id = ? AND user_id = ? AND version = ? RETURNING company_id, user_id, role, "
                        + "permissions, active, version, created_at", (rs, row) -> mapMembershipBase(rs),
                values.toArray());
        if (updated.isEmpty()) {
            throw new CompanyException(409, "STALE_VERSION",
                    "Company member was concurrently modified or version mismatch");
        }
        return findMembership(companyId, userId, false).orElseThrow();
    }

    @Override
    public void transferOwner(UUID companyId, UUID currentOwnerId, UUID targetUserId,
            int targetMemberVersion, int companyVersion) {
        int companyUpdated = jdbcTemplate.update("UPDATE company SET version = version + 1, updated_at = clock_timestamp() "
                        + "WHERE id = ? AND version = ?", companyId, companyVersion);
        if (companyUpdated != 1) {
            throw new CompanyException(409, "STALE_VERSION", "Company version mismatch during ownership transfer");
        }
        int ownerDemoted = jdbcTemplate.update("UPDATE company_membership SET role = 'RECRUITER', "
                        + "version = version + 1, updated_at = clock_timestamp() "
                        + "WHERE company_id = ? AND user_id = ? AND role = 'OWNER' AND active = TRUE",
                companyId, currentOwnerId);
        if (ownerDemoted != 1) {
            throw new CompanyException(409, "TRANSFER_FAILED", "Current user is no longer OWNER during transfer");
        }
        int targetPromoted = jdbcTemplate.update("UPDATE company_membership SET role = 'OWNER', active = TRUE, "
                        + "version = version + 1, updated_at = clock_timestamp() "
                        + "WHERE company_id = ? AND user_id = ? AND version = ?",
                companyId, targetUserId, targetMemberVersion);
        if (targetPromoted != 1) {
            throw new CompanyException(409, "STALE_VERSION",
                    "Target member version mismatch or member not found during transfer");
        }
    }

    @Override
    public int incrementCompanyVersion(UUID companyId) {
        Integer version = jdbcTemplate.queryForObject("UPDATE company SET version = version + 1, "
                + "updated_at = clock_timestamp() WHERE id = ? RETURNING version", Integer.class, companyId);
        return version == null ? -1 : version;
    }

    @Override
    public void appendCompanyCreated(UUID companyId, UUID ownerUserId, int aggregateVersion) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("companyId", companyId.toString());
        payload.put("ownerUserId", ownerUserId.toString());
        appendEvent(companyId, "company.created", aggregateVersion, payload);
    }

    @Override
    public void appendMembershipChanged(UUID companyId, UUID userId, String role, boolean active,
            int aggregateVersion) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("companyId", companyId.toString());
        payload.put("userId", userId.toString());
        payload.put("role", role);
        payload.put("active", active);
        appendEvent(companyId, "company.membership_changed", aggregateVersion, payload);
    }

    private void appendEvent(UUID companyId, String eventType, int aggregateVersion, Map<String, Object> payload) {
        try {
            jdbcTemplate.update("INSERT INTO outbox_event "
                            + "(id, aggregate_type, aggregate_id, event_type, payload, schema_version, aggregate_version) "
                            + "VALUES (?, 'COMPANY', ?, ?, ?::jsonb, 1, ?)",
                    UUID.randomUUID(), companyId, eventType, objectMapper.writeValueAsString(payload), aggregateVersion);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not serialize company event", exception);
        }
    }

    private <T> Optional<T> queryOne(String sql, org.springframework.jdbc.core.RowMapper<T> mapper, Object... args) {
        List<T> rows = jdbcTemplate.query(sql, mapper, args);
        return rows.stream().findFirst();
    }

    private int updateBound(String sql, Object... args) {
        return jdbcTemplate.update(connection -> prepare(connection, sql, args));
    }

    private <T> Optional<T> queryOneBound(String sql, org.springframework.jdbc.core.RowMapper<T> mapper, Object... args) {
        T result = jdbcTemplate.query(connection -> prepare(connection, sql, args), rs -> {
            if (!rs.next()) return null;
            return mapper.mapRow(rs, 0);
        });
        return Optional.ofNullable(result);
    }

    private PreparedStatement prepare(Connection connection, String sql, Object... args) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int index = 0; index < args.length; index++) {
            Object value = args[index];
            if (value instanceof String[] strings) {
                statement.setArray(index + 1, connection.createArrayOf("text", strings));
            } else {
                statement.setObject(index + 1, value);
            }
        }
        return statement;
    }

    private CompanyRecord mapCompany(ResultSet rs, int row) throws SQLException {
        return new CompanyRecord(rs.getObject("id", UUID.class), rs.getString("name"), rs.getString("tax_code"),
                rs.getString("address"), rs.getString("website"), rs.getString("description"),
                rs.getString("approval_status"), rs.getString("rejection_reason"),
                rs.getObject("created_by", UUID.class), rs.getInt("version"),
                instant(rs, "created_at"), instant(rs, "updated_at"));
    }

    private CompanyRecord mapCompany(ResultSet rs) throws SQLException {
        return mapCompany(rs, 0);
    }

    private CompanyRecord mapCompany(ResultSet rs, String prefix) throws SQLException {
        return new CompanyRecord(rs.getObject(prefix + "id", UUID.class), rs.getString(prefix + "name"),
                rs.getString(prefix + "tax_code"), rs.getString(prefix + "address"), rs.getString(prefix + "website"),
                rs.getString(prefix + "description"), rs.getString(prefix + "approval_status"),
                rs.getString(prefix + "rejection_reason"), rs.getObject(prefix + "created_by", UUID.class),
                rs.getInt(prefix + "version"), instant(rs, prefix + "created_at"), instant(rs, prefix + "updated_at"));
    }

    private CompanyMembershipRecord mapMembership(ResultSet rs, int row) throws SQLException {
        return new CompanyMembershipRecord(rs.getObject("company_id", UUID.class), rs.getObject("user_id", UUID.class),
                rs.getString("role"), stringArray(rs.getArray("permissions")), rs.getBoolean("active"),
                rs.getInt("version"), instant(rs, "created_at"), rs.getString("email"), rs.getString("full_name"),
                rs.getString("account_status"), instant(rs, "email_verified_at"));
    }

    private CompanyMembershipRecord mapMembershipBase(ResultSet rs) throws SQLException {
        return new CompanyMembershipRecord(rs.getObject("company_id", UUID.class), rs.getObject("user_id", UUID.class),
                rs.getString("role"), stringArray(rs.getArray("permissions")), rs.getBoolean("active"),
                rs.getInt("version"), instant(rs, "created_at"), null, null, null, null);
    }

    private CompanyUserRecord mapUser(ResultSet rs, int row) throws SQLException {
        return new CompanyUserRecord(rs.getObject("id", UUID.class), rs.getString("email"), rs.getString("full_name"),
                rs.getString("status"), instant(rs, "email_verified_at"));
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp value = rs.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }

    private List<String> stringArray(Array value) throws SQLException {
        if (value == null) {
            return List.of();
        }
        Object raw = value.getArray();
        if (raw instanceof String[] strings) {
            return List.of(strings);
        }
        if (raw instanceof Object[] values) {
            List<String> strings = new ArrayList<>();
            for (Object item : values) {
                strings.add(String.valueOf(item));
            }
            return strings;
        }
        return List.of();
    }
}
