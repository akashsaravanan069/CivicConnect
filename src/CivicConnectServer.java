import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Minimal REST API for CivicConnect using Java's built-in HttpServer.
 * Endpoints:
 *   GET /api/complaints?status=OPEN   -> list complaints by status
 *   GET /api/reports/categories       -> category-wise complaint report
 */
public class CivicConnectServer {

    public static void main(String[] args) throws Exception {
        ComplaintDao dao = new ComplaintDao();
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/api/complaints", exchange -> {
            String query = exchange.getRequestURI().getRawQuery();
            String status = "OPEN";
            if (query != null && query.startsWith("status=")) {
                status = query.substring("status=".length());
            }
            String body;
            try {
                List<String> rows = dao.findByStatus(status);
                body = String.join("\n", rows);
                if (body.isEmpty()) body = "No complaints with status " + status;
            } catch (Exception e) {
                body = "Error: " + e.getMessage();
            }
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        server.createContext("/api/reports/categories", exchange -> {
            String body;
            try {
                body = String.join("\n", dao.categoryReport());
            } catch (Exception e) {
                body = "Error: " + e.getMessage();
            }
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });

        server.start();
        System.out.println("CivicConnect API running on http://localhost:8080");
    }
}
