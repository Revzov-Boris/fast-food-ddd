package ff.orders.query;

import java.math.BigDecimal;

public record CompletedOrdersStats(long count, BigDecimal totalAmount) {
}
