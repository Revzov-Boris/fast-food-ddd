package ff;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import ff.inventory.domain.StockItem;
import ff.orders.domain.CustomerOrder;
import ff.purchasing.domain.*;

import java.time.*;
import java.math.*;
import java.util.*;

class DomainTest {
    static BigDecimal n(String x) {
        return new BigDecimal(x);
    }

    LocalDate day = LocalDate.of(2026, 12, 20);

    @Test
    void fefoAndReplay() {
        var s = new StockItem("p");
        s.receive("a", day, n("3"));
        s.receive("b", day.plusDays(1), n("4"));
        s.receive("a", day, n("3"));
        s.consume(n("5"), day);
        assertEquals(n("2"), s.available(day));
        assertEquals(n("0"), s.batches.getFirst().quantity());
        assertThrows(IllegalArgumentException.class, () -> s.consume(n("3"), day));
        assertEquals(n("2"), s.available(day));
    }

    @Test
    void staleCountAndExpiry() {
        var s = new StockItem("p");
        s.receive("a", day.minusDays(1), n("3"));
        s.receive("b", day, n("4"));
        s.take(n("4"), day);
        s.consume(n("1"), day);
        assertThrows(IllegalArgumentException.class, () -> s.adjust(day));
        s.writeOff(day);
        assertEquals(1, s.batches.size());
    }

    @Test
    void orderLifecycle() {
        var o = new CustomerOrder();
        o.add("a", n("5"), 1);
        o.add("b", n("2"), 2);
        o.place();
        assertThrows(IllegalArgumentException.class, () -> o.add("c", n("1"), 1));
        o.start();
        assertThrows(IllegalArgumentException.class, o::cancel);
        o.ready(o.items.getFirst().id());
        assertThrows(IllegalArgumentException.class, () -> o.complete(Instant.EPOCH));
        o.ready(o.items.getLast().id());
        o.complete(Instant.EPOCH);
        assertEquals(n("9"), o.total());
    }

    @Test
    void cancel() {
        var o = new CustomerOrder();
        o.cancel();
        assertEquals("CANCELLED", o.status);
    }

    @Test
    void delivery() {
        var d = new Delivery();
        assertThrows(IllegalArgumentException.class, d::accept);
        d.move("EXPECTED", "DISPATCHED");
        d.move("DISPATCHED", "ARRIVED");
        d.check(false);
        assertThrows(IllegalArgumentException.class, d::accept);
        d.reject();
        d.move("REJECTED", "RETURN_REQUESTED");
        d.move("RETURN_REQUESTED", "RETURNED");
    }
}
