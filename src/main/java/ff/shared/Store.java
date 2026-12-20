package ff.shared;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class Store {
    private final JdbcTemplate db;
    private final ObjectMapper json = new ObjectMapper().registerModule(new JavaTimeModule());

    public Store(JdbcTemplate db) {
        this.db = db;
    }

    private <T> T decode(String s, Class<T> t) {
        try {
            return json.readValue(s, t);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public <T> T get(String kind, String id, Class<T> t) {
        var rows = db.query("select body::text from aggregates where kind=? and id=? for update", (r, n) -> decode(r.getString(1), t), kind, id);
        if (rows.isEmpty()) throw new IllegalArgumentException("Объект не найден: " + id);
        return rows.getFirst();
    }

    public <T> List<T> list(String kind, Class<T> t) {
        return db.query("select body::text from aggregates where kind=? order by id", (r, n) -> decode(r.getString(1), t), kind);
    }

    public void save(String kind, String id, Object value) {
        try {
            db.update("insert into aggregates values(?,?,cast(? as jsonb)) on conflict(kind,id) do update set body=excluded.body", kind, id, json.writeValueAsString(value));
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
