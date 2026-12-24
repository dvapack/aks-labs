package aks.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class Outbox {
    private final JdbcTemplate db;
    private final JmsTemplate jms;
    private final ObjectMapper json;

    public Outbox(JdbcTemplate db, JmsTemplate jms, ObjectMapper json) {
        this.db = db;
        this.jms = jms;
        this.json = json;
    }

    public void add(String operation, String entity, Object data, Integer previousQuantity) {
        ObjectNode event = json.createObjectNode();
        event.put("operation", operation);
        event.put("entity", entity);
        event.set("data", json.valueToTree(data));
        if (previousQuantity != null) {
            event.put("previousQuantity", previousQuantity);
        }
        db.update("INSERT INTO outbox (payload) VALUES (?)", event.toString());
    }

    @Scheduled(fixedDelay = 1000)
    public void publish() {
        var events = db.query("SELECT id, payload FROM outbox ORDER BY id LIMIT 100",
                (row, index) -> new Entry(row.getLong("id"), row.getString("payload")));
        for (Entry event : events) {
            jms.send("stock.changes", session -> {
                var message = session.createTextMessage(event.payload());
                message.setLongProperty("eventId", event.id());
                return message;
            });
            db.update("DELETE FROM outbox WHERE id = ?", event.id());
        }
    }

    private record Entry(long id, String payload) {}
}
