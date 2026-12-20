package ff.purchasing.domain;

import java.util.*;
import java.math.*;
import java.time.*;

import static ff.shared.Rules.*;

public class SupplyOrder {
    public String id, supplier, status = "DRAFT";
    public List<Line> lines = new ArrayList<>();

    public record Line(String product, BigDecimal quantity, LocalDate expiry) {
    }

    public void edit(List<Line> lines) {
        require(status.equals("DRAFT"), "Только черновик");
        require(lines != null, "Нужны строки");
        for (var l : lines) {
            positive(l.quantity());
            require(l.product() != null && !l.product().isBlank() && l.expiry() != null, "Нужны продукт и срок");
        }
        this.lines = new ArrayList<>(lines);
    }

    public void send() {
        require(status.equals("DRAFT") && !lines.isEmpty(), "Нужен непустой черновик");
        status = "SENT";
    }

    public void response(boolean yes) {
        require(status.equals("SENT"), "Заказ не ожидает ответа");
        status = yes ? "CONFIRMED" : "REJECTED";
    }
}
