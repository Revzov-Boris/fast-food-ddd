package ff.orders.query;

import java.time.*;
import java.util.*;

import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final StatsQueryHandler handler;
    private final JdbcTemplate db;

    public StatsController(StatsQueryHandler handler, JdbcTemplate db) {
        this.handler = handler;
        this.db = db;
    }

    @GetMapping
    public Object stats(@RequestParam LocalDate from, @RequestParam LocalDate to) {
        return handler.query(from, to);
    }

    @GetMapping("/outbox")
    public Object outbox() {
        return db.queryForList("select * from outbox order by completed_at");
    }

    @PostMapping("/replay/{id}")
    public void replay(@PathVariable UUID id) {
        db.update("update outbox set processed_at=null where id=?", id);
    }
}
