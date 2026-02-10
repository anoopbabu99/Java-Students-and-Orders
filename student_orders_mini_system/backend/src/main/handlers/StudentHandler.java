package handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import models.Student;
import services.StudentService;
import utils.Utils; 

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class StudentHandler implements HttpHandler {

    private final StudentService studentService = new StudentService();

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
    // POST /students
    private void handlePost(HttpExchange exchange) throws IOException {
        try {
            String body = Utils.readRequestBody(exchange);
            Map<String, String> data = Utils.parseFlatJson(body);

            String name = data.get("name");
            String grade = data.get("grade");
            String school = data.get("school");

            int id = studentService.registerStudent(name, grade, school);
            
            Utils.sendJson(exchange, 201, "{\"id\":" + id + ",\"name\":\"" + escapeJson(name) + "\"}");

        } catch (IllegalArgumentException e) {
            Utils.sendJson(exchange, 400, "{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            e.printStackTrace();
            Utils.sendJson(exchange, 500, "{\"error\":\"db error\"}");
        }
    }
    // GET /students
    private void handleGet(HttpExchange exchange) throws IOException {
        try {
            List<Student> students = studentService.getAllStudents();
            
            StringBuilder sb = new StringBuilder();
            sb.append("[");
            for (int i = 0; i < students.size(); i++) {
                Student s = students.get(i);
                if (i > 0) sb.append(",");
                sb.append("{");
                sb.append("\"id\":").append(s.getId()).append(",");
                sb.append("\"name\":\"").append(escapeJson(s.getName())).append("\",");
                sb.append("\"grade\":\"").append(escapeJson(s.getGrade())).append("\",");
                sb.append("\"school\":\"").append(escapeJson(s.getSchool())).append("\",");
                sb.append("\"created_at\":\"").append(s.getCreatedAt()).append("\"");
                sb.append("}");
            }
            sb.append("]");
            
            Utils.sendJson(exchange, 200, sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
            Utils.sendJson(exchange, 500, "{\"error\":\"db error\"}");
        }
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}