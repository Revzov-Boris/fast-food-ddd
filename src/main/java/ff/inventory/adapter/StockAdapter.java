package ff.inventory.adapter;

import ff.inventory.application.StockPort;
import ff.inventory.domain.StockItem;
import ff.shared.Store;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.*;

@Repository
public class StockAdapter implements StockPort {
    private final Store store;
    private final JdbcTemplate db;

    public StockAdapter(Store store, JdbcTemplate db) {
        this.store = store;
        this.db = db;
    }

    public StockItem load(String id) {
        db.update("insert into aggregates values('stock',?,cast(? as jsonb)) on conflict do nothing", id, "{}");
        var s = store.get("stock", id, StockItem.class);
        s.id = id;
        return s;
    }

    public void save(StockItem s) {
        store.save("stock", s.id, s);
    }

    public List<StockItem> list() {
        return store.list("stock", StockItem.class);
    }
}
