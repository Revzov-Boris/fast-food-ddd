package ff.purchasing.infrastructure;

import ff.shared.Store;
import ff.purchasing.domain.*;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class PurchasingRepository {
    private final Store store;

    public PurchasingRepository(Store store) {
        this.store = store;
    }

    public SupplyOrder order(String id) {
        return store.get("supply", id, SupplyOrder.class);
    }

    public Delivery delivery(String id) {
        return store.get("delivery", id, Delivery.class);
    }

    public void save(SupplyOrder o) {
        store.save("supply", o.id, o);
    }

    public void save(Delivery d) {
        store.save("delivery", d.id, d);
    }

    public List<SupplyOrder> orders() {
        return store.list("supply", SupplyOrder.class);
    }

    public List<Delivery> deliveries() {
        return store.list("delivery", Delivery.class);
    }
}
