package demo;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }

    @GetMapping("/healthz")
    public String healthz() {
        return "ok";
    }

    @GetMapping("/smoke")
    public ResponseEntity<Map<String, Object>> smoke() {
        String url = System.getenv("DATABASE_URL");
        if (url == null || url.isBlank()) {
            return ResponseEntity.status(500).body(Map.of("ok", false, "error", "DATABASE_URL is not set"));
        }
        try (Connection c = connect(url); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS smoke_ping (id serial PRIMARY KEY, note text)");
            ResultSet inserted = s.executeQuery("INSERT INTO smoke_ping (note) VALUES ('smoke') RETURNING id");
            inserted.next();
            int id = inserted.getInt(1);
            ResultSet back = s.executeQuery("SELECT note FROM smoke_ping WHERE id = " + id);
            back.next();
            return ResponseEntity.ok(Map.of("ok", "smoke".equals(back.getString(1)), "store", "postgres", "id", id));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("ok", false, "error", String.valueOf(e.getMessage())));
        }
    }

    /** DATABASE_URL is postgresql://user:pass@host:port/db?opts; the JDBC driver needs jdbc:postgresql://host:port/db?opts plus user and password. */
    static Connection connect(String url) throws Exception {
        if (url.startsWith("jdbc:")) return DriverManager.getConnection(url);
        URI u = URI.create(url);
        String[] user = u.getRawUserInfo() == null ? new String[] {"", ""} : (u.getRawUserInfo() + ":").split(":", 3);
        String jdbc = "jdbc:postgresql://" + u.getHost() + (u.getPort() > 0 ? ":" + u.getPort() : "") + u.getRawPath()
                + (u.getRawQuery() == null ? "" : "?" + u.getRawQuery());
        return DriverManager.getConnection(jdbc, URLDecoder.decode(user[0], StandardCharsets.UTF_8), URLDecoder.decode(user[1], StandardCharsets.UTF_8));
    }
}
