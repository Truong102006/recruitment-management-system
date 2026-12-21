package vn.rms.adapters.identity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;
import vn.rms.core.identity.AuthenticatedSession;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.IdentityRepository;
import vn.rms.core.identity.UserAuthRecord;

@Repository
public class JdbcIdentityRepository implements IdentityRepository {
    private static final String USER_COLUMNS = "id, email, password_hash, full_name, status, locked_reason";

    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;

    public JdbcIdentityRepository(JdbcTemplate jdbcTemplate, TransactionTemplate transactionTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public Optional<UserAuthRecord> findUserByEmail(String normalizedEmail) {
        List<UserAuthRecord> users = jdbcTemplate.query(
                "SELECT " + USER_COLUMNS + " FROM user_account WHERE email = ?",
                (rs, row) -> mapUser(rs, loadRoles(rs.getObject("id", UUID.class))),
                normalizedEmail);
        return users.stream().findFirst();
    }

    @Override
    public UserAuthRecord createSessionIfPasswordUnchanged(
            UserAuthRecord initialUser,
            UUID sessionId,
            String tokenHash,
            String csrfHash,
            Instant expiresAt,
            Instant now) {
        return transactionTemplate.execute(status -> {
            List<UserAuthRecord> locked = jdbcTemplate.query(
                    "SELECT " + USER_COLUMNS + " FROM user_account WHERE id = ? FOR UPDATE",
                    (rs, row) -> mapUser(rs, loadRoles(rs.getObject("id", UUID.class))),
                    initialUser.id());
            if (locked.isEmpty() || !locked.getFirst().passwordHash().equals(initialUser.passwordHash())) {
                throw new IdentityAuthException(401, "UNAUTHORIZED", "Invalid email or password");
            }
            UserAuthRecord user = locked.getFirst();
            if (!"ACTIVE".equals(user.status())) {
                throw new IdentityAuthException(401, "UNAUTHORIZED",
                        user.lockedReason() == null ? "Account is locked" : user.lockedReason());
            }
            jdbcTemplate.update(
                    "INSERT INTO auth_session (id, user_id, token_hash, csrf_hash, expires_at, last_seen_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?)",
                    sessionId, user.id(), tokenHash, csrfHash,
                    Timestamp.from(expiresAt), Timestamp.from(now));
            return user;
        });
    }

    @Override
    public Optional<AuthenticatedSession> findSessionByTokenHash(String tokenHash) {
        List<AuthenticatedSession> sessions = jdbcTemplate.query("""
                SELECT s.id AS session_id, s.user_id, s.expires_at, s.last_seen_at, s.revoked_at,
                       u.email, u.full_name, u.status
                FROM auth_session s
                JOIN user_account u ON u.id = s.user_id
                WHERE s.token_hash = ?
                """, (rs, row) -> mapSession(rs), tokenHash);
        if (sessions.isEmpty()) {
            return Optional.empty();
        }
        AuthenticatedSession session = sessions.getFirst();
        List<String> roles = loadRoles(session.userId());
        return Optional.of(new AuthenticatedSession(
                session.sessionId(), session.userId(), session.email(), session.fullName(),
                session.status(), roles, session.expiresAt(), session.lastSeenAt(), session.revokedAt()));
    }

    @Override
    public void updateLastSeen(UUID sessionId, Instant lastSeenAt) {
        jdbcTemplate.update("UPDATE auth_session SET last_seen_at = ?, updated_at = ? "
                        + "WHERE id = ? AND revoked_at IS NULL",
                Timestamp.from(lastSeenAt), Timestamp.from(lastSeenAt), sessionId);
    }

    @Override
    public void revokeSessionByTokenHash(String tokenHash, Instant revokedAt) {
        jdbcTemplate.update("UPDATE auth_session SET revoked_at = ?, updated_at = ? "
                        + "WHERE token_hash = ? AND revoked_at IS NULL",
                Timestamp.from(revokedAt), Timestamp.from(revokedAt), tokenHash);
    }

    private List<String> loadRoles(UUID userId) {
        return jdbcTemplate.query("SELECT role FROM user_role WHERE user_id = ? ORDER BY role",
                (rs, row) -> rs.getString("role"), userId);
    }

    private UserAuthRecord mapUser(ResultSet rs, List<String> roles) throws SQLException {
        return new UserAuthRecord(
                rs.getObject("id", UUID.class), rs.getString("email"),
                rs.getString("password_hash"), rs.getString("full_name"),
                rs.getString("status"), rs.getString("locked_reason"), roles);
    }

    private AuthenticatedSession mapSession(ResultSet rs) throws SQLException {
        Timestamp revokedAt = rs.getTimestamp("revoked_at");
        return new AuthenticatedSession(
                rs.getObject("session_id", UUID.class), rs.getObject("user_id", UUID.class),
                rs.getString("email"), rs.getString("full_name"), rs.getString("status"),
                List.of(), rs.getTimestamp("expires_at").toInstant(),
                rs.getTimestamp("last_seen_at").toInstant(), revokedAt == null ? null : revokedAt.toInstant());
    }
}
