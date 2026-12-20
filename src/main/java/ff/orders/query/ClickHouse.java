package ff.orders.query;

import java.net.*;
import java.net.http.*;
import java.time.*;
import java.math.*;
import java.util.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ClickHouse {
    private final String url;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();

    public ClickHouse(@Value("${clickhouse.url}") String url) {
        this.url = url;
    }

    public String sql(String sql) {
        try {
            var req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(5)).header("X-ClickHouse-User", "fastfood").header("X-ClickHouse-Key", "fastfood").POST(HttpRequest.BodyPublishers.ofString(sql)).build();
            var r = client.send(req, HttpResponse.BodyHandlers.ofString());
            if (r.statusCode() != 200) throw new IllegalStateException(r.body());
            return r.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public void init() {
        sql("CREATE TABLE IF NOT EXISTS completed_orders (order_id UUID,event_id UUID,completed_at DateTime64(3,'UTC'),total_amount Decimal(15,2)) ENGINE=ReplacingMergeTree ORDER BY order_id");
    }

    public void insert(UUID id, UUID order, Instant time, BigDecimal amount) {
        init();
        sql("INSERT INTO completed_orders VALUES ('" + order + "','" + id + "',fromUnixTimestamp64Milli(" + time.toEpochMilli() + ")," + amount.toPlainString() + ")");
    }

    public CompletedOrdersStats stats(Instant from, Instant to) {
        init();
        var s = sql("SELECT count(),sum(total_amount) FROM completed_orders FINAL WHERE completed_at >= fromUnixTimestamp64Milli(" + from.toEpochMilli() + ") AND completed_at < fromUnixTimestamp64Milli(" + to.toEpochMilli() + ") FORMAT TabSeparated").strip().split("\\t");
        return new CompletedOrdersStats(Long.parseLong(s[0]), new BigDecimal(s[1]));
    }
}
