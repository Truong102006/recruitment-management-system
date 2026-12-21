package vn.rms.worker;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class ReservationReconciliation {
    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactions;

    public ReservationReconciliation(JdbcTemplate jdbcTemplate, TransactionTemplate transactions) {
        this.jdbcTemplate = jdbcTemplate;
        this.transactions = transactions;
    }

    public int reconcile() {
        Integer count = transactions.execute(status -> jdbcTemplate.update("""
                UPDATE interview_reservation AS reservation
                SET released_at = now(), release_reason = 'RECONCILIATION_INTERVIEW_NOT_CONFIRMED'
                FROM interview
                WHERE reservation.interview_id = interview.id
                  AND reservation.released_at IS NULL
                  AND interview.status NOT IN ('CONFIRMED')
                """));
        return count == null ? 0 : count;
    }
}
