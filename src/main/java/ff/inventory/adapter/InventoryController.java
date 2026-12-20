package ff.inventory.adapter;

import ff.inventory.application.InventoryUseCase;

import java.math.*;
import java.time.*;
import java.util.*;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock")
public class InventoryController {
    private final InventoryUseCase use;
    private final Clock clock;

    public InventoryController(InventoryUseCase use, Clock clock) {
        this.use = use;
        this.clock = clock;
    }

    public record Operation(String action, BigDecimal quantity, LocalDate expiry) {
    }

    @GetMapping
    public Object list() {
        return use.list().stream().map(s -> Map.of("stock", s, "available", s.available(LocalDate.now(clock)), "critical", s.critical(LocalDate.now(clock)))).toList();
    }

    @PostMapping("/{id}")
    public Object execute(@PathVariable String id, @RequestBody Operation op) {
        return use.execute(id, op.action(), op.quantity(), op.expiry());
    }
}
