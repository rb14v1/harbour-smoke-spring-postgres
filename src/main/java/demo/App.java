package demo;

import java.util.Map;
import java.util.UUID;
import org.bson.Document;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class App {
    private final MongoTemplate mongo; // connects to MONGODB_URI via spring.data.mongodb.uri

    App(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }

    @GetMapping("/healthz")
    public String healthz() {
        return "ok";
    }

    @GetMapping("/smoke")
    public ResponseEntity<Map<String, Object>> smoke() {
        String uri = System.getenv("MONGODB_URI");
        if (uri == null || uri.isBlank()) {
            return ResponseEntity.status(500).body(Map.of("ok", false, "error", "MONGODB_URI is not set"));
        }
        try {
            String id = UUID.randomUUID().toString();
            mongo.insert(new Document("_id", id).append("note", "smoke"), "smoke_ping");
            Document back = mongo.findById(id, Document.class, "smoke_ping");
            return ResponseEntity.ok(Map.of("ok", back != null && "smoke".equals(back.getString("note")), "store", "mongo", "id", id));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("ok", false, "error", String.valueOf(e.getMessage())));
        }
    }
}
