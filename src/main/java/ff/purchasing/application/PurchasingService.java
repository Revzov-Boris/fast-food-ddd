package ff.purchasing.application;

import ff.purchasing.domain.*;
import ff.purchasing.infrastructure.PurchasingRepository;
import ff.inventory.application.InventoryUseCase;

import java.util.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static ff.shared.Rules.*;

@Service
@Transactional
public class PurchasingService {
    private final PurchasingRepository repo;
    private final InventoryUseCase inventory;

    public PurchasingService(PurchasingRepository repo, InventoryUseCase inventory) {
        this.repo = repo;
        this.inventory = inventory;
    }

    public record ProductsAccepted(String deliveryId, List<SupplyOrder.Line> lines) {
    }

    public SupplyOrder create(String supplier, List<SupplyOrder.Line> lines) {
        require(supplier != null && !supplier.isBlank(), "Нужен поставщик");
        var o = new SupplyOrder();
        o.id = UUID.randomUUID().toString();
        o.supplier = supplier;
        o.edit(lines);
        repo.save(o);
        return o;
    }

    public Object list() {
        return Map.of("orders", repo.orders(), "deliveries", repo.deliveries());
    }

    public SupplyOrder execute(String id, String action, List<SupplyOrder.Line> lines) {
        var o = repo.order(id);
        if (action.equals("edit")) {
            o.edit(lines);
        } else if (action.equals("send")) {
            o.send();
            var d = new Delivery();
            d.id = id;
            repo.save(d);
        } else {
            var d = repo.delivery(id);
            switch (action) {
                case "confirm" -> o.response(true);
                case "refuse" -> {
                    o.response(false);
                    d.move("EXPECTED", "CANCELLED");
                }
                case "dispatch" -> {
                    require(o.status.equals("CONFIRMED"), "Нет подтверждения");
                    d.move("EXPECTED", "DISPATCHED");
                }
                case "arrive" -> d.move("DISPATCHED", "ARRIVED");
                case "pass" -> d.check(true);
                case "fail" -> d.check(false);
                case "accept" -> {
                    if (!d.status.equals("ACCEPTED")) {
                        d.accept();
                        receive(new ProductsAccepted(id, o.lines));
                    }
                }
                case "reject" -> d.reject();
                case "requestReturn" -> d.move("REJECTED", "RETURN_REQUESTED");
                case "confirmReturn" -> d.move("RETURN_REQUESTED", "RETURNED");
                default -> throw new IllegalArgumentException("Неизвестная операция");
            }
            repo.save(d);
        }
        repo.save(o);
        return o;
    }

    private void receive(ProductsAccepted event) {
        for (int i = 0; i < event.lines().size(); i++) {
            var l = event.lines().get(i);
            inventory.receive(l.product(), event.deliveryId() + ":" + i, l.expiry(), l.quantity());
        }
    }
}
