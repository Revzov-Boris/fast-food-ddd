package ff.inventory.application;

import ff.inventory.domain.StockItem;

import java.math.*;
import java.time.*;
import java.util.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InventoryService implements InventoryUseCase {
    private final StockPort port;
    private final Clock clock;

    public InventoryService(StockPort port, Clock clock) {
        this.port = port;
        this.clock = clock;
    }

    public void receive(String product, String receipt, LocalDate expiry, BigDecimal qty) {
        var s = port.load(product);
        s.receive(receipt, expiry, qty);
        port.save(s);
    }

    public StockItem execute(String product, String action, BigDecimal qty, LocalDate expiry) {
        var s = port.load(product);
        var day = LocalDate.now(clock);
        switch (action) {
            case "consume" -> s.consume(qty, day);
            case "writeOff" -> s.writeOff(day);
            case "take" -> s.take(qty, expiry);
            case "adjust" -> s.adjust(day);
            default -> throw new IllegalArgumentException("Неизвестная операция");
        }
        port.save(s);
        return s;
    }

    public List<StockItem> list() {
        return port.list();
    }
}
