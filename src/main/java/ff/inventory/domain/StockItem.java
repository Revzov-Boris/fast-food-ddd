package ff.inventory.domain;

import java.math.*;
import java.time.*;
import java.util.*;

import static ff.shared.Rules.*;

public class StockItem {
    public String id;
    public long version;
    public BigDecimal threshold = new BigDecimal("2");
    public List<Batch> batches = new ArrayList<>();
    public Set<String> receipts = new HashSet<>();
    public Count count;

    public record Batch(String id, LocalDate expiry, BigDecimal quantity) {
    }

    public record Count(long version, BigDecimal quantity, LocalDate expiry) {
    }

    public StockItem() {
    }

    public StockItem(String id) {
        this.id = id;
    }

    public BigDecimal available(LocalDate day) {
        return batches.stream().filter(b -> !b.expiry().isBefore(day)).map(Batch::quantity).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean critical(LocalDate day) {
        return available(day).compareTo(threshold) <= 0;
    }

    public void receive(String receipt, LocalDate expiry, BigDecimal qty) {
        positive(qty);
        require(expiry != null, "Нужен срок годности");
        if (receipts.add(receipt)) {
            batches.add(new Batch(receipt, expiry, qty));
            version++;
        }
    }

    public void consume(BigDecimal qty, LocalDate day) {
        positive(qty);
        require(available(day).compareTo(qty) >= 0, "Недостаточно пригодного запаса");
        batches.sort(Comparator.comparing(Batch::expiry).thenComparing(Batch::id));
        for (int i = 0; i < batches.size() && qty.signum() > 0; i++) {
            var b = batches.get(i);
            if (b.expiry().isBefore(day)) continue;
            var used = qty.min(b.quantity());
            batches.set(i, new Batch(b.id(), b.expiry(), b.quantity().subtract(used)));
            qty = qty.subtract(used);
        }
        version++;
    }

    public void writeOff(LocalDate day) {
        if (batches.removeIf(b -> b.expiry().isBefore(day))) version++;
    }

    public void take(BigDecimal qty, LocalDate expiry) {
        require(qty != null && qty.signum() >= 0, "Некорректный подсчёт");
        count = new Count(version, qty, expiry);
    }

    public void adjust(LocalDate day) {
        require(count != null && count.version() == version, "Подсчёт устарел или отсутствует");
        var delta = count.quantity().subtract(available(day));
        if (delta.signum() < 0) consume(delta.negate(), day);
        else if (delta.signum() > 0) {
            require(count.expiry() != null && !count.expiry().isBefore(day), "Укажите пригодный срок для излишка");
            receive(UUID.randomUUID().toString(), count.expiry(), delta);
        } else version++;
        count = null;
    }
}
