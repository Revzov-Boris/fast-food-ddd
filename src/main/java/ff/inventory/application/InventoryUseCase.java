package ff.inventory.application;

import ff.inventory.domain.StockItem;

import java.math.*;
import java.time.*;
import java.util.*;

public interface InventoryUseCase {
    void receive(String product, String receipt, LocalDate expiry, BigDecimal qty);

    StockItem execute(String product, String action, BigDecimal qty, LocalDate expiry);

    List<StockItem> list();
}
