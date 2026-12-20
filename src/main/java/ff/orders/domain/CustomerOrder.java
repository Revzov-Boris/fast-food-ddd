package ff.orders.domain;

import java.util.*;
import java.math.*;
import java.time.*;

import static ff.shared.Rules.*;

public class CustomerOrder {
    public String id, status = "DRAFT";
    public List<Item> items = new ArrayList<>();
    public Instant completedAt;

    public record Item(String id, String name, BigDecimal price, int quantity, boolean ready) {
    }

    public void draft() {
        require(status.equals("DRAFT"), "Только черновик");
    }

    public void add(String name, BigDecimal price, int qty) {
        draft();
        require(qty > 0, "Количество положительное");
        items.add(new Item(UUID.randomUUID().toString(), name, price, qty, false));
    }

    private int index(String id) {
        for (int i = 0; i < items.size(); i++) if (items.get(i).id().equals(id)) return i;
        throw new IllegalArgumentException("Позиция не найдена");
    }

    public void change(String id, int qty) {
        draft();
        require(qty > 0, "Количество положительное");
        int i = index(id);
        var x = items.get(i);
        items.set(i, new Item(id, x.name(), x.price(), qty, false));
    }

    public void remove(String id) {
        draft();
        items.remove(index(id));
    }

    public void place() {
        draft();
        require(!items.isEmpty(), "Пустой заказ");
        status = "PLACED";
    }

    public void start() {
        require(status.equals("PLACED"), "Заказ не размещён");
        status = "COOKING";
    }

    public void ready(String id) {
        require(status.equals("COOKING"), "Приготовление не начато");
        int i = index(id);
        var x = items.get(i);
        items.set(i, new Item(id, x.name(), x.price(), x.quantity(), true));
        if (items.stream().allMatch(Item::ready)) status = "READY";
    }

    public void cancel() {
        require(status.equals("DRAFT") || status.equals("PLACED"), "Отмена запрещена");
        status = "CANCELLED";
    }

    public BigDecimal total() {
        return items.stream().map(x -> x.price().multiply(BigDecimal.valueOf(x.quantity()))).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void complete(Instant now) {
        require(status.equals("READY"), "Заказ не готов");
        status = "COMPLETED";
        completedAt = now;
    }
}
