package aks.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
public class ChangeListeners {
    private static final int LOW_STOCK = 5;
    private final JdbcTemplate db;
    private final ObjectMapper json;
    private final JavaMailSender mail;
    private final String[] recipients;

    public ChangeListeners(JdbcTemplate db, ObjectMapper json, JavaMailSender mail,
                           @Value("${stock.recipients}") String[] recipients) {
        this.db = db;
        this.json = json;
        this.mail = mail;
        this.recipients = recipients;
    }

    @JmsListener(destination = "stock.changes", subscription = "audit")
    public void logChange(Message message) throws JMSException {
        JsonNode event = readEvent(message);
        if (event == null) {
            return;
        }
        JsonNode data = event.get("data");
        db.update("""
                INSERT INTO change_log (event_id, operation, entity_type, entity_id, details)
                VALUES (?, ?, ?, ?, ?::jsonb)
                ON CONFLICT (event_id) DO NOTHING
                """, message.getLongProperty("eventId"), event.get("operation").asText(),
                event.get("entity").asText(), data.get("id").asInt(), data.toString());
    }

    @JmsListener(destination = "stock.changes", subscription = "notifications")
    @Transactional
    public void notifyLowStock(Message message) throws JMSException {
        JsonNode event = readEvent(message);
        if (event == null || !"Product".equals(event.get("entity").asText())
                || !"UPDATE".equals(event.get("operation").asText())) {
            return;
        }
        JsonNode data = event.get("data");
        int quantity = data.get("quantity").asInt();
        if (event.path("previousQuantity").asInt() < LOW_STOCK || quantity >= LOW_STOCK) {
            return;
        }
        int inserted = db.update("""
                INSERT INTO stock_notification (event_id) VALUES (?)
                ON CONFLICT (event_id) DO NOTHING
                """, message.getLongProperty("eventId"));
        if (inserted == 0) {
            return;
        }
        SimpleMailMessage letter = new SimpleMailMessage();
        letter.setFrom("stock@example.test");
        letter.setTo(recipients);
        letter.setSubject("Заканчивается товар");
        letter.setText("На складе осталось " + quantity + " шт. товара «" + data.get("name").asText() + "».");
        mail.send(letter);
    }

    private JsonNode readEvent(Message message) throws JMSException {
        if (!(message instanceof TextMessage text) || text.getText() == null
                || !(message.getObjectProperty("eventId") instanceof Long id) || id <= 0) {
            return null;
        }
        JsonNode event;
        try {
            event = json.readTree(text.getText());
        } catch (JsonProcessingException e) {
            return null;
        }
        JsonNode data = event.path("data");
        if (!Set.of("INSERT", "UPDATE", "DELETE").contains(event.path("operation").asText())
                || !data.path("id").isInt() || data.get("id").asInt() <= 0 || !data.path("name").isTextual()) {
            return null;
        }
        boolean valid = switch (event.path("entity").asText()) {
            case "Category" -> data.path("description").isTextual();
            case "Product" -> data.path("price").isNumber() && data.path("categoryId").isInt()
                    && data.path("quantity").isInt() && data.get("quantity").asInt() >= 0
                    && (!"UPDATE".equals(event.get("operation").asText()) || event.path("previousQuantity").isInt());
            default -> false;
        };
        return valid ? event : null;
    }
}
