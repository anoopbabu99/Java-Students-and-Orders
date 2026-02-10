package services;

import daos.OrderDAO;
import models.Order;
import java.util.List;

public class OrderService {

    private final OrderDAO orderDAO = new OrderDAO();

    public int createOrder(String studentIdStr, String totalStr, String status) throws Exception {
        if (studentIdStr == null || totalStr == null || status == null) {
            throw new IllegalArgumentException("studentId, total, and status are required");
        }

        int studentId;
        double total;
        try {
            studentId = Integer.parseInt(studentIdStr);
            total = Double.parseDouble(totalStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("studentId and total must be numeric");
        }

        if (!status.equals("pending") && !status.equals("paid")) {
            throw new IllegalArgumentException("status must be 'pending' or 'paid'");
        }

        Order o = new Order(studentId, total, status);
        return orderDAO.create(o);
    }

    public List<Order> getOrdersByStudent(String studentIdStr) throws Exception {
        if (studentIdStr == null) {
            throw new IllegalArgumentException("studentId query parameter required");
        }

        int studentId;
        try {
            studentId = Integer.parseInt(studentIdStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("studentId must be numeric");
        }

        return orderDAO.findByStudentId(studentId);
    }
}