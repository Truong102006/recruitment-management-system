package vn.rms.adapters.jobs;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import vn.rms.core.jobs.JobPage;
import vn.rms.core.jobs.JobPost;
import vn.rms.core.jobs.JobRepository;
import vn.rms.core.jobs.JobSearchCriteria;
import vn.rms.core.jobs.JobSkill;

@Repository
public class JdbcJobRepository implements JobRepository {
    private static final String JOB_COLUMNS = "j.id, j.company_id, c.name AS company_name, j.created_by, "
            + "j.title, j.description, j.location, j.headcount, j.job_type, j.workplace_mode, "
            + "j.salary_min, j.salary_max, j.currency, j.deadline, j.status, j.published_at, "
            + "j.closed_at, j.close_reason, j.version, j.created_at, j.updated_at";

    private final JdbcTemplate jdbcTemplate;

    public JdbcJobRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean lockActiveVerifiedAccount(UUID userId) {
        return !jdbcTemplate.query("SELECT id FROM user_account WHERE id = ? AND status = 'ACTIVE' "
                + "AND email_verified_at IS NOT NULL FOR UPDATE", (rs, row) -> rs.getObject(1, UUID.class), userId).isEmpty();
    }

    @Override
    public Optional<Company> findCompany(UUID companyId) {
        return queryCompany(companyId, false);
    }

    @Override
    public Optional<Company> lockCompany(UUID companyId) {
        return queryCompany(companyId, true);
    }

    private Optional<Company> queryCompany(UUID companyId, boolean lock) {
        List<Company> rows = jdbcTemplate.query("SELECT id, name, approval_status FROM company WHERE id = ?"
                + (lock ? " FOR UPDATE" : ""),
                (rs, row) -> new Company(rs.getObject("id", UUID.class), rs.getString("name"),
                        rs.getString("approval_status")), companyId);
        return rows.stream().findFirst();
    }

    @Override
    public Optional<Membership> findMembership(UUID companyId, UUID userId, boolean lock) {
        List<Membership> rows = jdbcTemplate.query("SELECT role, active FROM company_membership "
                + "WHERE company_id = ? AND user_id = ?" + (lock ? " FOR UPDATE" : ""),
                (rs, row) -> new Membership(rs.getString("role"), rs.getBoolean("active")), companyId, userId);
        return rows.stream().findFirst();
    }

