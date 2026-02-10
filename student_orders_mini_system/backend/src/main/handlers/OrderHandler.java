package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import models.Order;
import services.OrderService;
import utils.Utils; 

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class OrderHandler implements HttpHandler {

    private final OrderService orderService = new OrderService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            // CORS
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                handlePost(exchange);
            } else if (exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                handleGet(exchange);
            } else {
                Utils.sendJson(exchange, 405, "{\"error\":\"method not allowed\"}");
            }
        } catch (Exception e) {
            e.printStackTrace();
            Utils.sendJson(exchange, 500, "{\"error\":\"server error\"}");
        }
    }

    // POST /orders
    private void handlePost(HttpExchange exchange) throws IOException {
        try {
            String body = Utils.readRequestBody(exchange);
            Map<String, String> data = Utils.parseFlatJson(body);

            String studentIdStr = data.get("studentId");
            String totalStr = data.get("total");
            String status = data.get("status");

            int id = orderService.createOrder(studentIdStr, totalStr, status);

            Utils.sendJson(exchange, 201, "{\"id\":" + id + ",\"studentId\":" + studentIdStr + "}");

        } catch (IllegalArgumentException e) {
            Utils.sendJson(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            e.printStackTrace();
            Utils.sendJson(exchange, 500, "{\"error\":\"db error\"}");
        }
    }

    // GET /orders?studentId=###
    private void handleGet(HttpExchange exchange) throws IOException {
        try {
            String query = exchange.getRequestURI().getQuery();
            Map<String, String> q = Utils.parseQuery(query);
            String studentIdStr = q.get("studentId");

            List<Order> orders = orderService.getOrdersByStudent(studentIdStr);

            StringBuilder sb = new StringBuilder();
            sb.append("[");
            for (int i = 0; i < orders.size(); i++) {
                Order o = orders.get(i);
                if (i > 0) sb.append(",");
                sb.append("{");
                sb.append("\"id\":").append(o.getId()).append(",");
                sb.append("\"studentId\":").append(o.getStudentId()).append(",");
                sb.append("\"total\":").append(o.getTotal()).append(",");
                sb.append("\"status\":\"").append(o.getStatus()).append("\",");
                sb.append("\"created_at\":\"").append(o.getCreatedAt()).append("\"");
                sb.append("}");
            }
            sb.append("]");

            Utils.sendJson(exchange, 200, sb.toString());

        } catch (IllegalArgumentException e) {
            Utils.sendJson(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            e.printStackTrace();
            Utils.sendJson(exchange, 500, "{\"error\":\"db error\"}");
        }
    }
}