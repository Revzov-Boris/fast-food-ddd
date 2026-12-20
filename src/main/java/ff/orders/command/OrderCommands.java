package ff.orders.command;

import ff.orders.domain.CustomerOrder;
import ff.shared.Store;

import java.util.*;
import java.math.*;
import java.time.*;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static ff.shared.Rules.*;

@Service
@Transactional
public class OrderCommands {
    public static final Map<String, BigDecimal> MENU = Map.of("Бургер", new BigDecimal("250.00"), "Картофель", new BigDecimal("120.00"), "Чай", new BigDecimal("80.00"));
    private final Store store;
    private final JdbcTemplate db;
    private final Clock clock;

    public OrderCommands(Store store, JdbcTemplate db, Clock clock) {
        this.store = store;
        this.db = db;
        this.clock = clock;
    }

    public record CustomerOrderCompleted(UUID eventId, UUID orderId, Instant completedAt, BigDecimal amount) {
    }

    public CustomerOrder create() {
        var o = new CustomerOrder();
        o.id = UUID.randomUUID().toString();
        store.save("order", o.id, o);
        return o;
    }

    public List<CustomerOrder> list() {
        return store.list("order", CustomerOrder.class);
    }

    public CustomerOrder execute(String id, String action, String item, String dish, int quantity) {
        var o = store.get("order", id, CustomerOrder.class);
        switch (action) {
            case "add" -> {
                require(dish != null && MENU.containsKey(dish), "Блюдо отсутствует в меню");
                o.add(dish, MENU.get(dish), quantity);
            }
            case "change" -> o.change(item, quantity);
            case "remove" -> o.remove(item);
            case "place" -> o.place();
            case "start" -> o.start();
            case "ready" -> o.ready(item);
            case "cancel" -> o.cancel();
            case "complete" -> {
                o.complete(clock.instant());
                var e = new CustomerOrderCompleted(UUID.randomUUID(), UUID.fromString(id), o.completedAt, o.total());
                db.update("insert into outbox(id,order_id,completed_at,amount) values(?,?,?,?)", e.eventId(), e.orderId(), OffsetDateTime.ofInstant(e.completedAt(), ZoneOffset.UTC), e.amount());
            }
            default -> throw new IllegalArgumentException("Неизвестная операция");
        }
        store.save("order", id, o);
        return o;
    }
}