    @Override
    public long countAvailableOwners(UUID companyId) {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM company_membership cm "
                + "JOIN user_account u ON u.id = cm.user_id WHERE cm.company_id = ? AND cm.role = 'OWNER' "
                + "AND cm.active = TRUE AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL", Long.class, companyId);
        return count == null ? 0 : count;
    }

    @Override
    public Optional<JobPost> findById(UUID jobId) {
        return loadOne("SELECT " + JOB_COLUMNS + " FROM job_post j JOIN company c ON c.id = j.company_id WHERE j.id = ?", jobId);
    }

    @Override
    public Optional<JobPost> lockById(UUID jobId) {
        List<UUID> ids = jdbcTemplate.query("SELECT id FROM job_post WHERE id = ? FOR UPDATE",
                (rs, row) -> rs.getObject("id", UUID.class), jobId);
        return ids.isEmpty() ? Optional.empty() : findById(jobId);
    }

    @Override
    public JobPage<JobPost> listCompanyJobs(UUID companyId, int page, int pageSize) {
        long total = count("SELECT COUNT(*) FROM job_post WHERE company_id = ?", List.of(companyId));
        List<JobPost> jobs = jdbcTemplate.query("SELECT " + JOB_COLUMNS + " FROM job_post j "
                + "JOIN company c ON c.id = j.company_id WHERE j.company_id = ? "
                + "ORDER BY j.created_at DESC, j.id DESC LIMIT ? OFFSET ?", this::mapPost,
                companyId, pageSize, (long) (page - 1) * pageSize);
        return page(withSkills(jobs), page, pageSize, total);
    }

    @Override
    public JobPage<JobPost> searchPublicJobs(JobSearchCriteria criteria, Instant referenceTime) {
        SqlWhere where = publicWhere(criteria, referenceTime);
        long total = count("SELECT COUNT(*) FROM job_post j JOIN company c ON c.id = j.company_id "
                + where.sql(), where.args());
        String order = switch (criteria.sortBy()) {
            case "createdAt" -> "j.created_at " + direction(criteria.sortOrder()) + ", j.id DESC";
            case "deadline" -> "j.deadline " + direction(criteria.sortOrder()) + ", j.id DESC";
            case "salaryMax" -> "j.salary_max " + direction(criteria.sortOrder()) + ", j.id DESC";
            default -> "j.published_at " + direction(criteria.sortOrder()) + ", j.id DESC";
        };
        List<Object> args = new ArrayList<>(where.args());
        args.add(criteria.pageSize());
        args.add((long) (criteria.page() - 1) * criteria.pageSize());
        List<JobPost> jobs = jdbcTemplate.query("SELECT " + JOB_COLUMNS + " FROM job_post j "
                + "JOIN company c ON c.id = j.company_id " + where.sql()
                + " ORDER BY " + order + " LIMIT ? OFFSET ?", this::mapPost, args.toArray());
        return page(withSkills(jobs), criteria.page(), criteria.pageSize(), total);
    }

    @Override
    public Optional<JobPost> findPublicJob(UUID jobId, Instant referenceTime) {
        String sql = "SELECT " + JOB_COLUMNS + " FROM job_post j JOIN company c ON c.id = j.company_id "
                + "WHERE j.id = ? AND c.approval_status = 'APPROVED' AND j.status <> 'DRAFT' "
                + "AND (j.status <> 'CLOSED' OR j.published_at IS NOT NULL) "
                + "AND EXISTS (SELECT 1 FROM company_membership cm JOIN user_account u ON u.id = cm.user_id "
                + "WHERE cm.company_id = c.id AND cm.role = 'OWNER' AND cm.active = TRUE "
                + "AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL)";
        return loadOne(sql, jobId);
    }

    @Override
    public JobPost create(UUID companyId, UUID createdBy, CreateValues values) {
        UUID id = UUID.randomUUID();
        jdbcTemplate.update("INSERT INTO job_post (id, company_id, created_by, title, description, location, "
                        + "headcount, job_type, workplace_mode, salary_min, salary_max, currency, deadline, status, version) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'DRAFT', 0)",
                id, companyId, createdBy, values.title(), values.description(), values.location(), values.headcount(),
                values.jobType(), values.workplaceMode(), values.salaryMin(), values.salaryMax(), values.currency(),
                timestamp(values.deadline()));
        return findById(id).orElseThrow();
    }

    @Override
    public JobPost update(UUID jobId, int expectedVersion, UpdateValues values) {
        List<String> setters = new ArrayList<>();
        List<Object> args = new ArrayList<>();
        addSetter(setters, args, "title", values.titleSet(), values.title());
        addSetter(setters, args, "description", values.descriptionSet(), values.description());
        addSetter(setters, args, "location", values.locationSet(), values.location());
        addSetter(setters, args, "headcount", values.headcountSet(), values.headcount());
        addSetter(setters, args, "job_type", values.jobTypeSet(), values.jobType());
        addSetter(setters, args, "workplace_mode", values.workplaceModeSet(), values.workplaceMode());
        addSetter(setters, args, "salary_min", values.salaryMinSet(), values.salaryMin());
        addSetter(setters, args, "salary_max", values.salaryMaxSet(), values.salaryMax());
        addSetter(setters, args, "currency", values.currencySet(), values.currency());
        addSetter(setters, args, "deadline", values.deadlineSet(), timestamp(values.deadline()));
        if (values.status() != null) addSetter(setters, args, "status", true, values.status());
        if (values.publishedAt() != null) addSetter(setters, args, "published_at", true, timestamp(values.publishedAt()));
        if (values.closedAt() != null) addSetter(setters, args, "closed_at", true, timestamp(values.closedAt()));
        if (values.closeReason() != null) addSetter(setters, args, "close_reason", true, values.closeReason());
        setters.add("version = version + 1");
        setters.add("updated_at = now()");
        args.add(jobId);
        args.add(expectedVersion);
        int count = jdbcTemplate.update("UPDATE job_post SET " + String.join(", ", setters)
                + " WHERE id = ? AND version = ?", args.toArray());
        if (count != 1) {
            throw vn.rms.core.jobs.JobException.conflict("Job post has been concurrently modified or does not exist.");
        }
        return findById(jobId).orElseThrow();
    }

    @Override
    public JobPost replaceSkills(UUID jobId, List<UUID> skillIds) {
        jdbcTemplate.update("DELETE FROM job_skill WHERE job_id = ?", jobId);
        if (!skillIds.isEmpty()) {
            jdbcTemplate.batchUpdate("INSERT INTO job_skill (job_id, skill_id) VALUES (?, ?) ON CONFLICT DO NOTHING",
                    skillIds, 100, (statement, skillId) -> {
                        statement.setObject(1, jobId);
                        statement.setObject(2, skillId);
                    });
        }
        return findById(jobId).orElseThrow();
    }

    @Override
    public List<UUID> findActiveSkillIds(List<UUID> skillIds) {
        if (skillIds.isEmpty()) return List.of();
        String placeholders = String.join(",", java.util.Collections.nCopies(skillIds.size(), "?"));
        return jdbcTemplate.query("SELECT id FROM skill WHERE active = TRUE AND id IN (" + placeholders + ") ORDER BY id",
                (rs, row) -> rs.getObject("id", UUID.class), skillIds.toArray());
    }

    @Override
    public void appendEvent(UUID eventId, UUID aggregateId, String eventType, int schemaVersion,
            int aggregateVersion, Instant occurredAt, String jsonPayload) {
        jdbcTemplate.update("INSERT INTO outbox_event (id, aggregate_type, aggregate_id, event_type, payload, "
                        + "status, attempt_count, next_retry_at, schema_version, aggregate_version, created_at) "
                        + "VALUES (?, 'JOB', ?, ?, ?::jsonb, 'PENDING', 0, now(), ?, ?, ?)",
                eventId, aggregateId, eventType, jsonPayload, schemaVersion, aggregateVersion, timestamp(occurredAt));
    }

    private Optional<JobPost> loadOne(String sql, UUID id) {
        List<JobPost> rows = jdbcTemplate.query(sql, this::mapPost, id);
        return rows.isEmpty() ? Optional.empty() : Optional.of(withSkills(rows).getFirst());
    }

    private JobPost mapPost(ResultSet rs, int row) throws SQLException {
        return new JobPost(
                rs.getObject("id", UUID.class), rs.getObject("company_id", UUID.class), rs.getString("company_name"),
                rs.getObject("created_by", UUID.class), rs.getString("title"), rs.getString("description"),
                rs.getString("location"), (Integer) rs.getObject("headcount"), rs.getString("job_type"),
                rs.getString("workplace_mode"), rs.getBigDecimal("salary_min"), rs.getBigDecimal("salary_max"),
                rs.getString("currency"), instant(rs, "deadline"), rs.getString("status"),
                instant(rs, "published_at"), instant(rs, "closed_at"), rs.getString("close_reason"),
                rs.getInt("version"), instantRequired(rs, "created_at"), instantRequired(rs, "updated_at"), List.of());
    }

    private List<JobPost> withSkills(List<JobPost> jobs) {
        if (jobs.isEmpty()) return jobs;
        List<UUID> ids = jobs.stream().map(JobPost::id).toList();
        String placeholders = String.join(",", java.util.Collections.nCopies(ids.size(), "?"));
        var byJob = new java.util.LinkedHashMap<UUID, List<JobSkill>>();
        for (UUID id : ids) byJob.put(id, new ArrayList<>());
        jdbcTemplate.query("SELECT js.job_id, s.id, s.name, s.category, s.active FROM job_skill js "
                        + "JOIN skill s ON s.id = js.skill_id WHERE js.job_id IN (" + placeholders + ") "
                        + "ORDER BY s.name ASC, s.id ASC",
                (org.springframework.jdbc.core.ResultSetExtractor<Void>) rs -> {
                    while (rs.next()) {
                        byJob.get(rs.getObject("job_id", UUID.class)).add(new JobSkill(
                                rs.getObject("id", UUID.class), rs.getString("name"), rs.getString("category"), rs.getBoolean("active")));
                    }
                    return null;
                }, ids.toArray());
        return jobs.stream().map(job -> new JobPost(job.id(), job.companyId(), job.companyName(), job.createdBy(),
                job.title(), job.description(), job.location(), job.headcount(), job.jobType(), job.workplaceMode(),
                job.salaryMin(), job.salaryMax(), job.currency(), job.deadline(), job.status(), job.publishedAt(),
                job.closedAt(), job.closeReason(), job.version(), job.createdAt(), job.updatedAt(), byJob.get(job.id()))).toList();
    }

    private SqlWhere publicWhere(JobSearchCriteria criteria, Instant referenceTime) {
        StringBuilder sql = new StringBuilder("WHERE j.status = 'PUBLISHED' AND j.deadline > ? "
                + "AND c.approval_status = 'APPROVED' AND EXISTS (SELECT 1 FROM company_membership cm "
                + "JOIN user_account u ON u.id = cm.user_id WHERE cm.company_id = c.id AND cm.role = 'OWNER' "
                + "AND cm.active = TRUE AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL)");
        List<Object> args = new ArrayList<>();
        args.add(timestamp(referenceTime));
        if (criteria.query() != null && !criteria.query().isBlank()) {
            sql.append(" AND (POSITION(LOWER(?) IN LOWER(COALESCE(j.title, ''))) > 0 "
                    + "OR POSITION(LOWER(?) IN LOWER(COALESCE(j.description, ''))) > 0 "
                    + "OR POSITION(LOWER(?) IN LOWER(c.name)) > 0)");
            args.add(criteria.query()); args.add(criteria.query()); args.add(criteria.query());
        }
        if (!criteria.locationVariants().isEmpty()) {
            sql.append(" AND (");
            for (int i = 0; i < criteria.locationVariants().size(); i++) {
                if (i > 0) sql.append(" OR ");
                sql.append("POSITION(LOWER(?) IN LOWER(COALESCE(j.location, ''))) > 0");
                args.add(criteria.locationVariants().get(i));
            }
            sql.append(")");
        }
        if (criteria.jobType() != null) { sql.append(" AND j.job_type = ?"); args.add(criteria.jobType()); }
        if (criteria.workplaceMode() != null) { sql.append(" AND j.workplace_mode = ?"); args.add(criteria.workplaceMode()); }
        if (criteria.currency() != null) { sql.append(" AND j.currency = ?"); args.add(criteria.currency()); }
        if (criteria.salaryMin() != null) { sql.append(" AND j.salary_max >= ?"); args.add(criteria.salaryMin()); }
        if (criteria.salaryMax() != null) { sql.append(" AND j.salary_min <= ?"); args.add(criteria.salaryMax()); }
        if (!criteria.skillIds().isEmpty()) {
            if ("ALL".equals(criteria.skillMatchMode())) {
                for (String skillId : criteria.skillIds()) {
                    sql.append(" AND EXISTS (SELECT 1 FROM job_skill js WHERE js.job_id = j.id AND js.skill_id = ?)");
                    args.add(UUID.fromString(skillId));
                }
            } else {
                String placeholders = String.join(",", java.util.Collections.nCopies(criteria.skillIds().size(), "?"));
                sql.append(" AND EXISTS (SELECT 1 FROM job_skill js WHERE js.job_id = j.id AND js.skill_id IN (" + placeholders + "))");
                criteria.skillIds().forEach(skillId -> args.add(UUID.fromString(skillId)));
            }
        }
        return new SqlWhere(sql.toString(), args);
    }

    private long count(String sql, List<?> args) {
        Long count = jdbcTemplate.queryForObject(sql, Long.class, args.toArray());
        return count == null ? 0 : count;
    }

    private JobPage<JobPost> page(List<JobPost> data, int page, int pageSize, long total) {
        return new JobPage<>(data, new JobPage.Meta(page, pageSize, total, Math.max(1, (long) Math.ceil((double) total / pageSize))));
    }

    private String direction(String value) {
        return "asc".equals(value) ? "ASC" : "DESC";
    }

    private void addSetter(List<String> setters, List<Object> args, String column, boolean set, Object value) {
        if (set) { setters.add(column + " = ?"); args.add(value); }
    }

    private Timestamp timestamp(Instant value) {
        return value == null ? null : Timestamp.from(value);
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        Timestamp value = rs.getTimestamp(column);
        return value == null ? null : value.toInstant();
    }

    private Instant instantRequired(ResultSet rs, String column) throws SQLException {
        return rs.getTimestamp(column).toInstant();
    }

    private record SqlWhere(String sql, List<Object> args) {
    }
}
