package ff.orders.query;

import java.time.*;

import org.springframework.stereotype.Service;

import static ff.shared.Rules.*;

@Service
public class StatsQueryHandler {
    private final ClickHouse ch;
    private final Clock clock;

    public StatsQueryHandler(ClickHouse ch, Clock clock) {
        this.ch = ch;
        this.clock = clock;
    }

    public CompletedOrdersStats query(LocalDate from, LocalDate to) {
        require(!to.isBefore(from), "Некорректный период");
        return ch.stats(from.atStartOfDay(clock.getZone()).toInstant(), to.plusDays(1).atStartOfDay(clock.getZone()).toInstant());
    }
}
