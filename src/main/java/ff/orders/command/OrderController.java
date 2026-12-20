package ff.orders.command;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderCommands commands;

    public OrderController(OrderCommands commands) {
        this.commands = commands;
    }

    public record Request(String action, String item, String dish, int quantity) {
    }

    @GetMapping
    public Object list() {
        return commands.list();
    }

    @GetMapping("/menu")
    public Object menu() {
        return OrderCommands.MENU;
    }

    @PostMapping
    public Object create() {
        return commands.create();
    }

    @PostMapping("/{id}")
    public Object execute(@PathVariable String id, @RequestBody Request r) {
        return commands.execute(id, r.action(), r.item(), r.dish(), r.quantity());
    }
}
