package ff.purchasing.presentation;

import ff.purchasing.application.PurchasingService;
import ff.purchasing.domain.SupplyOrder;

import java.util.*;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/purchasing")
public class PurchasingController {
    private final PurchasingService service;

    public PurchasingController(PurchasingService service) {
        this.service = service;
    }

    public record Request(String supplier, String action, List<SupplyOrder.Line> lines) {
    }

    @GetMapping
    public Object list() {
        return service.list();
    }

    @PostMapping
    public Object create(@RequestBody Request r) {
        return service.create(r.supplier(), r.lines());
    }

    @PostMapping("/{id}")
    public Object execute(@PathVariable String id, @RequestBody Request r) {
        return service.execute(id, r.action(), r.lines());
    }
}
