import com.sun.net.httpserver.HttpServer;
import handlers.OrderHandler;
import handlers.StudentHandler;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Map routes to the controller classes:
        server.createContext("/students", new StudentHandler());
        server.createContext("/orders", new OrderHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Server listening on http://localhost:" + port);
    }
}