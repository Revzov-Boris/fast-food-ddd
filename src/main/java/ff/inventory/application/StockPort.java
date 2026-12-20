package ff.inventory.application;

import ff.inventory.domain.StockItem;

import java.util.List;

public interface StockPort {
    StockItem load(String id);

    void save(StockItem item);

    List<StockItem> list();
}
