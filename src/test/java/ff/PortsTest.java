package ff;

import ff.inventory.application.*;
import ff.inventory.domain.*;

import java.time.*;
import java.math.*;
import java.util.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PortsTest {
    @Test
    void memoryAdapter() {
        var data = new HashMap<String, StockItem>();
        StockPort port = new StockPort() {
            public StockItem load(String id) {
                return data.computeIfAbsent(id, StockItem::new);
            }

            public void save(StockItem s) {
                data.put(s.id, s);
            }

            public List<StockItem> list() {
                return List.copyOf(data.values());
            }
        };
        var service = new InventoryService(port, Clock.fixed(Instant.parse("2026-12-20T00:00:00Z"), ZoneOffset.UTC));
        service.receive("p", "a", LocalDate.of(2026, 12, 20), BigDecimal.TEN);
        service.execute("p", "consume", BigDecimal.ONE, null);
        assertEquals(new BigDecimal("9"), port.load("p").available(LocalDate.of(2026, 12, 20)));
    }
}
