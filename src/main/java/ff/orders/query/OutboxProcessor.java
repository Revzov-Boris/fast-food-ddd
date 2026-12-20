package ff.orders.query;

import java.util.*;
import java.time.*;
import java.math.*;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxProcessor {
    private final JdbcTemplate db;
    private final ClickHouse ch;

    public OutboxProcessor(JdbcTemplate db, ClickHouse ch) {
        this.db = db;
        this.ch = ch;
    }

    record Event(UUID id, UUID order, Instant time, BigDecimal amount) {
    }

    @Scheduled(fixedDelay = 1000)
    public void poll() {
        var events = db.query("select id,order_id,completed_at,amount from outbox where processed_at is null order by completed_at limit 50", (r, n) -> new Event(r.getObject(1, UUID.class), r.getObject(2, UUID.class), r.getObject(3, OffsetDateTime.class).toInstant(), r.getBigDecimal(4)));
        for (var e : events) {
            try {
                ch.insert(e.id, e.order, e.time, e.amount);
                db.update("update outbox set processed_at=now(),last_error=null,attempts=attempts+1 where id=?", e.id);
            } catch (Exception ex) {
                db.update("update outbox set attempts=attempts+1,last_error=? where id=?", ex.toString(), e.id);
                break;
            }
        }
    }
}
